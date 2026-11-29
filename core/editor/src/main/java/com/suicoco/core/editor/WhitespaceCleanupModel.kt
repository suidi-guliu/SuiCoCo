package com.suicoco.core.editor

/**
 * 空白清理内核（v0.3.39）：VSCode 常见的「Trim Trailing Whitespace」+「Insert Final Newline」
 * 词法级实现，纯 Kotlin 标准库、不依赖 Android/Compose/feature。
 *
 * - [trimTrailing]：删除每行行尾的空格/制表符（换行符之前或文件末尾），保留行首缩进、行内空白与
 *   CRLF / LF / CR 原字节；无选区作用于全文，有选区仅处理被选区覆盖的行，UTF-16 选区偏移按
 *   累积删除量同步，落在被删区间内的边界收敛到该区间起点。
 * - [ensureFinalNewline]：文档末尾缺换行时按首个换行序列的风格补一个换行，空文件/已换行/超长
 *   文本原样返回，不改动选区。
 *
 * 失败安全：越界偏移夹紧、反向选区规范化、超容量直接回退原文本，所有返回都是幂等可单测的纯值。
 */
class WhitespaceCleanupModel(private val maxChars: Int = DEFAULT_MAX_CHARS) {

    data class Result(
        val text: String,
        val selectionStart: Int,
        val selectionEnd: Int,
    )

    /** 删除行尾空白；无选区（start == end）时作用于全文。 */
    fun trimTrailing(text: String, selectionStart: Int, selectionEnd: Int): Result {
        val len = text.length
        val lo = minOf(selectionStart.coerceIn(0, len), selectionEnd.coerceIn(0, len))
        val hi = maxOf(selectionStart.coerceIn(0, len), selectionEnd.coerceIn(0, len))
        if (len == 0 || len > maxChars) return Result(text, lo, hi)

        // 先扫出所有待删除的半开区间，按原文本坐标记录，再从右往左删除，避免偏移漂移。
        val deletions = mutableListOf<Pair<Int, Int>>()
        var pos = 0
        while (pos < len) {
            val lineStart = pos
            var contentEnd = pos
            while (contentEnd < len && text[contentEnd] != '\r' && text[contentEnd] != '\n') contentEnd++
            val nlStart = contentEnd
            val nlLen = when {
                nlStart >= len -> 0
                text[nlStart] == '\r' && nlStart + 1 < len && text[nlStart + 1] == '\n' -> 2
                else -> 1
            }
            val lineEndExclusive = if (nlLen == 0) len else nlStart + nlLen
            // 选区恰好止于下一行行首时，不把上一行算作覆盖行。
            val affected = lo == hi || (lo < lineEndExclusive && hi > lineStart)
            if (affected && contentEnd > lineStart) {
                var t = contentEnd
                while (t > lineStart && (text[t - 1] == ' ' || text[t - 1] == '\t')) t--
                if (t < contentEnd) deletions.add(t to contentEnd)
            }
            if (nlLen == 0) break
            pos = nlStart + nlLen
        }
        if (deletions.isEmpty()) return Result(text, lo, hi)

        val sb = StringBuilder(text)
        for (i in deletions.indices.reversed()) {
            val (s, e) = deletions[i]
            sb.delete(s, e)
        }
        // 删除区间按原坐标升序；逐个换算到当前文本坐标并同步选区，区间内端点收敛到区间起点。
        var deleted = 0
        var newLo = lo
        var newHi = hi
        for ((s, e) in deletions) {
            val cs = s - deleted
            val ce = e - deleted
            val size = ce - cs
            fun map(p: Int): Int = when {
                p <= cs -> p
                p >= ce -> p - size
                else -> cs
            }
            newLo = map(newLo)
            newHi = map(newHi)
            deleted += size
        }
        val built = sb.toString()
        val mappedLo = newLo.coerceIn(0, built.length)
        return Result(built, mappedLo, newHi.coerceIn(mappedLo, built.length))
    }

    /** 末尾缺换行时按首个换行风格补一个；不改动选区。 */
    fun ensureFinalNewline(text: String, selectionStart: Int, selectionEnd: Int): Result {
        val len = text.length
        val lo = minOf(selectionStart.coerceIn(0, len), selectionEnd.coerceIn(0, len))
        val hi = maxOf(selectionStart.coerceIn(0, len), selectionEnd.coerceIn(0, len))
        if (len == 0 || len > maxChars || text[len - 1] == '\n' || text[len - 1] == '\r') {
            return Result(text, lo, hi)
        }
        var i = 0
        while (i < len && text[i] != '\r' && text[i] != '\n') i++
        val eol = when {
            i >= len -> "\n"
            text[i] == '\n' -> "\n"
            i + 1 < len && text[i + 1] == '\n' -> "\r\n"
            else -> "\r"
        }
        return Result(text + eol, lo, hi)
    }

    companion object {
        const val DEFAULT_MAX_CHARS: Int = 2_000_000
    }
}
