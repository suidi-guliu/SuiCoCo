# 编辑器能力清单（v0.3.x 内核分类）

> 本文从 [ARCHITECTURE.md](ARCHITECTURE.md) §7「已知限制（后续阶段）」拆分而来，按内核职责分类归档 v0.3.10～v0.3.51 的全部编辑器增强项，**原文逐句完整保留、未删减技术口径**，仅新增分类标题与索引以便阅读和增量维护。架构分层与构建约束仍以 ARCHITECTURE.md 为准。

## 分类索引

| 类别 | 覆盖版本 / 代表内核 |
| --- | --- |
| 编辑基础 | 4 项：v0.3.10、v0.3.24、v0.3.28、v0.3.34 |
| 选区与多光标 | 11 项：v0.3.13、v0.3.15、v0.3.17、v0.3.32、v0.3.40、v0.3.42、v0.3.45、v0.3.46、v0.3.47、v0.3.48、v0.3.50 |
| 查找与替换 | 4 项：v0.3.18、v0.3.19、v0.3.38、v0.3.43 |
| 行与文本操作 | 9 项：v0.3.22、v0.3.26、v0.3.35、v0.3.36、v0.3.37、v0.3.39、v0.3.44、v0.3.49、v0.3.51 |
| 导航与视图 | 6 项：v0.3.12/14/16、v0.3.20、v0.3.21、v0.3.23、v0.3.25、v0.3.30 |

## 全局说明

- 编辑器为 Compose 文本域 + 语法着色；

> 仍缺（贯穿多节）：BasicTextField 原生多段选区、视图级行折叠、LSP / DAP 语义能力均属后续阶段；以下各条已落地的内核均为纯 Kotlin 标准库实现，`:core:editor` 不依赖 feature，零 Android / Compose / 三方依赖。

- **对外 APK 基线（v0.4.1 更新）**：v0.4.0 里程碑 APK 基于 v0.3.50 源码终态 `3707323aacfc`，不含 v0.3.51 字符转置；v0.4.1 已由在线 CI 重新构建并随包交付 v0.3.51 及后续 `main` 源码终态（CI run `47372451257`，APK SHA256 `4b574d44bed98b725c89f481ca04a1bb21bb1dbba792fe4f3cdb4e33228c1776`）。本文仍以源码能力清单为准，文档/CI 序号不新增编辑器内核能力。

- **LSP / DAP 边界与优先级（v0.3.55 明确）**：本清单所有已落地能力均为 `:core:editor` 纯 Kotlin 词法 / 行级内核，统一处理 UTF-16 code unit、CRLF / LF / CR 混排、越界夹紧与失败安全幂等，是当前编辑器的确定性本地基线。LSP（语义补全、跳转、重构、诊断）与 DAP（调试）尚未接入，属后续专项：须在立项后以独立模块提供，只做语义增强且必须可降级，**不得重写或替换既有词法内核**（查找 / 替换 / 正则、括号匹配、折叠 / 大纲、多光标、行操作、扩选 / 缩选 / 行选、光标历史、字符转置等在语言服务器不可用时继续可用）；优先级为「阶段5 真实 arm64 proot 运行时 > 阶段4 安装向导真实执行 > BasicTextField 原生多段选区 / 视图级行折叠 > LSP / DAP 语义能力」，避免重复投入。接入前须同步更新 [ARCHITECTURE.md](ARCHITECTURE.md) §7 与本清单的职责边界。

## 编辑基础

撤销树、缩进启发式、大小写转换与括号/引号自动配对——均改文本、走撤销树整步回退，非 LSP 语义格式化。

### v0.3.10 撤销树

撤销树已于 v0.3.10 落地（`:core:editor` 分支撤销内核 + 终端/UI 接线）；

### v0.3.24 自动缩进 Auto Indent

v0.3.24 起新增**自动缩进（Auto Indent）**（`:core:editor` 的 `AutoIndentModel` 纯 Kotlin 内核：词法级跳过字符串/字符与行尾 `//`、`#` 注释，回车时按上一行 `{}`/`[]`/`()`/`->`/`=>`/`:` 结尾自动加一级缩进、光标右侧紧跟闭合括号时反缩进、`{|}` 场景拆为两行；Tab 对齐下一制表位、Shift+Tab 退一级，沿用原 tab/空格风格与 CRLF/LF/CR 换行符，缩进列数上限 64、越界/空输入/非法配置失败安全幂等 + 单测；`EditorArea` 的 `BasicTextField` 在 `onKeyEvent` 拦截 Enter/Tab/Shift+Tab，结果经 `MainViewModel.updateContent` 回写、撤销树整步回退）。自动缩进为词法级启发式（非 LSP 格式化/语义缩进），折叠/注释/大纲/撤销/补全/查找/替换/括号匹配/多光标/minimap 既有行为不变；LSP 级格式化与语言专属缩进规则属后续。

### v0.3.28 大小写转换 Transform Case

v0.3.28 起新增**大小写转换（Transform Case）**（`:core:editor` 的 `CaseModel` 纯 Kotlin 内核：大写/小写/首字母大写（句首式）/标题式/驼峰/蛇形/短横线共 7 种转换，按选区或光标词处理，逐行处理并保留 CRLF/LF/CR 与选区外字符，标识符大小写边界拆分，越界/空输入/超长选区失败安全幂等 + 单测；`EditorArea` 工具栏「Aa 大小写」展开 7 项快捷栏，Ctrl+Shift+U/L 直接转大写/小写，结果经 `MainViewModel.updateContent` 回写、撤销树整步回退，新选区保持高亮便于连续切换风格）。转换为纯文本词法处理（非 LSP 语义重命名/重构），折叠/注释/大纲/撤销/补全/查找/替换/括号匹配/多光标/minimap 既有行为不变。

