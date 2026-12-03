# suicoco 架构设计

> suicoco — 面向安卓平板的类 VSCode 代码编辑器 · 插件驱动 IDE
> 借鉴 JCode (j-code-android) 的内部组织架构，独立从零构建

## 1. 定位

suicoco 是一款 **原生安卓平板应用**（APK），提供 VSCode 风格的编码体验。软件本体**不包含**操作系统和语言环境——用户在图形化向导中按需安装 Ubuntu 精简系统与各语言工具链。

**最终产物**：`app-debug.apk` + `.suicj` 插件包。

## 2. 五层架构（严格分层）

```
┌─────────────────────────────────────────┐
│ L4 语言环境   apt 官方源：C/C++ · Python · Java │  ← 按需安装
├─────────────────────────────────────────┤
│ L3 自有插件   .suicj（zip+manifest+JS）      │  ← 官方下载 / 第三方导入
├─────────────────────────────────────────┤
│ L2 软件本体   Kotlin+Compose APK（VSCode UI） │  ← 本工程
├─────────────────────────────────────────┤
│ L1 系统环境   proot + ARM64 Ubuntu 24.04     │  ← 图形化安装，官方源
├─────────────────────────────────────────┤
│ L0 内核       安卓平板 Linux 内核（设备提供，不打包）│
└─────────────────────────────────────────┘
```

## 3. 与 JCode 的借鉴关系

| 维度 | JCode | suicoco |
|---|---|---|
| 界面 | Kotlin + Jetpack Compose | 同（VSCode Dark Modern 复刻，去 AI 入口） |
| 性能层 | C++/NDK（buffer/VT/parser） | 同思路（native:proot / native:pty） |
| 运行时 | proot + Ubuntu rootfs | 同（无 host root 硬性约束） |
| 插件 | `.jext` + Ed25519 签名 | `.suicj` 自有格式（zip+manifest+JS），不兼容其他格式 |
| 模块规则 | core 不依赖 feature，native 叶子 | 完全沿用 |
| 语言服务 | LSP/DAP（成熟） | 本阶段先做声明式高亮/补全/任务，LSP 留后续 |

## 4. Gradle 模块地图

依赖规则（沿用 JCode）：
```
:core:*     永不依赖 :feature:*
:feature:*  只依赖 :core:*
:native:*   叶子模块，产出 .so
:app        聚合一切
```

| 模块 | 职责 |
|---|---|
| `:app` | 集成层 + 主 Shell（MainActivity、MainViewModel、VSCode UI） |
| `:core:design` | VSCode 主题、配色、尺寸常量 |
| `:core:resource` | 资源与句柄管理 |
| `:core:fs` | 文件系统抽象（工作区/项目） |
| `:core:config` | 配置模型 |
| `:core:buffer` | 文本缓冲区（piece table） |
| `:core:editor` | 编辑器状态、撤销、渲染 |
| `:core:term` | PTY/VT、终端会话 |
| `:core:distro` | proot、rootfs 下载、工具链目录、apt |
| `:core:syntax` | 语法高亮引擎（grammar.json 驱动） |
| `:core:extapi` | 插件宿主 API 契约 |
| `:core:extengine` | `.suicj` 解包、校验、Rhino JS 执行 |
| `:feature:explorer` | 资源管理器 |
| `:feature:editorpane` | 编辑器标签/分组 |
| `:feature:terminalpane` | 终端面板 |
| `:feature:marketplace` | 插件市场（官方下载 + 第三方导入） |
| `:feature:onboarding` | 图形化安装向导 |
| `:feature:settings` | 设置 |
| `:native:proot` | proot JNI 桥（arm64-v8a） |
| `:native:pty` | PTY JNI 桥 |

## 5. 运行时不变量

- **无 host root**：隔离完全在 proot 用户空间（fake root `-0`）。禁止 su/libsu/Shizuku。
- **官方源**：Ubuntu rootfs 与 apt 工具链均来自官方源，安装向导中标注。
- **仅 arm64-v8a**：面向安卓平板，minSdk 33（Android 13+）。
- **插件白名单**：插件只能访问 ctx 暴露的 API，无法任意执行原生代码。

## 6. 构建

```bash
# 环境：JDK 21 / Android SDK platform 36 / NDK 27 / CMake 3.31
./gradlew :app:assembleDebug
# → app/build/outputs/apk/debug/app-debug.apk
```

二进制 `.suicj` 插件包由 `scripts/build-plugin.sh` 从 `plugins/` 源码构建，产物在 `release/`。

## 7. 已知限制（后续阶段）

> 阶段定位说明（2026-11-18 修订）：阶段5 已由「Electron 桌面壳」修订为「安卓 proot 运行时与真实环境安装对接」——随 v0.2.0 方向修正，Electron/Web 原型（`legacy-web-prototype/`）已弃用，真实安装执行载体为本 APK 内的 proot PTY（`:core:distro` + `:native:proot` / `:native:pty`）。

