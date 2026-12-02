package com.suicoco.core.editor

/**
 * 字符转置（Transpose Characters）内核（v0.3.51）。
 *
 * 把 VSCode 高频编辑能力「Transpose Characters」（Ctrl+T）收敛为纯 Kotlin 计算：
 *  - 折叠光标：交换光标两侧相邻字符，光标随交换结果移动到被交换两字符之后（连续 Ctrl+T 可把字符逐格右移）；
 *    光标在行首 / 文首时交换右侧两个字符，光标在行末 / 文末时交换左侧两个字符；
 *  - 有选区：按 Unicode code point 反转选区内字符顺序（与 [CaseModel] / [LineOperationsModel] /
 *    [WordMovementModel] 职责正交，不改动选区外任何字符）。
 *
 * 设计约束（与既有内核同口径）：
 *  - 偏移按 UTF-16 code unit 计（与 Compose TextRange / BasicTextField selection 一致），
 *    「字符」按 Unicode code point 处理，中文 / emoji 代理对 (surrogate pair) 不被拆开；
 *  - 换行符 CRLF / LF / 孤立 CR 逐字节保留，转置不跨越换行符（换行符视为不可分割的行边界）；
 *  - 越界夹紧到 [0, text.length]、反向选区规范化、空输入 / 单字符 / 超长文本失败安全幂等；
 *  - 只产出 [Result]，零 Android / Compose / 三方依赖，core 不依赖 feature 的架构约束不变。
 */
class TransposeModel {

    /** [start,end) 为转置后新文本中受影响片段的区间，caret 为新光标位置（UTF-16 code unit）。 */
    data class Result(val text: String, val start: Int, val end: Int, val caret: Int)

    companion object {
        /** 单次转置的文本上限，超出失败安全返回 null。 */
        const val MAX_TEXT = 2_000_000
    }

    /** offset 所在 code point 的起始索引：落在 low surrogate 上时归到前一个 high surrogate。 */
    private fun cpStartAt(text: String, offset: Int): Int {
        val at = offset.coerceIn(0, text.length)
        return if (at > 0 && at < text.length &&
            Character.isLowSurrogate(text[at]) && Character.isHighSurrogate(text[at - 1])
        ) at - 1 else at
    }

    /** 从 index 起该 code point 的结束索引（exclusive）。 */
    private fun cpEndFrom(text: String, index: Int): Int {
        if (index >= text.length) return text.length
        return if (Character.isHighSurrogate(text[index]) && index + 1 < text.length &&
            Character.isLowSurrogate(text[index + 1])
        ) index + 2 else index + 1
    }

    /** 光标左侧 code point 的 [start,end)，不存在返回 null。 */
    private fun cpBefore(text: String, at: Int): Pair<Int, Int>? {
        if (at <= 0) return null
        val e = at.coerceAtMost(text.length)
        val s = if (e >= 2 && Character.isLowSurrogate(text[e - 1]) && Character.isHighSurrogate(text[e - 2]))
            e - 2 else e - 1
        return s to e
    }

    /** 光标右侧 code point 的 [start,end)，不存在返回 null。 */
    private fun cpAfter(text: String, at: Int): Pair<Int, Int>? {
        if (at >= text.length) return null
        val s = at.coerceAtLeast(0)
        return s to cpEndFrom(text, s)
    }

    /** code point 是否为换行符（CR / LF 均不参与跨行交换）。 */
    private fun isNewlineCp(text: String, s: Int, e: Int): Boolean {
        if (e - s != 1) return false
        val c = text[s]
        return c == '\r' || c == '\n'
    }

    private data class Swap(val aStart: Int, val aEnd: Int, val bStart: Int, val bEnd: Int, val caret: Int)

    /**
     * 折叠光标转置：交换光标两侧相邻 code point，光标落在被交换两字符之后。
     * 换行符视为行边界：紧邻换行符时改取另一侧的两个同排字符；无处可取则失败安全返回 null。
     */
    private fun transposeAtCaret(text: String, offset: Int): Result? {
        val len = text.length
        if (len < 2) return null
        val at = cpStartAt(text, offset)
        val left = cpBefore(text, at)
        val right = cpAfter(text, at)
        val leftOk = left != null && !isNewlineCp(text, left.first, left.second)
        val rightOk = right != null && !isNewlineCp(text, right.first, right.second)

        val swap = when {
            leftOk && rightOk -> {
                val l = left!!
                val r = right!!
                Swap(l.first, l.second, r.first, r.second, r.second)
            }
            rightOk && !leftOk -> {
                val first = right!!
                val second = cpAfter(text, first.second) ?: return null
                if (isNewlineCp(text, second.first, second.second)) return null
                Swap(first.first, first.second, second.first, second.second, second.second)
            }
            leftOk && !rightOk -> {
                val second = left!!
                val first = cpBefore(text, second.first) ?: return null
                if (isNewlineCp(text, first.first, first.second)) return null
                Swap(first.first, first.second, second.first, second.second, second.second)
            }
            else -> return null
        }
        val a = text.substring(swap.aStart, swap.aEnd)
        val b = text.substring(swap.bStart, swap.bEnd)
        if (a == b && swap.aStart == swap.bStart) return null
        val newText = text.substring(0, swap.aStart) + b + a + text.substring(swap.bEnd)
        if (newText == text) return null
        return Result(newText, swap.caret, swap.caret, swap.caret)
    }

    /** 选区反转：按 code point 反转 [start,end) 内字符，边界对齐代理对。 */
    private fun reverseRange(text: String, start: Int, end: Int): Result? {
        val len = text.length
        var s = start.coerceIn(0, len)
        var e = end.coerceIn(0, len)
        if (s > e) { val t = s; s = e; e = t }
        if (s >= e) return null
        s = cpStartAt(text, s)
        if (e < len && e > 0 && Character.isLowSurrogate(text[e]) && Character.isHighSurrogate(text[e - 1])) e += 1
        if (s >= e) return null
        val cps = ArrayList<String>()
        var i = s
        while (i < e) {
            val next = cpEndFrom(text, i)
            cps.add(text.substring(i, next))
            i = next
        }
        if (cps.size < 2) return null
        val reversed = buildString(e - s) {
            for (j in cps.indices.reversed()) append(cps[j])
        }
        if (reversed == text.substring(s, e)) return null
        val newText = text.substring(0, s) + reversed + text.substring(e)
        return Result(newText, s, e, e)
    }

    /**
     * 执行转置：start == end 时交换光标两侧字符，否则反转选区内字符顺序。
     * 返回 null 表示无可转置内容（失败安全，调用方不改动文本）。
     */
    fun apply(text: String, start: Int, end: Int): Result? {
        if (text.isEmpty() || text.length > MAX_TEXT) return null
        val s = start.coerceIn(0, text.length)
        val e = end.coerceIn(0, text.length)
        return if (s == e) transposeAtCaret(text, s) else reverseRange(text, s, e)
    }
}