### v0.3.34 自动配对括号/引号 Auto Closing Pairs

v0.3.34 起新增**自动配对括号/引号（Auto Closing Pairs）**（`:core:editor` 的 `AutoPairModel` 纯 Kotlin 内核：配对表 `()` `[]` `{}` `""` `''` 与反引号、引号左右同字符按右侧同符号优先跳过消歧、`afterChange` 比较 onValueChange 的 old/new 以光标定位插入点并校验单字符插入（左符号补右符号留光标中间、右符号遇同符号跳过、有选区被左符号替换则包裹选区）、`onBackspace` 成对符号中间一次删两个，UTF-16 偏移与 CRLF/LF/CR 同口径、越界夹紧与超长文本失败安全幂等 + 84 项单测；`EditorArea` 的 `onValueChange` 经内核推断编辑类型、配对结果经 `MainViewModel.updateContent` 回写，普通 Backspace 经 `onBackspace` 成对删除，撤销/补全/查找/折叠/注释/大纲/按词操作/多光标/minimap/指南线既有行为不变）。自动配对为纯词法启发式（非 LSP 语义配对/标签补全），与 `BracketMatchModel` 的配对高亮/跳转职责正交。

## 选区与多光标

caret 与选区高亮为纯内核计算 + UI 叠加的视觉指示；多光标以「缓冲输入 + 批量应用」落地。BasicTextField 原生多段选区仍未完成。

### v0.3.13 多光标编辑 Multi Cursor

多光标编辑内核已于 v0.3.13 落地（`:core:editor` 的 `MultiCursorModel` 纯 Kotlin 内核：多光标集合管理、同列上/下放置、批量插入/退格/删除、偏移稳定与容量上限，`EditorArea` 工具栏「⋮ 多光标」开关 + 批量编辑操作条接线）。**仍缺**：BasicTextField 原生不支持多光标文本域，当前以「缓冲输入 + 批量应用」交互落地；

### v0.3.15 逐光标 caret 定位渲染

v0.3.15 起新增**逐光标 caret 定位渲染**（`:core:editor` 的 `CursorLayoutModel` 纯 Kotlin 内核，把光标偏移映射为 0-based 行列与像素坐标，`EditorArea` 文本域用 `Box+offset` 叠加多条 caret 竖线，让每个光标位置可见）；

### v0.3.17 逐光标多段选区高亮

v0.3.17 起新增**逐光标多段选区高亮**（`:core:editor` 的 `SelectionHighlightModel` 纯 Kotlin 内核：选区 (anchor,active) 规范化/夹紧/合并重叠、跨行选区逐行拆分为高亮矩形、CRLF 与 tab 同口径、token 全词出现匹配、矩形容量上限与失败安全幂等 + 96 项单测；`EditorArea` 取主光标下 token 的全部出现，用 `Box+offset+background` 叠加半透明选区块，VSCode「选中所有匹配项」视觉）。但仍非 BasicTextField 原生多选区文本域：caret 与选区均为纯内核计算 + UI 叠加的视觉指示，真正的原生多段文本选区与独立选区编辑仍属后续阶段（P2 余项）。

### v0.3.32 按词移动与按词删除

v0.3.32 起新增**按词移动与按词删除（Word Movement）**（`:core:editor` 的 `WordMovementModel` 纯 Kotlin 内核：字符分空白/词字符/其它标点三类、连续同类非空白为一个词块，`wordLeft`/`wordRight` 先跨紧邻空白再跨同类词块算目标偏移，`wordRangeAt` 取光标所在或紧邻左侧词块，`deleteWordBefore`/`deleteWordAfter` 有选区删选区、无选区删左/右词块，UTF-16 偏移与 CRLF/LF/CR 同口径、越界夹紧、超长文本与无可删内容失败安全幂等 + 70 项单测；`EditorArea` 的 Ctrl+←/→ 移动一个词块、Ctrl+Backspace/Ctrl+Delete 删左/右词块，工具栏「← 词 / 词 → / ⌫ 词 / ⌦ 词」供平板点按，移动仅改 `TextFieldValue.selection` 不碰文本，删除经 `MainViewModel.updateContent` 回写、撤销树整步回退）。按词操作为纯词法启发式（非 LSP 语义移动/删除），折叠/注释/大纲/撤销/补全/查找/替换/括号匹配/多光标/minimap/指南线既有行为不变。

### v0.3.40 选中所有匹配项 → 多光标

v0.3.40 起新增**选中所有匹配项 → 多光标（Select All Matches）**（`:core:editor` 的 `SelectAllMatchesModel` 纯 Kotlin 内核：把 `FindModel` / `RegexFindModel` 产出的匹配区间 `(start,end)` 规划为多光标锚点，`Anchor.START`/`END` 可选插前缀或追加后缀，UTF-16 半开区间、去重升序、夹紧到文档长度、非法区间跳过、容量上限 64 且硬上限 256、截断提示，`applyTo` 经 `MultiCursorModel.replaceAll` 原子替换光标集合（不额外保留位置 0），另提供 `asSelectionPairs` 供高亮复用 + 42 项单测；`EditorArea` 查找栏新增「⊕全选→多光标」按钮，一次把当前全部匹配（字面量/正则两种模式共用 `findMatches`）变为多光标并自动开启多光标操作条，平板无物理键盘亦可点按批量编辑，提示区分「已选中 N 处」与「超上限已截断」，查询/选项变化时清空提示）。该能力为查找与多光标两个既有内核的桥接（非 BasicTextField 原生多段选区——后者仍未完成；不改变文本、撤销树与补全/minimap/折叠等既有行为），LSP 语义级批量重构属后续。