- 编辑器为 Compose 文本域 + 语法着色；v0.3.10～v0.3.51 期间已累计落地撤销树、minimap（点击跳转 / 拖拽连续滑动）、多光标（批量编辑 / 逐个选择 / 全选匹配）、逐光标 caret 定位与多段选区高亮、查找 / 替换 / 正则 / 选区内查找、括号匹配、代码折叠、符号大纲、自动缩进、转到行、行操作、大小写转换、缩进指南线、按词移动 / 删除、自动配对、缩进选区 / 块注释、缩进转换 / 行排序、行尾符切换、空白清理、扩选 / 缩选 / 行选、合并行、插入新行、光标位置历史导航、字符转置等数十项纯 Kotlin 内核与 `EditorArea` 接线。**完整分类清单、版本对应、内核职责边界与「仍缺 / 后续」项见 [docs/EDITOR_CAPABILITIES.md](EDITOR_CAPABILITIES.md)**（本文件 §7 自此只保留摘要与链接，避免单段持续膨胀）。
- 多光标接线说明（v0.3.13）：`EditorArea` 的多光标操作条把 `MultiCursorModel` 的批量编辑结果经 `MainViewModel.updateContent` 回写，因此撤销树快照、补全刷新、minimap 重算均自动同步，无需额外接线。v0.3.15 逐光标 caret 定位复用同一份 `MultiCursorModel.cursors()`，v0.3.17 多段选区高亮复用主光标 token，均仅按 `cursorTick` 重组，编辑语义不变。
- 安装向导（v0.2.5 起）为**真实执行**：由 `InstallerController` 编排（下载→解压→更新源→装工具链），argv 经 `ProotManager.buildCommand` 产生。v0.3.11 起执行后端经 `:core:term` 的 `CommandExecutor` 契约注入：默认 `ProcessRunner`（ProcessBuilder，保持 feature 层零 native 依赖、可独立单测），app 层注入 `PtyCommandExecutor` 后向导与终端共享同一 `PtySessionController` 会话内核（native 优先 + 进程降级 + fail-closed + 幂等 close），逐行回传日志并支持取消。真实 proot arm64 二进制随包仍属阶段5 余项。
- 补全（v0.3.1 起）为 `CompletionEngine` **智能模糊补全**：三级打分（精确 > 前缀 > 子序列 fuzzy）、候选类型加权、动态文档词提取、光标 token 区间计算，替代原 `startsWith` 纯前缀过滤；仍未接入 LSP（P2 余项）。
- native 层（v0.2.7 起）：`:native:proot` 已实现真实 ELF64 arm64 头校验（注入二进制随包自检）；二者保持叶子模块定位。`:native:pty`（v0.3.6 起）**已实现完整 forkpty 会话链**（8 个 JNI 方法：available/open/write/read/resize/isAlive/wait/close），v0.3.7 进一步以 `PtySessionController` 封装为 fail-closed 会话编排内核（native 优先 + 进程降级 + 统一句柄 + 幂等 close），v0.3.8 由 app 层 `TerminalCommandExecutor` 接入终端命令执行（`MainViewModel.execTerminalCommand` 不再为模拟响应）。**仍未完成**：真实 proot arm64 二进制随包集成（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机验证，阶段5），会话内核到向导的统一复用已于 v0.3.11 完成（`CommandExecutor` 契约 + `PtyCommandExecutor` 适配，终端与向导共享 `PtySessionController`）。

- LSP / DAP 语义能力边界与优先级（v0.3.55 口径）：`:core:editor` 已落地的数十项纯 Kotlin 词法 / 行级内核（完整清单见 [EDITOR_CAPABILITIES.md](EDITOR_CAPABILITIES.md)）是编辑器的确定性本地基线，UTF-16 code unit、CRLF / LF / CR 混排、越界夹紧与失败安全幂等口径已固化；LSP（语义补全 / 跳转 / 重构 / 诊断）与 DAP（调试）尚未接入，属后续专项。立项后须以独立模块接入，既有词法内核继续承担无语言服务器场景下的全部本地编辑行为，LSP / DAP 只做语义增强且必须可降级，**不得重写或替换既有内核**（查找 / 替换 / 正则、括号匹配、折叠 / 大纲、多光标、行操作、扩选 / 缩选 / 行选、光标历史、字符转置等保持可用）；优先级为阶段5 真实 arm64 proot 运行时 > 阶段4 安装向导真实执行 > BasicTextField 原生多段选区 / 视图级行折叠 > LSP / DAP。立项前同步更新本 §7 与能力清单，避免重复实现。

