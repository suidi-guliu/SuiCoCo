package com.suicoco.core.editor

/**
 * 在光标所在行（或选区覆盖的首/末行）上方 / 下方插入一个空行，语义对齐 VSCode
 * 「Insert Line Above / Below」（Ctrl+Shift+Enter / Ctrl+Enter）。
 *
 * 纯 Kotlin 标准库实现：把文档拆为「行内容 + 行间换行符」，按目标行插入缩进空行，
 * 换行符沿用锚点行原有口径（CRLF / LF / 孤立 CR 混排安全），新行继承锚点行的前导缩进。
 * 只产出新文本与新光标偏移，不触碰文本域撤销树以外的任何状态；零 Android / Compose /
 * 三方依赖，可离线单测。与 [LineOperationsModel] 的移动/复制/删除行、[JoinLinesModel]
 * 的合并行职责正交。
 */
class InsertLineModel {

    data class Result(val text: String, val caret: Int)

    private data class Doc(
        val lines: List<String>,
        val seps: List<String>,
        val starts: IntArray
    )

    companion object {
        const val BELOW = 0
        const val ABOVE = 1
        private const val MAX_CHARS = 2_000_000
        private const val MAX_LINES = 200_000
    }

    private fun split(text: String): Doc? {
        if (text.isEmpty()) return Doc(listOf(""), emptyList(), intArrayOf(0))
        if (text.length > MAX_CHARS) return null
        val lines = ArrayList<String>()
        val seps = ArrayList<String>()
        val starts = ArrayList<Int>()
        var i = 0
        var lineStart = 0
        starts.add(0)
        while (true) {
            if (i >= text.length) {
                lines.add(text.substring(lineStart, i))
                break
            }
            var sepLen = 0
            when (text[i]) {
                '\r' -> sepLen = if (i + 1 < text.length && text[i + 1] == '\n') 2 else 1
                '\n' -> sepLen = 1
            }
            if (sepLen == 0) {
                i++
                continue
            }
            lines.add(text.substring(lineStart, i))
            seps.add(text.substring(i, i + sepLen))
            i += sepLen
            lineStart = i
            starts.add(lineStart)
            if (lines.size > MAX_LINES) return null
        }
        return Doc(lines, seps, starts.toIntArray())
    }

    private fun lineAt(doc: Doc, offset: Int): Int {
        var lo = 0
        var hi = doc.starts.lastIndex
        var ans = 0
        while (lo <= hi) {
            val mid = (lo + hi) ushr 1
            if (doc.starts[mid] <= offset) {
                ans = mid
                lo = mid + 1
            } else {
                hi = mid - 1
            }
        }
        return ans
    }

    /** 文档行数（空文本视为 1 行）；超容量返回 MAX_LINES + 1。 */
    fun lineCount(text: String): Int = split(text)?.lines?.size ?: (MAX_LINES + 1)

    /** 指定行的起始偏移，越界行号夹紧到首/末行。 */
    fun lineStartOf(text: String, line: Int): Int {
        val doc = split(text) ?: return 0
        return doc.starts[line.coerceAtLeast(0).coerceAtMost(doc.starts.lastIndex)]
    }

    /**
     * 插入一行。[selectionStart]/[selectionEnd] 可为反向选区，会先规范化。
     * [mode] 取 [BELOW] 或 [ABOVE]，其它值返回 null。越界偏移、超容量输入、非法模式
     * 均失败安全返回 null（调用方保持原文本与原选区）。
     */
    fun apply(text: String, selectionStart: Int, selectionEnd: Int, mode: Int): Result? {
        if (mode != BELOW && mode != ABOVE) return null
        if (selectionStart < 0 || selectionEnd < 0) return null
        if (selectionStart > text.length || selectionEnd > text.length) return null
        val doc = split(text) ?: return null
        val from = minOf(selectionStart, selectionEnd)
        val to = maxOf(selectionStart, selectionEnd)
        val anchor = if (mode == BELOW) lineAt(doc, to) else lineAt(doc, from)
        val indent = doc.lines[anchor].takeWhile { it == ' ' || it == '\t' }

        val newLines = ArrayList<String>(doc.lines.size + 1)
        val newSeps = ArrayList<String>(doc.seps.size + 1)
        if (mode == BELOW) {
            val sep = if (anchor < doc.seps.size) doc.seps[anchor] else (doc.seps.lastOrNull() ?: "\n")
            for (i in doc.lines.indices) {
                newLines.add(doc.lines[i])
                if (i == anchor) newSeps.add(sep)
                if (i < doc.seps.size) newSeps.add(doc.seps[i])
            }
        } else {
            val sep = if (anchor > 0) doc.seps[anchor - 1] else (doc.seps.firstOrNull() ?: "\n")
            for (i in doc.lines.indices) {
                if (i == anchor) newSeps.add(sep)
                newLines.add(doc.lines[i])
                if (i < doc.seps.size) newSeps.add(doc.seps[i])
            }
        }
        val insertAt = if (mode == BELOW) anchor + 1 else anchor
        newLines.add(insertAt, indent)
        if (newLines.size > MAX_LINES) return null

        val sb = StringBuilder(text.length + indent.length + 2)
        var newLineStart = 0
        for (i in newLines.indices) {
            if (i == insertAt) newLineStart = sb.length
            sb.append(newLines[i])
            if (i < newSeps.size) sb.append(newSeps[i])
        }
        if (sb.length > MAX_CHARS) return null
        return Result(sb.toString(), newLineStart + indent.length)
    }
}