### v0.3.42 智能扩展选区 Expand Selection

v0.3.42 起新增**智能扩展选区（Expand Selection）**（`:core:editor` 的 `ExpandSelectionModel` 纯 Kotlin 内核：复用 `WordMovementModel` 词块判定与 `BracketMatchModel` 括号配对，按「折叠光标 → 词块/整行内容 → 最近包围括号内部 → 含括号 → 整行含行尾符 → 全文」阶梯逐级扩大选区；`Stage` 标注到达层级，`changed` 标记是否真的改变以支持幂等；反向选区先规范化、越界夹紧、跨行任意选区直接走整行扩展、字符串/字符/注释中的括号由 `BracketMatchModel` 跳过、UTF-16 code unit 与 CRLF/LF/CR 同口径、200 万字符容量上限、失败安全幂等 + 31 项单测；`EditorArea` 工具栏「⊞ 扩选」按钮与 Shift+Alt+→ 共用 `expandRequest` 通道连点扩展，只改 `TextFieldValue.selection` 不碰文本、不动撤销树，折叠/注释/大纲/撤销/补全/查找/替换/正则/括号匹配/自动配对/按词操作/多行缩进/块注释/文本工具/行尾符/多光标/minimap/指南线既有行为不变）。扩展选区为纯词法启发式（非 LSP 语义选择/结构化选择），与 `WordMovementModel` / `BracketMatchModel` 职责正交。

### v0.3.45 逐个选择匹配项 → 多光标

v0.3.45 起新增**逐个选择匹配项 → 多光标（Add Selection to Next Find Match）**（`:core:editor` 的 `AddSelectionToNextMatchModel` 纯 Kotlin 内核：从当前选区之后定位下一个查找匹配，选区恰好等于某匹配时把该匹配起点确认为多光标锚点，逐个追加、越过末尾回卷到首个匹配；反向选区规范化、越界夹紧、非法区间跳过、锚点容量上限 64/硬上限 256、匹配集合指纹变化时自动清空旧锚点、UTF-16 与 CRLF/LF/CR 同口径、失败安全幂等 + 23 项单测；`EditorArea` 查找栏新增「⊕下一个」按钮、快捷键 Ctrl+Shift+D（Ctrl+D 自 v0.3.26 起占用为复制行故用 Shift 变体），内核产出的新选区经 `addSelTick` 回写 `fieldValue.selection`、已确认锚点原子写入 `MultiCursorModel` 并开启多光标操作条；与 v0.3.40「⊕全选→多光标」一次性选取职责正交）。该能力为查找与多光标两个既有内核的逐个桥接（非 BasicTextField 原生多段选区——后者仍未完成；不改文本、不动撤销树，折叠/注释/大纲/撤销/补全/替换/正则/括号匹配/自动配对/按词操作/多行缩进/块注释/文本工具/行尾符/空白清理/选区内查找/合并行/minimap/扩选既有行为不变）。

### v0.3.46 逐个选择上一个匹配项 → 多光标

v0.3.46 起新增**逐个选择上一个匹配项 → 多光标（Add Selection to Previous Find Match）**（`:core:editor` 的 `AddSelectionToPreviousMatchModel` 纯 Kotlin 内核：与 `AddSelectionToNextMatchModel` 严格对称，从当前确认锚点向前定位上一个查找匹配，选区恰好等于某匹配时把该匹配起点确认为锚点，逐个追加、越过开头回卷到末尾匹配；反向选区规范化、越界夹紧、非法区间跳过、锚点容量上限 64/硬上限 256、匹配集合指纹变化自动清空旧锚点、UTF-16 与 CRLF/LF/CR 同口径、失败安全幂等 + 55 项单测；`EditorArea` 查找栏新增「⊕上一个」按钮、快捷键 Ctrl+Alt+D——与「⊕下一个」Ctrl+Shift+D 对称且避开 Ctrl+D 复制行，并为 Ctrl+D/Ctrl+Shift+D 分支补 `!isAltPressed` 守卫防串扰，与「⊕下一个」共用选区回写通道与 `MultiCursorModel` 锚点写入；与 v0.3.40「⊕全选→多光标」一次性选取职责正交）。该能力为查找与多光标两个既有内核的向前逐个桥接（非 BasicTextField 原生多段选区——后者仍未完成；不改文本、不动撤销树，折叠/注释/大纲/撤销/补全/替换/正则/括号匹配/自动配对/按词操作/多行缩进/块注释/文本工具/行尾符/空白清理/选区内查找/合并行/逐个下一个/minimap/扩选既有行为不变），LSP 语义级逐个重构属后续。

### v0.3.47 收缩选区 Shrink Selection

