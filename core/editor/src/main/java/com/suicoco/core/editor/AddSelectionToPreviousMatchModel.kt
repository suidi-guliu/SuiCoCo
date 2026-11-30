package com.suicoco.core.editor

/**
 * 「逐个选择上一个匹配项 → 多光标」内核（纯 Kotlin 标准库，无 Android / Compose / 三方依赖，可独立编译单测）。
 *
 * 背景：VSCode 的「Add Selection to Previous Find Match」把光标之前的上一个查找匹配选为当前选区，
 * 并把此前已逐个确认的匹配固化成多光标锚点，供随后一次性批量编辑。本内核是
 * [AddSelectionToNextMatchModel]（v0.3.45，逐个向后）的严格对称补充：输入匹配区间与当前选区，
 * 从当前确认锚点向前定位上一个匹配，越过开头回卷到末尾，输出应选中的区间、累积锚点集合与状态提示，
 * 锚点可直接交给 [MultiCursorModel.replaceAll]。
 *
 * 与既有内核的职责边界：
 *  - [SelectAllMatchesModel]：一次性全选所有匹配→多光标；
 *  - [AddSelectionToNextMatchModel]：逐个确认、向后追加、越过末尾回卷首个；
 *  - 本类：逐个确认、向前追加、越过开头回卷末尾。三者正交，共用 [FindModel] / [RegexFindModel] 的匹配区间。
 *
 * 设计约束（与 [AddSelectionToNextMatchModel] / [FindModel] / [MultiCursorModel] 同口径）：
 *  - 区间为 UTF-16 code unit 半开 `[start, end)`，与 Kotlin String index 一致；
 *  - 输入选区先规范化（反向交换、夹紧到 `[0, textLength]`）；若选区恰好等于某匹配区间，
 *    视为「已确认」——把该匹配起点加入锚点集合（去重、受容量约束），再定位到它的上一个匹配；
 *  - 若选区不精确等于任何匹配（折叠光标/手选片段），视为新的选择上下文，清空此前累积锚点，
 *    从光标处定位包含光标或在光标之前的上一个匹配；
 *  - 越过开头后回卷到末尾匹配（[Result.wrapped]），[Result.complete] 标记已确认全部可确认匹配；
 *  - 匹配集合指纹变化时自动重置锚点（查询/选项/文本变化后旧偏移失效），避免陈旧锚点误用；
 *  - 容量上限默认与 [MultiCursorModel.DEFAULT_MAX_CURSORS] 一致（64），硬上限 [HARD_CAP]；
 *  - 所有公开方法失败安全：空输入、空文本、非法区间、越界偏移均安全回退，绝不抛异常；
 *  - 内核自身持有累积锚点集合（与 [MultiCursorModel] 同风格的可变状态内核），
 *    [reset] 显式清空；[previous] 对同一输入序列结果确定，可单测；
 *  - 保持三条不变量（无 host root / 官方源 / 仅 arm64）：本类不涉及任何系统能力，也不解释文本内容。
 */
class AddSelectionToPreviousMatchModel {

    private val anchors = mutableSetOf<Int>()
    private var lastMatchesKey: String? = null

    /**
     * 一次「上一个匹配」的结果。
     * - [found]：是否找到了可选中的匹配；
     * - [selection]：应选中的新区间 `(start, end)`（UTF-16 半开，已夹紧）；
     * - [anchors]：当前累积的多光标锚点（升序去重，可直接交给 [MultiCursorModel.replaceAll]）；
     * - [added]：本次是否新确认了一个锚点；
     * - [wrapped]：是否越过开头回卷到末尾匹配；
     * - [complete]：是否已完成一轮（累积锚点数已达可确认匹配数或容量上限）；
     * - [matchIndex]：新选中匹配在有效匹配列表中的下标，-1 表示未找到。
     */
    data class Result(
        val found: Boolean,
        val selection: Pair<Int, Int>,
        val anchors: List<Int>,
        val added: Boolean,
        val wrapped: Boolean,
        val complete: Boolean,
        val matchIndex: Int
    ) {
        val isEmpty: Boolean get() = !found
    }

