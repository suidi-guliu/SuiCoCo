package com.suicoco.core.editor

/**
 * 收缩选区（Shrink Selection / Shift+Alt+←）内核（v0.3.47）。
 *
 * 背景：编辑器已有 [ExpandSelectionModel]（智能扩展选区 / Shift+Alt+→）按
 * 「折叠光标 → 词块 → 括号内部 → 含括号 → 整行 → 全文」逐级扩大选区，但缺 VSCode 同款的
 * 反向能力——从当前选区逐级收缩。本内核与 [ExpandSelectionModel] 严格对称：复用
 * [WordMovementModel] 的词块判定与 [BracketMatchModel] 的括号配对，按
 * 「全文 → 整行含行尾符 → 整行内容 → 含括号 → 括号内部 → 词块 → 折叠光标」逐级收缩，
 * 拆成纯逻辑：只根据当前选区形态给出「下一级」更小的区间，文本不变、只返回选区，
 * 天然支持连点收缩、到折叠光标后 changed=false 幂等、可独立编译单测，且不触碰撤销树/补全/minimap。
 *
 * 设计约束（与 [ExpandSelectionModel] / [WordMovementModel] / [BracketMatchModel] 同口径）：
 *  - 偏移为 0-based UTF-16 code unit（与 Kotlin String index / TextFieldValue.selection 一致）；
 *  - 输入选区允许反向（anchor>active），先规范化为 start<=end 再计算；越界夹紧到 [0, text.length]；
 *  - 括号只处理 ()[]{}，跳过字符串/字符/注释（由 [BracketMatchModel] 负责）；
 *  - 行边界按 CRLF / LF / 孤立 CR 同口径拆行；「整行内容」不含行尾符，「整行」含行尾符；
 *  - 单次收缩严格单调变小（changed=true 时新区间是真子集），重复调用收敛到折叠光标且不再变化；
 *  - 跨行选区（含换行符）直接走整行收缩，不按词块/括号语义处理；
 *  - 空文本、空输入、超 [MAX_TEXT_LENGTH] 文本、无词无括号的空白行全部失败安全返回；
 *  - 零 Android / Compose / 三方依赖，core 不依赖 feature 的约束不变。
 */
