package com.suicoco.core.editor

/**
 * 行尾符（End of Line，VSCode 状态栏 LF / CRLF）检测与转换内核。
 *
 * 与 [IndentationConvertModel]（只改行首缩进）、[SortLinesModel]（整行交换）职责正交：
 * 本内核只替换换行字节序列，不触碰任何行内字符、缩进或文本语义，也不调用 shell / LSP。
 * 纯 Kotlin 标准库实现，零 Android / Compose / 三方依赖，可独立编译单测。
 *
 * - [detect] 取文档中第一个换行序列作为口径；无换行时视为 LF（与新建空文件一致）。
 * - [convert] 把 CRLF / LF / CR 统一换算到目标序列，并按 UTF-16 code unit 同步映射选区偏移。
 * - 已是单一目标序列时返回原文本（调用方据此跳过写回）；混排文档按目标序列统一。
 * - 越界选区夹紧、超容量返回 null，失败安全且幂等。
 */
enum class LineEnding(val label: String, val sequence: String) {
    LF("LF", "\n"),
    CRLF("CRLF", "\r\n"),
    CR("CR", "\r")
}

class LineEndingModel {

    data class Result(
        val text: String,
        val selectionStart: Int,
        val selectionEnd: Int,
        val ending: LineEnding
    )

    /** 取第一个换行序列；CRLF 必须成对识别，落单 CR 视为 CR。无换行返回 LF。 */
    fun detect(text: String): LineEnding {
        var i = 0
        while (i < text.length) {
            when (text[i]) {
                '\r' -> return if (i + 1 < text.length && text[i + 1] == '\n') LineEnding.CRLF else LineEnding.CR
                '\n' -> return LineEnding.LF
            }
            i++
        }
        return LineEnding.LF
    }

    /**
     * 把全文换行统一为 [target]。选区偏移按转换前后的字节映射同步，
     * 保证光标仍落在原先所在行/列（UTF-16 code unit 口径，与 TextFieldValue.selection 一致）。
     * 文本超 [MAX_TEXT] 返回 null；选区越界夹紧到 [0, text.length]。
     */
    fun convert(
        text: String,
        target: LineEnding,
        selectionStart: Int,
        selectionEnd: Int
    ): Result? {
        if (text.length > MAX_TEXT) return null
        val len = text.length
        val s = selectionStart.coerceIn(0, len)
        val e = selectionEnd.coerceIn(0, len)
        val seq = target.sequence
        val out = StringBuilder(len + 16)
        // offsetMap[i] = 原文本前 i 个 UTF-16 code unit 转换后的新偏移。
        val offsetMap = IntArray(len + 1)
        var changed = false
        var i = 0
        while (i < len) {
            val c = text[i]
            if (c == '\r' && i + 1 < len && text[i + 1] == '\n') {
                if (target != LineEnding.CRLF) changed = true
                out.append(seq)
                // CRLF 是单个换行序列：两个原偏移都映射到序列末尾，光标不会卡在中间。
                offsetMap[i + 1] = out.length
                i += 2
                offsetMap[i] = out.length
                continue
            }
            when (c) {
                '\r' -> {
                    if (target != LineEnding.CR) changed = true
                    out.append(seq)
                }
                '\n' -> {
                    if (target != LineEnding.LF) changed = true
                    out.append(seq)
                }
                else -> out.append(c)
            }
            i++
            offsetMap[i] = out.length
        }
        if (!changed) return Result(text, s, e, target)
        val converted = out.toString()
        val ns = minOf(offsetMap[s], offsetMap[e]).coerceAtMost(converted.length)
        val ne = maxOf(offsetMap[s], offsetMap[e]).coerceAtMost(converted.length)
        return Result(converted, ns, ne, target)
    }

    companion object {
        private const val MAX_TEXT = 2_000_000
    }
}