v0.3.47 起新增**收缩选区（Shrink Selection）**（`:core:editor` 的 `ShrinkSelectionModel` 纯 Kotlin 内核：与 v0.3.42 `ExpandSelectionModel` 严格对称，复用 `WordMovementModel` 词块判定与 `BracketMatchModel` 括号配对，按「全文 → 整行含行尾符 → 整行内容 → 含括号 → 括号内部 → 词块 → 折叠光标」逐级收缩选区；`Stage` 标注到达层级、`changed` 支持幂等、单次收缩严格单调变小、反向选区规范化、越界夹紧、跨行选区直接走整行、空括号/空行失败安全、UTF-16 与 CRLF/LF/CR 同口径、200 万字符容量上限 + 44 项单测；`EditorArea` 工具栏「⊟ 缩选」按钮与 Shift+Alt+← 共用 `shrinkRequest` 通道连点收缩，只改 `TextFieldValue.selection` 不碰文本、不动撤销树，折叠/注释/大纲/撤销/补全/查找/替换/正则/括号匹配/自动配对/按词操作/多行缩进/块注释/文本工具/行尾符/空白清理/选区内查找/合并行/逐个上一个与下一个/多光标/minimap/扩选既有行为不变）。收缩选区为纯词法启发式（非 LSP 语义选择/结构化选择），与 `ExpandSelectionModel` / `WordMovementModel` / `BracketMatchModel` 职责对称/正交。

### v0.3.48 扩展行选区 Expand Line Selection

v0.3.48 起新增**扩展行选区（Expand Line Selection）**（`:core:editor` 的 `ExpandLineSelectionModel` 纯 Kotlin 内核：VSCode Ctrl+L 同款纯行级扩展——折叠光标一次选中当前整行含行尾符（末行到文本末尾），任意非整行选区先对齐到覆盖的整行，已是整行则每次向下扩展一行；`Stage` 标注 LINE/LINES/DOCUMENT、`changed` 支持幂等、反向选区规范化、越界夹紧、CRLF/LF/CR 同口径、UTF-16 code unit 偏移、文本 200 万字符与行数 20 万容量上限 + 44 项单测；`EditorArea` 工具栏「⇥ 行选」按钮与 Ctrl+L 共用 `expandLineRequest` 通道，只改 `TextFieldValue.selection` 不碰文本、不动撤销树，折叠/注释/大纲/撤销/补全/查找/替换/正则/括号匹配/自动配对/按词操作/多行缩进/块注释/文本工具/行尾符/空白清理/选区内查找/合并行/逐个上一个与下一个/多光标/minimap/扩选/缩选既有行为不变）。扩展行选区为纯行级启发式（非 LSP 语义选择、非词块/括号阶梯扩选），与 `ExpandSelectionModel` / `ShrinkSelectionModel` 职责正交。

### v0.3.50 光标位置历史导航 Navigate Back / Forward

v0.3.50 起新增**光标位置历史导航（Navigate Back / Forward）**（`:core:editor` 的 `CursorHistoryModel` 纯 Kotlin 内核：维护过去/未来双栈锚点，`record` 在跳转发生时记录离开位置并清空未来栈、`back`/`forward` 严格对称地弹出目标并把当前位置压回对侧栈，连续相同锚点去重、越界夹紧到 `[0,textLength]`、容量上限 100/硬上限 1000、空栈失败安全幂等，UTF-16 code unit 偏移 + 68 项单测；`EditorArea` 在查找前后跳转、符号大纲跳转、转到行、括号配对跳转四处记录锚点，Ctrl+- / Ctrl+Shift+- 与工具栏「⟲ 后退 / ⟳ 前进」共用 `navigateHistory`，目标偏移经 `historyTargetOffset`/`historyTick` 复用查找/大纲/转到行同款「偏移→行→像素→animateScrollTo」滚动锚点，切换文件自动清空历史）。历史导航只改光标与滚动，不碰文本、不动撤销树，非 BasicTextField 原生导航栈也非 LSP 语义跳转；与 `FindModel` / `SymbolOutlineModel` / `GoToLineModel` / `BracketMatchModel` 四种既有跳转对接、职责正交。

## 查找与替换

字面量 / 正则双模式，配合选区内裁剪；纯内核匹配 + UI 叠加高亮，不改动编辑语义，LSP 语义搜索属后续。

### v0.3.18 文件内查找 Find-in-file

v0.3.18 起新增**文件内查找（Find-in-file）**（`:core:editor` 的 `FindModel` 纯 Kotlin 内核：子串/忽略大小写/全词匹配、互不重叠升序的全部匹配区间、下一个/上一个循环索引与光标起点定位、匹配上限与失败安全幂等 + 41 项单测；`EditorArea` 的 Ctrl+F 查找栏即时高亮全部匹配（淡黄底 + 当前项橙底，复用 `SelectionHighlightModel` 拆分矩形），F3/Shift+F3 循环跳转并经 `CursorLayoutModel` 求行号后平滑滚动定位，复用稳定 API）。查找为纯内核 + UI 叠加，不改动编辑语义；LSP 级语义查找仍属后续（P3 余项）。

### v0.3.19 文件内查找替换 Find & Replace

v0.3.19 起新增**文件内查找替换（Find & Replace）**（`:core:editor` 的 `ReplaceModel` 纯 Kotlin 内核：单区间替换、全部匹配一次遍历替换（乱序/重叠/越界夹紧、字面量替换串、失败安全幂等）、替换后光标位置；`EditorArea` 查找栏 Ctrl+H 展开替换行，Enter 替换当前、「全部」批量替换，结果经 `MainViewModel.updateContent` 回写，撤销树可整批撤销）。替换亦为纯内核 + 现有高亮/定位复用，未引入正则或 shell 解释；LSP 级语义重命名仍属后续。

### v0.3.38 查找替换正则模式 Regex