    /**
     * 定位上一个匹配并更新累积锚点。
     *
     * @param matches 候选匹配区间 `(start, end)` 列表（来自 [FindModel] / [RegexFindModel]）；
     * @param anchor 当前选区的 anchor（UTF-16 偏移，允许反向）；
     * @param active 当前选区的 active（UTF-16 偏移）；
     * @param textLength 文档长度，用于夹紧与非法区间过滤；
     * @param capacity 期望锚点容量，非法值回退到安全下限，且不超过 [HARD_CAP]。
     */
    fun previous(
        matches: List<Pair<Int, Int>>,
        anchor: Int,
        active: Int,
        textLength: Int,
        capacity: Int = DEFAULT_CAPACITY
    ): Result {
        val len = if (textLength < 0) 0 else textLength

        // 过滤非法/越界区间，保持输入顺序（上游 FindModel 已保证升序不重叠）。
        val valid = ArrayList<Pair<Int, Int>>(matches.size)
        for (m in matches) {
            if (m.first < 0 || m.second < m.first || m.first > len || m.second > len) continue
            valid.add(m)
        }

        // 匹配集合指纹变化（查询/选项/文本变化）→ 旧锚点失效，重置。
        val key = valid.joinToString("|") { "${it.first}:${it.second}" }
        if (key != lastMatchesKey) {
            anchors.clear()
            lastMatchesKey = key
        }
        if (valid.isEmpty()) {
            return Result(false, normalize(anchor, active, len), anchors.sorted(), false, false, false, -1)
        }

        val cap = when {
            capacity < MIN_CAPACITY -> MIN_CAPACITY
            capacity > HARD_CAP -> HARD_CAP
            else -> capacity
        }
        val s = minOf(anchor, active).coerceIn(0, len)
        val e = maxOf(anchor, active).coerceIn(0, len)

        var added = false
        var searchFrom = s
        var searchByStart = false
        // 选区恰好等于某匹配 → 确认它、追加锚点、从它之前找上一个。
        val exact = valid.indexOfFirst { it.first == s && it.second == e }
        if (exact >= 0) {
            if (anchors.size < cap && anchors.add(valid[exact].first)) added = true
            searchFrom = s
            searchByStart = true
        } else {
            // 折叠光标/手选片段：视为新的选择上下文，此前逐个确认的锚点失效。
            anchors.clear()
        }

        var idx = -1
        if (searchByStart) {
            // 从当前确认匹配的起点之前，取起点 < searchFrom 的最后一个匹配（严格在前，不重复确认）。
            for (i in valid.indices.reversed()) {
                if (valid[i].first < searchFrom) { idx = i; break }
            }
        } else {
            // 折叠光标/手选片段：定位包含光标或在光标之前的上一个匹配（起点 <= 光标，取最靠近的一个）。
            for (i in valid.indices.reversed()) {
                if (valid[i].first <= searchFrom) { idx = i; break }
            }
        }
        var wrapped = false
        if (idx < 0) {
            idx = valid.lastIndex
            wrapped = true
        }

        val target = valid[idx]
        val complete = anchors.size >= minOf(valid.size, cap)
        return Result(
            found = true,
            selection = target.first to target.second,
            anchors = anchors.sorted(),
            added = added,
            wrapped = wrapped,
            complete = complete,
            matchIndex = idx
        )
    }

    /** 显式清空累积锚点与匹配指纹（切换文件/关闭查找时调用）。 */
    fun reset() {
        anchors.clear()
        lastMatchesKey = null
    }

    /** 当前累积锚点（升序只读副本）。 */
    fun anchors(): List<Int> = anchors.sorted()

    private fun normalize(a: Int, b: Int, len: Int): Pair<Int, Int> =
        minOf(a, b).coerceIn(0, len) to maxOf(a, b).coerceIn(0, len)

    companion object {
        /** 默认容量与 MultiCursorModel 一致，避免「规划成功但 addCursor 失败」的不一致。 */
        const val DEFAULT_CAPACITY: Int = 64
        const val MIN_CAPACITY: Int = 1
        /** 硬上限：即便调用方传入更大容量也不放大。 */
        const val HARD_CAP: Int = 256
    }
}
