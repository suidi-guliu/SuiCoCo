package com.suicoco.core.editor

/**
 * 光标位置历史导航（Navigate Back / Forward，Ctrl+- / Ctrl+Shift+-）内核（v0.3.50）。
 *
 * 背景：编辑器已有 [FindModel]（文件内查找跳转）、[SymbolOutlineModel]（代码大纲跳转）、
 * [GoToLineModel]（转到行）与 [BracketMatchModel]（括号配对跳转）等「按内容/位置定位」能力，
 * 但跳转后无法像 VSCode 那样用 Navigate Back / Forward 在历史锚点间来回导航。本内核负责纯逻辑：
 * 维护「过去锚点栈」与「未来锚点栈」，在每次跳转发生时记录离开位置，支持回退/前进、容量上限、
 * 越界夹紧与失败安全幂等。文本长度作为参数传入，内核只存 UTF-16 偏移、不改文本、不碰撤销树，
 * 天然可独立编译单测；零 Android / Compose / 三方依赖，core 不依赖 feature 的约束不变。
 *
 * 语义（与 VSCode `workbench.action.navigateBack` / `navigateForward` 一致）：
 *  - [record] 在「一次跳转发生」时调用：from 为跳转前光标偏移，to 为跳转目标偏移；
 *    把 from 压入过去栈并清空未来栈（产生新分支后不能再前进）。from==to 视为原地跳转、不记录。
 *  - [back] 从过去栈弹出最近锚点作为目标，同时把当前光标压入未来栈，供 [forward] 原路返回。
 *  - [forward] 与 [back] 严格对称：从未来栈弹出目标，把当前光标压回过去栈。
 *  - 连续相同锚点去重，避免连按查找/大纲时产生一串重复位置；越界偏移夹紧到 [0, textLength]。
 *
 * 设计约束（与 [GoToLineModel] / [CursorLayoutModel] 同口径）：
 *  - 偏移均按 UTF-16 code unit 计（与 Kotlin String index 一致），中文/emoji 代理对安全；
 *  - CRLF / LF / 孤立 CR 混排不影响偏移语义（本内核只记偏移、不解析换行）；
 *  - 过去/未来栈容量上限 [DEFAULT_CAPACITY]，超出丢弃最旧锚点，[MAX_CAPACITY] 为硬上限；
 *  - 空栈回退/前进返回 null（失败安全），非法容量回退默认值，绝不抛异常；
 *  - [Result.changed] 告知调用方是否真的移动（供 UI 决定是否触发滚动与提示）。
 */
class CursorHistoryModel {

    /** 回退/前进结果：offset 为夹紧后的 UTF-16 目标偏移，changed 标记是否成功移动。 */
    data class Result(val offset: Int, val changed: Boolean)

    companion object {
        const val DEFAULT_CAPACITY = 100 // 默认历史容量：足够覆盖日常跳转，避免无限增长
        const val MAX_CAPACITY = 1000    // 硬上限：非法/超大配置回退默认值
    }

    // 用 ArrayList 充当栈：末尾为栈顶（最近锚点）。避免依赖 java.util.ArrayDeque，
    // 保证纯 Kotlin 标准库即可独立编译单测。
    private val past = ArrayList<Int>()
    private val future = ArrayList<Int>()
    private var capacity = DEFAULT_CAPACITY

    /** 偏移夹紧到 [0, len]；len 为负时按 0 处理。 */
    private fun clamp(offset: Int, len: Int): Int =
        offset.coerceIn(0, if (len < 0) 0 else len)

    /** 裁剪两个栈到容量上限（丢弃最旧锚点）。 */
    private fun trim() {
        while (past.size > capacity) past.removeAt(0)
        while (future.size > capacity) future.removeAt(0)
    }

    /**
     * 设置历史容量；仅接受 [1, MAX_CAPACITY]，非法值回退 [DEFAULT_CAPACITY] 并立即裁剪。
     */
    fun setCapacity(cap: Int) {
        capacity = if (cap in 1..MAX_CAPACITY) cap else DEFAULT_CAPACITY
        trim()
    }

    fun capacity(): Int = capacity

    /**
     * 记录一次跳转：把离开位置 from 压入过去栈、清空未来栈。
     * from==to（夹紧后）视为原地跳转返回 false 且不改历史；
     * 若 from 与过去栈栈顶相同则不重复压入（连按去重），但仍清空未来栈。
     *
     * @return 是否产生了一次有效历史记录。
     */
    fun record(from: Int, to: Int, textLength: Int): Boolean {
        val a = clamp(from, textLength)
        val b = clamp(to, textLength)
        if (a == b) return false
        if (past.isEmpty() || past.last() != a) past.add(a)
        future.clear()
        trim()
        return true
    }

    /**
     * 回退到上一个锚点：过去栈为空时返回 null（失败安全、不改历史）。
     * 成功时把当前光标 current 压入未来栈，保证可原路 [forward] 返回。
     */
    fun back(current: Int, textLength: Int): Result? {
        if (past.isEmpty()) return null
        val cur = clamp(current, textLength)
        val target = past.removeAt(past.size - 1)
        future.add(cur)
        trim()
        return Result(clamp(target, textLength), true)
    }

    /**
     * 前进到下一个锚点：未来栈为空时返回 null（失败安全、不改历史）。
     * 成功时把当前光标 current 压回过去栈，与 [back] 严格对称。
     */
    fun forward(current: Int, textLength: Int): Result? {
        if (future.isEmpty()) return null
        val cur = clamp(current, textLength)
        val target = future.removeAt(future.size - 1)
        past.add(cur)
        trim()
        return Result(clamp(target, textLength), true)
    }

    fun canBack(): Boolean = past.isNotEmpty()
    fun canForward(): Boolean = future.isNotEmpty()
    fun pastSize(): Int = past.size
    fun futureSize(): Int = future.size

    /** 清空全部历史（切换文件/重建编辑器时调用）。 */
    fun clear() {
        past.clear()
        future.clear()
    }
}