v0.3.38 起新增**查找替换正则模式（Regex Find & Replace）**（`:core:editor` 的 `RegexFindModel` 纯 Kotlin 内核：以 `kotlin.text.Regex` 编译查询串，非法正则返回 null 失败安全、忽略大小写走 `RegexOption.IGNORE_CASE`、全词边界交由表达式显式写 `\b`；匹配区间沿用 `FindModel.Match` 的 UTF-16 半开口径、跳过零宽匹配、升序互不重叠、上限 2048；替换串支持 `$0` 整段与 `$1`~`$9` 捕获组展开、`$$` 字面 `$`，其余 `$` 原样保留；单个替换按索引定位、「全部替换」一次遍历构建结果避免偏移漂移，空输入/越界/无匹配幂等 + 27 项单测；`EditorArea` 查找栏新增「.*」开关与非法表达式提示，字面量模式保持 `FindModel`/`ReplaceModel` 原行为，替换结果经 `MainViewModel.updateContent` 回写、撤销树整步回退）。正则为 JDK 标准正则引擎能力（非 LSP 语义搜索、不展开命名组、不调用 shell），与字面量查找替换职责正交，折叠/注释/大纲/撤销/补全/括号匹配/自动配对/按词操作/多行缩进/块注释/文本工具/行尾符/多光标/minimap/指南线既有行为不变。

### v0.3.43 选区内查找 Find in Selection

v0.3.43 起新增**选区内查找（Find in Selection）**（`:core:editor` 的 `FindInSelectionModel` 纯 Kotlin 内核：把 `FindModel` / `RegexFindModel` 产出的匹配区间按当前选区裁剪，反向选区先规范化、越界夹紧、零宽视为无有效选区（不过滤、回退全文），仅保留**完全落在选区内**的匹配——跨边界的半个匹配一律排除，对齐 VSCode 语义；保持上游匹配顺序，不排序不去重不复制匹配对象，输出 `Plan(matches,total,selection,clipped)` 供 UI 区分「选区内 N 处 / 隐藏 M 处」，UTF-16 与 CRLF/LF/CR 同口径、失败安全幂等 + 50 项单测；`EditorArea` 把 `CodeEditor` 的 `TextFieldValue.selection` 提升到顶层，查找栏新增「选区」开关且仅有选区时可用，开启后计数、高亮、跳转、替换与「⊕全选→多光标」全部基于裁剪后的匹配，关闭则原样回退全文查找，查询/选项/选区变化重置当前项）。该能力为查找与选区状态的内核桥接（非 LSP 语义搜索、非视图级多段选区），不改动文本与撤销树，折叠/注释/大纲/撤销/补全/替换/正则/括号匹配/自动配对/按词操作/多行缩进/块注释/文本工具/行尾符/多光标/minimap/扩选既有行为不变。

## 行与文本操作

行级增删、注释、缩进/行尾/空白规范化与文本工具，均为纯词法变换，行尾符 CRLF/LF/孤立 CR 同口径。

### v0.3.22 行注释切换 Toggle Line Comment

v0.3.22 起新增**行注释切换（Toggle Line Comment）**（`:core:editor` 的 `CommentModel` 纯 Kotlin 内核：按文件扩展名推断行注释符号——C/Kotlin/Java/JS 系 `//`、Python/Shell/YAML 系 `#`、Lua/SQL/Haskell 系 `--`、批处理 `REM`，默认 `//`；对光标行或选区涉及的多行，若全部非空白行均为注释则统一去注释、否则统一加注释，纯空白行跳过，保留缩进与 CRLF/LF/CR，按行增删同步光标偏移，单次行数上限 512，失败安全幂等 + 65 项单测；`EditorArea` 工具栏「// 注释」按钮与 Ctrl+/ 共用切换函数，经 `MainViewModel.updateContent` 回写、撤销树整步回退，新光标偏移随增删同步）。注释为纯文本行级切换，语言符号按扩展名启发式推断、不依赖 LSP/解析器；折叠/撤销/补全/查找/替换/括号匹配/多光标/minimap 既有行为不变；LSP 语义级注释与块注释切换属后续。

### v0.3.26 行操作 Line Operations

v0.3.26 起新增**行操作（Line Operations）**（`:core:editor` 的 `LineOperationsModel` 纯 Kotlin 内核：把文档拆为行内容与行间换行符，上移/下移整行区间、复制行、删除行，换行符按位置保留支持 CRLF/LF/CR 混排，缩进随行内容整体移动，越界/空输入/超容量失败安全，光标随块移动与增删同步 + 70 项单测；`EditorArea` 的 Alt+↑/↓、Ctrl+D、Ctrl+Shift+K 与工具栏「↑ 行 / ↓ 行 / ⧉ 复制 / ✕ 删行」，选区覆盖的多行整块处理，结果经 `MainViewModel.updateContent` 回写，撤销树整步回退、补全/minimap/查找高亮自动刷新）。

> **防重复核对（2026-12-03，回应 12:00 巡检 P2）**：VSCode「Move Line Up / Down（移动行）」**已由 v0.3.26 的 `LineOperationsModel` 完整实现**（`MOVE_UP` / `MOVE_DOWN`，UTF-16 code unit 偏移、CRLF / LF / 孤立 CR 混排保持、越界夹紧、超长文本失败安全幂等 + 70 项断言）；`EditorArea` 已接 **Alt+↑/↓** 与工具栏「↑ 行 / ↓ 行」，同一内核还覆盖复制行（Ctrl+D）与删除行（Ctrl+Shift+K）。因此**无需再新增 `MoveLineModel`**：若后续巡检或迭代再次提出该建议，请直接核对本条目并跳过，避免重复内核与 Alt+↑/↓ 键位冲突。

### v0.3.35 多行缩进/反缩进 + 块注释切换

