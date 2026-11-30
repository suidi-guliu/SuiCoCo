package com.suicoco.core.editor

import kotlin.math.max

/**
 * 选区内查找（Find in Selection）内核（纯 Kotlin 标准库，无 Android / Compose / 三方依赖，可独立编译单测）。
 *
 * 背景：[FindModel] / [RegexFindModel] 负责「全文查找」并产出 UTF-16 半开匹配区间，
 * 但 VSCode 查找栏还有「在选区中查找（Find in Selection / Alt+L）」开关：只在当前选区内显示与跳转匹配，
 * 选区外的匹配不参与计数、高亮、替换与「全选→多光标」。本内核负责这一层纯逻辑过滤，
 * 不重新实现搜索——输入是上游已经算好的匹配列表，输出是裁剪后的匹配列表与统计。
 *
 * 设计约束（与 [FindModel] / [SelectionHighlightModel] 同口径）：
 *  - 选区 (anchor, active) 先规范化：反向交换、夹紧到 `[0, textLength]`，零宽视为无有效选区（不过滤）；
 *  - 采用 VSCode 语义：**仅保留完全落在选区内**的匹配（`start >= sel.start && end <= sel.end`），
 *    跨越选区边界的匹配一律排除，避免「半个匹配」被高亮/替换；
 *  - 匹配顺序与上游保持一致（升序、互不重叠由上游保证），本内核不排序、不去重、不复制匹配对象；
 *  - 无有效选区（零宽 / 文本为空 / 匹配为空）时失败安全：原样返回上游匹配，绝不抛异常；
 *  - [plan] 返回 [Plan] 供 UI 区分「未开启/无选区」「选区内 N 处」「隐藏 M 处」；
 *  - 纯函数无隐藏状态，天然幂等可单测；保持三条不变量（无 host root / 官方源 / 仅 arm64）：本类不涉及任何系统能力。
 */
class FindInSelectionModel {

    /** 规范化后的选区：半开区间 [start, end)，均为 0-based UTF-16 偏移。 */
    data class Selection(val start: Int, val end: Int) {
        val isEmpty: Boolean get() = start >= end
        val length: Int get() = max(0, end - start)
    }

    /**
     * 规划结果。[matches] 为裁剪后的匹配，[total] 为裁剪前上游匹配总数，
     * [selection] 为有效选区（null = 无有效选区，此时不过滤），[clipped] 标记是否真的隐藏了匹配。
     */
    data class Plan(
        val matches: List<FindModel.Match>,
        val total: Int,
        val selection: Selection?,
        val clipped: Boolean
    ) {
        /** 选区内的匹配数。 */
        val inSelection: Int get() = matches.size
        /** 被选区排除的匹配数。 */
        val hidden: Int get() = total - matches.size
    }

    /**
     * 把 (anchor, active) 规范化为有效选区；反向交换、夹紧到 `[0, textLength]`。
     * 零宽（含光标态、越界全夹紧到同一端）返回 null，表示无有效选区。
     */
    fun normalize(anchor: Int, active: Int, textLength: Int): Selection? {
        val len = max(0, textLength)
        var a = clamp(anchor, len)
        var b = clamp(active, len)
        if (a > b) {
            val t = a
            a = b
            b = t
        }
        return if (a < b) Selection(a, b) else null
    }

    /**
     * 只保留完全落在 [selection] 内的匹配；[selection] 为 null 或零宽时原样返回 [matches]。
     * 不改文本、不改上游列表、不复制匹配对象。
     */
    fun clip(matches: List<FindModel.Match>, selection: Selection?): List<FindModel.Match> {
        if (selection == null || selection.isEmpty) return matches
        val out = ArrayList<FindModel.Match>(matches.size)
        for (m in matches) {
            if (contains(selection, m)) out.add(m)
        }
        return out
    }

    /**
     * 一步规划：规范化选区 → 裁剪 → 统计。等价于 [normalize] + [clip]，
     * 供 UI 一次拿到「选区内匹配 / 总数 / 是否隐藏」。
     */
    fun plan(
        matches: List<FindModel.Match>,
        anchor: Int,
        active: Int,
        textLength: Int
    ): Plan {
        val selection = normalize(anchor, active, textLength)
        val clipped = clip(matches, selection)
        return Plan(
            matches = clipped,
            total = matches.size,
            selection = selection,
            clipped = selection != null && clipped.size != matches.size
        )
    }

    /** 判定单个匹配是否完全落在选区内。 */
    fun contains(selection: Selection, match: FindModel.Match): Boolean =
        !selection.isEmpty && match.start >= selection.start && match.end <= selection.end

    /**
     * 把裁剪后的匹配转换为 [SelectionHighlightModel] 可直接消费的 (start,end) 对，
     * 与 [FindModel.asSelectionPairs] 同口径，UI 复用既有高亮路径。
     */
    fun asSelectionPairs(matches: List<FindModel.Match>): List<Pair<Int, Int>> =
        matches.map { it.start to it.end }

    /** 供查找栏显示选区摘要；无有效选区返回空串。 */
    fun describe(selection: Selection?): String =
        if (selection == null || selection.isEmpty) "" else "选区 ${selection.start}–${selection.end}"

    private fun clamp(offset: Int, textLength: Int): Int = when {
        offset < 0 -> 0
        offset > textLength -> textLength
        else -> offset
    }
}
