package com.suicoco.core.editor

/**
 * 智能扩展选区（Expand Selection / Shift+Alt+→）内核（v0.3.42）。
 *
 * 背景：编辑器已有 [WordMovementModel]（按词移动/删除）、[BracketMatchModel]（括号配对/跳转）、
 * [FoldingModel]（折叠区间）、[SelectionHighlightModel]（匹配高亮）等词法能力，但缺 VSCode 的
 * 「逐步扩大选区」：光标 → 词块 → 最近包围括号 → 整行 → 全文。本内核把这一交互拆成纯逻辑：
 * 复用两个既有内核的判定结果，按当前区间形态给出「下一级」区间，文本不变、只返回选区，
 * 天然幂等（到全文后再触发 changed=false）、可独立编译单测，且不触碰撤销树/补全/minimap。
 *
 * 设计约束（与 [WordMovementModel] / [BracketMatchModel] 同口径）：
 *  - 偏移为 0-based UTF-16 code unit（与 Kotlin String index / TextFieldValue.selection 一致）；
 *  - 输入选区允许反向（anchor>active），先规范化为 start<=end 再计算；越界夹紧到 [0, text.length]；
 *  - 括号只处理 ()[]{}，跳过字符串/字符/注释（由 [BracketMatchModel] 负责）；
 *  - 行边界按 CRLF / LF / 孤立 CR 同口径拆行；「整行内容」不含行尾符，「整行」含行尾符；
 *  - 阶梯严格单调扩大：caret → 词块/行内容 → 括号内部 → 含括号 → 整行 → 全文，
 *    任一级若已是更大区间则不回退；重复调用到全文后 changed=false（幂等）；
 *  - 空文本、空输入、超 [MAX_TEXT_LENGTH] 文本、无词无括号的空白行全部失败安全返回；
 *  - 零 Android / Compose / 三方依赖，core 不依赖 feature 的约束不变。
 */