v0.3.35 起新增**多行选区整体缩进/反缩进（Indent Selection）**与**块注释切换（Toggle Block Comment）**（`:core:editor` 的 `IndentSelectionModel` 纯 Kotlin 内核：按行拆分选区并推断 tab/空格风格与宽度，逐行在行首加一个缩进单元或去掉一个 tab/至多 tabWidth 空格，选区结束恰在下一行行首时末行不计、选区偏移按行内相对位移与累计增量同步、空行同样缩进、UTF-16 与 CRLF/LF/CR 同口径、行数/文本容量上限与失败安全幂等 + 单测；`EditorArea` 有选区时 Tab/Shift+Tab 走块缩进、无选区保留 `AutoIndentModel` 单行行为，工具栏「⇥ 缩进 / ⇤ 反缩进」供平板点按，结果经 `MainViewModel.updateContent` 回写、撤销树整步回退；`BlockCommentModel` 纯 Kotlin 内核：按扩展名推断块注释符号对——C/Kotlin/Java/JS/Go/Rust/CSS/SQL → `/* */`、HTML/XML/Vue/Markdown → `<!-- -->`、Python → `""" """`，Shell/YAML 等无块注释语言返回 null 不处理，有选区包裹选区、折叠光标扩到当前行，跳过首尾空白后插入或解除成对符号、保留空白在符号对外，包裹后选区收敛到内层、再切换时向外扩展一层解除，UTF-16 偏移、越界/非法符号/超长失败安全幂等 + 单测；`EditorArea` 工具栏「/* 块注释」按钮与 Ctrl+Shift+A 共用切换函数，行注释与块注释职责正交）。缩进为纯词法行首变换（非 LSP 格式化），块注释为纯文本符号对切换（非 LSP 语义注释、不处理嵌套块注释），折叠/注释/大纲/撤销/补全/查找/替换/括号匹配/自动配对/按词操作/多光标/minimap/指南线既有行为不变。

### v0.3.36 文本工具：缩进转换 + 行排序

v0.3.36 起新增**文本工具（Indent Convert + Sort Lines）**（`:core:editor` 的 `IndentationConvertModel` 纯 Kotlin 内核：前导缩进折算视觉列后在 tab 与空格间无损互转，tab 按 tabWidth 跳到下一制表位、空格 +1，转 tab 保留不足一格的余数空格，只动行首不碰行内字符，无选区作用全文、有选区仅处理覆盖行、末行行首边界、选区偏移按行增量同步、CRLF/LF/CR 与 UTF-16 同口径、容量上限与失败安全幂等；`SortLinesModel` 纯 Kotlin 内核：选区整行稳定升序/降序、ignoreCase 比较、行尾符按原位置保留不漂移、排序后选区收敛到块范围、容量上限与失败安全幂等；`EditorArea` 工具栏「⚒ 文本工具」展开横向快捷栏「⇥→空格 / 空格→⇥ / A→Z 升序 / Z→A 降序」，缩进宽度复用 `IndentSelectionModel.optionsFor` 与文档风格一致，结果经 `MainViewModel.updateContent` 回写、撤销树整步回退）。缩进转换为纯词法行首变换（非 LSP 格式化），行排序为整行词法交换（非语义排序、不调用 shell），折叠/注释/大纲/撤销/补全/查找/替换/括号匹配/自动配对/按词操作/多行缩进/块注释/多光标/minimap/指南线既有行为不变。

### v0.3.37 行尾符切换 End of Line

v0.3.37 起新增**行尾符切换（End of Line：LF / CRLF / CR）**（`:core:editor` 的 `LineEndingModel` 纯 Kotlin 内核：按文档首个换行序列检测当前 EOL，无换行时视为 LF，`convert` 把 CRLF / LF / CR 统一换算到目标序列，UTF-16 code unit 偏移映射同步选区（CRLF 中间偏移收敛到序列末尾）、已是单一目标序列则原样返回、越界夹紧与 200 万字符容量上限、失败安全幂等 + 40 项单测；`EditorArea`「⚒ 文本工具」快捷栏新增「⏎ LF / ⏎ CRLF」两按钮，工具栏直接显示当前检测到的 EOL 标签，切换结果经 `MainViewModel.updateContent` 回写、撤销树整步回退）。行尾符切换为纯换行字节变换（非编码转换、不碰行内字符与缩进），与 `IndentationConvertModel` / `SortLinesModel` 职责正交，折叠/注释/大纲/撤销/补全/查找/替换/括号匹配/自动配对/按词操作/多行缩进/块注释/文本工具/多光标/minimap/指南线既有行为不变。

### v0.3.39 空白清理 Whitespace Cleanup

v0.3.39 起新增**空白清理（Whitespace Cleanup）**（`:core:editor` 的 `WhitespaceCleanupModel` 纯 Kotlin 内核：`trimTrailing` 删除每行行尾空格/制表符（换行符前或文件末尾），保留行首缩进、行内空白与 CRLF/LF/CR 原字节，无选区作用全文、有选区仅处理覆盖行且选区止于下一行行首不误伤，UTF-16 偏移按累计删除量同步、区间内端点收敛到起点；`ensureFinalNewline` 在文档末尾缺换行时按首个换行序列风格补一个，空文件/已换行/超 200 万字符失败安全幂等 + 35 项单测；`EditorArea`「⚒ 文本工具」快捷栏新增「✂ 去行尾空白 / ⏎ 末尾换行」两按钮，复用文本工具请求通道，结果经 `MainViewModel.updateContent` 回写、撤销树整步回退）。空白清理为纯词法文本变换（非 LSP 格式化、不重写缩进风格、不转换编码），与 `LineEndingModel` / `IndentationConvertModel` 职责正交，折叠/注释/大纲/撤销/补全/查找/替换/正则/括号匹配/自动配对/按词操作/多行缩进/块注释/行尾符/多光标/minimap/指南线既有行为不变。

### v0.3.44 合并行 Join Lines

v0.3.44 起新增**合并行（Join Lines）**（`:core:editor` 的 `JoinLinesModel` 纯 Kotlin 内核：把当前行与下一行、或选区覆盖的多行拼为一行——有选区取覆盖首末行、反向选区规范化、同行内选区按折叠光标处理、末行无可合并返回 null；每行先 trimEnd 去行尾空白，非空行用单个空格连接，纯空白行跳过避免多余空格，行首缩进原样保留；合并区间的换行符移除、边界换行符按原字节保留，CRLF/LF/孤立 CR 混排安全，UTF-16 code unit 偏移与光标同步到连接点便于连续合并，空文本/单行/越界/200 万字符超容量失败安全幂等 + 45 项单测；`EditorArea` 工具栏「⤵ 合并行」按钮与 Ctrl+J 共用 `joinLinesRequest` 通道，结果经 `MainViewModel.updateContent` 回写、撤销树整步回退，补全/minimap/查找高亮自动刷新）。合并行为纯文本行级拼接（非 LSP 格式化），与 `LineOperationsModel` 的上移/下移/复制/删除行职责正交，折叠/注释/大纲/撤销/补全/查找/替换/正则/括号匹配/自动配对/按词操作/多行缩进/块注释/文本工具/行尾符/空白清理/选区内查找/多光标/minimap/扩选既有行为不变。

### v0.3.49 插入新行 Insert Line Above / Below

v0.3.49 起新增**插入新行（Insert Line Above / Below）**（`:core:editor` 的 `InsertLineModel` 纯 Kotlin 内核：VSCode Ctrl+Enter / Ctrl+Shift+Enter 同款——在选区首行上方 / 末行下方插入一个空行，新行继承锚点行的前导空格/tab 缩进，换行符沿用锚点行原有口径（CRLF/LF/孤立 CR 混排安全），反向选区规范化、越界夹紧、空文本/超 200 万字符与 20 万行容量上限失败安全幂等 + 44 项单测；`EditorArea` 工具栏「⏎ 上插行 / ⏎ 下插行」按钮与 Ctrl+Shift+Enter / Ctrl+Enter 共用 `insertLineRequest` 通道，结果经 `MainViewModel.updateContent` 回写、撤销树整步回退，折叠/注释/大纲/撤销/补全/查找/替换/正则/括号匹配/自动配对/按词操作/多行缩进/块注释/文本工具/行尾符/空白清理/选区内查找/合并行/逐个上一个与下一个/多光标/minimap/扩选/缩选/行选既有行为不变）。插入新行为纯文本行级增删（非 LSP 格式化、不重排缩进风格），与 `LineOperationsModel`（上移/下移/复制/删除行）、`JoinLinesModel`（合并行）职责正交。

### v0.3.51 字符转置 Transpose Characters

v0.3.51 起新增**字符转置（Transpose Characters）**（`:core:editor` 的 `TransposeModel` 纯 Kotlin 内核：VSCode Ctrl+T 同款——折叠光标交换光标两侧相邻字符，光标落在被交换两字符之后（连续转置可逐格右移），光标在行首/文首交换右侧两字符、行末/文末交换左侧两字符；有选区则按 Unicode code point 反转选区内字符顺序，选区边界对齐代理对；偏移按 UTF-16 code unit 计（与 Compose TextRange 一致），中文/emoji 代理对不被拆开，换行符 CRLF/LF/孤立 CR 视为不可分割行边界不跨越，越界夹紧、反向选区规范化、空文本/单字符/超 200 万字符失败安全幂等 + 45 项单测；`EditorArea` 工具栏「⇄ 转置」按钮与 Ctrl+T（`Key.T`，零键位冲突）共用 `transposeRequest` 通道，结果经 `MainViewModel.updateContent` 回写、撤销树整步回退，折叠/注释/大纲/撤销/补全/查找/替换/正则/括号匹配/自动配对/按词操作/多行缩进/块注释/文本工具/行尾符/空白清理/选区内查找/合并行/插入新行/逐个上一个与下一个/多光标/minimap/扩选/缩选/行选既有行为不变）。转置为纯文本字符级换位（非 LSP 语义重构），与 `CaseModel`（大小写转换）、`LineOperationsModel`（行级操作）、`WordMovementModel`（按词移动/删除）职责正交。

## 导航与视图

minimap、括号匹配、折叠、大纲、转到行、缩进指南——均为词法级视觉指示或偏移定位，非 LSP 语义导航。

### v0.3.12/14/16 minimap 缩略图与拖拽滑动

minimap 于 v0.3.12 落地（`:core:editor` 的 `MinimapModel` 纯 Kotlin 缩略内核 + `EditorArea` 右侧密度条，含容量上限/视口矩形/点击行号映射内核），并于 v0.3.14 完成点击跳转接线（`MinimapModel.scrollAnchorLine` 滚动锚点内核 + `EditorArea` 外层 `verticalScroll` 承接、`lineAt → scrollAnchorLine → animateScrollTo` 平滑定位目标行居中 + `viewportRect` 视口高亮框），并于 v0.3.16 完成**拖拽连续滑动**接线（`MinimapModel.scrollAnchorFromDrag` 浮点连续锚点内核：保留小数避免跳格、截断按比例还原、视口居中、夹紧失败安全 + 37 项单测；`EditorArea` 的 `MinimapRail` 用 `pointerInput/detectVerticalDragGestures` 稳定 API 把连续 y 即时映射为 `verticalScroll` 滚动位置，点击跳转保留）；

### v0.3.20 括号匹配高亮与跳转

v0.3.20 起新增**括号匹配高亮与跳转**（`:core:editor` 的 `BracketMatchModel` 纯 Kotlin 内核：跳过字符串/字符字面量与 `//`、`/* */` 注释后扫描代码区括号，栈式配对 `()[]{}`，按光标左右相邻偏移取配对结果，单字符半开区间可直接复用 `SelectionHighlightModel` 画矩形；不处理 `<>` 以避免泛型/比较歧义，失败安全幂等 + 35 项单测；`EditorArea` 改用 `TextFieldValue` 读取 `selection.end`，在文本域叠加亮黄配对块，Ctrl+Shift+\ 跳转到配对括号，撤销/补全/查找/多光标/minimap 既有行为不变）。该能力仍是词法级视觉指示，LSP 语义级括号/标签配对属后续。

### v0.3.21 代码折叠 Code Folding

v0.3.21 起新增**代码折叠（Code Folding）**（`:core:editor` 的 `FoldingModel` 纯 Kotlin 内核：花括号配对为主、Python 缩进块为辅识别可折叠区间，跳过字符串/字符/注释，同起始行取更长覆盖、容量上限 512；`fold` 保留首行、把区间余行折为一行 `⋯ (N lines)` 占位符并按 path+行记快照，`unfold` 仅在当前文本与折叠态一致时还原、用户后续编辑则失败安全放弃，`isFolded`/`invalidate`/`clear` 供 UI 与清理 + 44 项单测；`EditorArea` 行号栏每行左侧新增折叠标记区，已折叠行 ▸ 可展开、可折叠首行 ▾ 可折叠，结果经 `MainViewModel.updateContent` 回写、撤销树整步回退，`foldTick` 触发重组）。折叠为纯文本占位替换（非 BasicTextField 视图级行折叠），撤销/补全/查找/括号匹配/多光标/minimap 既有行为不变；LSP 语义级折叠属后续。

### v0.3.23 代码大纲 Symbol Outline

v0.3.23 起新增**代码大纲（Symbol Outline）**（`:core:editor` 的 `SymbolOutlineModel` 纯 Kotlin 内核：词法扫描跳过字符串/字符与 `//`、`/* */` 注释，识别 class/interface/object/enum/struct/record、Kotlin `fun`、Python `def`、JS `function`/箭头函数、Go `func`（含方法接收者）与 `type X struct`、namespace 等声明，输出符号名/种类/行号/偏移/缩进，关键字前仅允许修饰词与 `@注解` 以防表达式误报，容量上限 512、失败安全幂等 + 45 项单测；`EditorArea` 工具栏「☰ 大纲」开关，编辑器主体右侧显示按种类着色的符号列表，点击经 `outlineJumpLine`/`outlineJumpTick` 复用查找同款滚动锚点定位到目标行并移动光标）。大纲为纯词法级符号扫描（非 LSP 语义大纲），折叠/注释/撤销/补全/查找/替换/括号匹配/多光标/minimap 既有行为不变；LSP 语义级大纲与符号重命名属后续。

