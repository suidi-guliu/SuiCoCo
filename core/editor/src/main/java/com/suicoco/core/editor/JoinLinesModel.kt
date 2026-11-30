package com.suicoco.core.editor

/**
 * 合并行（Join Lines / Ctrl+J）内核（v0.3.44）。
 *
 * 背景：编辑器已有 [LineOperationsModel]（上移/下移/复制/删除行）、[WordMovementModel]（按词移动/删除）
 * 等「按行 / 按词」能力，但缺 VSCode 最高频的「合并行（Ctrl+J）」——把当前行与下一行、或选区覆盖的
 * 多行拼为一行，用于快速收拢被手动折行的代码、拼接字符串片段、压缩空行。本内核只负责纯文本计算：
 * 拆行 → 折叠目标区间 → 拼接 → 同步光标，文本与选区作为参数传入，无隐藏状态、天然幂等、可独立编译单测。
 *
 * 语义（对齐 VSCode editor.action.joinLines）：
 *  - 有选区：合并选区覆盖的首末行之间的全部行（反向选区先取 min/max）；
 *  - 折叠光标（无选区或选区在同一行内）：合并当前行与下一行；末行无可合并返回 null；
 *  - 每行先 trimEnd 去掉行尾空白（空格/tab），非空行用**单个空格**连接，纯空白行跳过，
 *    避免产生多余空格；行首缩进原样保留（trimEnd 不碰行首）；
 *  - 合并区间内的换行符被移除，区间边界的换行符按原字节保留，故 CRLF / LF / 孤立 CR 混排文档
 *    合并后仍保持各边界原有换行风格；
 *  - 光标落在「连接点」——第一行有效内容末尾对应的列，便于连续 Ctrl+J 从同一处继续合并；
 *  - 偏移与列按 UTF-16 code unit 计（与 Kotlin String index / TextFieldValue.selection 一致），
 *    emoji 代理对安全；
 *  - 文本/行号越界夹紧，空文本、单行、末行、超长文本、超容量一律返回 null（失败安全幂等）；
 *  - 零 Android / Compose / 三方依赖，core 不依赖 feature 的约束不变。
 */
class JoinLinesModel {

    /** 合并结果：新文本、同步后的光标偏移、实际合并的行数（供 UI 提示）。 */
    data class Result(val text: String, val caret: Int, val linesJoined: Int)

    companion object {
        /** 单次处理的最大文本长度；超出直接失败安全，避免超大缓冲区卡顿。 */
        private const val MAX_TEXT_LENGTH = 2_000_000
        /** 单次处理的最大行数，与 [LineOperationsModel] 同口径。 */
        private const val MAX_LINES = 4096
    }

    /** 行内容 + 行间换行符（长度恒为 lines.size - 1）。 */
    private data class Document(val lines: List<String>, val seps: List<String>) {
        fun join(): String = buildString {
            for (i in lines.indices) {
                append(lines[i])
                if (i < seps.size) append(seps[i])
            }
        }
    }

    /** 拆分文本：CRLF / LF / 孤立 CR 各算一次换行；空文本视作一个空行。超容量返回 null。 */
    private fun split(text: String): Document? {
        val lines = ArrayList<String>()
        val seps = ArrayList<String>()
        var start = 0
        var i = 0
        while (i < text.length) {
            when (text[i]) {
                '\r' -> {
                    if (lines.size >= MAX_LINES) return null
                    lines.add(text.substring(start, i))
                    if (i + 1 < text.length && text[i + 1] == '\n') {
                        seps.add("\r\n")
                        i++
                    } else {
                        seps.add("\r")
                    }
                    i++
                    start = i
                }
                '\n' -> {
                    if (lines.size >= MAX_LINES) return null
                    lines.add(text.substring(start, i))
                    seps.add("\n")
                    i++
                    start = i
                }
                else -> i++
            }
        }
        if (lines.size >= MAX_LINES) return null
        lines.add(text.substring(start))
        return Document(lines, seps)
    }

    private fun lineIndexOf(doc: Document, offset: Int): Int {
        var pos = 0
        val off = offset.coerceAtLeast(0)
        for (i in doc.seps.indices) {
            pos += doc.lines[i].length + doc.seps[i].length
            if (off < pos) return i
        }
        return doc.lines.lastIndex.coerceAtLeast(0)
    }

    private fun startOf(doc: Document, line: Int): Int {
        var pos = 0
        val safe = line.coerceIn(0, doc.lines.lastIndex.coerceAtLeast(0))
        for (i in 0 until safe) pos += doc.lines[i].length + doc.seps[i].length
        return pos
    }

    private fun offsetOf(doc: Document, line: Int, column: Int): Int {
        val safe = line.coerceIn(0, doc.lines.lastIndex.coerceAtLeast(0))
        return startOf(doc, safe) + column.coerceAtLeast(0).coerceAtMost(doc.lines[safe].length)
    }

    /**
     * 合并行。有选区合并选区覆盖的全部行；折叠光标（含同行内选区）合并当前行与下一行。
     * 失败（空文本/单行/末行/越界不可合并/超容量）返回 null，调用方据此不回写、不记撤销。
     */
    fun join(text: String, selStart: Int, selEnd: Int): Result? {
        if (text.isEmpty() || text.length > MAX_TEXT_LENGTH) return null
        val doc = split(text) ?: return null
        val last = doc.lines.lastIndex
        if (last < 1) return null // 只有一行，无可合并
        val s = selStart.coerceAtLeast(0).coerceAtMost(text.length)
        val e = selEnd.coerceAtLeast(0).coerceAtMost(text.length)
        val lineA = lineIndexOf(doc, s)
        val lineB = lineIndexOf(doc, e)
        var a = minOf(lineA, lineB) // 反向选区规范化
        var b: Int
        if (s == e || lineA == lineB) {
            // 折叠光标或同行内选区：合并当前行与下一行
            if (a >= last) return null
            b = a + 1
        } else {
            a = lineA
            b = lineB
            if (a > b) { a = b; b = lineA }
            if (b > last) b = last
            if (a >= b) return null
        }

        // 拼接 [a..b]：去行尾空白、单空格连接非空行、跳过空白行；记录第一行内容末尾为光标列。
        val merged = StringBuilder()
        var caretColumn = 0
        var contentCount = 0
        for (i in a..b) {
            val stripped = doc.lines[i].trimEnd()
            if (stripped.isEmpty()) continue
            if (contentCount > 0) merged.append(' ')
            merged.append(stripped)
            if (contentCount == 0) caretColumn = merged.length
            contentCount++
        }
        val mergedLine = merged.toString()

        // 重建行：区间 [a..b] 折叠为一行。
        val newLines = ArrayList<String>(doc.lines.size - (b - a))
        for (i in doc.lines.indices) {
            when {
                i < a -> newLines.add(doc.lines[i])
                i == a -> newLines.add(mergedLine)
                i > b -> newLines.add(doc.lines[i])
            }
        }
        // 重建分隔：删除区间内换行符 seps[a..b-1]，保留区间边界 seps[a-1] 与 seps[b] 的原字节。
        val newSeps = ArrayList<String>(doc.seps.size - (b - a))
        for (i in doc.seps.indices) {
            if (i in a until b) continue
            newSeps.add(doc.seps[i])
        }
        val next = Document(newLines, newSeps)
        val newText = next.join()
        val newCaret = offsetOf(next, a, caretColumn)
        return Result(newText, newCaret, b - a + 1)
    }
}