class ExpandSelectionModel(
    private val wordModel: WordMovementModel = WordMovementModel(),
    private val bracketModel: BracketMatchModel = BracketMatchModel()
) {
    companion object {
        /** 单次处理的最大文本长度；超出直接失败安全，避免超大文档构造行表卡顿。 */
        const val MAX_TEXT_LENGTH: Int = 2_000_000
    }

    /** 扩展到达的层级，便于 UI 提示与单测断言。 */
    enum class Stage {
        NONE,           // 空输入 / 已到顶且无变化
        WORD,           // 词块
        BRACKET_INNER,  // 括号内部（不含括号本身）
        BRACKET,        // 含括号
        LINE,           // 整行（内容或含行尾符）
        DOCUMENT        // 全文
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
     * 计算下一级选区。不改变文本，只给出新的选区区间。
     * 空输入 / 空文本 / 超容量 / 已全文时返回 changed=false 的原区间（夹紧后）。
     */
    fun expand(text: String, selStart: Int, selEnd: Int): Result {
        val len = text.length
        if (len == 0) return Result(0, 0, Stage.NONE, false)
        var s = selStart.coerceIn(0, len)
        var e = selEnd.coerceIn(0, len)
        if (s > e) { val t = s; s = e; e = t }
        if (len > MAX_TEXT_LENGTH) return Result(s, e, Stage.NONE, false)
        // 已全文：幂等终点，重复触发不再变化。
        if (s == 0 && e == len) return Result(0, len, Stage.DOCUMENT, false)

        // 1) 折叠光标（无选区）：优先扩到光标所在词块，其次扩到当前行的整行内容，
        //    空行（无词且行内容为空）直接扩到全文，避免重复触发卡在零宽区间。
        if (s == e) {
            val w = wordModel.wordRangeAt(text, s)
            // wordRangeAt 返回闭区间 IntRange（last 为末字符下标），半开终点为 last + 1。
            if (w != null && w.first <= w.last && w.first <= s && s <= w.last + 1) {
                return Result(w.first, w.last + 1, Stage.WORD, true)
            }
            val lines = linesOf(text, len)
            val line = lineAt(lines, s)
            if (line.contentStart < line.contentEnd) {
                return Result(line.contentStart, line.contentEnd, Stage.LINE, true)
            }
            return Result(0, len, Stage.DOCUMENT, true)
        }

        val pairs = bracketModel.matchesOf(text)
        // 2a) 当前恰好是某对括号的「内部」→ 扩到「含括号」。
        for (p in pairs) {
            if (p.openStart + 1 == s && p.closeStart == e) {
                return Result(p.openStart, p.closeStart + 1, Stage.BRACKET, true)
            }
        }
        // 2b) 当前恰好是「含括号」→ 扩到最近外层括号内部；无外层则退到整行。
        for (p in pairs) {
            if (p.openStart == s && p.closeStart + 1 == e) {
                val outer = pairs
                    .filter { it.openStart < s && it.closeStart >= e }
                    .minByOrNull { it.closeStart - it.openStart }
                if (outer != null) {
                    return Result(outer.openStart + 1, outer.closeStart, Stage.BRACKET_INNER, true)
                }
                return expandToLine(text, s, e, len)
            }
        }
        // 2c) 当前是词块（或与词块有交集，如手动拖选了半个词）→ 先补齐到整词，
        //     再扩到最近包围括号的内部；无包围括号则退到整行。
        //     跨行选区（含换行符）不属于词块补齐语义，直接走 2d 的整行扩展。
        val selectionHasNewline = text.indexOf('\n', s).let { it in s until e } ||
            text.indexOf('\r', s).let { it in s until e }
        val w = if (selectionHasNewline) null else wordModel.wordRangeAt(text, s)
        if (w != null && w.first <= w.last && w.first <= e && w.last + 1 >= s) {
            if (w.first < s || w.last + 1 > e) {
                return Result(w.first, w.last + 1, Stage.WORD, true)
            }
            val enclosing = pairs
                .filter { it.openStart < s && it.closeStart >= e }
                .minByOrNull { it.closeStart - it.openStart }
            if (enclosing != null) {
                return Result(enclosing.openStart + 1, enclosing.closeStart, Stage.BRACKET_INNER, true)
            }
            return expandToLine(text, s, e, len)
        }
        // 2d) 其它形态（手动拖选的任意区间）→ 扩到覆盖的整行；已是整行则再扩一级。
        return expandToLine(text, s, e, len)
    }

    /** 把任意区间扩到「整行内容 → 整行含行尾符 → 全文」，保证单调不退。 */
    private fun expandToLine(text: String, s: Int, e: Int, len: Int): Result {
        val lines = linesOf(text, len)
        val first = lineAt(lines, s)
        val last = lineAt(lines, (e - 1).coerceAtLeast(0))
        val contentStart = first.contentStart
        val contentEnd = last.contentEnd
        // 若当前区间已覆盖整行内容，下一级扩到含行尾符的整行（或全文）。
        if (s <= contentStart && e >= contentEnd) {
            val fullStart = first.fullStart
            val fullEnd = last.fullEnd
            if (s <= fullStart && e >= fullEnd) {
                return Result(0, len, Stage.DOCUMENT, true)
            }
            return Result(fullStart, fullEnd, Stage.LINE, true)
        }
        return Result(contentStart, contentEnd, Stage.LINE, contentStart != s || contentEnd != e)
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
        for (line in lines) {
            if (offset < line.fullEnd) return line
            if (offset == line.fullEnd && line.fullEnd == lenOf(lines)) return line
        }
        return lines.last()
    }

    /** 末行 fullEnd 缓存辅助（行表由 [linesOf] 构造，末行 fullEnd 即文本长度）。 */
    private fun lenOf(lines: List<Line>): Int = lines.last().fullEnd
}
