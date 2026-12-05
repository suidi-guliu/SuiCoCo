# 参与贡献 suicoco

欢迎为 suicoco 贡献代码、文档或插件。本项目是面向**安卓平板**的类 VSCode 编辑器 / IDE，原生 Kotlin + Jetpack Compose APK（minSdk 33 / 仅 arm64-v8a），**不是** Electron / Web 桌面程序。

## 三条不变量（不可协商）

- **无 host root**：所有隔离在 proot 用户空间完成。
- **apt 官方源**：系统与语言环境只从官方源安装。
- **仅 arm64-v8a**：不引入其他 ABI。

## 权威来源与沟通

- 仓库：<https://github.com/suidi-guliu/SuiCoCo>（`main` 分支为权威来源，本地副本仅作修改 / 测试）。
- 版本与决策：[RELEASE.md](RELEASE.md) 记录每次功能迭代与里程碑；版本标记口径见 [README.md](README.md)「版本标记口径」。
- 讨论与巡检：项目讨论区中「@主对话代理」的每日巡检日报及其回复。

## 开发环境与构建

- JDK 21 / Android SDK platform 36 / CMake 3.31（NDK 27 仅 native 层需要）。
- 构建：`./gradlew :app:assembleDebug`。
- 沙箱无 SDK 时，以 GitHub Actions 的 `Build suicoco` 与 `build-plugins` 双 job 结果为验收依据。

## 代码规范

- 多模块：`app` / `core:*` / `feature:*` / `native:*`。`:core:*` 不依赖 `:feature:*`；`:feature:*` 只依赖 `:core:*`；`:native:*` 是叶子模块；`:app` 聚合一切。
- 编辑器内核优先写成**纯 Kotlin 标准库**（零 Android / Compose / 三方依赖），便于离线单测；UI 接线集中在 `app/.../ui/editor/EditorArea.kt`。
- 文本偏移按 UTF-16 code unit 计（与 Compose `TextRange` 一致）；CRLF / LF / 孤立 CR 混排安全；越界夹紧、失败安全幂等；设置输入容量上限。
- 新增内核须同步 [RELEASE.md](RELEASE.md) 条目与 [docs/EDITOR_CAPABILITIES.md](docs/EDITOR_CAPABILITIES.md) 分类索引，并说明与既有内核的职责边界。

## 插件

- 唯一格式 `.suicj` = zip 容器 + `manifest.json` + `main.js`（Rhino JS），**不兼容其他格式**。
- 打包：`bash scripts/build-plugin.sh plugins/<name>/`；校验：`bash scripts/verify-plugin.sh`。
- 规范见 [docs/PLUGIN_SPEC.md](docs/PLUGIN_SPEC.md)。导入必须 fail-closed（manifest、engines 兼容性、目录穿越防护）。

## 提交与 PR

1. 从 `main` 切分支，一个分支一个主题。
2. 提交信息使用 `feat(...)` / `fix(...)` / `docs(...)` / `chore(...)` 前缀。
3. 推送前跑插件校验；涉及 `core` 内核的改动补齐单测断言。
4. PR 描述写清：动机、改动文件、验证结果、未闭环项；CI 双 job 全绿后再合并。
5. docs-only 改动命中 `paths-ignore` 不会触发完整编译，请在描述中说明。

## CI 并发口径（避免重复建议）

三条 workflow 的 `concurrency` 已定稿，**不要再为「补齐并发组」或「统一 cancel 策略」提交重复改动**：

| 工作流 | 分组 | `cancel-in-progress` | 理由 |
|---|---|---|---|
| `build.yml` | `build-${{ github.ref }}` | `false` | 串行化保护 APK 产物提交，中断会丢产物 |
| `build-plugins.yml` | `build-plugins-${{ github.ref }}` | `false` | 同上，保护 `.suicj` 产物提交 |
| `docs-check.yml` | `docs-check-${{ github.ref }}` | `true` | 只做插件校验与文档链接检查、不产生产物；新提交取代旧 run 才能消除冗余噪音 |

三个分组名彼此独立，互不取消。日常巡检若发现「某工作流缺 concurrency」或「三者 `cancel-in-progress` 不一致」，先回读本表与 [RELEASE.md](RELEASE.md) 的 v0.3.33 / v0.3.60 条目，确认是否属于已刻意定稿的口径，避免重复投入。

## 长期阻塞项（欢迎方案，避免重复投入）

以下事项已登记为公开 issue，请先到对应 issue 认领 / 讨论，避免重复投入：

- [#1 真实 arm64 `libproot.so` 随包与真机端到端验收](https://github.com/suidi-guliu/SuiCoCo/issues/1)：NDK 27 交叉编译 + SHA256 / RUNPATH + arm64 真机端到端验收。
- [#2 BasicTextField 原生多段选区与视图级行折叠](https://github.com/suidi-guliu/SuiCoCo/issues/2)：逐光标选区渲染、渲染层折叠。
- [#3 LSP / DAP 语义能力接入](https://github.com/suidi-guliu/SuiCoCo/issues/3)：语义跳转、补全、诊断与断点调试。

编辑器内核的既有能力边界见 [docs/EDITOR_CAPABILITIES.md](docs/EDITOR_CAPABILITIES.md)；「移动行 Move Line Up / Down」已由 `LineOperationsModel` 覆盖且 Alt+↑/↓ 已占用，勿重复新增内核。
