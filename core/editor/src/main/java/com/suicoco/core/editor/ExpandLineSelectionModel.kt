package com.suicoco.core.editor

/**
 * 扩展行选区（Expand Line Selection / Ctrl+L）内核（v0.3.48）。
 *
 * 背景：编辑器已有 [ExpandSelectionModel]（智能扩展选区 / Shift+Alt+→）按词块/括号/整行/全文
 * 逐级扩大，但 VSCode 还有更高频的「Ctrl+L：选中当前整行，再按逐行向下扩展」——它只做纯行级
 * 扩展，与词法阶梯扩选、缩选职责正交。本内核把这一交互拆成纯逻辑：只根据当前选区形态给出
 * 「下一级」整行区间，文本不变、只返回选区，天然支持连点/连按扩展、到文末后 changed=false
 * 幂等，可独立编译单测，且不触碰撤销树/补全/minimap。
 *
 * 语义（对齐 VSCode）：
 *  - 折叠光标：一次选中光标所在行的整行（含行尾符，末行无行尾符则到文本末尾）；
 *  - 任意非整行选区（含手动拖选的半行）先对齐到其覆盖的整行，不额外加行；
 *  - 已是整行选区：每次向下扩展一行（起点行保持不变），直到文档末尾；
 *  - 全文 [0,len) 为幂等终点，重复触发 changed=false。
 *
 * 设计约束（与 [ExpandSelectionModel] / [ShrinkSelectionModel] 同口径）：
 *  - 偏移为 0-based UTF-16 code unit（与 Kotlin String index / TextFieldValue.selection 一致）；
 *  - 输入选区允许反向（anchor>active），先规范化为 start<=end 再计算；越界夹紧到 [0, text.length]；
 *  - 行边界按 CRLF / LF / 孤立 CR 同口径拆行；「整行」含行尾符，「整行内容」不含行尾符；
 *  - 单次扩展严格单调不变小（changed=true 时新区间真包含旧区间），重复调用收敛到文末后幂等；
 *  - 空文本、空输入、超 [MAX_TEXT_LENGTH] / [MAX_LINES] 文本全部失败安全返回；
 *  - 零 Android / Compose / 三方依赖，core 不依赖 feature 的约束不变。
 */
class ExpandLineSelectionModel {
    companion object {
        /** 单次处理的最大文本长度；超出直接失败安全，避免超大文档构造行表卡顿。 */
        const val MAX_TEXT_LENGTH: Int = 2_000_000

        /** 单次处理的最大行数；超出直接失败安全，避免极端短行文档占用过多内存。 */
        const val MAX_LINES: Int = 200_000
    }

    /** 扩展到达的层级，便于 UI 提示与单测断言。 */
    enum class Stage {
        NONE,      // 空输入 / 已到文末且无变化
        LINE,      // 单个整行
        LINES,     // 多个整行
        DOCUMENT   // 全文
    }

    /** 扩展结果：新的半开选区 [start, end)、到达层级、是否真的改变（供 UI 决定是否写回）。 */
    data class Result(
        val start: Int,
        val end: Int,
        val stage: Stage,
        val changed: Boolean
    )

    /** 一行在原文中的边界，全部为 UTF-16 偏移。 */
    private data class Line(
        val fullStart: Int,
        val contentStart: Int,
        val contentEnd: Int,
        val fullEnd: Int
    )

    /**
     * 计算下一级行选区。不改变文本，只给出新的选区区间。
     * 空输入 / 空文本 / 超容量 / 已全文时返回 changed=false 的原区间（夹紧后）。
     */
    fun expandLine(text: String, selStart: Int, selEnd: Int): Result {
        val len = text.length
        if (len == 0) return Result(0, 0, Stage.NONE, false)
        var s = selStart.coerceIn(0, len)
        var e = selEnd.coerceIn(0, len)
        if (s > e) { val t = s; s = e; e = t }
        if (len > MAX_TEXT_LENGTH) return Result(s, e, Stage.NONE, false)
        // 全文：幂等终点，重复触发不再变化（单行文本文档按操作语义记为 LINE）。
        if (s == 0 && e == len) {
            val singleLine = text.indexOf('\n') < 0 && text.indexOf('\r') < 0
            return Result(s, e, if (singleLine) Stage.LINE else Stage.DOCUMENT, false)
        }

        val lines = linesOf(text, len) ?: return Result(s, e, Stage.NONE, false)
        val firstLine = lineIndexAtCaret(lines, s)
        val lastLine = lineIndexAtCaret(lines, (e - 1).coerceAtLeast(0))
        val start = lines[firstLine].fullStart
        val endOfCovered = lines[lastLine].fullEnd

        return when {
            // 已是整行选区：向下再扩一行（起点行不变）。
            s == start && e == endOfCovered -> {
                val newEnd = if (lastLine < lines.lastIndex) lines[lastLine + 1].fullEnd else len
                build(start, newEnd, s, e, len, lines)
            }
            // 任意非整行选区（含折叠光标）：先对齐到覆盖的整行。
            else -> build(start, endOfCovered, s, e, len, lines)
        }
    }

    /** 统一构造结果并标注层级/是否变化。 */
    private fun build(
        start: Int, end: Int, oldStart: Int, oldEnd: Int, len: Int, lines: List<Line>
    ): Result {
        val stage = when {
            start >= end -> Stage.NONE
            // 单行文本文档的整行选中同时等于全文，按操作语义记为 LINE。
            lineIndexAtCaret(lines, start) == lineIndexAtCaret(lines, end - 1) -> Stage.LINE
            start == 0 && end == len -> Stage.DOCUMENT
            else -> Stage.LINES
        }
        return Result(start, end, stage, start != oldStart || end != oldEnd)
    }

    /** 按 CRLF / LF / 孤立 CR 拆行；至少返回一行，超 [MAX_LINES] 返回 null。 */
    private fun linesOf(text: String, len: Int): List<Line>? {
        val lines = ArrayList<Line>()
        var fullStart = 0
        var contentStart = 0
        var i = 0
        while (i < len) {
            val c = text[i]
            if (c == '\r' || c == '\n') {
                val seqEnd = if (c == '\r' && i + 1 < len && text[i + 1] == '\n') i + 2 else i + 1
                lines.add(Line(fullStart, contentStart, i, seqEnd))
                if (lines.size > MAX_LINES) return null
                fullStart = seqEnd
                contentStart = seqEnd
                i = seqEnd
            } else {
                i++
            }
        }
        lines.add(Line(fullStart, contentStart, len, len))
        return lines
    }

    /**
     * 取覆盖 offset 的行：换行序列起点归到上一行，序列之后的偏移归到下一行；
     * 文末偏移归到最后一行。折叠光标在行首时应归到下一行，故此口径与选区右端一致。
     */
    private fun lineIndexAtCaret(lines: List<Line>, offset: Int): Int {
        for (i in lines.indices) {
            if (offset < lines[i].fullEnd) return i
            if (offset == lines[i].fullEnd && i == lines.lastIndex) return i
        }
        return lines.lastIndex
    }
}
