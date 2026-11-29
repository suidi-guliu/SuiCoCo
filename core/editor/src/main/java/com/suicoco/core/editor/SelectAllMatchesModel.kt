package com.suicoco.core.editor

/**
 * 「选中所有匹配项 → 多光标」内核（纯 Kotlin 标准库，无 Android / Compose / 三方依赖，可独立编译单测）。
 *
 * 背景：VSCode 的「Select All Occurrences of Find Match」把查找栏当前所有匹配一次性变成多光标，
 * 供随后一次性批量编辑。本项目已有 [FindModel] / [RegexFindModel] 产出匹配区间、
 * [MultiCursorModel] 管理一组点光标，但缺少「把匹配集合转换为多光标锚点」的桥接逻辑。
 * 本内核即该桥接：输入匹配的 UTF-16 半开区间列表，输出可直接交给
 * [MultiCursorModel.addCursor] 的偏移集合，并给出容量截断提示。
 *
 * 设计约束（与 [FindModel] / [MultiCursorModel] 同口径）：
 *  - 区间为 UTF-16 code unit 半开 `[start, end)`，与 Kotlin String index 一致；
 *  - [Anchor.START] 取每处匹配起点（批量插入前缀），[Anchor.END] 取终点（批量追加后缀）；
 *  - 偏移去重、升序、夹紧到 `[0, textLength]`，非法区间（end < start）跳过；
 *  - 容量上限默认与 [MultiCursorModel.DEFAULT_MAX_CURSORS] 一致（64），且不超过硬上限，
 *    超出时保留升序靠前的若干个，避免部分放置造成光标集合与 UI 提示不一致；
 *  - 所有公开方法失败安全：空输入、空文本、非法容量、越界偏移均安全回退，绝不抛异常；
 *  - 内核无隐藏状态，文本与匹配均作为参数传入，天然幂等、可单测；
 *  - 保持三条不变量（无 host root / 官方源 / 仅 arm64）：本类不涉及任何系统能力，
 *    也不解码/解释文本内容。
 */
class SelectAllMatchesModel {

    /** 光标锚点策略：START=匹配起点（插前缀），END=匹配终点（追加后缀）。 */
    enum class Anchor { START, END }

    /**
     * 规划结果。
     * - [offsets]：升序去重、夹紧后的光标偏移，可直接逐个 `addCursor`；
     * - [total]：输入区间总数（含被跳过的非法区间）；
     * - [placed]：实际可放置数 = offsets.size；
     * - [truncated]：是否因容量或非法区间导致 placed < total。
     */
    data class Result(
        val offsets: List<Int>,
        val total: Int,
        val placed: Int,
        val truncated: Boolean
    ) {
        val isEmpty: Boolean get() = offsets.isEmpty()
    }

    /**
     * 把匹配区间列表规划为多光标偏移集合。
     *
     * @param matches 半开区间 `(start, end)` 列表，UTF-16 code unit 偏移；
     * @param textLength 文档长度，用于夹紧；
     * @param capacity 期望容量，非法值回退到安全下限，且不超过 [HARD_CAP]；
     * @param anchor 锚点取起点还是终点。
     */
    fun plan(
        matches: List<Pair<Int, Int>>,
        textLength: Int,
        capacity: Int = DEFAULT_CAPACITY,
        anchor: Anchor = Anchor.START
    ): Result {
        if (matches.isEmpty()) return Result(emptyList(), 0, 0, false)
        val upper = if (textLength < 0) 0 else textLength
        if (upper == 0) return Result(emptyList(), matches.size, 0, true)
        val cap = when {
            capacity < MIN_CAPACITY -> MIN_CAPACITY
            capacity > HARD_CAP -> HARD_CAP
            else -> capacity
        }
        val unique = sortedSetOf<Int>()
        for ((start, end) in matches) {
            if (unique.size >= cap) break
            if (end < start || end < 0 || start > upper) continue // 非法/完全越界区间跳过
            val raw = if (anchor == Anchor.END) end else start
            val offset = if (raw < 0) 0 else if (raw > upper) upper else raw
            unique.add(offset)
        }
        val offsets = unique.toList()
        return Result(offsets, matches.size, offsets.size, offsets.size < matches.size)
    }

    /**
     * 把规划结果中的偏移一次性写入 [MultiCursorModel]（原子替换，不额外保留位置 0）。
     * @return 实际成功放置的光标数；[MultiCursorModel] 内部容量不足时按序截断。
     */
    fun applyTo(model: MultiCursorModel, result: Result, textLength: Int): Int =
        model.replaceAll(result.offsets, textLength)

    /** 把匹配区间转成 [SelectionHighlightModel] 可消费的选区对（按容量截断，UTF-16 半开）。 */
    fun asSelectionPairs(
        matches: List<Pair<Int, Int>>,
        textLength: Int,
        capacity: Int = DEFAULT_CAPACITY
    ): List<Pair<Int, Int>> {
        if (matches.isEmpty() || textLength <= 0) return emptyList()
        val cap = when {
            capacity < MIN_CAPACITY -> MIN_CAPACITY
            capacity > HARD_CAP -> HARD_CAP
            else -> capacity
        }
        val upper = textLength
        val out = ArrayList<Pair<Int, Int>>(minOf(cap, matches.size))
        for ((start, end) in matches) {
            if (out.size >= cap) break
            if (end < start || end < 0 || start > upper) continue
            val s = if (start < 0) 0 else start
            val e = if (end > upper) upper else end
            out.add(s to e)
        }
        return out
    }

    companion object {
        /** 默认容量与 MultiCursorModel 一致，避免「规划成功但 addCursor 失败」的不一致。 */
        const val DEFAULT_CAPACITY: Int = 64
        const val MIN_CAPACITY: Int = 1
        /** 硬上限：即便调用方传入更大容量也不放大，防止长文档一次放置上千光标。 */
        const val HARD_CAP: Int = 256
    }
}