class ShrinkSelectionModel(
    private val wordModel: WordMovementModel = WordMovementModel(),
    private val bracketModel: BracketMatchModel = BracketMatchModel()
) {
    companion object {
        /** 单次处理的最大文本长度；超出直接失败安全，避免超大文档构造行表卡顿。 */
        const val MAX_TEXT_LENGTH: Int = 2_000_000
    }

    /** 本次收缩到达的层级，便于 UI 提示与单测断言。 */
    enum class Stage {
        NONE,           // 空输入 / 已折叠且无变化
        LINE,           // 整行（含行尾符 → 整行内容）
        BRACKET,        // 含括号
        BRACKET_INNER,  // 括号内部（不含括号本身）
        WORD,           // 词块
        CARET           // 折叠光标
    }

    /** 收缩结果：新的半开选区 [start, end)、到达层级、是否真的改变（供 UI 决定是否写回）。 */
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
     * 计算下一级选区。不改变文本，只给出更小的选区区间。
     * 空输入 / 空文本 / 超容量 / 已折叠时返回 changed=false 的原区间（夹紧后）。
     */
    fun shrink(text: String, selStart: Int, selEnd: Int): Result {
        val len = text.length
        if (len == 0) return Result(0, 0, Stage.NONE, false)
        var s = selStart.coerceIn(0, len)
        var e = selEnd.coerceIn(0, len)
        if (s > e) { val t = s; s = e; e = t }
        if (len > MAX_TEXT_LENGTH) return Result(s, e, Stage.NONE, false)
        // 已折叠光标：幂等终点，重复触发不再变化。
        if (s == e) return Result(s, e, Stage.CARET, false)

        val lines = linesOf(text, len)
        val pairs = bracketModel.matchesOf(text)
        val lineS = lineAt(lines, s)
        val lineE = lineAt(lines, (e - 1).coerceAtLeast(0))
        val crossesLine = lineS !== lineE

        // 1) 全文 [0,len) → 起点所在行的整行含行尾符（无行尾符则退到整行内容）。
        if (s == 0 && e == len) {
            if (lineS.fullEnd > lineS.contentEnd) {
                return Result(lineS.fullStart, lineS.fullEnd, Stage.LINE, true)
            }
            if (lineS.contentStart < lineS.contentEnd) {
                return Result(lineS.contentStart, lineS.contentEnd, Stage.LINE, true)
            }
            return Result(0, 0, Stage.CARET, true)
        }

        // 2) 跨行选区（非全文）→ 直接走整行：收缩到起点行的整行内容，空行则折叠。
        if (crossesLine) {
            if (lineS.contentStart < lineS.contentEnd &&
                (lineS.contentStart > s || lineS.contentEnd < e)
            ) {
                return Result(lineS.contentStart, lineS.contentEnd, Stage.LINE, true)
            }
            return Result(s, s, Stage.CARET, true)
        }

        // 从此处起 s、e 落在同一行。

        // 3) 当前恰好是某行的「整行含行尾符」→ 收缩到该行「整行内容」。
        for (line in lines) {
            if (line.fullStart == s && line.fullEnd == e && line.fullEnd > line.contentEnd) {
                if (line.contentStart < line.contentEnd) {
                    return Result(line.contentStart, line.contentEnd, Stage.LINE, true)
                }
                return Result(s, s, Stage.CARET, true) // 空行无可收缩内容 → 折叠
            }
        }

        // 4) 当前恰好是「含括号」→ 收缩到「括号内部」；空括号则折叠到开括号之后。
        for (p in pairs) {
            if (p.openStart == s && p.closeStart + 1 == e) {
                if (p.closeStart > p.openStart + 1) {
                    return Result(p.openStart + 1, p.closeStart, Stage.BRACKET_INNER, true)
                }
                return Result(p.openStart + 1, p.openStart + 1, Stage.CARET, true)
            }
        }

        // 5) 当前恰好是某行的「整行内容」→ 收缩到行内最外层括号（含括号）；无括号则到词块。
        if (lineS.contentStart == s && lineS.contentEnd == e) {
            val inLine = pairs.filter { it.openStart >= s && it.closeStart + 1 <= e }
            if (inLine.isNotEmpty()) {
                val outer = inLine.maxByOrNull { it.closeStart - it.openStart }!!
                if (outer.openStart != s || outer.closeStart + 1 != e) {
                    return Result(outer.openStart, outer.closeStart + 1, Stage.BRACKET, true)
                }
            }
            val w = firstWordIn(text, s, e)
            if (w != null && (w.first > s || w.last + 1 < e)) {
                return Result(w.first, w.last + 1, Stage.WORD, true)
            }
            return Result(s, s, Stage.CARET, true)
        }

        // 6) 当前恰好是「括号内部」→ 收缩到起点所在词块。
        for (p in pairs) {
            if (p.openStart + 1 == s && p.closeStart == e) {
                val w = firstWordIn(text, s, e)
                if (w != null && (w.first > s || w.last + 1 < e)) {
                    return Result(w.first, w.last + 1, Stage.WORD, true)
                }
                return Result(s, s, Stage.CARET, true)
            }
        }

        // 7) 当前恰好是词块 → 折叠到词块起点。
        val w = wordModel.wordRangeAt(text, s)
        if (w != null && w.first == s && w.last + 1 == e) {
            return Result(s, s, Stage.CARET, true)
        }

        // 8) 其它任意单行区间 → 收缩到起点词块（若严格更窄），否则折叠光标。
        val inner = firstWordIn(text, s, e)
        if (inner != null && inner.first >= s && inner.last + 1 <= e &&
            (inner.first > s || inner.last + 1 < e)
        ) {
            return Result(inner.first, inner.last + 1, Stage.WORD, true)
        }
        return Result(s, s, Stage.CARET, true)
    }

    /** 在 [s, e) 内找第一个词块：跳过前导空白后复用 wordRangeAt；无词返回 null。 */
    private fun firstWordIn(text: String, s: Int, e: Int): IntRange? {
        var p = s
        while (p < e && text[p].isWhitespace()) p++
        if (p >= e) return null
        return wordModel.wordRangeAt(text, p)
    }

    /** 按 CRLF / LF / 孤立 CR 拆行；至少返回一行，涵盖空文本。 */
    private fun linesOf(text: String, len: Int): List<Line> {
        val lines = ArrayList<Line>()
        var fullStart = 0
        var contentStart = 0
        var i = 0
        while (i < len) {
            val c = text[i]
            if (c == '\r' || c == '\n') {
                val seqEnd = if (c == '\r' && i + 1 < len && text[i + 1] == '\n') i + 2 else i + 1
                lines.add(Line(fullStart, contentStart, i, seqEnd))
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

    /** 取覆盖 offset 的行：换行序列起点归到上一行，序列之后的偏移归到下一行。 */
    private fun lineAt(lines: List<Line>, offset: Int): Line {
        val lastFullEnd = lines.last().fullEnd
        for (line in lines) {
            if (offset < line.fullEnd) return line
            if (offset == line.fullEnd && line.fullEnd == lastFullEnd) return line
        }
        return lines.last()
    }
}