### v0.3.25 跳转到指定行 Go to Line

v0.3.25 起新增**跳转到指定行（Go to Line）**（`:core:editor` 的 `GoToLineModel` 纯 Kotlin 内核：解析 `行[:列]`（`:` / `,` 分隔、列可省略）、1-based→0-based、按文档行数与行尾夹紧并返回 `clamped` 标志、CRLF/LF/CR 同口径、UTF-16 偏移与 `CursorLayoutModel` 一致、非法输入失败安全幂等 + 71 项单测含 8 组交叉验证；`EditorArea` 的 Ctrl+G / 工具栏「:# 转到行」输入栏，回车确认、Esc 关闭，内核产出的光标偏移经 `CursorLayoutModel` 反算行号并复用查找/大纲同款滚动锚点定位、光标经 `TextFieldValue.selection` 移动，不改动文本，撤销/补全/minimap/查找高亮/大纲/自动缩进既有行为不变）。跳转为纯内核偏移定位（非 LSP 语义跳转），LSP 级符号跳转属后续。

### v0.3.30 缩进指南线 Indent Guides

v0.3.30 起新增**缩进指南线（Indent Guides）**（`:core:editor` 的 `IndentGuideModel` 纯 Kotlin 内核：按前导空格/tab 与 tabWidth（1..8，非法回退 4）算每行视觉缩进列，guide 列为 0/tabWidth/2*tabWidth… 且严格小于缩进宽度，空行/纯空白行跳过，`runsOf` 把相邻行同列合并为连续竖线段并按 (startLine,column) 稳定排序，行数/列数/总段数容量上限、失败安全幂等 + 56 项单测；`EditorArea` 的 `decorationBox` 在 `inner()` 后用 `Box+offset+width(1.dp)+height+background` 叠加竖线，坐标口径与 caret/选区高亮一致，随文本重组刷新、不拦截输入）。指南线为纯词法视觉指示（非 LSP 语义缩进），不写回缓冲区，折叠/注释/大纲/撤销/补全/查找/替换/括号匹配/多光标/minimap 既有行为不变。
