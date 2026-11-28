package com.suicoco.core.editor

/**
 * 文件内查找替换的正则模式内核（纯 Kotlin 标准库，无 Android / Compose / 三方依赖，可独立编译单测）。
 *
 * [FindModel] / [ReplaceModel] 只支持字面量查询与字面量替换；本内核补齐 VSCode 查找栏「使用正则表达式 (.*)」
 * 同款能力：以 [Regex] 匹配文本，匹配区间沿用 [FindModel.Match] 的 UTF-16 半开口径，替换串支持
 * `$0`（整段匹配）与 `$1`~`$9`（捕获组）展开，`$$` 表示字面 `$`。
 *
 * 设计约束：
 *  - 查询串由 [compile] 编译，非法正则返回 null（失败安全，绝不抛异常到 UI）；
 *  - 忽略大小写通过 [RegexOption.IGNORE_CASE] 传入；全词匹配交由用户在正则中显式写 `\b`，
 *    避免与 [FindModel.Options.wholeWord] 的词字符口径混淆；
 *  - 零宽匹配（如 `^`、`\b`）跳过，保证「替换当前 / 全部替换」不会在原地插入；
 *  - 匹配按起点升序、互不重叠，数量上限 [maxMatches]，避免长文档画爆；
 *  - 全部公开方法失败安全：空文本 / 空查询 / 越界索引 / 非法捕获组均幂等回退，绝不抛异常；
 *  - 纯函数无隐藏状态，天然可单测；保持三条不变量（无 host root / 官方源 / 仅 arm64）：本类不涉及任何系统能力。
 */
class RegexFindModel(private val maxMatches: Int = FindModel.DEFAULT_MAX_MATCHES) {

    /** 全部替换结果：[text] 为新文本，[replaced] 为实际替换数。 */
    data class Result(val text: String, val replaced: Int)

    private val cap: Int
        get() = if (maxMatches < 1) FindModel.DEFAULT_MAX_MATCHES else maxMatches

    /**
     * 把 [pattern] 编译为 [Regex]；空串或非法正则返回 null。
     * 只捕获 [Throwable] 并收敛为 null，保证调用方（Compose 重组）不会被正则异常击穿。
     */
    fun compile(pattern: String, ignoreCase: Boolean): Regex? {
        if (pattern.isEmpty()) return null
        return try {
            Regex(pattern, if (ignoreCase) setOf(RegexOption.IGNORE_CASE) else emptySet())
        } catch (t: Throwable) {
            null
        }
    }

    /** 返回 [text] 中正则匹配的全部非空区间，UTF-16 半开 `[start, end)`、升序、互不重叠。 */
    fun findAll(text: String, regex: Regex): List<FindModel.Match> =
        collect(text, regex).map { FindModel.Match(it.range.first, it.range.last + 1) }

    /**
     * 展开替换串中的 `$0`~`$9` 与 `$$`；其他 `$` 原样保留。
     * [groups] 取自 [MatchResult.groupValues]（下标 0 为整段匹配），越界下标按空串处理。
     */
    fun expand(replacement: String, groups: List<String>): String {
        if (!replacement.contains('$')) return replacement
        val sb = StringBuilder(replacement.length)
        var i = 0
        while (i < replacement.length) {
            val ch = replacement[i]
            if (ch != '$') {
                sb.append(ch)
                i++
                continue
            }
            if (i + 1 >= replacement.length) {
                sb.append('$')
                break
            }
            val next = replacement[i + 1]
            if (next == '$') {
                sb.append('$')
                i += 2
                continue
            }
            if (next in '0'..'9') {
                val group = next - '0'
                if (group < groups.size) sb.append(groups[group])
                i += 2
                continue
            }
            // 命名组 ${name} 与裸露 $x 不解释，原样输出，避免误改用户输入
            sb.append('$')
            i++
        }
        return sb.toString()
    }

    /**
     * 替换第 [index] 个匹配（序号对应 [findAll] 顺序），支持捕获组展开。
     * 空文本 / 越界索引返回原文本；仅改这一处，其余字节不动。
     */
    fun replaceOne(text: String, regex: Regex, index: Int, replacement: String): String {
        if (text.isEmpty() || index < 0) return text
        val matches = collect(text, regex)
        if (index >= matches.size) return text
        val match = matches[index]
        val from = match.range.first
        val to = match.range.last + 1
        return text.substring(0, from) + expand(replacement, match.groupValues) + text.substring(to)
    }

    /**
     * 一次性替换全部匹配；按起点升序构建结果，不会因前面的替换造成后续偏移漂移。
     * 空文本 / 无匹配返回 `Result(text, 0)`（幂等）。
     */
    fun replaceAll(text: String, regex: Regex, replacement: String): Result {
        if (text.isEmpty()) return Result(text, 0)
        val matches = collect(text, regex)
        if (matches.isEmpty()) return Result(text, 0)
        val out = StringBuilder(text.length)
        var cursor = 0
        for (match in matches) {
            out.append(text, cursor, match.range.first)
            out.append(expand(replacement, match.groupValues))
            cursor = match.range.last + 1
        }
        out.append(text, cursor, text.length)
        return Result(out.toString(), matches.size)
    }

    /** 收集非空的正则匹配，跳过零宽项并按容量上限截断。 */
    private fun collect(text: String, regex: Regex): List<MatchResult> {
        if (text.isEmpty()) return emptyList()
        val out = ArrayList<MatchResult>()
        for (match in regex.findAll(text)) {
            if (match.range.first > match.range.last) continue
            out.add(match)
            if (out.size >= cap) break
        }
        return out
    }
}
