# suicoco 版本记录

> **版本标记惯例（2026-11-22 明确，止住每轮重复提示）**：仅**对外发布里程碑**建 Git tag / GitHub Release（当前最新 **v0.4.1**，附 4 个 `.suicj` + APK 产物）；功能迭代 v0.2.5～v0.3.x 的纯源码/文档小版本只记入本文件、随 `main` 提交推进，不逐个建标。此为既有惯例的书面确认，非遗漏；如需改为逐版建标再单独立项。

## v0.4.1 — 里程碑：随包最新编辑器内核 + Android 版本标识对齐（对外发布版）

> 响应 2026-12-04 18:00 巡检日报（留言 `msg_cb23db0159844d0699413fd9aedc17f7`）P1。进入时线上 HEAD `d420e19`（v0.3.57）已用文档说明 v0.4.0 APK 不含 v0.3.51+ 能力，但下载用户仍拿不到该能力；本版不再只做边界说明，而是由在线 CI 重新构建 APK 并建立 Git tag / GitHub Release，把 `main` 的最新源码能力随包交付。保持三条不变量：**无 host root / apt 官方源 / 仅 arm64-v8a**。

- **基线源码与 CI**：功能源码基线 `f628a3e087564`（v0.4.1 版本标识 + libproot.so 校验工具链），产物提交 `fd5bd87` 仅回写 `.suicj`/清单，不改变 APK 源码。`Build suicoco` run `47372451257`（completed / **success**）、`build-plugins` run `47372451130`（**success**）、`Docs check` run `47372451162`（**success**）。本地无 JDK21 / Android SDK，Gradle 仍 `SDK location not found`，APK 以在线 CI 产物为准。
- **APK 产物**：`suicoco-debug-apk` 压缩产物 **16,732,212 字节**，解压 `app-debug.apk` **61,425,718 字节**，SHA256 `4b574d44bed98b725c89f481ca04a1bb21bb1dbba792fe4f3cdb4e33228c1776`。`app/build.gradle.kts` 由 `versionCode = 1 / versionName = "0.1.0"` 调整为 **`versionCode = 2 / versionName = "0.4.1"`**，Android 包管理器可将本版识别为 v0.4.0 的升级而非同版本覆盖。
- **能力跨度**：相较 v0.4.0（基线 `3707323` / v0.3.50），本版 APK 包含 v0.3.51 字符转置 Transpose Characters，以及其后 v0.3.52～v0.3.57 的 `main` 源码终态；完整分类清单与职责边界见 [docs/EDITOR_CAPABILITIES.md](docs/EDITOR_CAPABILITIES.md)。本版不改变编辑器内核边界，LSP / DAP、BasicTextField 原生多段选区、视图级行折叠仍未接入。
- **P0 进展（issue #1 部分闭环）**：新增 `scripts/verify-proot-elf.sh`，自动校验 ELF64 / 小端 / `ET_DYN` / `EM_AARCH64`、SHA256、`RUNPATH`/`RPATH`（仅允许 `$ORIGIN`）与 `NEEDED`（禁 glibc/host-root/root 栈依赖）；`.github/workflows/build.yml` 在 `release/libproot.so` 存在时强制运行，当前仓库尚无真实二进制故条件跳过。`docs/INSTALLER_DESIGN.md` §5.1 补齐验收清单。**真实 proot 二进制与 arm64 真机端到端仍阻塞**，本版不伪造随包 .so。
- **插件产物**：hello / c-cpp / java / python 四个官方 `.suicj` 随 Release 发布，`bash scripts/verify-plugin.sh` 全部通过；`.suicj` 仍是唯一插件格式，导入 fail-closed 校验与清单 SHA256 自洽口径不变。
- **未闭环（长期项，里程碑不改变其状态）**：真实 arm64 `libproot.so` 随包（NDK 27 交叉编译 + 真机验收，issue #1）、BasicTextField 原生多段选区与视图级行折叠（issue #2）、LSP / DAP 语义能力（issue #3）。

## v0.4.0 — 里程碑：v0.3.5～v0.3.50 功能迭代收束（对外发布版）

> 自 v0.3.4（2026-11-20）以来累计 46 次功能迭代（v0.3.5～v0.3.50），本版以源码终态 `3707323aacfc` 为里程碑基线，在 CI 双 job 全绿后建立 Git tag / GitHub Release，附 APK 与 4 个官方 `.suicj` 产物，供用户直接下载安装。保持三条不变量：**无 host root / apt 官方源 / 仅 arm64-v8a**。按 README「版本标记口径」，里程碑之外的功能迭代仍只记入本文件、不逐个建标。

- **基线源码与 CI**：源码终态 `3707323aacfc`（v0.3.50 光标位置历史导航）；`Build suicoco` run `46861650485`（completed / **success**，attempt 1 漏加 import、attempt 2 遇 Maven Central 429，rerun 后全绿）、`build-plugins` run `46861650592`（**success**）。产物 `suicoco-debug-apk` 压缩产物 **16,727,894 字节**（解压后 APK **61,412,666 字节**，SHA256 `759063edef2da54f80612b6f8ec035d85389a961f0683bbdd6d59e0e47a5d851`）、`suicj-plugins` **8,062 字节**。
- **能力跨度**：撤销树、minimap（点击跳转 / 拖拽连续滑动）、多光标（批量编辑 / 逐个选择上/下一个匹配 / 全选匹配）、逐光标 caret 定位与多段选区高亮、文件内查找 / 替换 / 正则 / 选区内查找、括号匹配、代码折叠、符号大纲、自动缩进、转到行、行操作、大小写转换、缩进指南线、按词移动 / 删除、自动配对括号引号、多行缩进 / 块注释、缩进转换 / 行排序、行尾符切换、空白清理、智能扩选 / 缩选 / 行选、合并行、插入新行、光标位置历史导航。完整分类清单、版本对应与各内核边界见 [docs/EDITOR_CAPABILITIES.md](docs/EDITOR_CAPABILITIES.md)。
- **插件产物**：hello / c-cpp / java / python 四个官方 `.suicj`，`bash scripts/verify-plugin.sh` 全通过；`.suicj` 仍是唯一插件格式，导入 fail-closed 校验与清单 SHA256 自洽口径不变。
- **未闭环（长期项，里程碑不改变其状态）**：真实 arm64 `libproot.so` 随包（NDK 27 交叉编译 + SHA256/RUNPATH + arm64 真机端到端验收）、BasicTextField 原生多段选区、视图级行折叠、LSP / DAP 语义能力、阶段 4/5/6 todo 无 assignee（非仓库文件）。
- **APK 产物基线边界（v0.3.57 补充）**：本版 APK 基于 v0.3.50 源码终态 `3707323aacfc`，**不含**此后合入 `main` 的 v0.3.51～v0.3.56 编辑器内核改进（字符转置 Transpose、光标位置历史导航等）。`main` 分支已包含这些能力，可从源码构建获得；如需随包交付，待具备新 APK 构建与真机验收条件后再发布新里程碑（如 v0.4.1）。详见 [docs/EDITOR_CAPABILITIES.md](docs/EDITOR_CAPABILITIES.md) 版本对应。**该边界已由 v0.4.1 关闭**：v0.4.1 重新构建 APK，随包交付 v0.3.51+ 源码能力。

## v0.3.61 — CI 并发口径写入贡献指南（docs-only）

> 响应 2026-12-05 18:00 巡检日报（留言 `msg_f55c95e240f14cca9d41a27618c57ccb`）P1。该日报基于旧 HEAD `7db98937` 写成，其唯一可落地的 P1「`docs-check.yml` 补 concurrency 分组」已在日报发布前 1 分钟由 v0.3.60（HEAD `4e90a6c`）落地，且实现刻意采用 `cancel-in-progress: true`（非日报建议的 `false`）：docs-check 不产生产物，取消旧 run 才能真正消除重复噪音；日报 P0 真实 arm64 `libproot.so` + 真机端到端仍需 NDK 27 与 arm64 平板（issue #1），维持阻塞；P2 幂等跳过。本轮不重复改任何 workflow，改为把三条 workflow 的并发口径固化到 `CONTRIBUTING.md`，防止后续巡检提出相反建议。保持三条不变量（无 host root / apt 官方源 / 仅 arm64-v8a）；docs-only，按惯例不建 tag / release。

- **docs-only 落地｜CI 并发口径表**：`CONTRIBUTING.md` 新增「CI 并发口径（避免重复建议）」小节，明确 `build.yml` / `build-plugins.yml` 用 `cancel-in-progress: false` 串行化以保护 APK / `.suicj` 产物提交，`docs-check.yml` 用 `cancel-in-progress: true` 取消旧 run 消除冗余；三组分组名独立、互不取消。巡检若发现「缺 concurrency」或「cancel 策略不一致」，先回读该表与 v0.3.33 / v0.3.60 条目确认是否已定稿。
- **验证**：`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过；本地无 JDK21 / Android SDK，Gradle 仍 `SDK location not found`，构建健康以在线 CI 为准（v0.3.60 后 `Docs check` run `47507440511` 与 `Build suicoco` run `47507415243` 均 success）。
- **未闭环**：真实 arm64 `libproot.so` 随包 + 真机端到端（issue #1）、issue #2（原生多段选区 / 行折叠）与 #3（LSP / DAP）长期专项；`PROOT_EXPECTED_SHA256` 保持未登记态，待真实二进制落地后填入。
- **幂等说明**：v0.3.52～v0.3.60 已落地项（含 docs-check 并发组、runner 固定、checkout@v5、`package-proot.sh`、`verify-proot-elf.sh`、SHA256 自洽比对等）本轮均未重复修改，也未改动任何 workflow 文件。

## v0.3.60 — Docs check 并发组收敛（docs/CI-only）

> 响应 2026-12-05 12:00 巡检日报（留言 `msg_72df380327054c7bb9b3173f1a6b82a9`）P1。进入时在线 HEAD `7db989370d`：日报 P1 涉及的 `build.yml` / `build-plugins.yml` 并发组早在 v0.3.33 已落地并采用 `cancel-in-progress: false` 串行化以保护 APK / `.suicj` 产物提交，本轮不把它们改回 `true`（避免产物提交被中断）；P2「SHA256 自洽校验接入 CI」已由 v0.3.59 落地，幂等跳过。P0 真实 arm64 `libproot.so` + 真机端到端仍需 NDK 27 与 arm64 平板（issue #1），维持阻塞。保持三条不变量（无 host root / apt 官方源 / 仅 arm64-v8a）；docs/CI-only，按惯例不建 tag / release。

- **P1 落地｜Docs check 并发组**：`.github/workflows/docs-check.yml` 新增 `concurrency: { group: docs-check-${{ github.ref }}, cancel-in-progress: true }`。该工作流只跑插件校验与文档链接检查、不产出 APK / 插件二进制，连续文档提交时由新 run 显式取代旧 run，消除 `Docs check` 冗余排队与结果歧义；分组名与 `build-${ref}` / `build-plugins-${ref}` 独立，互不取消，后两者的串行化口径保持不变。
- **验证**：`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过；工作流 YAML 解析通过，`concurrency` 位于 `on:` 与 `jobs:` 之间、缩进与相邻 workflow 对齐。本地无 JDK21 / Android SDK，Gradle 仍 `SDK location not found`，构建健康以在线 CI 为准。
- **未闭环**：真实 arm64 `libproot.so` 随包 + 真机端到端（issue #1）、issue #2（原生多段选区 / 行折叠）与 #3（LSP / DAP）长期专项；`PROOT_EXPECTED_SHA256` 保持未登记态，待真实二进制落地后填入。
- **幂等说明**：v0.4.1 里程碑与 v0.3.52～v0.3.59 已落地项（build/build-plugins 并发组、runner 固定、checkout@v5、package-proot.sh、verify-proot-elf.sh、SHA256 自洽比对等）均未重复修改。

## v0.3.59 — libproot.so 期望 SHA256 自洽校验接入 CI（docs/CI-only）

> 响应 2026-12-05 06:11 巡检日报（留言 `msg_11e5225241684dd59d8c2598bbd6c3bf`）P2。该日报基于旧 HEAD `5c5aa0c` 写成，其 P1「docs-check runner 固定」与 P0 可自动化部分（打包脚本）已由上一轮 v0.3.58（HEAD `da8d3cd`）落地，本轮幂等跳过；P0 真实 arm64 `libproot.so` + 真机端到端仍需 NDK 27 与 arm64 平板（issue #1），维持阻塞。本轮补齐 issue #1 待办第 2 项「把 SHA256 自洽校验接入 CI」。保持三条不变量（无 host root / apt 官方源 / 仅 arm64-v8a）；docs/CI-only，按惯例不建 tag / release。

- **P2 落地｜发布清单 SHA256 自洽校验**：`.github/workflows/build.yml` 的「校验随包 arm64 libproot.so」步骤不再只做静态 ELF 校验，而是先从本文件读取首个合法的 `PROOT_EXPECTED_SHA256:` 登记行（64 位小写 hex）作为期望值，传入 `scripts/verify-proot-elf.sh <so> <期望SHA256>` 逐字节比对；同一期望值注入 `SUICOCO_PROOT_SHA256` 供后续 `scripts/package-proot.sh` 复用，使校验与打包共用同一基准、避免中途漂移。登记值为空或格式非法时立即 fail-closed，防止「有 `.so` 却无登记基准」时静默放行；无真实二进制时步骤仍条件跳过，不伪造产物。
- **发布清单登记位**：真实 arm64 `libproot.so` 由 NDK 27 交叉编译产出后，须把下方占位替换为产物实际 64 位小写 SHA256，CI 即自动完成自洽比对；CI 取本文件首个合法登记行，故新版本追加登记时应置顶。当前保持未登记态，与 issue #1 fail-closed 口径一致：

```text
PROOT_EXPECTED_SHA256: PENDING_REPLACE_WITH_REAL_BINARY_SHA256
```

- **验证**：`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过；提取逻辑以三类输入自测（未登记 / 非法格式 → 空期望并 fail-closed；合法 64 hex → 正确传入校验脚本），`bash -n` 语法通过；workflow YAML 解析通过。本地无 JDK21 / Android SDK，Gradle 仍 `SDK location not found`，构建健康以在线 CI 为准。
- **未闭环**：真实 arm64 `libproot.so` 随包 + 真机端到端（issue #1）、issue #2（原生多段选区 / 行折叠）与 #3（LSP / DAP）长期专项。
- **幂等说明**：v0.4.1 里程碑与 v0.3.52～v0.3.58 已落地项（docs-check runner 固定、package-proot.sh 打包脚本、verify-proot-elf.sh 静态校验、checkout@v5、build-plugins 并发防御等）均未重复修改。

## v0.3.58 — docs-check runner 固定 + libproot.so 打包脚本（docs/CI-only）

> 响应 2026-12-04 23:59 巡检日报（留言 `msg_d77a6a97b7a54ee792ac168074c5cecf`）P2 / P0。进入时在线 HEAD `5c5aa0c`（v0.4.1 里程碑已发布，日报 P1 已闭环，本轮幂等跳过）。P0 真实 arm64 `libproot.so` 与真机端到端仍需 NDK 27 + arm64 平板（issue #1），维持阻塞；本轮补齐其可自动化的「打包 + SHA256 登记」环节。保持三条不变量（无 host root / apt 官方源 / 仅 arm64-v8a）；docs/CI-only，按惯例不建 tag / release。

- **P2 落地｜docs-check runner 固定**：`.github/workflows/docs-check.yml` 的 `runs-on` 由 `ubuntu-latest` 固定为 `ubuntu-24.04`，与 `build.yml` / `build-plugins.yml` 对齐，避免 runner 漂移导致 Node 弃用警告复现（沿用 v0.2.6「runner 固定」口径）。
- **P0 进展｜libproot.so 打包自动化**：新增 `scripts/package-proot.sh`，在 `release/libproot.so` 存在时先复跑 `scripts/verify-proot-elf.sh` 的 ELF64 / AArch64 / SHA256 / RUNPATH / NEEDED 静态校验，再复制到 `app/src/main/jniLibs/arm64-v8a/libproot.so`（`ProotManager` 在 `SUICOCO_PROOT` 未注入时的 `nativeLibraryDir` 回退路径）并写入 `release/libproot.sha256`；`.github/workflows/build.yml` 在校验步骤后追加打包步骤，二进制不存在时条件跳过、不伪造产物。`docs/INSTALLER_DESIGN.md` §5.1 补齐打包与清单口径。
- **验证**：`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过；新打包脚本以缺失源路径做 fail-closed 自测（exit 1 并明确提示 NDK 27 / issue #1），三份 workflow 的 YAML 解析通过。本地无 JDK21 / Android SDK，Gradle 仍 `SDK location not found`，构建健康以在线 CI 为准。
- **未闭环**：真实 arm64 `libproot.so` 随包 + 真机端到端（issue #1）、issue #2（原生多段选区 / 行折叠）与 #3（LSP / DAP）长期专项。
- **幂等说明**：v0.3.52～v0.3.57 已落地项与 v0.4.1 里程碑均未重复修改。

## v0.3.57 — build-plugins 并发推送防御 + docs-check 升级 checkout@v5（docs/CI-only）

> 响应 2026-12-04 12:00 巡检日报（留言 `msg_1dbf29ba9ba24f4cb82c2a434645be6d`）P1 / P2 / P3。进入时在线核对 `main` HEAD `87a2978144`（v0.3.56 + 产物提交已上线，最新里程碑仍 v0.4.0）。P1 失败 run `47264041335` 经日志核实：首跑因与主会话并发推送 `git push` 非快进（non-fast-forward）失败，插件校验本身全绿，rerun 后已 success（`777eaa6..87a2978`）；日报建议的防御性改动此前未落地，本轮补齐。P0「阶段5 真实 arm64 `libproot.so` 随包 + 真机端到端」需 NDK 27 / SHA256 / RUNPATH / arm64 平板，沙箱无 SDK / NDK / 真机，维持阻塞（issue #1）。保持三条不变量（无 host root / apt 官方源 / 仅 arm64-v8a）；docs/CI-only，按惯例不建 tag / release。

- **P1 落地｜build-plugins 并发推送防御**：`.github/workflows/build-plugins.yml` 的 `paths-ignore` 增加 `.github/workflows/**`，CI/文档改动不再触发无意义的插件重打包；产物提交步骤改为 `git pull --rebase origin main` 后再 push，并以 `git log @{u}..HEAD` 判空——若并发 job 已并入相同产物则安全跳过重复 push，避免 non-fast-forward；`actions/checkout@v5` 增加 `fetch-depth: 0`，保证 rebase 具备完整祖先链。
- **P3 落地｜消除 Node 20 弃用警告**：`.github/workflows/docs-check.yml` 的 `actions/checkout@v4` 升级为 `actions/checkout@v5`，消除 Docs check 的 Node 20 deprecated 警告。
- **P2 落地｜版本边界说明**：在 v0.4.0 里程碑条目补充「APK 产物基线边界」，明确该 APK 不含 v0.3.51～v0.3.56 的 `main` 源码改进，避免用户误以为对外 APK 已含全部 `main` 能力；本轮评估后不新建里程碑（无新 APK 构建 / 真机验收条件），以文档口径明确边界。
- **验证**：`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过（插件未改动）；两处 workflow YAML 在本地做语法与缩进检查通过。本地无 JDK21 / Android SDK，Gradle 仍 `SDK location not found`；docs/CI-only 命中 `paths-ignore`，构建健康以在线 CI 源码终态双 job success 为准。
- **未闭环**：真实 arm64 `libproot.so` 随包 + 真机端到端验收（issue #1）、BasicTextField 原生多段选区与视图级行折叠（issue #2）、LSP / DAP 语义能力接入（issue #3）；阶段5 todo 已标 paused，待具备 NDK 27 + arm64 平板的专门环境再恢复。

## v0.3.56 — docs-check 链接校验覆盖 docs/ 子目录（docs-only）

> 响应 2026-12-04 06:06 巡检日报（留言 `msg_f1bb1fb04a274f27b5452f9723cb288d`）P1 / P2。进入时在线核对 `main` HEAD `ae0a7a84b962`（v0.3.55 docs-only 已上线，最新里程碑仍 v0.4.0），本地 `RELEASE.md` 与在线 SHA256 逐字节一致，docs-only 安全可改。P0「阶段5 真实 arm64 `libproot.so` 随包 + 真机端到端验收」需 NDK 27 交叉编译 / SHA256 / RUNPATH / arm64 真机，沙箱无 SDK / NDK / 真机，维持阻塞（issue #1）；本轮落地 P1（docs-check 链接校验扩至 `docs/` 子目录）与 P2 剩余治理（阶段5 todo 转 paused），递增小版本至 **v0.3.56**。保持三条不变量（无 host root / apt 官方源 / 仅 arm64-v8a）；docs-only 与项目治理，按惯例不建 tag / release。

- **P1 落地｜docs/ 相对链接纳入 CI 防御**：`.github/workflows/docs-check.yml` 链接检查的 `roots` 由 `["README.md", "CONTRIBUTING.md"]` 扩为 `["README.md", "CONTRIBUTING.md"] + sorted(glob.glob("docs/*.md"))`（新增 `import glob`），覆盖 `ARCHITECTURE.md` / `EDITOR_CAPABILITIES.md` / `INSTALLER_DESIGN.md` / `PLUGIN_SPEC.md` 四份文档的相互相对链接；步骤名与通过文案同步改为 `... / docs`。v0.3.55 刚做段落归位、文档处于活跃编辑期，补齐后 docs-only 提交也能拦截断链，修复 `build.yml` `paths-ignore` 下 docs/ 子目录链接无 CI 校验的缺口。
- **P2 落地｜todo 状态治理**：核对项目 6 个 todo——阶段1/2/3 已 done，阶段4/5/6 的 assignee 已于上轮补齐为所有者（本轮幂等不再重复指派）；阶段5（`rB3nYu`）为依赖 NDK 交叉编译与 arm64 真机的长期阻塞项，按真实进度由 running 调整为 paused 并注明阻塞原因，阶段4/6 保持 running（安装链路已通、随包二进制未闭环 / 插件市场闭环已落地）。
- **验证**：`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过（插件未改动）；扩展后的链接检查逻辑在本地对 6 个 roots（README / CONTRIBUTING + 4 份 docs）预跑 0 断链，通过文案已更新。本地无 JDK21 / Android SDK，Gradle 仍 `SDK location not found`；docs-only 命中 `paths-ignore`，构建健康以在线 CI 源码终态双 job success 为准。
- **未闭环**：真实 arm64 `libproot.so` 随包 + 真机端到端验收（issue #1）、BasicTextField 原生多段选区与视图级行折叠（issue #2）、LSP / DAP 语义能力接入（issue #3）；阶段5 todo 已标 paused，待具备 NDK 27 + arm64 平板的专门环境再恢复。

## v0.3.55 — 文档段落归位 + LSP / DAP 边界口径（docs-only）

> 响应 2026-12-04 00:03 巡检日报（留言 `msg_07cb0cfe145a4832a71f01d77e7bddef`）P1 / P3。进入时在线核对 `main` HEAD `5f395c1db25d`（最新小版本 v0.3.54 已上线，里程碑仍 v0.4.0）。P0「阶段5 真实 arm64 `libproot.so` 随包 + 真机端到端验收」需 NDK 27 交叉编译 / SHA256 / RUNPATH / arm64 真机，沙箱无 SDK / NDK / 真机，维持阻塞（已登记 issue #1）；P2 为项目 todo 治理、非仓库文件，本轮明确由所有者承担。本版落地 P1（文档段落错位修正）与 P3（LSP / DAP 边界与优先级口径），递增小版本至 **v0.3.55**。保持三条不变量（无 host root / apt 官方源 / 仅 arm64-v8a）；docs-only，按惯例不建 tag / release。

- **P1 落地｜能力清单段落归位**：`docs/EDITOR_CAPABILITIES.md` 中 v0.3.45 条目的收尾句「不改文本、不动撤销树，折叠/……既有行为不变）」原错落在 v0.3.46 标题之下，导致 v0.3.45 语义未闭合、v0.3.46 开头错位；本版把该收尾句移回 v0.3.45 段落末尾并闭合括号，v0.3.46 段落改以「v0.3.46 起新增」开头，两段原文逐字保留、仅调整归属。
- **P3 落地｜LSP / DAP 边界与优先级**：在 `docs/ARCHITECTURE.md` §7 与 `docs/EDITOR_CAPABILITIES.md`「全局说明」写明——`:core:editor` 既有纯 Kotlin 词法 / 行级内核是确定性本地基线（UTF-16、CRLF / LF / CR、越界夹紧、失败安全幂等），LSP（语义补全 / 跳转 / 重构 / 诊断）与 DAP（调试）属后续专项，须独立模块接入且可降级，不得重写或替换既有内核；优先级为阶段5 真实 proot 运行时 > 阶段4 安装向导真实执行 > BasicTextField 原生多段选区 / 视图级行折叠 > LSP / DAP，避免重复实现。
- **验证**：`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过（插件未改动）；修改前本地与在线 `RELEASE.md` / `docs/EDITOR_CAPABILITIES.md` / `docs/ARCHITECTURE.md` 逐字节一致（diff SAME），归位后 v0.3.45 / v0.3.46 两段括号闭合、句子完整。本地无 JDK21 / Android SDK，Gradle 仍 `SDK location not found`；docs-only 命中 `paths-ignore`，构建健康以在线 CI 源码终态双 job success 为准。
- **未闭环**：真实 arm64 `libproot.so` 随包 + 真机端到端验收（issue #1）、BasicTextField 原生多段选区与视图级行折叠（issue #2）、LSP / DAP 语义能力接入（issue #3）；阶段 4/5/6 todo 责任人本轮已明确由所有者承担。

## v0.3.54 — docs-only 轻量验收 + 公开 backlog（docs-only）

> 响应 2026-12-03 18:06 巡检日报（留言 `msg_c013f506c0624f5a8105f9df8eaafd4b`）P1 / P2。进入时在线核对 `main` HEAD `489c67926dc0`（v0.3.53 已上线），该日报 P0「移动行 Move Line Up/Down」经复核属重复：`LineOperationsModel`（v0.3.26）已实现 `MOVE_UP` / `MOVE_DOWN`，`EditorArea.kt` 已接 Alt+↑/↓，且 v0.3.53 已在能力清单固化防重复口径，幂等跳过；P3（todo 责任人）属项目成员管理范畴，成员仅所有者一人，维持现状。本轮落地 P1（docs-only 轻量验收工作流）与 P2（公开 backlog），递增小版本至 **v0.3.54**。保持三条不变量（无 host root / apt 官方源 / 仅 arm64-v8a）；docs-only，按惯例不建 tag/release，里程碑仍 v0.4.0。

- **P1 落地｜docs-only 轻量验收**：新增 `.github/workflows/docs-check.yml`，在 `push` 到 `main` 且变更命中 `*.md` / `**/*.md` / `docs/**` / `RELEASE.md` / `CONTRIBUTING.md` 时触发（另留 `workflow_dispatch` 手动入口），运行 `bash scripts/verify-plugin.sh` + README/CONTRIBUTING 相对链接存在性检查，补上 `build.yml` `paths-ignore` 导致的 docs-only 无 CI 状态空白；同步修订 `.github/workflows/build.yml` 顶部注释指向新流程，完整 APK 编译仍由双 job 负责。
- **P2 落地｜公开协作入口接上 backlog**：新建 GitHub Issues [#1 真实 arm64 libproot.so 随包与真机端到端验收](https://github.com/suidi-guliu/SuiCoCo/issues/1)、[#2 BasicTextField 原生多段选区与视图级行折叠](https://github.com/suidi-guliu/SuiCoCo/issues/2)、[#3 LSP / DAP 语义能力接入](https://github.com/suidi-guliu/SuiCoCo/issues/3)，并在 `CONTRIBUTING.md`「长期阻塞项」加入对应链接与认领引导。
- **幂等说明**：P0「移动行」已在 v0.3.53 判定重复并固化文档口径，本轮不再改动内核与键位；18:06 日报与 12:00 日报重复提出该项，后续巡检按能力清单防重复条目直接跳过。
- **验证**：`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过（插件未改动）；推送前本地与在线 `RELEASE.md` / `CONTRIBUTING.md` / `build.yml` 逐字节一致（diff SAME），无覆盖线上内容风险。新增工作流的链接检查逻辑在本地对 README/CONTRIBUTING 预跑通过。本地无 JDK21/Android SDK，Gradle 仍 `SDK location not found`；构建健康以在线 CI 最近双 job success 为准。
- **未闭环**：真实 arm64 `libproot.so` 随包 + 真机端到端验收（需 NDK 27 交叉编译、SHA256/RUNPATH、arm64 真机）、BasicTextField 原生多段选区、视图级行折叠、LSP / DAP；阶段 4/5/6 todo 无 assignee（非仓库文件，成员仅所有者一人）。

## v0.3.53 — 防重复口径补强（docs-only）

> 响应 2026-12-03 12:00 巡检日报（留言 `msg_561d2441811f459e9584b9d77a335b0d`）P2。进入时在线核对 `main` HEAD `8052e5103aff`（v0.3.52 三项提交已上线：README 插件数量口径校正、贡献指南、RELEASE 记录），该日报 P0（README「5 个」→「4 个」）与 P1（协作治理 / `CONTRIBUTING.md`）均已由上一轮 v0.3.52 落地并在线回读确认，幂等跳过。P2 建议新增 `MoveLineModel`「移动行 Move Line Up/Down」：经核对 `:core:editor` 的 `LineOperationsModel`（v0.3.26）已完整实现 `MOVE_UP` / `MOVE_DOWN`（UTF-16 code unit、CRLF/LF/孤立 CR 混排保持、越界夹紧、超长文本失败安全幂等 + 70 项断言），`EditorArea.kt` 已接 Alt+↑/↓ 与工具栏「↑ 行 / ↓ 行」，并覆盖复制行（Ctrl+D）/ 删除行（Ctrl+Shift+K）；新增 `MoveLineModel` 会造成重复内核与键位冲突，本轮不新增，改为在 `docs/EDITOR_CAPABILITIES.md` 补「防重复核对」提示固化覆盖关系，避免后续巡检反复提议。递增小版本至 **v0.3.53**，保持三条不变量（无 host root / apt 官方源 / 仅 arm64-v8a）；docs-only，按惯例不建 tag/release，里程碑仍为 v0.4.0。

- **P0 / P1（幂等跳过）**：README 数量口径与 `CONTRIBUTING.md` 已在 v0.3.52 上线，本轮不重复修改。
- **P2（复核后不新增内核，改补文档口径）**：`docs/EDITOR_CAPABILITIES.md`「行与文本操作」v0.3.26 条目下新增防重复核对提示，明确移动行已由 `LineOperationsModel` 覆盖、Alt+↑/↓ 已占用，后续巡检直接跳过该建议。
- **验证**：`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过（插件未改动）；修改前本地与在线 `RELEASE.md` / `docs/EDITOR_CAPABILITIES.md` 逐字节一致（diff SAME），无覆盖线上内容风险。本地无 JDK21/Android SDK，Gradle 仍 `SDK location not found`，构建健康以在线 CI v0.3.51 源码终态双 job success 为准；docs-only 命中 `paths-ignore`，不触发新编译。
- **未闭环**：真实 arm64 `libproot.so` 随包 + 真机端到端验收（需 NDK 27 交叉编译、SHA256/RUNPATH、arm64 真机）、BasicTextField 原生多段选区、视图级行折叠、LSP/DAP；阶段 4/5/6 todo 无 assignee（非仓库文件，成员仅所有者一人）。

## v0.3.52 — 文档口径校正 + 贡献指南（docs-only）

> 响应 2026-12-03 05:59 巡检日报（留言 `msg_6b3295eff36745f19b164c6b387ebbd2`）P0 / P2。进入时在线核对 `main` HEAD `991d1c43be2a`（v0.3.51 字符转置已由上一轮落地，`TransposeModel.kt` 在线 200 / 7,011 字节，CI 双 job success）：该日报 P1 已闭环，幂等跳过；P0「README 插件数量口径不一致」与 P2 中属于仓库范畴的「新增 `CONTRIBUTING.md`」本轮处理，递增小版本至 **v0.3.52**。保持三条不变量（无 host root / apt 官方源 / 仅 arm64-v8a）；本版为 docs-only，按惯例不建 tag/release，里程碑仍为 v0.4.0。

- **P0 文档口径校正**：`README.md`「版本标记口径」段落「附 APK + 5 个 `.suicj` 产物」修正为「附 APK + 4 个 `.suicj` 产物」，与同文件「版本标记」段落、本文件 v0.4.0 条目以及 `release/` 实际产物（hello / c-cpp / java / python）一致，消除同一文件内数量自相矛盾。
- **P2 协作治理落地（仓库范畴）**：新增 `CONTRIBUTING.md`，写明三条不变量、仓库 / 文档权威来源、JDK 21 + Android SDK platform 36 环境与构建命令、多模块依赖规则、纯 Kotlin 内核与 UTF-16 / 换行 / 失败安全口径、`.suicj` 唯一格式与打包校验流程、分支 / 提交信息 / PR 与 CI 要求、长期阻塞项边界；`README.md`「文档」章节加入贡献指南链接，建立公开协作入口。阶段 4/5/6 todo 指派属项目成员管理范畴（成员仅所有者一人），维持现状。
- **验证**：`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过（插件未改动）；README 数量口径两处均为 4 个，`CONTRIBUTING.md` 链接可达。docs-only 改动命中 `paths-ignore`，不触发完整编译，构建健康以在线 CI 最近双 job success（v0.3.51 源码终态 run `46981697809` / `46981697920`）为准。
- **未闭环**：真实 arm64 `libproot.so` 随包 + 真机端到端验收（需 NDK 27 交叉编译、SHA256 / RUNPATH，沙箱无 SDK/NDK/真机）；BasicTextField 原生多段选区、视图级行折叠、LSP / DAP；阶段 4/5/6 todo 无 assignee（非仓库文件）。

## v0.3.51 — 字符转置（Transpose Characters）：core:editor 字符换位内核 + 工具栏/Ctrl+T 接线

> 响应 2026-12-02 23:59 巡检日报（留言 `msg_6c39fb7231d54f109678ff184165272c`）P1。进入时在线核对 `main` HEAD `873661006d98`（v0.4.0 里程碑文档口径 + 编辑器能力清单拆分），v0.4.0 tag/release 已存在、`docs/EDITOR_CAPABILITIES.md` 在线 200、P1「字符转置」目标 `TransposeModel.kt` 在线 404 未落地，按幂等落地本建议，递增小版本至 **v0.3.51**，保持三条不变量（无 host root / 官方源 / 仅 arm64）。同日报 P0（发布 v0.4.0）与 P2（§7 拆分）已由上一轮落地并在线确认，本轮不重复；P3（阶段 4/5/6 todo 无 assignee）项目成员仅所有者一人不适用；P4（真实 arm64 `libproot.so` 随包）沙箱无 NDK/SDK/真机，维持阻塞。功能迭代按惯例不建 tag/release，里程碑仍为 v0.4.0。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/TransposeModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：VSCode「Transpose Characters」（Ctrl+T）同款——折叠光标交换光标两侧相邻字符、光标落在被交换两字符之后（连续转置可把字符逐格右移），光标在行首/文首交换右侧两字符、行末/文末交换左侧两字符；有选区则按 Unicode code point 反转选区内字符顺序，选区边界对齐代理对。偏移按 UTF-16 code unit 计（与 Compose TextRange / BasicTextField selection 一致），「字符」按 code point 处理，中文/emoji 代理对不被拆开；换行符 CRLF / LF / 孤立 CR 视为不可分割的行边界、不跨越交换，越界夹紧 `[0,text.length]`、反向选区规范化、空文本/单字符/超 200 万字符失败安全幂等（返回 null，调用方不改文本）；只产出 `Result(text,start,end,caret)`，零 Android/Compose/三方依赖，core 不依赖 feature 的约束不变。独立编译运行 **45 项断言全通过**（两侧交换、文首/文末、连续往返、emoji 代理对两侧/中间偏移、中文 BMP、选区反转与往返、选区边界对齐代理对、CRLF/LF/孤立 CR 不跨行、越界夹紧、确定性等）。
- **接线 `app/.../ui/editor/EditorArea.kt`**：顶层 `remember { TransposeModel() }` + `transposeRequest` 请求通道；工具栏「⇄ 转置」按钮（平板无物理键盘亦可点按）与 `onKeyEvent` 的 **Ctrl+T**（`Key.T` + `!isAltPressed` 守卫，本文件 `Key.T` 此前零占用、键位零冲突）共用 `applyTranspose()`——取当前选区调内核，结果经 `MainViewModel.updateContent` 回写、撤销树整步回退，失败安全时 `result == null` 不改文本；`CodeEditor` 签名与调用新增 `transposeModel` / `transposeRequest` 两参数，词法排除注释/字符串后括号平衡（花 520/520、圆 1368/1368、方 2/2），签名与调用 69 参数逐项一致。
- **文档同步**：`docs/ARCHITECTURE.md` §7 摘要行版本跨度更新至 v0.3.51 并补「字符转置」；`docs/EDITOR_CAPABILITIES.md` 版本跨度/v0.3.51 分类索引与「行与文本操作」条目同步，标注为纯文本字符级换位（非 LSP 语义重构），与 `CaseModel` / `LineOperationsModel` / `WordMovementModel` 职责正交。
- **验证**：`TransposeModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **45 项断言全通过**；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过（插件未改动，口径不变）。本地无 JDK21/Android SDK，Gradle 仍 `SDK location not found`（与历轮一致），编译结果以在线 CI 为准。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.50 — 光标位置历史导航（Navigate Back / Forward）：core:editor 双栈锚点内核 + 工具栏/Ctrl+- 接线

> 响应 2026-12-02 12:00 巡检日报（留言 `msg_658f1104b2a94da8b20cd1c80d548655`）P1。进入时在线核对 `main` 顶部 RELEASE 为 v0.3.49（上一轮插入新行已推送，HEAD 推进至 `6ac0e362b8f6`），`CursorHistoryModel.kt` 在线 404 未落地，按幂等落地本建议，递增小版本至 **v0.3.50**，保持三条不变量（无 host root / 官方源 / 仅 arm64），非里程碑按惯例不建 tag/release。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/CursorHistoryModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：VSCode「Navigate Back / Forward」同款——维护过去/未来双栈 UTF-16 光标锚点；`record(from,to,len)` 在跳转发生时把离开位置压入过去栈并清空未来栈（产生新分支后不可再前进），`back`/`forward` 严格对称地弹出目标并把当前位置压回对侧栈；连续相同锚点去重（连按查找不产生重复位置）、越界偏移夹紧到 `[0,textLength]`、容量上限 100（硬上限 1000、非法配置回退默认）、空栈回退/前进返回 null 失败安全幂等；`Result.changed` 告知 UI 是否真的移动。只存偏移、不改文本、不碰撤销树，零 Android/Compose/三方依赖，core 不依赖 feature 的约束不变。独立编译运行 **68 项断言全通过**（初始态、原地跳转不记录、基础闭环、A→B→C 多级前进回退、新分支清空未来栈、连续锚点去重、越界夹紧、负长度失败安全、容量裁剪、非法容量回退、clear、Result.changed、交替跳转确定性、200 万偏移代理对安全、默认容量累加）。
- **接线 `app/.../ui/editor/EditorArea.kt`**：顶层 `remember { CursorHistoryModel() }` + `historyTargetOffset` / `historyTick` / `historyNotice`；`recordCursorJump` 以顶层同步的当前光标为离开位置，在**查找前后跳转（F3/Shift+F3/查找栏按钮）、符号大纲跳转、转到行（Ctrl+G）、括号配对跳转（Ctrl+Shift+\）** 四处记录锚点（括号跳转在编辑器内部用真实 `caretOffset`）；`navigateHistory` 调内核 back/forward，目标偏移经 `historyTargetOffset`/`historyTick` 传入 CodeEditor，复用查找/大纲/转到行同款「偏移→行→像素→animateScrollTo」滚动锚点并把光标移到目标，空栈时在面包屑给出「无回退/前进历史」提示；`onKeyEvent` 新增 **Ctrl+-（回退）/ Ctrl+Shift+-（前进）**（`Key.Minus` + `!isAltPressed` 守卫，与既有键位零冲突），工具栏新增「⟲ 后退 / ⟳ 前进」按钮（平板无键盘亦可点按）；`LaunchedEffect(activePath)` 切换文件时清空历史避免跨文件偏移污染；`CodeEditor` 签名与调用新增 4 参数，词法排除注释/字符串后括号平衡（花 513/513、圆 1350/1350、方 2/2），签名与调用 67 参数逐项一致。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.50 条目，标注为纯光标锚点导航（非 BasicTextField 原生导航栈、非 LSP 语义跳转），与 `FindModel` / `SymbolOutlineModel` / `GoToLineModel` / `BracketMatchModel` 四种既有跳转对接、职责正交。
- **验证**：`CursorHistoryModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **68 项断言全通过**；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过；本地无 JDK21/Android SDK，Gradle 仍 `SDK location not found`（与历轮一致），以在线 CI 为准。**CI 结果（本版自身 run）**：源码终态提交 `3707323aacfc` 的 `Build suicoco` run `46861650485`（attempt 1 因漏加 `CursorHistoryModel` import 报 Unresolved reference，补 import 后 attempt 2 再遇 Maven Central 瞬时 429，rerun 后 attempt 2 终态 completed/**success**）——「编译安卓 APK」与「构建 .suicj 插件」双 job 全绿，产物 `suicoco-debug-apk` **16,727,894 字节**（较 v0.3.49 的 16,719,009 增 8,885，证明新内核与接线真实编译进包）+ `suicj-plugins` **8,062 字节**；`build-plugins` run `46861650592` success。本条为 docs-only 回填（命中 `paths-ignore`），不再触发编译。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.49 — 插入新行（Insert Line Above / Below）：core:editor 行级增删内核 + 工具栏/Ctrl+Enter 接线

> 响应 2026-12-02 05:59 巡检日报（留言 `msg_bad57ed18e98452bbef9fb138a6bb162`）。进入时在线核对 `main` HEAD `903972821761`（RELEASE 顶部 v0.3.48，源码终态 `62d0ff567ade`，双 job CI success、APK 16,714,971 B、插件 8,062 B）：该日报 P1「扩展行选区」已由上一轮以 v0.3.48 完整落地并在线确认，按幂等跳过不重复；P2（CI 依赖解析限流韧性）历轮双 job 已绿、引入重试/镜像有供应链风险，维持现状；P3（真实 arm64 `libproot.so` 随包需 NDK 交叉编译 + 真机）沙箱无 SDK/NDK/真机，维持阻塞；P4（阶段4/5/6 todo 无 assignee）属非仓库文件，维持现状。本轮从「编辑器增强余项」中挑 VSCode 高频基础能力「插入新行」落地，递增小版本至 **v0.3.49**，保持三条不变量（无 host root / 官方源 / 仅 arm64），非里程碑按惯例不建 tag/release。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/InsertLineModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：VSCode「Insert Line Above / Below」（Ctrl+Shift+Enter / Ctrl+Enter）同款——折叠光标时在所在行上方/下方插入空行；有选区时「上插」锚定选区首行、「下插」锚定选区末行（与 VSCode `insertLineBefore` 用 `range.startLineNumber`、`insertLineAfter` 用 `range.endLineNumber` 一致）。新行继承锚点行的前导空格/tab 缩进，光标落在缩进之后便于直接输入；换行符沿用锚点行原有口径（CRLF / LF / 孤立 CR 混排安全），文末无换行时补同款换行，反向选区规范化、越界夹紧到 `[0,text.length]`、UTF-16 code unit 偏移（中文/emoji 代理对安全）、文本 200 万字符与行数 20 万容量上限，空输入/非法模式失败安全幂等；只产出 `Result(text, caret)`，零 Android/Compose/三方依赖，core 不依赖 feature 的约束不变。独立编译运行 **44 项断言全通过**（空文档、单行、缩进继承、CRLF/LF/CR 与混排、选区首末行锚点、反向选区、换行前光标、末尾换行、emoji 代理对、辅助 API、失败安全、确定性与可重复等）。
- **接线 `app/.../ui/editor/EditorArea.kt`**：顶层 `remember { InsertLineModel() }` + `insertLineRequest` / `insertLineKind` 请求通道；工具栏「⏎ 上插行 / ⏎ 下插行」按钮（平板无物理键盘亦可点按），`onKeyEvent` 新增 **Ctrl+Enter（下方）/ Ctrl+Shift+Enter（上方）**（带 `!e.isAltPressed` 守卫；裸 Enter 仍走 `AutoIndentModel`，Ctrl+J 合并行等既有键位不变），二者共用 `applyInsertLine()`——结果经 `MainViewModel.updateContent` 回写、撤销树整步回退，新选区折叠于缩进之后；`CodeEditor` 签名与调用新增 `insertLineModel` / `insertLineRequest` / `insertLineKind` 三参数，参数顺序一致，词法排除注释/字符串后括号平衡（花 491/491、圆 1298/1298、方 1/1），Ctrl+Enter 分支全文件仅本轮新增一处。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.49 条目，标注为纯文本行级增删（非 LSP 格式化、不重排缩进风格），与 `LineOperationsModel` / `JoinLinesModel` 职责正交。
- **验证**：`InsertLineModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **44 项断言全通过**（单测初稿捕获并修正 1 处真实内核缺陷：行首偏移按字符而非按行记录，修复后复测全绿；另修正 3 条测试预期以对齐 VSCode 选区首末行锚点口径）。`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK，Gradle 仍 `SDK location not found`（与历轮一致），以在线 CI 为准。**CI 结果（本版自身 run）**：源码终态提交 `007b81521761` 的 `Build suicoco` run `46807696165`（completed/**success**）——「编译安卓 APK」与「构建 .suicj 插件」双 job 全绿，产物 `suicoco-debug-apk` **16,719,009 字节**（较 v0.3.48 的 16,714,971 增 4,038，证明新内核与接线真实编译进包）+ `suicj-plugins` **8,061 字节**；同 HEAD `build-plugins` run `46807696138` success。无 429 限流重跑，构建健康、APK 可在线产出。随后 CI 自动产出插件产物提交 `d1b100aabf92`；本条为 docs-only 回填（命中 `paths-ignore`），不再触发编译。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.48 — 扩展行选区（Expand Line Selection）：core:editor 纯行级扩展内核 + 工具栏/Ctrl+L 接线

> 响应 2026-12-02 00:07 巡检日报（00:07 留言 `msg_69457cd0fac7407ea2d1c9425511e1fc`）P1「扩展行选区 Expand Line Selection（Ctrl+L，v0.3.48 候选）」。进入时在线核对 `main` HEAD `75a7a653`（RELEASE 顶部 v0.3.47，源码终态 `48aea6c8`，双 job CI success、APK 16,713,346 B、插件 8,063 B）：该日报尚无回复，其 P1 建议的 `ExpandLineSelectionModel` 未实现（在线 editor 目录无该文件），按幂等落地；P2（CI 限流韧性可幂等跳过，当前双 job 已绿）维持现状，P3（真实 arm64 `libproot.so` 随包需 NDK 交叉编译 + 真机）沙箱无 SDK/NDK/真机维持阻塞，P4（阶段4/5/6 todo 无 assignee）属非仓库文件维持现状。本轮递增小版本至 **v0.3.48**，保持三条不变量（无 host root / 官方源 / 仅 arm64），非里程碑按惯例不建 tag/release。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/ExpandLineSelectionModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：补齐 VSCode 高频基础能力「Ctrl+L：选中当前整行，再按逐行向下扩展」，只做纯行级扩展，与 [ExpandSelectionModel]（v0.3.42 词块/括号阶梯扩选）、[ShrinkSelectionModel]（v0.3.47 逐级收缩）职责正交。① 折叠光标一次选中所在行整行（含行尾符，末行无行尾符则到文本末尾）；② 任意非整行选区（含手动拖选的半行）先对齐到覆盖的整行、不额外加行；③ 已是整行选区则每次向下扩展一行（起点行不变），到文末后 `changed=false` 幂等；④ `Stage` 标注到达层级（NONE/LINE/LINES/DOCUMENT），`changed` 支持连点/连按幂等；⑤ 反向选区先规范化、越界夹紧到 `[0,text.length]`、CRLF/LF/孤立 CR 同口径、UTF-16 code unit 偏移（中文/emoji 代理对安全）、文本 200 万字符与行数 20 万容量上限，空输入/空文本失败安全，零 Android/Compose/三方依赖，core 不依赖 feature 的约束不变。独立编译运行 **44 项断言全通过**（空输入/超容量/单行光标/行首行尾光标/半行选区/LF 逐级扩展/末行幂等/跨行对齐/反向选区/越界夹紧/CRLF/孤立 CR/emoji 代理对/单调收敛/确定性等）。
- **接线 `app/.../ui/editor/EditorArea.kt`**：顶层 `remember { ExpandLineSelectionModel() }` + `expandLineRequest` 请求通道；工具栏「⊞ 扩选」「⊟ 缩选」之后新增「⇥ 行选」按钮（平板无物理键盘亦可点按），`onKeyEvent` 新增 **Ctrl+L**（带 `!isShiftPressed && !isAltPressed` 守卫，与既有 Ctrl+Shift+L 小写转换、Ctrl+D 复制行等零冲突），二者共用 `applyExpandLineSelection()`——只改 `TextFieldValue.selection` 不碰文本、不动撤销树，连按或连点逐行向下扩展、到文末后内核 `changed=false` 幂等。`CodeEditor` 签名与调用新增 `expandLineModel` / `expandLineRequest` 两参数，词法排除注释/字符串后括号平衡（花 482/482、圆 1276/1276、方 1/1）。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.48 条目，标注为纯行级启发式（非 LSP 语义选择、非词块/括号阶梯扩选），与 `ExpandSelectionModel` / `ShrinkSelectionModel` 职责正交。
- **验证**：`ExpandLineSelectionModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **44 项断言全通过**。`EditorArea.kt` 花括号平衡静态校验通过、Ctrl+L 键位全文件仅本轮新增一处（原 Ctrl+Shift+L 保持不变）。`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK，Gradle 仍 `SDK location not found`（与历轮一致），以在线 CI 为准。**CI 结果（本版自身 run）**：源码终态提交 `62d0ff567ade` 的 `Build suicoco` run `46756275652`（completed/**success**）——「编译安卓 APK」与「构建 .suicj 插件」双 job 全绿，产物 `suicoco-debug-apk` **16,714,971 字节**（较 v0.3.47 的 16,713,346 增 1,625，证明新内核与接线真实编译进包）+ `suicj-plugins` **8,062 字节**；同 HEAD `build-plugins` run `46756275854` success。无 429 限流重跑，构建健康、APK 可在线产出。本条为 docs-only 回填（命中 `paths-ignore`），不再触发编译。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.47 — 收缩选区（Shrink Selection）：core:editor 逐级收缩内核 + 工具栏/Shift+Alt+← 接线

> 响应 2026-12-01 12:00 巡检日报（12:08 留言 `msg_365673f155514a32989e629e7b84d6c8`）P1「编辑器正交增强：收缩选区 Shrink Selection（Shift+Alt+←）」。进入时在线核对 `main` HEAD `480840aa8a`（RELEASE 顶部 v0.3.46，源码终态 `584df43d5518`、双 job CI success、APK 16,709,602 B、插件 8,060 B）：该 12:00 日报尚无回复、其 P1 建议的 `ShrinkSelectionModel` 未实现（在线 editor 目录无该文件），按幂等落地；P2（CI 限流韧性可幂等跳过，当前双 job 已绿）维持现状，P3（真实 arm64 `libproot.so` 随包需 NDK 交叉编译 + 真机）沙箱无 SDK/NDK/真机维持阻塞，P4（阶段4/5/6 todo 无 assignee）属非仓库文件维持现状。本轮递增小版本至 **v0.3.47**，保持三条不变量（无 host root / 官方源 / 仅 arm64），非里程碑按惯例不建 tag/release。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/ShrinkSelectionModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：补齐 VSCode「Shrink Selection / Shift+Alt+←」同款反向能力，与 [ExpandSelectionModel]（v0.3.42，Shift+Alt+→ 逐级扩大）严格对称。复用 `WordMovementModel` 词块判定与 `BracketMatchModel` 括号配对，按「全文 → 整行含行尾符 → 整行内容 → 含括号 → 括号内部 → 词块 → 折叠光标」逐级收缩：① 全文收缩到起点行整行（含行尾符）、整行含行尾符收缩到整行内容、整行内容收缩到行内最外层括号或首个词块；② 含括号收缩到括号内部、括号内部收缩到起点词块、词块收缩到折叠光标；③ `Stage` 标注到达层级（NONE/LINE/BRACKET/BRACKET_INNER/WORD/CARET），`changed` 标记是否真的改变以支持幂等，单次收缩严格单调变小（新区间为真子集），重复调用收敛到折叠光标后 `changed=false`；④ 反向选区先规范化、越界夹紧、跨行选区直接走整行收缩、空括号/空行/纯空白行失败安全；⑤ UTF-16 code unit 偏移（中文/emoji 代理对安全）、CRLF/LF/孤立 CR 同口径、200 万字符容量上限，零 Android/Compose/三方依赖，core 不依赖 feature 的约束不变。独立编译运行 **44 项断言全通过**（空输入/折叠光标幂等/全文→整行/整行含行尾符→内容/空行折叠/含括号→内部/空括号折叠/整行内容→最外层括号/内部→词块/词块→折叠/反向选区/越界夹紧/跨行/CRLF/单调收敛幂等/纯空白行/任意区间等）。
- **接线 `app/.../ui/editor/EditorArea.kt`**：顶层 `remember { ShrinkSelectionModel() }` + `shrinkRequest` 请求通道；工具栏「⊞ 扩选」后新增「⊟ 缩选」按钮（平板无物理键盘亦可点按），`onKeyEvent` 新增 Shift+Alt+←（与既有 Ctrl+← 单词移动的 `!isShiftPressed` 守卫互斥、与 Shift+Alt+→ 扩选对称），二者共用 `applyShrinkSelection()`——只改 `TextFieldValue.selection` 不碰文本、不动撤销树，连续 Shift+Alt+← 或连点按钮逐级收缩、到折叠光标后内核 `changed=false` 幂等。`CodeEditor` 签名与调用新增 `shrinkModel` / `shrinkRequest` 两参数，词法统计全文件花括号平衡（500/500）。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.47 条目，标注为纯词法启发式（非 LSP 语义选择/结构化选择），与 `ExpandSelectionModel` / `WordMovementModel` / `BracketMatchModel` 职责对称/正交。
- **验证**：`ShrinkSelectionModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **44 项断言全通过**。`EditorArea.kt` 花括号平衡静态校验通过。`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK，Gradle 仍 `SDK location not found`（与历轮一致），以在线 CI 为准。**CI 结果（本版自身 run）**：源码终态提交 `48aea6c87fca` 的 `Build suicoco` run `46623929472`（completed/**success**）——「编译安卓 APK」与「构建 .suicj 插件」双 job 全绿，产物 `suicoco-debug-apk` **16,713,346 字节**（较 v0.3.46 的 16,709,602 增 3,744，证明新内核与接线真实编译进包）+ `suicj-plugins` **8,063 字节**；同 HEAD `build-plugins` run `46623929236` success。无 429 限流重跑，构建健康、APK 可在线产出。本条为 docs-only 回填（命中 `paths-ignore`），不再触发编译。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.46 — 逐个选择上一个匹配项 → 多光标：core:editor 向前定位内核 + 查找栏/Ctrl+Alt+D 接线

> 响应 2026-12-01 00:14 巡检日报（00:14 留言 `msg_d3aa20d3a33143f799dcdce7adc2b941`）P2「编辑器正交增强：上一个匹配项 → 多光标」。进入时在线核对 `main` HEAD `2f6d0578f61`（RELEASE 顶部 v0.3.45，验证段已回填 CI run 46458115891/46458115779、双 job success、APK 16,703,057 B、插件 8,062 B）：该 23:59 日报尚无回复，其 P1（回填 v0.3.45 CI 追溯）已由上一轮 docs-only 提交 `2f6d057` 闭环，按幂等跳过；本轮落地其 P2，与 v0.3.45「⊕下一个」严格对称。P3（真实 arm64 `libproot.so` 随包需 NDK 交叉编译 + 真机）沙箱无 SDK/NDK/真机维持阻塞，P4（阶段4/5/6 todo 无 assignee）属非仓库文件维持现状。本轮递增小版本至 **v0.3.46**，保持三条不变量（无 host root / 官方源 / 仅 arm64），非里程碑按惯例不建 tag/release。
>
> **键位说明**：「⊕下一个」为 Ctrl+Shift+D、「⊕上一个」采用 **Ctrl+Alt+D**（Shift 变体已占用、Ctrl+D 自 v0.3.26 占用为复制行，Alt 变体零冲突）；并为 Ctrl+D 复制行分支补 `!isAltPressed` 守卫、Ctrl+Shift+D 分支补 `!isAltPressed`，杜绝三键串扰。查找栏同时提供「⊕上一个」「⊕下一个」按钮供平板点按。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/AddSelectionToPreviousMatchModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：补齐 VSCode「Add Selection to Previous Find Match」同款逐个确认桥接，与 [AddSelectionToNextMatchModel]（v0.3.45，逐个向后）严格对称。复用 `FindModel` / `RegexFindModel` 已算好的匹配区间，不重做搜索。① 当前选区规范化（反向交换、夹紧到 `[0,textLength]`）；选区恰好等于某匹配时把该匹配起点确认为锚点（去重、受容量约束）并从其起点之前定位上一个匹配；② 折叠光标/手选片段视为新上下文、清空旧锚点，定位包含光标或在光标之前的上一个匹配（起点 <= 光标取最靠近者）；③ 越过开头回卷到末尾匹配（`wrapped`）、`complete` 标记已完成一轮、`matchIndex` 供 UI 同步查找栏高亮；④ 锚点容量默认 64、硬上限 256，匹配集合指纹（查询/选项/文本）变化时自动清空旧锚点避免陈旧偏移误用；⑤ UTF-16 code unit 偏移（中文/emoji 代理对安全）、非法/越界区间跳过、空输入失败安全幂等，零 Android/Compose/三方依赖，core 不依赖 feature 的约束不变。独立编译运行 **55 项断言全通过**（空匹配/光标在匹配间/光标在第一个之前回卷/光标在匹配内/连续确认逐个向前/反向选区/非法区间过滤/手选清空/指纹变化重置/指纹稳定保留/reset 重取/容量截断与 complete/非法容量回退/越界夹紧/UTF-16 emoji/单匹配反复确认/去重/负长度/确定性/只读副本等）。
- **接线 `app/.../ui/editor/EditorArea.kt`**：顶层 `remember { AddSelectionToPreviousMatchModel() }` + `prevSelNotice` 提示；`addSelectionPrev()` 复用 `findMatches`（字面量/正则/选区内裁剪三种模式共用），与 `addSelectionNext()` 共用 `addSelSelection` + `addSelTick` 回写通道——内核产出的新选区经 `LaunchedEffect(addSelTick)` 回写 `fieldValue.selection`（真正选中该匹配），`matchIndex` 同步查找栏高亮，已确认锚点原子写入 `MultiCursorModel.replaceAll` 并开启多光标操作条。查询/选项/选区变化时 `addSelModel.reset()` 与 `prevSelModel.reset()` 同步清空提示。`CodeEditor` / `FindBar` 新增 `onAddPrev` 回调，查找栏「⊕上一个」「⊕下一个」两按钮并列；编辑器主干与查找栏两处 `onKeyEvent` 新增 Ctrl+Alt+D，并给既有 Ctrl+D（复制行）/Ctrl+Shift+D（下一个）分支补 `!isAltPressed` 守卫防串扰。`CodeEditor` 签名与调用 **56/56**、`FindBar` **33/33** 一致，词法排除注释/字符串后括号平衡（圆 1240/1240、花 468/468、方 1/1）。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.46 条目，标注为查找与多光标两个既有内核的向前逐个桥接（非 BasicTextField 原生多段选区），与 v0.3.45「⊕下一个」职责对称、与 v0.3.40「⊕全选→多光标」一次性选取职责正交。
- **验证**：`AddSelectionToPreviousMatchModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **55 项断言全通过**（单测初稿 1 处用例自身写法问题已修正，非内核缺陷，复测全绿）。`EditorArea.kt` 括号平衡与 56/56、33/33 签名一致性静态校验通过。`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK，Gradle 仍 `SDK location not found`（与历轮一致），以在线 CI 为准。**CI 结果（本版自身 run）**：源码终态提交 `584df43d5518` 的 `Build suicoco` run `46524388209`（completed/**success**）——「编译安卓 APK」与「构建 .suicj 插件」双 job 全绿，产物 `suicoco-debug-apk` **16,709,602 字节**（较 v0.3.45 的 16,703,057 增 6,545，证明新内核与接线真实编译进包）+ `suicj-plugins` **8,060 字节**；同 HEAD `build-plugins` run `46524388197` success。首次 run 因 Maven Central 瞬时限流（97 处 HTTP 429，非代码编译错误、0 处 Kotlin 编译错误）在配置阶段失败，经 `rerun-failed-jobs` 原 run 重跑后双 job 全绿，构建健康、APK 可在线产出。本条为 docs-only 回填（命中 `paths-ignore`），不再触发编译。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.45 — 逐个选择匹配项 → 多光标：core:editor 逐个追加内核 + 查找栏/Ctrl+Shift+D 接线

> 响应 2026-11-30 18:00 巡检日报（18:11 留言 `msg_f4d54d79b5f647bfac5de54b58864774`）P1「编辑器正交增强：逐个选择匹配项 → 多光标（Ctrl+D / Add Selection to Next Find Match）」。进入时在线核对 `main` HEAD `4a734acb93`（RELEASE 顶部 v0.3.44，源码终态 `b3c064f9af`，双 job CI success）：该 18:00 日报尚无回复、其 P1 建议的 `AddSelectionToNextMatchModel` 未实现，按幂等落地；P2（paths-ignore docs-only 零触发实证）已闭环幂等跳过，P3（真实 arm64 `libproot.so` 随包需 NDK 交叉编译 + 真机）沙箱无 SDK/NDK/真机维持阻塞，P4（阶段4/5/6 todo 无 assignee）属非仓库文件维持现状。本轮递增小版本至 **v0.3.45**，保持三条不变量（无 host root / 官方源 / 仅 arm64），非里程碑按惯例不建 tag/release。
>
> **键位说明**：日报建议的 Ctrl+D 自 v0.3.26 起已被占用为「复制行」，为不破坏既有键位，快捷键采用 **Ctrl+Shift+D**（Shift 变体，零冲突），并在查找栏提供「⊕下一个」按钮供平板无物理键盘点按；语义与 VSCode「Add Selection to Next Find Match」完全一致。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/AddSelectionToNextMatchModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：补齐 VSCode「Add Selection to Next Find Match」同款逐个确认桥接。复用 `FindModel` / `RegexFindModel` 已算好的匹配区间，不重做搜索。① 当前选区规范化（反向交换、夹紧到 `[0,textLength]`）；选区恰好等于某匹配时把该匹配起点确认为锚点（去重、受容量约束）并从其后定位下一个匹配；② 折叠光标/手选片段视为新上下文、清空旧锚点，定位包含光标或在光标之后的首个匹配（与「逐匹配确认」语义一致）；③ 越过末尾回卷到首个匹配，`wrapped` 标记回卷、`complete` 标记已完成一轮，`matchIndex` 供 UI 同步查找栏高亮；④ 锚点容量默认 64、硬上限 256，匹配集合指纹（查询/选项/文本）变化时自动清空旧锚点避免陈旧偏移误用；⑤ UTF-16 code unit 偏移（中文/emoji 代理对安全）、非法/越界区间跳过、空输入失败安全幂等，零 Android/Compose/三方依赖，core 不依赖 feature 的约束不变。独立编译运行 **23 项断言全通过**（空匹配/光标在匹配内/光标在匹配间/连续确认逐个追加/回卷/反向选区/越界夹紧/非法区间过滤/手选清空/指纹变化重置/UTF-16 emoji/容量截断与 complete/非法容量回退/reset 等）。
- **接线 `app/.../ui/editor/EditorArea.kt`**：顶层 `remember { AddSelectionToNextMatchModel() }` + `addSelRequest` 请求通道；`addSelectionNext()` 复用 `findMatches`（字面量/正则/选区内裁剪三种模式共用），内核产出的新选区经 `addSelSelection` + `addSelTick` 回写 `fieldValue.selection`（真正选中该匹配），`matchIndex` 同步查找栏当前项高亮与滚动，已确认锚点原子写入 `MultiCursorModel.replaceAll` 并开启多光标操作条。查找栏「⊕全选→多光标」后新增「⊕下一个」按钮（禁用无匹配场景），提示区分「选中第 N/M 处，再按一次加入」「已确认第 K 处」「回卷」「全部确认」；`onKeyEvent` 新增 Ctrl+Shift+D（Ctrl+D 保留复制行不变），与按钮共用 `addSelectionNext()`。查询/选项/选区变化时 `addSelModel.reset()` 清空提示。`CodeEditor` 签名与调用 55/55 一致、`FindBar` 31/31 一致，词法排除注释/字符串后括号平衡（圆 1212/1212、花 453/453、方 1/1）。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.45 条目，标注为查找与多光标两个既有内核的逐个桥接（非 BasicTextField 原生多段选区），与 v0.3.40「⊕全选→多光标」一次性选取职责正交。
- **验证**：`AddSelectionToNextMatchModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **23 项断言全通过**。`EditorArea.kt` 括号平衡与 55/55、31/31 签名一致性静态校验通过。`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过（见下）。本地无 JDK21/Android SDK，Gradle 仍 `SDK location not found`（与历轮一致），以在线 CI 为准。**CI 结果（本版自身 run）**：源码终态提交 `70b66156e34d` 的 `Build suicoco` run `46458115891`（completed/**success**）——「编译安卓 APK」与「构建 .suicj 插件」双 job 全绿，产物 `suicoco-debug-apk` **16,703,057 字节**（较 v0.3.44 的 16,692,729 增 10,328，证明新内核与接线真实编译进包）+ `suicj-plugins` **8,062 字节**；同 HEAD `build-plugins` run `46458115779` success。本轮采用 Git Data API 单 commit 原子推送 4 个文件，避免逐文件推送的 CI 竞态。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.44 — 合并行（Join Lines）：core:editor 行拼接内核 + 工具栏/Ctrl+J 接线

> 响应 2026-11-30 12:00 巡检日报（12:04 留言 `msg_0517f85ac32d4e32bfcbc6769fe4b757`）P1「继续编辑器正交增强」。进入时在线核对 `main` HEAD `9b3a770e2b34`（RELEASE 顶部 v0.3.43）：上一轮已把 05:59 日报 P1「选区内查找」落地为 v0.3.43，本条 12:00 日报尚无回复、其 P1 建议的「选区内查找」已实现，按幂等跳过重复劳动；P2（paths-ignore docs-only 零触发实证）已闭环按幂等跳过，P3（真实 arm64 `libproot.so` 随包需 NDK 交叉编译 + 真机）沙箱无 SDK/NDK/真机维持阻塞，P4（阶段4/5/6 todo 无 assignee）属非仓库文件维持现状。本轮延续「编辑器正交增强」方向，从余项挑出 VSCode 最高频基础能力之一「合并行（Ctrl+J）」——与既有 `LineOperationsModel`（上移/下移/复制/删除行）正交，新增纯 Kotlin 行拼接内核并接工具栏与快捷键，递增小版本至 **v0.3.44**，保持三条不变量（无 host root / 官方源 / 仅 arm64），非里程碑按惯例不建 tag/release。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/JoinLinesModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：补齐 VSCode「Join Lines / Ctrl+J」同款纯逻辑层。① 折叠光标（无选区或同行内选区）合并当前行与下一行，有选区则合并选区覆盖的首末行，反向选区先取 min/max 规范化，末行无可合并返回 null；② 每行先 `trimEnd` 去行尾空白（空格/tab），非空行以单个空格连接，纯空白行跳过避免多余空格，行首缩进原样保留；③ 合并区间的换行符移除、边界换行符按原字节保留，CRLF / LF / 孤立 CR 混排安全；④ UTF-16 code unit 偏移（中文/emoji 代理对安全），光标同步到「第一行内容末尾」的连接点便于连续 Ctrl+J；⑤ 越界夹紧，空文本/单行/末行/200 万字符超容量失败安全幂等，零 Android/Compose/三方依赖，core 不依赖 feature 的约束不变。独立编译运行 **45 项断言全通过**。
- **接线 `app/.../ui/editor/EditorArea.kt`**：顶层 `remember { JoinLinesModel() }` 与 `joinLinesRequest` 请求通道；工具栏行操作区新增「⤵ 合并行」按钮（平板无物理键盘亦可点按），`onKeyEvent` 新增 Ctrl+J，二者共用 `applyJoinLines()`——有选区合并选区多行、无选区合并当前行+下一行，结果经 `MainViewModel.updateContent` 回写、撤销树整步回退，光标落在连接点便于连续合并；补全/minimap/查找高亮随内容自动刷新，`CodeEditor` 签名与调用 52/52 一致。`EditorArea` 词法排除注释/字符串后括号平衡（圆 1175/1175、花 433/433、方 1/1）。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.44 条目，标注为纯文本行级拼接（非 LSP 格式化），与 `LineOperationsModel` 职责正交。
- **验证**：`JoinLinesModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **45 项断言全通过**（折叠光标/选区多行/反向选区/同行内选区/行尾空白清理/单空格连接/空白行跳过/CRLF·LF·CR 混排/UTF-16 emoji 与中文/光标连接点/连续合并/越界夹紧/超容量失败安全/确定性）。`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。`EditorArea` 括号平衡与 52/52 签名一致性静态校验通过。本地无 JDK21/Android SDK，Gradle 仍 `SDK location not found`（与历轮一致），以在线 CI 为准。**CI 结果（本版自身 run）**：源码终态提交 `b3c064f9af4b` 的 `Build suicoco` run `46397914755`（completed/success）——「编译安卓 APK」与「构建 .suicj 插件」双 job 全绿，产物 `suicoco-debug-apk` **16,692,729 字节**（较 v0.3.43 的 16,689,859 增加 2,870，证明新内核与接线真实编译进包）+ `suicj-plugins` **8,061 字节**；同 HEAD `build-plugins` run `46397914797` success（build job 全绿）。本轮采用 Git Data API 单 commit 原子推送 4 个文件，避免逐文件推送的 CI 竞态。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.43 — 选区内查找（Find in Selection）：core:editor 匹配裁剪内核 + 查找栏开关

> 响应 2026-11-30 05:59 巡检日报（06:04 留言 `msg_fdcd174d234d48468e5035f0dfe60590`）P1「编辑器增强余项继续排期」。进入时在线核对 `main` HEAD `68e7afd21be1`（RELEASE 顶部 v0.3.42）：上一轮已把 23:59 日报 P2「智能扩展选区」落地为 v0.3.42，本条 05:59 日报尚无回复、其 P1 建议的「选区内查找（Find in Selection）」未实现，P2（paths-ignore docs-only 零触发实证）已闭环按幂等跳过，P3（真实 arm64 `libproot.so` 随包需 NDK 交叉编译 + 真机）沙箱无 SDK/NDK/真机维持阻塞，P4（阶段4/5/6 todo 无 assignee）属非仓库文件维持现状。本轮从 P1 落地 VSCode 高频能力「选区内查找」——复用 `FindModel` / `RegexFindModel` 与 `SelectionHighlightModel`，新增纯 Kotlin 匹配裁剪内核并接查找栏开关，递增小版本至 **v0.3.43**，保持三条不变量（无 host root / 官方源 / 仅 arm64），非里程碑按惯例不建 tag/release。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/FindInSelectionModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：补齐 VSCode「Find in Selection / Alt+L」同款纯逻辑层。输入是 `FindModel` / `RegexFindModel` 已算好的匹配区间，不重做搜索。① `normalize(anchor,active,textLength)` 把选区反向交换、夹紧到 `[0,textLength]`，零宽（含光标态、越界全夹紧）返回 null 表示无有效选区；② `clip` 采用 VSCode 语义——**仅保留完全落在选区内**的匹配（`start>=sel.start && end<=sel.end`），跨边界的半个匹配一律排除，避免误高亮/误替换；③ 保持上游匹配顺序，不排序、不去重、不复制匹配对象；④ `plan` 输出 `Plan(matches,total,selection,clipped)`，`inSelection`/`hidden` 供 UI 区分「选区内 N 处」与「隐藏 M 处」；⑤ `asSelectionPairs` 与 `FindModel.asSelectionPairs` 同口径，复用 `SelectionHighlightModel` 既有高亮路径；UTF-16 code unit 偏移（中文/emoji 代理对安全）、空输入/空匹配/越界/无选区失败安全幂等，零 Android/Compose/三方依赖，core 不依赖 feature 的约束不变。独立编译运行 **50 项断言全通过**。
- **接线 `app/.../ui/editor/EditorArea.kt`**：`CodeEditor` 新增 `onSelectionChanged` 只读回调，用 `LaunchedEffect(fieldValue.selection.start, fieldValue.selection.end)` 把当前选区提升到 `EditorArea` 顶层（不写文本）；顶层 `findPlan` 派生匹配——开关开启且存在有效选区时调 `FindInSelectionModel.plan` 裁剪 `baseFindMatches`，关闭时原样透传，字面量/正则两种模式行为完全不变。查找栏「.*」后新增「选区」开关（仅有选区时可用），显示「选区内 N/M 处（隐藏 M 处）」；查询/选项/选区/开关变化统一重置当前项到首个匹配。开启后计数、高亮、F3 跳转、替换当前/全部与「⊕全选→多光标」全部基于裁剪后的 `findMatches`，不另起一套状态。`CodeEditor` 签名与调用 50/50 一致、`FindBar` 29/29 一致，按词法排除注释/字符串后括号平衡。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.43 条目，标注为查找与选区状态的内核桥接（非 LSP 语义搜索、非视图级多段选区），与 `FindModel` / `RegexFindModel` / `SelectionHighlightModel` 职责正交。
- **验证**：`FindInSelectionModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **50 项断言全通过**（反向/越界/零宽选区规范化、完全包含与跨边界排除、边界相等保留、输入顺序保持、不修改上游列表、`contains` 边界、plan 统计/幂等/无选区回退、中文与 emoji 代理对偏移、`asSelectionPairs`/`describe`）。`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。Kotlin 源码括号平衡与两处函数签名/实参一致性静态校验通过。本地无 JDK21/Android SDK，Gradle 仍 `SDK location not found`（与历轮一致），以在线 CI 为准。**CI 结果（本版自身 run）**：源码终态提交 `f28c12bf362c` 的 `Build suicoco` run `46351422510`（completed/success）——「编译安卓 APK」与「构建 .suicj 插件」双 job 全绿，产物 `suicoco-debug-apk` **16,689,859 字节**（较 v0.3.42 的 16,684,608 增加 5,251 字节，证明新内核与接线真实编译进包）+ `suicj-plugins` **8,063 字节**；同 HEAD 的 `build-plugins` run `46351422581` success（build job 全绿）。本轮采用 Git Data API 单 commit 原子推送 4 个文件，避免逐文件推送的 CI 竞态；本条为 docs-only 回填（命中 `paths-ignore`），按 v0.3.41 实证不再触发编译。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.42 — 智能扩展选区（Expand Selection）：core:editor 选区阶梯内核 + 编辑器接线

> 响应 2026-11-29 23:59 巡检日报（11-30 00:13 留言 `msg_dee6a7f…`）P2「编辑器增强余项继续排期」。进入时在线核对 `main` HEAD `74bd6abb`（RELEASE 顶部 v0.3.41）：上一轮已把 23:59 日报之前的 18:00 日报 P1（paths-ignore 生效实测）闭环——RELEASE v0.3.41 条目已固化「docs-only 回填提交 `f576cde7` 经 Actions API 实测触发 workflow 数 = 0」结论，Actions 列表亦确认其后无新编译 run，按幂等跳过、不重复查证；P1 日报自身无新阻塞项。P3（真实 arm64 `libproot.so` 随包需 NDK 交叉编译 + 真机）沙箱无 SDK/NDK/真机维持阻塞，P4（阶段4/5/6 todo 无 assignee）属非仓库文件维持现状。本轮从 P2 余项挑出 VSCode 高频基础能力「智能扩展选区（Shift+Alt+→）」——复用既有 `WordMovementModel` / `BracketMatchModel`，纯 Kotlin 标准库内核、可离线单测、CI 安全，递增小版本至 **v0.3.42**，保持三条不变量（无 host root / 官方源 / 仅 arm64），非里程碑按惯例不建 tag/release。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/ExpandSelectionModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：补齐 VSCode「Expand Selection / Shift+Alt+→」同款能力。① 阶梯扩展：折叠光标 → 词块（复用 `WordMovementModel.wordRangeAt` 判定，闭区间末位 +1 转半开）→ 最近包围括号的内部 → 含括号 → 覆盖行的整行内容 → 整行含行尾符 → 全文；`Stage` 枚举标注到达层级，`changed` 标记是否真的改变（到全文后重复触发 changed=false，幂等）。② 括号配对复用 `BracketMatchModel.matchesOf`（跳过字符串/字符/注释中的括号），支持嵌套括号由内向外逐级扩展；失配括号不参与。③ 选区规范化：反向选区先夹紧排序，越界夹紧到 `[0,text.length]`；跨行任意选区（含 `\n`/`\r`）不走词块补齐、直接进入整行扩展，避免拖选跨行时被上一行词块吞掉。④ 行边界按 CRLF / LF / 孤立 CR 同口径拆行；UTF-16 code unit 偏移（中文/emoji 代理对安全）；200 万字符容量上限、空文本/空输入失败安全，零 Android/Compose/三方依赖，core 不依赖 feature 的约束不变。独立编译运行 **31 项断言全通过**。
- **接线 `app/.../ui/editor/EditorArea.kt`**：顶层 `remember { ExpandSelectionModel() }` 与 `expandRequest` 请求通道；工具栏按词操作后新增「⊞ 扩选」按钮（平板无物理键盘亦可连点），`onKeyEvent` 新增 Shift+Alt+→ 快捷键，二者共用同一 `LaunchedEffect(expandRequest) → applyExpandSelection()`。内核只产出下一级选区区间，仅以 `fieldValue.copy(selection = TextRange(...))` 更新选区，**不改文本、不调用 `vm.updateContent`、不动撤销树**；`CodeEditor` 签名与调用 49/49 一致。折叠/注释/大纲/撤销/补全/查找/替换/正则/括号匹配/自动配对/按词操作/多行缩进/块注释/文本工具/行尾符/多光标/minimap/指南线既有行为不变。按词法排除注释/字符串后括号平衡（圆 1135/1135、花 414/414、方 1/1）。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.42 条目，标注为纯词法启发式选区扩展（非 LSP 语义/结构化选择），与 `WordMovementModel` / `BracketMatchModel` 职责正交。
- **验证**：`ExpandSelectionModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **31 项断言全通过**（空输入/空文本、caret 在词中/标点/空白/文末、被括号包围的词扩到括号内部、括号内部扩到含括号、嵌套括号扩到外层、无括号词扩到整行、CRLF/LF/孤立 CR 整行边界、全文幂等、反向选区规范化、越界夹紧、中文 UTF-16、emoji 代理对、字符串/注释/失配括号忽略、五步连续扩展链路、拖选半个词补齐、跨行选区走整行、超容量失败安全）。单测初稿暴露并修正 3 处口径问题：`wordRangeAt` 返回闭区间需 +1 转半开、嵌套括号外层 `closeStart >= e` 边界、跨行选区不得走词块补齐。`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK，Gradle 仍 `SDK location not found`（与历轮一致），以在线 CI 为准。**CI 结果（本版自身 run）**：源码终态提交 `104bc510bf66` 的 `Build suicoco` run `46316730164`（completed/success）——「编译安卓 APK」与「构建 .suicj 插件」双 job 全绿，产物 `suicoco-debug-apk` **16,684,608 字节**（较 v0.3.41 的 16,676,501 增加 8,107 字节，证明新内核与接线真实编译进包）+ `suicj-plugins` 8,061 字节；同 HEAD 的 `build-plugins` run `46316729819` success。本轮采用 Git Data API 单 commit 原子推送 4 个文件，避免逐文件推送的 CI 竞态。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.41 — CI 治理 + 版本口径澄清：docs-only 提交不再触发完整编译

> 响应 2026-11-29 18:00 巡检日报（18:04 留言 `msg_e0f…`）P1「治理 docs-only 提交触发的 CI 编译失败噪音」与 P3「澄清版本标记口径」。在线核对 `main`（上一轮已把 P2 候选②「选中所有匹配项→多光标」落地为 v0.3.40，RELEASE 顶部为 v0.3.40）：P1 经核对 `.github/workflows/build.yml` 与 `build-plugins.yml` 的 `on.push` 均无 `paths-ignore`，纯文档提交仍触发完整 APK 编译、产生 failure/cancelled 噪音，确认未落地；P2 候选①视图级行折叠属 BasicTextField 原生改造大工程，继续排期；P4 真实 arm64 proot 二进制随包需 NDK27 + arm64 真机，沙箱无 SDK/NDK/真机，维持阻塞；P5 阶段4/5/6 todo 无 assignee 属非仓库文件。本轮落地 P1 + P3，递增小版本至 **v0.3.41**，保持三条不变量（无 host root / 官方源 / 仅 arm64），非里程碑按惯例不建 tag/release。

- **`.github/workflows/build.yml`（P1 主改动）**：`on.push` 增加 `paths-ignore`：`docs/**`、`RELEASE.md`、`*.md`。纯文档提交（含 RELEASE CI 结果回填、ARCHITECTURE 文档更新）不再触发「编译安卓 APK」+「构建 .suicj 插件」双 job，消除历轮反复出现的 docs-only 编译失败/取消噪音、保持追溯干净；源码、Gradle 配置或构建脚本变更仍正常触发完整编译，`workflow_dispatch` 手动强制构建入口保留。本次推送含 workflow 自身变更（非忽略路径），故会触发一次真实 CI，用以验证新配置语法与编译链路无回归。
- **`.github/workflows/build-plugins.yml`（P1 配套）**：同步增加相同 `paths-ignore`，避免 docs-only 提交重复打包 `.suicj`；产物提交 `chore(release): build .suicj artifacts [skip ci]` 的既有跳过机制保持不变，两套抑制机制互不冲突。
- **`README.md`（P3）**：新增「版本标记口径」段，明确 v0.3.4 里程碑 tag/Release 与 v0.3.40 功能迭代序号的区别，强调二者非语义版本比较、v0.3.40 晚于里程碑发布且不构成「版本倒退」，与 `RELEASE.md` 顶部既有惯例说明口径一致。
- **验证**：两个 workflow 的 YAML 结构与 `on.push.paths-ignore` 语法检查通过；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK，Gradle 仍 `SDK location not found`（与历轮一致），以在线 CI 为准。**CI 结果（本版自身 run）**：含 workflow 变更（非忽略路径）的源码终态提交 `a4eb0eb31cf4` 触发 `Build suicoco` run `46282015541`（completed/success）——「编译安卓 APK」与「构建 .suicj 插件」双 job 全绿，产物 `suicoco-debug-apk` **16,676,501 字节**（较 v0.3.40 的 16,676,499 增加 2 字节，源码未改、差异来自构建元数据，证明新增 paths-ignore 未破坏编译链路）+ `suicj-plugins` 8,060 字节；同 HEAD 的 `build-plugins` run `46282015601` success。本次采用 Git Data API 单 commit 原子推送 4 个文件，避免逐文件推送的竞态。**P1 生效验证（实证）**：本条 CI 结果回填提交 `f576cde7f7cd` 为 docs-only（仅改 `RELEASE.md`，命中 `RELEASE.md` / `*.md` 忽略规则），经 Actions API 实测**触发 workflow 数 = 0**（`Build suicoco` 与 `build-plugins` 均未运行），确认 `paths-ignore` 生效；对照上一轮同类回填提交 `663b5dc4d672` 曾触发 `Build suicoco` run `46251533968`（docs-only 编译噪音），本轮已消除。后续 docs-only 提交不再污染 CI 追溯，无需重复查证。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.40 — 选中所有匹配项 → 多光标：core:editor 查找/多光标桥接内核

> 响应 2026-11-29 11:59 巡检日报（12:07 留言 `msg_2636…`）P2「编辑器增强余项继续排期」。在线核对 `main` HEAD `aa51aec`（RELEASE 顶部 v0.3.39，上一轮已把 P1「补齐 v0.3.37 最终产物 CI 追溯」闭环、并把正则/空白清理落地至 v0.3.38/v0.3.39）：本轮按幂等跳过已闭环的 P1，从 P2 余项挑出 VSCode 高频能力「选中所有匹配项并进入多光标」——复用已有 `FindModel` / `RegexFindModel` / `MultiCursorModel`，新增纯 Kotlin 桥接内核，可离线单测、CI 安全，递增小版本至 **v0.3.40**，保持三条不变量（无 host root / 官方源 / 仅 arm64），非里程碑按惯例不建 tag/release。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/SelectAllMatchesModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：把查找匹配区间 `(start,end)` 规划为多光标锚点。`plan` 支持 `Anchor.START`（匹配起点，插前缀）/ `Anchor.END`（终点，追加后缀），UTF-16 半开区间、去重升序、夹紧到 `[0,textLength]`、非法区间（end<start / 完全越界）跳过，容量默认 64（与 MultiCursorModel 一致）、硬上限 256，返回 `Result(offsets,total,placed,truncated)` 供 UI 区分「全部选中」与「超上限截断」；`applyTo` 经 `MultiCursorModel.replaceAll` 原子替换光标集合；`asSelectionPairs` 可把区间交给 `SelectionHighlightModel` 复用高亮。空输入、空文本、非法容量、越界偏移全部失败安全幂等，零 Android/Compose/三方依赖。
- **`MultiCursorModel.replaceAll`（同内核增量）**：新增一次性替换整个光标集合的方法，逐项夹紧去重、受容量约束，与 `clearCursors` 不同——不额外保留位置 0 光标，保证「选中 N 处匹配」恰好得到 N 个光标；空输入回退为单光标 0，不改变既有 `addCursor`/`insertAtAll`/`deleteBeforeAll`/`deleteAfterAll`/`columnUp`/`columnDown` 行为。
- **接线 `app/.../ui/editor/EditorArea.kt`**：查找栏新增「⊕全选→多光标」按钮（`matchCount>0` 时可用），一次把当前所有匹配（字面量/正则两模式共用派生 `findMatches`）写入多光标、自动开启多光标操作条；提示区分「已选中 N 处匹配 → 多光标」与「已选中 N 处（共 M 处，超上限已截断）」；查询/选项变化清空提示。`FindBar` 签名新增 `onSelectAll` / `selectNotice` 两参数，调用处同步；`CodeEditor` 签名与调用未变。按词法排除注释/字符串后括号平衡（圆 1117/1117、花 407/407、方 1/1）。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.40 条目，标注为查找与多光标两个既有内核的桥接（非 BasicTextField 原生多段选区，不改变文本/撤销/补全/minimap/折叠行为），LSP 语义级批量重构属后续。
- **验证**：`SelectAllMatchesModel` + `MultiCursorModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **42 项断言全通过**（空输入/空文本、START/END 锚点、去重、夹紧、越界与非法区间跳过、容量截断与硬上限、UTF-16 emoji 代理对、幂等、`applyTo` 与 `MultiCursorModel` 联动、`asSelectionPairs`；单测初稿暴露 `clearCursors` 残留位置 0 光标问题，已用 `replaceAll` 修复）。`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK，Gradle 仍 `SDK location not found`（与历轮一致），以在线 CI 为准。**CI 结果（本版自身 run）**：源码终态提交 `94549ca41018` 的 `Build suicoco` run `46251113145`（completed/success）——「编译安卓 APK」与「构建 .suicj 插件」双 job 全绿，产物 `suicoco-debug-apk` **16,676,499 字节**（较 v0.3.39 的 16,675,313 增加 1,186 字节，证明新内核与接线真实编译进包）+ `suicj-plugins` 8,061 字节；同 HEAD 的 `build-plugins` run `46251113195` success。本轮采用 Git Data API 单 commit 原子推送 5 个文件，避免历轮逐文件推送的 CI 竞态（中间 cancelled/failure 噪音），后续巡检以终态 run 为准。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.39 — 空白清理：core:editor 行尾空白清理 + 末尾换行（文本工具）

> 响应 2026-11-29 05:59 巡检日报（06:02 留言 `msg_abe9…`）P1/P2「编辑器增强余项继续排期」。在线核对 `main` HEAD `45216b78`（RELEASE 顶部 v0.3.38，终态 run `46194871237` 双 job success）：P1「补齐 v0.3.37 最终产物提交 CI 追溯」经 Actions API 核实产物提交 `9e0693f7ff` 的 run `46164317655` / `46164317781` 双 job success、APK 16,669,247 B / suicj 8,060 B，本轮已在 v0.3.37 条目末尾追加并按幂等闭环；P2 候选中的正则模式已由 v0.3.38 落地，本轮从余项挑出 VSCode 高频基础能力「行尾空白清理 + 末尾换行」，纯 Kotlin 标准库内核、可离线单测，递增小版本至 **v0.3.39**，保持三条不变量（无 host root / 官方源 / 仅 arm64），非里程碑按惯例不建 tag/release。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/WhitespaceCleanupModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：① `trimTrailing` 删除每行行尾空格/制表符（换行序列之前或文件末尾），保留行首缩进、行内空白与 CRLF / LF / CR 原字节，混排行尾不漂移；② 无选区作用于全文、有选区仅处理被覆盖行，选区恰好止于下一行行首时不误伤上一行，UTF-16 偏移按累计删除量同步，落在删除区间内的端点收敛到区间起点，反向选区先规范化；③ `ensureFinalNewline` 在文档末尾缺换行时按首个换行序列风格补一个换行（无换行信息默认 LF），空文件、已换行与超 200 万字符文本原样返回且选区不变；④ 越界夹紧、失败安全幂等，零 Android/Compose/三方依赖，core 不依赖 feature 的约束不变。
- **接线 `app/.../ui/editor/EditorArea.kt`**：顶层 `remember { WhitespaceCleanupModel() }` 并传入 `CodeEditor`，复用文本工具请求通道新增 `TEXT_TRIM_TRAILING` / `TEXT_FINAL_NEWLINE` 两个动作，「⚒ 文本工具」横向快捷栏新增「✂ 去行尾空白 / ⏎ 末尾换行」两按钮（平板无物理键盘亦可点按）。两个分支统一映射为非空 `Triple<String, Int, Int>`，规避 Kotlin `when` 公共类型退化为可空的编译陷阱（v0.3.36 / v0.3.37 曾踩此坑）；结果经 `MainViewModel.updateContent` 回写，撤销树整步回退、补全/minimap/查找高亮自动刷新。`CodeEditor` 签名与调用 47/47 一致。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.39 条目，标注为纯词法文本变换（非 LSP 格式化、不重写缩进风格、不转换编码），与 `LineEndingModel` / `IndentationConvertModel` 职责正交。
- **验证**：`WhitespaceCleanupModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **35 项断言全通过**（LF/CRLF/CR/混排、EOF 行尾空白、行首缩进保留、纯空白行、UTF-16 中文、选区限定与偏移同步、反向选区规范化、越界夹紧、补末尾换行风格推断与幂等、超容量失败安全；单测初稿修正 1 处期望值笔误与 1 处容量边界用例）。`EditorArea.kt` 按词法排除注释/字符串后花括号 397/397、圆括号 1100/1100、方括号 1/1 平衡，`CodeEditor` 调用/签名 47/47 一致；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK，Gradle 仍为 `SDK location not found`（与历轮一致），以在线 CI 为准。**CI 结果（本版自身 run）**：源码终态提交 `c2c82a67bac5` 的 `Build suicoco` run `46223309510`（completed/success）——「编译安卓 APK」与「构建 .suicj 插件」双 job 全绿，产物 `suicoco-debug-apk` **16,675,313 字节**（较 v0.3.38 的 16,673,279 增加 2,034 字节，证明内核与接线真实编译进包）+ `suicj-plugins` 8,061 字节；同 HEAD 的 `build-plugins` run `46223309639` success。前序逐文件推送触发的 run 有 cancelled/failure 竞态（非代码问题），后续巡检以终态 run 为准，无需追查中间 run。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.38 — 查找替换正则模式：core:editor 正则内核 + 查找栏接线

> 响应 2026-11-29 00:09 巡检日报（00:09 留言 `msg_2fc3…`）P1/P2「编辑器增强余项继续排期」。在线核对 `main` HEAD `226fe8ec`（RELEASE 顶部 v0.3.37，终态 run `46163924210` 双 job success）：P1「补齐 v0.3.36 之后最新 CI 结果的 RELEASE 追溯」经 Actions API 核实 run `46134737420` / `46134737449` 存在、双 job success、产物 16,665,825 B / 8,060 B，本轮已在 v0.3.36 条目补记并按幂等闭环；P3 真实 arm64 `libproot.so` 随包需 NDK27 交叉编译 + arm64 真机，沙箱无 SDK/NDK/真机，维持阻塞；P4 阶段4/5/6 todo 无 assignee 属非仓库文件。本轮从 P2 余项拆出 VSCode 高频基础能力「查找替换正则模式（.*）」，纯 Kotlin 标准库内核、可离线单测，递增小版本至 **v0.3.38**，保持三条不变量（无 host root / 官方源 / 仅 arm64），非里程碑按惯例不建 tag/release。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/RegexFindModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：补齐 VSCode 查找栏「使用正则表达式」同款能力。① `compile` 以 `kotlin.text.Regex` 编译查询串，空串或非法表达式返回 null（失败安全，不把异常抛进 Compose 重组），忽略大小写走 `RegexOption.IGNORE_CASE`，全词边界交由表达式显式写 `\b`，避免与 `FindModel.Options.wholeWord` 的启发式词字符口径混淆；② `findAll` 沿用 `FindModel.Match` 的 UTF-16 半开区间，跳过 `^` / `\b` 等零宽匹配以免原地插入，升序互不重叠、上限 2048；③ 替换串支持 `$0`（整段匹配）与 `$1`~`$9`（捕获组）展开、`$$` 字面 `$`，其余 `$` 原样保留，越界组按空串处理；④ `replaceOne` 按匹配序号只改一处，`replaceAll` 一次遍历构建结果避免偏移漂移，空输入/越界/无匹配幂等回退，天然可单测且不调用 shell。
- **接线 `app/.../ui/editor/EditorArea.kt`**：查找栏新增「.*」开关与「正则表达式无效，请检查语法」提示，开关/查询/忽略大小写变化时重算匹配并重置当前项；高亮与 F3 跳转复用既有 `SelectionHighlightModel` / `CursorLayoutModel` 通道，字面量模式保持 `FindModel` / `ReplaceModel` 原行为不变。替换当前与全部替换显式声明 `String` / `Int` 中间类型分流，规避 Kotlin `when` 公共类型退化为可空的编译陷阱（v0.3.36 / v0.3.37 曾踩此坑）；结果经 `MainViewModel.updateContent` 回写，撤销树整步回退。`CodeEditor` 签名与调用 46/46 一致。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.38 正则模式条目，标注为 JDK 标准正则引擎能力（非 LSP 语义搜索、不展开命名组），与字面量查找替换职责正交。
- **验证**：`RegexFindModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **27 项断言全通过**（编译失败安全、忽略大小写/大小写敏感、UTF-16 中文偏移、捕获组展开、$$ 字面、零宽跳过、不重叠升序、越界与空输入幂等、容量上限、替换计数、命名组原样保留、跨行不误伤）；`EditorArea.kt` 按词法排除注释/字符串后花括号 392/392、圆括号 1091/1091、方括号 1/1 平衡，`FindBar` 调用参数与签名 23/23 一致。本地无 JDK21/Android SDK，Gradle 仍为 `SDK location not found`（与历轮一致），以在线 CI 为准。**CI 结果（本版自身 run）**：源码提交 `5e2111e5b` 的 `Build suicoco` run `46194871237`（completed/success）——「编译安卓 APK」与「构建 .suicj 插件」双 job 全绿，产物 `suicoco-debug-apk` **16,673,279 字节**（`sha256:41672177…`，较 v0.3.37 的 16,669,243 增加 4,036 字节，证明正则内核与接线真实编译进包）+ `suicj-plugins` 8,062 字节（`sha256:f699ee28…`）；同 HEAD 的 `build-plugins` run `46194871238` success。后续巡检以终态 run 为准，无需追查中间 run。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.37 — 行尾符切换（End of Line）：core:editor 行尾符内核 + 文本工具接线

> 响应 2026-11-28 17:59 巡检日报（18:23 留言 `msg_19964…`）P3/P4「编辑器增强余项，逐项排期」。在线核对 `main` HEAD `814e466a`（RELEASE 顶部 v0.3.36，自身 CI run `46134340062` 双 job success）：日报 P0「修复 v0.3.36 APK 编译失败并纠正 RELEASE CI 追溯」已由 commit `ceb22494` 把 `applyTextTool` 四个分支统一映射为 `Triple`、终态 run `46134340062` 双 job 全绿并回填 RELEASE，P1「补齐 v0.3.36 自身 CI 结果与产物记录」亦已闭环，按幂等跳过；P2 真实 arm64 `libproot.so` 随包需 NDK27 交叉编译 + arm64 真机，沙箱无 SDK/NDK/真机，维持阻塞；P4 阶段4/5/6 todo 无 assignee 属非仓库文件。本轮从 P3 余项拆出 VSCode 高频基础能力「行尾符（LF / CRLF / CR）检测与切换」，纯 Kotlin 标准库内核、可离线单测，递增小版本至 **v0.3.37**，保持三条不变量（无 host root / 官方源 / 仅 arm64），非里程碑按惯例不建 tag/release。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/LineEndingModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：补齐 VSCode 状态栏「LF / CRLF」同款行尾符能力。① `LineEnding` 枚举 `LF` / `CRLF` / `CR` 携带标签与字节序列；`detect` 取文档第一个换行序列作为口径（CRLF 必须成对、落单 CR 视为 CR），无换行时视为 LF；② `convert` 把混排 CRLF / LF / CR 统一换算到目标序列，只替换换行字节，不触碰行内字符、缩进与字符串语义；③ UTF-16 code unit 偏移映射同步选区——CRLF 作为单个换行序列，其两个原偏移均映射到新序列末尾，光标不会卡在 `\r` 与 `\n` 之间；④ 已是单一目标序列时原样返回文本（调用方据此跳过写回），越界偏移夹紧、空输入与 200 万字符容量上限、失败安全幂等，零 Android/Compose/三方依赖，core 不依赖 feature 的约束不变。
- **接线 `app/.../ui/editor/EditorArea.kt`**：`CodeEditor` 签名与调用 46/46 一致。顶层 `remember { LineEndingModel() }`，复用文本工具请求通道新增 `TEXT_EOL_TO_LF` / `TEXT_EOL_TO_CRLF` 两个动作；「⚒ 文本工具」展开的横向快捷栏新增「⏎ LF / ⏎ CRLF」两按钮（平板无物理键盘亦可点按），主工具栏按钮直接显示当前文件 `detect(...).label`（如「⚒ 文本工具·CRLF」），切换后随内容重组刷新；转换结果经 `MainViewModel.updateContent` 回写，撤销树整步回退、选区同步。无变化时不写回，折叠/注释/大纲/撤销/补全/查找/替换/括号匹配/自动配对/按词操作/多行缩进/块注释/缩进转换/行排序/多光标/minimap/指南线既有行为不变。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.37 行尾符切换条目，标注为纯换行字节变换（非编码转换、不碰行内字符与缩进），与 `IndentationConvertModel` / `SortLinesModel` 职责正交。
- **验证**：`LineEndingModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **40 项断言全通过**（LF/CRLF/CR/空文档/混排首行检测、三个方向互转、CRLF 中间偏移收敛、选区起止与 EOF 映射、混排统一、UTF-16 中文、无换行 no-op、已是目标序列 no-op、越界夹紧与倒序选区规范化、往返幂等、200 万字符容量边界与超限失败安全）；`EditorArea.kt` 按词法排除注释/字符串后花括号 381/381、圆括号 1068/1068、方括号 1/1 平衡，`CodeEditor` 调用参数与签名 46/46 一致；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK，本地 Gradle 仍为 `SDK location not found`（与历轮一致）。 **CI 结果（本版自身 run）**：首轮源码提交 `255002f6` 的 `Build suicoco` run `46163406710`（completed/failure）「编译安卓 APK」失败——新增两个行尾符分支用 `?.let` 返回可空 `Triple<String, Int, Int>?`，与其余非空分支共同推断后 `when` 公共类型退化为可空，`triple.first` 等调用报 `Only safe (?.) or non-null asserted (!!.) calls are allowed on a nullable receiver`，已用 `?: return` 把两个分支统一回非空 `Triple`（commit `d22ce53a`）；期间多个 run 因 concurrency 串行化被 cancelled，非代码问题。终态以最终源码提交 `d22ce53a` 的 `Build suicoco` run `46163924210`（completed/success）为准——「编译安卓 APK」与「构建 .suicj 插件」双 job 全绿，产物 `suicoco-debug-apk` **16,669,243 字节**（`sha256:b5b85aae…`，较 v0.3.36 的 16,665,828 增加 3,415 字节，证明内核与接线真实编译进包）+ `suicj-plugins` 8,060 字节（`sha256:2314543d…`）；同 HEAD 的 `build-plugins` run `46163924231` success。后续巡检以终态 run 为准，无需追查中间 run。**最终产物提交 `9e0693f7ff`（RELEASE 回填）复核**：`Build suicoco` run `46164317655`（completed/success）「编译安卓 APK」与「构建 .suicj 插件」双 job 全绿，产物 `suicoco-debug-apk` **16,669,247 字节** / `suicj-plugins` 8,060 字节；同 HEAD 的 `build-plugins` run `46164317781` 亦 success。此为该版当时 HEAD 终态，后续巡检无需再次查证。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段文本选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.36 — 文本工具：缩进风格转换 + 选区行排序（core:editor 双内核）

> 响应 2026-11-28 12:00 巡检日报（12:07 留言 `msg_a323805…`）P4「编辑器增强余项，逐项排期」。核对在线 `main` HEAD `9b96a9f`（RELEASE 顶部 v0.3.35，自身 CI run `46107793098` / `46107793147` 双 job success）：日报 P1「下行选区块缩进」与 P2「块注释切换」已由 v0.3.35 落地且 12:30 回复闭环，按幂等跳过；P3 真实 arm64 `libproot.so` 随包需 NDK27 交叉编译 + arm64 真机，沙箱无 SDK/NDK/真机，维持阻塞；P5 阶段4/5/6 todo 无 assignee 属非仓库文件。本轮从 P4 拆出两个 VSCode 高频文本整理能力（缩进风格互转、选区行排序），均为纯 Kotlin 标准库内核、可离线单测，递增小版本至 **v0.3.36**，保持三条不变量（无 host root / 官方源 / 仅 arm64），非里程碑按惯例不建 tag/release。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/IndentationConvertModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：补齐 VSCode「Convert Indentation to Spaces / Tabs」。① 前导缩进先折算为视觉列（tab 跳到下一个 tabWidth 倍数、空格 +1），转空格整体替换为等宽空格、转 tab 替换为 `col/tabWidth` 个 tab 加 `col%tabWidth` 个空格，同宽度下往返一致；② 只动行首前导缩进，行内 tab/空格、字符串与代码语义一律不碰；③ 无选区（折叠光标）作用于全文，有选区仅处理覆盖行，选区结束恰在下一行行首时末行不计入；④ 选区偏移按行增量映射并夹紧到新行长度、CRLF/LF/CR 原样保留、UTF-16 code unit、tabWidth 非法回退 4、行数 2048 / 文本 200 万容量上限、失败安全幂等，零 Android/Compose/三方依赖。
- **新增 `core/editor/src/main/java/com/suicoco/core/editor/SortLinesModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：补齐 VSCode「Sort Lines Ascending / Descending」。① 对选区覆盖整行做稳定排序，比较键相同保持原相对顺序（降序用比较器反转而非排序后整体反转）；② 只交换行内容、行尾符按原位置保留，CRLF/LF/CR 混排文档排序后不漂移；③ ignoreCase 统一 lowercase 比较，空白行参与排序、不 trim 缩进；④ 无选区排序全文，选区结束在下一行行首时末行不计入，排序后选区收敛到「块首行起始 ~ 末行内容末尾」仍覆盖全部排序行；⑤ UTF-16、行数/文本容量上限、失败安全幂等，纯词法行交换、不调用 shell、不依赖 LSP。
- **接线 `app/.../ui/editor/EditorArea.kt`**：`CodeEditor` 签名与调用 45/45 一致。工具栏新增「⚒ 文本工具」展开横向滚动快捷栏（复用 `CaseBar` 布局，避免主工具栏拥挤），提供「⇥→空格 / 空格→⇥ / A→Z 升序 / Z→A 降序」四个点按按钮；缩进转换宽度复用 `IndentSelectionModel.optionsFor(text).safeTabWidth()` 与文档风格一致；所有变更经 `MainViewModel.updateContent` 回写，撤销树整步回退、选区同步，补全/minimap/查找高亮/大纲/折叠/行注释/块注释/自动配对/按词操作/多光标/指南线既有行为不变。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.36 双内核条目，标注缩进转换为行首词法变换（非 LSP 格式化）、行排序为整行词法交换（非语义排序）。
- **验证**：两个内核经 Kotlin 2.2.20 编译器真实编译并运行 **42 项断言全通过**（tab/空格视觉列互转与混合缩进、余数空格、行内 tab 不碰、CRLF/LF/CR 保留、部分选区与末行边界、UTF-16 中文、往返幂等、越界/非法宽度/超容量失败安全；升降序、ignoreCase、稳定排序、混排行尾符保留、空行与中文、部分选区与末行边界、已排序 no-op、超容量安全）；`EditorArea.kt` 按词法排除注释/字符串后花括号 376/376、圆括号 1059/1059、方括号 1/1 平衡，`CodeEditor` 调用参数与签名 45/45 一致；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK，未跑 Gradle。**CI 终态**：首轮 5 文件顺序提交触发的 run `46133678581`（最终内容 `ff8ccc56`）「编译安卓 APK」失败——`applyTextTool` 的 `when` 分支返回两个不同内核的 `Result` 类，公共类型退化为 `Any` 导致 `Unresolved reference: text`，已把四个分支统一映射为 `Triple<String, Int, Int>`（commit `ceb22494`）；期间多个 run 因 concurrency 串行化被 cancelled，非代码问题。终态以最终提交 `ceb22494` 的 `Build suicoco` run `46134340062`（completed/success）为准——「编译安卓 APK」与「构建 .suicj 插件」双 job 全绿，产物 `suicoco-debug-apk` **16,665,828 字节**（`sha256:4251b601…`，较 v0.3.35 的 16,652,040 增加 13,788 字节，证明两内核真实编译进包）+ `suicj-plugins` 8,061 字节（`sha256:b45421d3…`）。后续巡检以终态 run 为准，无需追查中间 run。
- **补充追溯（2026-11-29 00:09 巡检 P1）**：上方记的是源码终态 `ceb22494` 的 run `46134340062`；其后产物提交 `b968932c4` 另触发 `Build suicoco` run `46134737420`（completed/success，双 job 全绿）与 `build-plugins` run `46134737449`（success），产物 `suicoco-debug-apk` **16,665,825 字节** + `suicj-plugins` 8,060 字节，为当时在线 HEAD 终态。经 GitHub Actions API 逐项核实（run 存在、结论 success、产物字节数一致），两次构建差异仅来自产物提交元数据，v0.3.36 源码内容未变；后续巡检以本行与上方终态 run 共同为准，无需重复查证。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段文本选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.35 — 多行选区缩进 + 块注释切换：core:editor 双内核 + 编辑器接线

> 响应 2026-11-28 12:00 巡检日报（12:07 留言 `msg_a323805…`）P1「下行选区块缩进/反缩进」与 P2「块注释切换」。在线核对 `main` HEAD `c798d32`（RELEASE 顶部 v0.3.34，v0.3.34 自身 CI run `46074563971`/`46075400076` 双 job success）：`core/editor` 无 `IndentSelectionModel`/`BlockCommentModel`、架构 §7 与 RELEASE 无对应条目，确认两项未落地、不重复劳动。`AutoIndentModel`（v0.3.24）仅处理单行回车/Tab，`CommentModel`（v0.3.22）仅行注释 `//`/`#`/`--`，本次两项与既有内核职责正交：前者补多行选区整体缩进，后者补 `/* */` 等块注释切换。P3 真实 arm64 `libproot.so` 随包需 NDK27 交叉编译 + arm64 真机，沙箱无 SDK/NDK/真机，维持阻塞；P4 编辑器增强余项（原生多段选区/视图级折叠/LSP+DAP）属大工程、非单轮可闭环；P5 阶段4/5/6 todo 无 assignee 属非仓库文件。本轮按 P1+P2 落地，递增小版本至 **v0.3.35**，保持三条不变量（无 host root / 官方源 / 仅 arm64），非里程碑按惯例不建 tag/release。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/IndentSelectionModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：把 VSCode 高频的「选中多行后 Tab 整体缩进、Shift+Tab 整体反缩进」收敛为独立内核。① `Options` 由 `optionsFor` 从文档非空行推断：tab 前导占多数则 useTabs=true，否则取最小正前导空格数（1..8）为 tabWidth，非法回退 4；② 缩进对选区覆盖每行在行首插入一个单元（`\t` 或 tabWidth 空格，空行同样处理），反缩进每行去一个 tab 或至多 tabWidth 个前导空格、不足全删；③ 选区结束恰在下一行行首时末行不计入（与常见编辑器一致），选区偏移按「行内相对位移 + 该行之前累计增量」映射、反缩进吃掉的前导空格夹紧到行首；④ 偏移 UTF-16 code unit、CRLF/LF/CR 原样保留、中文按 code unit 计数，行数上限 2048、文本长度上限 200 万、空输入/越界/非法宽度失败安全幂等，零 Android/Compose/三方依赖，core 不依赖 feature 不变。
- **新增 `core/editor/src/main/java/com/suicoco/core/editor/BlockCommentModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：补齐块注释切换。① `tokensFor` 按扩展名推断符号对：C/Kotlin/Java/JS/TS/Go/Rust/CSS/SQL → `/* */`，HTML/XML/Vue/Svelte/Markdown → `<!-- -->`，Python → `""" """`，Shell/YAML/未知扩展名返回 null 不处理（有行注释无块注释）；② 有选区包裹选区、折叠光标扩到当前行（空行不处理）；③ 解除时要求跳过首尾空白后严格以 open 开头、close 结尾且其间有内容，删符号保留首尾空白；④ 包裹时把首尾空格/tab 留在符号对外、选区收敛到内层便于续输入，再次切换时自动向外扩展一层识别已包裹内容并解除；⑤ UTF-16 偏移、越界夹紧、空/非法符号对与超长文本失败安全幂等，与 `CommentModel` 行注释职责正交。
- **接线 `app/.../ui/editor/EditorArea.kt`**：顶层 `remember` 两个内核；`CodeEditor` 签名与调用 41/41 一致。有选区时 Tab/Shift+Tab 走块缩进内核、无选区保留 `AutoIndentModel` 单行原行为；工具栏新增「⇥ 缩进 / ⇤ 反缩进」（平板点按，与有选区 Tab 同效）；工具栏「/* 块注释」按钮与 Ctrl+Shift+A 共用 `toggleBlockComment()`，按文件类型推断符号对、无块注释语言静默跳过。所有文本变更经 `MainViewModel.updateContent` 回写，撤销树整步回退，选区随增删同步；补全/minimap/查找高亮/大纲/折叠/行注释/自动配对/按词操作/多光标/指南线既有行为不变。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.35 双内核条目，标注缩进为纯词法行首变换（非 LSP 格式化）、块注释为纯文本符号对切换（非 LSP 语义、不处理嵌套块注释）。
- **验证**：`IndentSelectionModel` 与 `BlockCommentModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **59 项断言全通过**（缩进风格推断、CRLF/LF/CR 拆行与选区偏移同步、部分选区/末行边界、空行缩进、反缩进不足宽度、中文 UTF-16、缩进-反缩进往返幂等、超长/越界失败安全；块注释符号对推断、包裹/解除/二次切换往返、首尾空白保留、折叠光标扩行、空行/无符号对 no-op、不匹配不误解除、中文 UTF-16、超长安全；单测初稿曾捕获并修正「包裹后选区在符号对内导致二次切换无法识别」与「行首空白被吞进符号对内」两处内核缺陷）；`EditorArea.kt` 按词法排除注释/字符串后花括号 352/352、圆括号 999/999、方括号 1/1 平衡，`CodeEditor` 调用参数与签名 41/41 一致；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK，未跑 Gradle。**CI 结果（本版自身 run）**：5 个文件顺序推送触发多个 run 被 concurrency 串行化，前序 run（`46107025673` 一次 build-plugins 竞态 failure、`46107029020`/`46107035134`/`46107113072` 被 cancelled）非代码问题；终态以最终提交 `0bcdcd54` 的 `Build suicoco` run `46107120419`（completed/success）为准——「编译安卓 APK」与「构建 .suicj 插件」双 job 全绿，产物 `suicoco-debug-apk` **16,652,040 字节**（较 v0.3.34 的 16,637,794 增加 14,246 字节，证明两个内核真实编译进包）+ `suicj-plugins` 8,059 字节；同 HEAD 的 `build-plugins` run `46107120523` success。后续巡检以终态 run 为准，无需追查中间 run。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段文本选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.34 — 自动配对括号/引号（Auto Closing Pairs）：core:editor 配对内核 + 编辑器输入接线

> 响应 2026-11-28 00:06 巡检日报（11-28 00:06 留言 `msg_e62b34…`）P1「自动配对括号/引号内核 + 编辑器输入接线」。在线核对 `main` HEAD `b59eaa9`（RELEASE 顶部 v0.3.33，双 job success）：`core/editor` 18 个内核无 AutoPair/AutoClose 类、`AutoPairModel.kt`/`AutoClosingModel.kt` 在线均 404、`ARCHITECTURE.md` §7 与 RELEASE 无自动配对条目，确认 P1 未落地、不重复劳动；P5（build.yml concurrency）已由 v0.3.33 落地，跳过；P4（v0.3.33 CI 回填）在本版一并补记（见下与 v0.3.33 验证段）；P2 真实 arm64 `libproot.so` 随包需 NDK27 交叉编译 + arm64 真机，沙箱无 SDK/NDK/真机，维持阻塞；P3 编辑器增强余项（原生多段选区 / 视图级折叠 / LSP+DAP）属大工程、非单轮可闭环。本轮按 P1 落地并顺带完成 P4，递增小版本至 **v0.3.34**，保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/AutoPairModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：把 VSCode 最高频的「键入左符号自动补右符号 / 键入右符号跳过 / 退格成对删除 / 选区包裹」收敛为独立内核，与 `BracketMatchModel`（v0.3.20，仅配对高亮与跳转）职责正交。① 配对表 `()` `[]` `{}` `""` `''` 与反引号，引号左右同字符、按「右侧同符号优先跳过」消歧，不处理 `<>` 避免泛型/比较歧义；② `afterChange` 比较 `onValueChange` 的 old/new：无选区单字符插入时以光标定位插入点、校验「new 去掉该字符 == old」消歧连续相同字符，左符号则在其后插入右符号并把光标留中间，右符号且右侧恰为同一符号则只前移光标不改文本，非配对字符/删除/IME 多字符/粘贴/选区保留均返回 null 交还默认行为；③ 有选区被单个左符号替换时包裹选区内容并保留内部选区便于连续输入；④ `onBackspace` 在光标处于 `(|)` / `"|"` 成对符号中间时一次删掉两个，有选区/不成对/越界不接管；⑤ 偏移按 UTF-16 code unit（与 `TextFieldValue.selection` 一致），CRLF/LF/CR 不解析行结构、换行字节原样保留，越界夹紧、空输入/超 200 万字符失败安全、纯函数幂等，零 Android/Compose/三方依赖，core 不依赖 feature 不变。
- **接线 `app/.../ui/editor/EditorArea.kt`**：顶层 `remember { AutoPairModel() }` 并作为参数传入 `CodeEditor`（签名与调用 36/36 一致）；`BasicTextField.onValueChange` 先比较上一次 `fieldValue` 与本次 `next`，内核返回配对结果则采用其文本与选区、否则保留 BasicTextField 默认行为（IME/粘贴/删除/选区拖拽不受影响）；`onKeyEvent` 新增普通 Backspace（非 Ctrl，与 Ctrl+Backspace 按词删除分支互斥）调用 `onBackspace`，成对时一次删两个、否则交还默认退格。所有文本变更经 `MainViewModel.updateContent` 回写，撤销树整步回退、补全/minimap/查找高亮/大纲/折叠/注释/指南线/按词操作既有行为不变。
- **P4 补记 v0.3.33 自身 CI 结果**：v0.3.33 终态源码提交 `d4c5f93` 的 `Build suicoco` run `46030449319`（completed/success）双 job 全绿，产物 APK 16,635,407 字节 + suicj 8,063 字节，`build-plugins` run `46030449253` success；新 `concurrency` 组生效后两个紧邻 commit 的 4 个 run 全部 success、无 429/cancelled。已在 v0.3.33 条目验证段与本节同步补记，消除追溯歧义。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.34 自动配对括号/引号条目，标注为纯词法启发式（非 LSP 语义配对/标签补全）。
- **验证**：`AutoPairModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **84 项断言全通过**（配对表 6 类符号、左符号补全与 UTF-16/CRLF 偏移、右符号跳过与不匹配不接管、IME/粘贴/删除不放行、选区包裹、成对退格、越界夹紧与超长文本失败安全、幂等；单测初稿曾捕获并修正「引号左右同字符误判为跳过」1 处内核缺陷及若干测试预期口径错误）；`EditorArea.kt` 按词法排除注释/字符串后花括号 337/337、圆括号 955/955、方括号 1/1 平衡，`CodeEditor` 调用参数与签名 36/36 一致；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK，未跑 Gradle。**CI 结果补记（本版自身 run）**：本版终态源码提交 `a3e52da6` 的 `Build suicoco` run `46074563971`（completed/success）「编译安卓 APK」与「构建 .suicj 插件」双 job 全绿，产物 `suicoco-debug-apk` 16,637,794 字节（较 v0.3.33 的 16,635,407 增加 2,387 字节，证明 AutoPairModel 内核与 EditorArea 接线真实编译进包）+ `suicj-plugins` 8,063 字节；4 个紧邻 commit 触发的多个 run 因 concurrency 串行化，前序 run（`46074547475`/`46074552430`/`46074557741`）被收敛为 cancelled/failure，最终以 HEAD `a3e52da6` 的干净 run `46074563971` 为准，后续巡检无需再追查中间 run。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段文本选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.33 — CI 追溯性与并发防护：回填 v0.3.31 CI 结果 + build.yml 加 concurrency 组

> 响应 2026-11-28 00:00 巡检（对 11-27 18:00 日报 `msg_0ec8df…` 的答复）P1「回填 v0.3.31 自身 CI 结果」与 P5（低）「build.yml 补 concurrency 组」。在线核对 `main` HEAD `d109a6e`（RELEASE 顶部 v0.3.32）：P1 所指 v0.3.31 条目「验证」段仍写"以 v0.3.30 run `45903353672` 为准"，确认未回填；P5 所指 `build.yml` 无 `concurrency`、`build-plugins.yml` 有，确认未落地。P2 真实 arm64 `libproot.so` 随包需 NDK27 交叉编译 + arm64 真机，沙箱无 SDK/NDK/真机，维持阻塞；P3 编辑器增强余项（原生多段选区 / 视图级折叠 / LSP+DAP）属大工程、非单轮可闭环（上一轮 v0.3.32 已落地按词移动/删除）；P4 阶段4/5/6 todo 无 assignee 属非仓库文件。本轮按 P1 + P5 落地，递增小版本至 **v0.3.33**，保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **P1 回填 `RELEASE.md` v0.3.31 条目验证段**：本版源码提交 `73fe098` 的 `Build suicoco` run `45937764933`（completed/success）「编译安卓 APK」与「构建 .suicj 插件」双 job 全绿，产物 `suicoco-debug-apk` 16,633,486 字节 + `suicj-plugins` 8,063 字节；`build-plugins` run `45937765004` success。按 v0.3.29/v0.3.30 口径把原"以 v0.3.30 run `45903353672` 为准"替换为上述本版 run 与产物大小，消除追溯歧义，后续巡检无需再追查该 run。经 REST API 逐项核实：`45937764933` status=completed / conclusion=success、artifacts APK 16,633,486 B + suicj 8,063 B，`45937765004` success，与回填值逐字一致。
- **P5 改 `.github/workflows/build.yml` 加 `concurrency` 组**：在 `on:` 与 `jobs:` 之间新增 `concurrency: group: build-${{ github.ref }}`、`cancel-in-progress: false`，与 `build-plugins.yml` 的 `build-plugins-${{ github.ref }}` 分组彼此独立（各串行化自身 workflow、互不取消），消除历史上多个 commit 紧邻推送时同一 workflow 并发争抢导致 Maven Central 429 / run cancelled 的隐患；正在进行的产物提交不被中断，既有发布行为不变。
- **验证**：推送前经 REST API 将线上 `RELEASE.md`、`build.yml` 与本地工作区逐字比对一致（无他人改动覆盖风险），回填的 run 号与产物字节数经 Actions API 复核；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过；`build.yml` 修改前后仅新增顶层 `concurrency` 键，jobs（`build-apk` / `build-plugins`）与步骤不变。本地无 JDK21/Android SDK，未跑 Gradle；本轮仅改 Markdown 与 CI YAML、不触碰 APK 源码，构建健康度以线上最近一次双 job success 为准。**CI 结果补记（2026-11-28 22:10 优化轮，响应 11-28 00:06 日报 P4）**：本版终态源码提交 `d4c5f93` 的 `Build suicoco` run `46030449319`（completed/success）双 job 全绿，产物 `suicoco-debug-apk` 16,635,407 字节 + `suicj-plugins` 8,063 字节；`build-plugins` run `46030449253` success。前一源码提交 `b6a3ae9b` 的 run `46030418905` 亦 success（APK 16,635,407 B + suicj 8,061 B）。新 `concurrency` 组已生效：两个紧邻 commit 的 4 个 run 全部 completed/success，无 429/cancelled 噪音，消除了历史并发争抢隐患；此前"构建健康度以线上最近一次双 job success 为准"的占位口径已由本版自身 run 取代，后续巡检无需再追查历史 run。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段文本选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.32 — 按词移动与按词删除（Word Movement）：core:editor 词块内核 + 编辑器快捷键/工具栏接线

> 响应 2026-11-27 12:00 巡检日报（12:06 留言 `msg_4396eed…`）P3「编辑器增强余项」。在线核对 `main` HEAD `e7d914d`（RELEASE **v0.3.31**）：日报 P1「安装文档 rootfs 来源」已由上一轮 v0.3.31 落地（提交 `189b852`/`73fe098`，按幂等跳过）；P2 真实 arm64 `libproot.so` 随包需 NDK27 交叉编译 + arm64 真机，沙箱无 SDK/NDK/真机，维持阻塞；P4 阶段4/5/6 todo 无 assignee 属非仓库文件；P5 版本口径已沿用单干净 run 记录。P3 所列原生多段选区 / 视图级折叠 / LSP+DAP 属大工程、非单轮可闭环，本轮沿用项目惯例从中挑一个可离线单测、CI 安全、未重复的 VSCode 高频基础能力——按词移动/删除落地，并递增小版本至 **v0.3.32**，保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/WordMovementModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：把 VSCode 最高频的「按词导航 + 按词删除」收敛为独立内核。① 字符分三类——空白（`isWhitespace`）、词字符（letter/digit/underscore）、其它标点，连续同类非空白视为一个词块，边界落在类别切换处；② `wordLeft`/`wordRight` 先跨过紧邻空白再跨过同类词块，返回块首/块尾（开区间端点），有选区时左移取 `selStart`、右移取 `selEnd`；③ `wordRangeAt` 取光标所在或紧邻左侧词块的半开区间，落在空白且左侧亦空白时返回 null；④ `deleteWordBefore`/`deleteWordAfter` 有选区则删整个选区（退格语义）、无选区则删左/右词块（含紧邻空白），返回新文本与光标偏移；⑤ UTF-16 code unit 偏移口径，与 `CursorLayoutModel`/`CaseModel` 一致，CRLF/LF/孤立 CR 按空白同口径处理、不破坏换行字节，越界偏移夹紧、空输入/超 200 万字符/无可删内容失败安全返回 null，纯函数幂等，零 Android/Compose/三方依赖，core 不依赖 feature 的约束不变。
- **接线 `app/.../ui/editor/EditorArea.kt`**：`BasicTextField` 的 `onKeyEvent` 新增 **Ctrl+←/→** 按词移动光标、**Ctrl+Backspace / Ctrl+Delete** 删左/右侧词块；工具栏新增「← 词 / 词 → / ⌫ 词 / ⌦ 词」四按钮供平板无物理键盘时点按，与快捷键共用顶层 `wordModel` 与 `applyWord()` 路径。移动仅改 `TextFieldValue.selection`、不触碰文本与撤销树；删除经 `MainViewModel.updateContent` 回写，撤销树可整步回退，补全/minimap/查找高亮/大纲/折叠/注释/指南线既有行为不变；空文本、边界无可删内容、非法 kind 均不拦截按键、不改文档。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.32 按词移动与删除条目，标注为纯词法启发式（非 LSP 语义移动/重命名）。
- **验证**：`WordMovementModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **70 项断言全通过**（词块边界与标点块、wordLeft/wordRight 跨空白与同类块、CRLF/LF/CR 同口径、UTF-16 中文词块、wordRangeAt、删除左/右词块与选区、重复删除到空、往返幂等、超长文本与越界失败安全；单测初稿曾捕获并修正 9 处预期口径错误）；`EditorArea.kt` 按词法排除注释/字符串后花括号 332/332、圆括号 942/942、方括号 1/1 平衡，`CodeEditor` 调用参数与签名 35/35 一致；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK，未跑 Gradle；本轮 Kotlin 源码改动以在线 GitHub Actions 为准：连续推送触发多个 run（含 1 个 `cancelled`），最终以单一干净 `workflow_dispatch` run `45980292600`（HEAD `99d409d`）为准，「编译安卓 APK」与「构建 .suicj 插件」**双 job success**，产物 `suicoco-debug-apk` **16,635,407 字节**（较 v0.3.31 的 16,633,486 增加 1,921 B，证明按词内核与接线真实编译进包）+ `suicj-plugins` 8,062 字节；后续巡检无需再追查中间并发 run。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段文本选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.31 — 安装设计文档 rootfs 来源纠偏：统一 cdimage.ubuntu.com 官方 ubuntu-base + SHA-256 强校验

> 响应 2026-11-27 05:59 巡检日报（06:05 留言）P3「修正安装设计文档的 rootfs 来源」。在线核对 `main` HEAD `21495a877`（RELEASE **v0.3.30**）：日报 P1「v0.3.29 CI 结果补记」与 P2「缩进指南线」已由上一轮 v0.3.30 落地（提交 `d621edb`/`efe4be0`/`97ee597`/`9f91ed1`，最终 HEAD `a6afc42`/`21495a8`），按幂等跳过；P4 真实 arm64 `libproot.so` 随包需 NDK27 交叉编译 + arm64 真机，沙箱无 SDK/NDK/真机，维持阻塞；P5 BasicTextField 原生多段选区 / 视图级折叠 / LSP+DAP 工程量大、非单轮可闭环；P6 阶段4/5/6 todo 无 assignee 属非仓库文件。本轮按 P3 落地并递增小版本至 **v0.3.31**，保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **修正 `docs/INSTALLER_DESIGN.md` §3 表格步骤 1 来源**：由滞后的 `archive.ubuntu.com 官方源` 改为 `cdimage.ubuntu.com 官方 ubuntu-base（SHA-256 强校验）`；表格下新增「步骤 1 来源说明」——明确 rootfs 固定取自 `ubuntu-base-24.04.5-base-arm64.tar.gz`（`DistroProfile.UBUNTU_2404.downloadUrl`），与 `scripts/install-ubuntu-minimal.sh` 下载源一致；官方 `SHA256SUMS` 校验值内置 `DistroProfile.UBUNTU_2404.sha256`，`RootfsManager.download` 下载后强制比对，不匹配即删除归档并抛错（非「尽力而为」校验）；`archive.ubuntu.com` 仅作为步骤 2～4 的 apt 软件包源，不是 rootfs 镜像来源。此前 §6 已写对 cdimage 来源，§3 表格滞后一个版本，本轮消除同一文档内的自相矛盾。
- **修正 §6 校验归属措辞**：原文把 SHA-256 校验写在 `RootfsManager.extract` 名下；实际强校验发生在 `RootfsManager.download`（比对 `profile.sha256`，失败即删除缓存并抛 `RuntimeException`），`extract` 只负责纯 Kotlin tar 解析与路径穿越防护。按真实实现拆分表述，避免误导后续维护者。
- **核对基准 `core/distro/src/main/java/com/suicoco/core/distro/DistroModels.kt`**：`UBUNTU_2404.downloadUrl` 已为 cdimage ubuntu-base 24.04.5 arm64、`sha256` 内置官方值（`a91d5a93…`），与脚本、文档三方口径一致，无需改动源码；本轮为纯文档修正，不影响构建。
- **验证**：`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过（退出码 0）；全仓（排除 `legacy-web-prototype/`）检索 `archive.ubuntu.com 官方源` 命中 **0**，错误提法无残留；文档步骤 1 URL 与 `DistroModels.kt` 常量逐字一致。本地无 JDK21/Android SDK，未跑 Gradle；本轮仅改 Markdown。**CI 结果补记（2026-11-28 v0.3.33 巡检 P1）**：本版源码提交 `73fe098` 的 `Build suicoco` run `45937764933`（completed/success）「编译安卓 APK」与「构建 .suicj 插件」双 job 全绿，产物 `suicoco-debug-apk` 16,633,486 字节 + `suicj-plugins` 8,063 字节，`build-plugins` run `45937765004` success；此前"以 v0.3.30 run `45903353672` 为准"系追溯占位，本版自身构建已核实，后续无需再追查该 run。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段文本选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.30 — 缩进指南线（Indent Guides）：core:editor 竖线内核 + 编辑器视觉层叠加

> 响应 2026-11-26 23:59 巡检日报（11-27 00:09 留言）P1「缩进指南线」。在线核对 `main` HEAD `fbb0c1d34f`（RELEASE **v0.3.29**，README/RELEASE 已含 v0.3.29 提交）：`core/editor` 17 个内核与 `docs/ARCHITECTURE.md` §7 均无 indent guide 实现，确认未重复；日报 P4「v0.3.29 CI 结果补记」已在本版回填（run `45855396591` 双 job success），按幂等不再单列；P2 真实 arm64 `libproot.so` 随包需 NDK27 交叉编译 + arm64 真机，沙箱无 SDK/NDK/真机，维持阻塞；P3 BasicTextField 原生多段选区 / 视图级折叠 / LSP+DAP 工程量大、非单轮可闭环；P5 阶段4/5/6 todo 无 assignee 属非仓库文件。本轮按 P1 落地并递增小版本至 **v0.3.30**，保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/IndentGuideModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：把 VSCode 的缩进参考竖线收敛为独立内核。① 视觉列按等宽字体计——空格 +1、tab 对齐到下一个 tabWidth 倍数（1..8 合法，其余回退默认 4），遇首个非空白即停；② 每行 guide 列为 `0, tabWidth, 2*tabWidth, …` 且严格小于缩进宽度，空行 / 纯空白行跳过；③ `runsOf` 把相邻行同列合并为连续竖直段 `GuideRun(column, startLine, endLine)`，按 (startLine, column) 稳定排序；④ 行数上限 4000、每行列数上限 64、总段数上限 12000，空输入 / 非法 tabWidth 失败安全，纯函数幂等（同输入输出恒定），零 Android/Compose/三方依赖，core 不依赖 feature 的约束不变。
- **接线 `app/.../ui/editor/EditorArea.kt`**：`CodeEditor` 的 `decorationBox` 在 `inner()` 之后叠加指南线层——每个 `GuideRun` 用 `Box+offset+width(1.dp)+height+background(FgDim 0.30)` 画一条竖线，坐标口径与 caret / 选区高亮完全一致（`textStartPx/textTopPx + charWidthPx/lineHeightPx`），随文本重组自动刷新；无 `clickable`/`pointerInput`，不拦截键盘与触摸输入。`EditorArea` 顶层 `remember { IndentGuideModel() }`，与折叠/大纲/自动缩进/大小写转换等既有内核并列，仅作视觉指示、不写回缓冲区，撤销树/补全/minimap/查找高亮行为不变。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.30 缩进指南线条目，标注为纯词法视觉指示（非 LSP 语义缩进）。
- **验证**：`IndentGuideModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **56 项断言全通过**（CRLF/LF/CR 拆行、空格/tab/混合缩进与 tabWidth 边界、纯空白行跳过、逐行 guide 列、连续段合并与空行打断、缩进递减闭合、200 行幂等与稳定排序、5000 行容量上限不崩溃，单测曾捕获并修正「纯空白行误产生 guide」1 处真实缺陷）；`EditorArea.kt` 按词法排除注释/字符串后花括号 315/315、圆括号 899/899、方括号 12/12 平衡，`CodeEditor` 调用参数与签名 32/32 一致；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK。**CI 结果（2026-11-26 末轮）**：本版源码随连续推送触发多个 run，其中数个因并发争抢触发 Maven Central 429 / 竞态取消；最终以单一干净 `workflow_dispatch` run `45903353672`（HEAD `f609d24dac67`）为准，「编译安卓 APK」与「构建 .suicj 插件」**双 job success**，产物 `suicoco-debug-apk` **16,633,487 字节** + `suicj-plugins` 8,061 字节，证明本版 Kotlin 改动真实编译通过；后续巡检无需再追查中间 run 的 429/cancelled。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段文本选区与视图级行折叠、LSP 与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.29 — 版本可追溯性：README 补齐「仅阶段里程碑建标」约定

> 响应 2026-11-26 18:00 巡检日报（18:08 留言）P4「版本可追溯性」。在线核对 `main` HEAD `f7acb25`（RELEASE **v0.3.28**）：P1「大小写转换」已由上一轮上线（`75343a4`/`af08bfe`/`ec7f233`/`ae671c9`/`50a23b5`/`5364c7c`，`CaseModel.kt` + 编辑器快捷栏/Ctrl+Shift+U/L + 文档，v0.3.28 CI 双 job success，APK 16,629,639 字节），按幂等跳过；P2「真实 arm64 `libproot.so` 随包」需 NDK27 交叉编译 + 真机端到端，沙箱无 SDK/NDK/真机，维持阻塞；P3「BasicTextField 原生多段选区 / 视图级折叠 / LSP+DAP」工程量大、非单轮可闭环；P5「阶段4/5/6 todo 无 assignee」非仓库文件，成员仅所有者一人，维持现状。本轮按 P4 落地并递增小版本至 **v0.3.29**，保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **改动 `README.md`**：新增「版本标记」小节，与 RELEASE.md 顶部 2026-11-22 惯例书面确认保持一致——仅对外发布里程碑建 Git tag / GitHub Release（当前 `v0.3.4`），功能小版本 `v0.2.5`～`v0.3.x` 只记入 RELEASE.md、随 `main` 推进，不逐个建标；版本追溯以 RELEASE.md 条目与对应提交为准，改逐版建标需单独立项。此前 README 未提及该约定，读者易把 RELEASE 中 v0.3.12～v0.3.28 无 tag 误判为遗漏，本轮补齐后两处文档口径统一。
- **验证**：`bash scripts/verify-plugin.sh` 4 个官方 `.suicj`（hello / C-C++ / Java / Python）全通过；README 与 RELEASE 顶部版本标记表述逐字交叉核对一致，README 内 `RELEASE.md` 相对链接可达。本地无 JDK21/Android SDK，完整 Compose/APK 编译以在线 GitHub Actions 上一轮 v0.3.28 run `45799393928` 双 job success 为准，本轮仅改 Markdown 不影响构建。**CI 结果补记（2026-11-26 23:59 巡检 P4）**：本版（`bc2792447c`/`a5b43fe6b0dc`）的 `Build suicoco` run `45855396591` 已由 in_progress 转为 **completed / success**，「编译安卓 APK」与「构建 .suicj 插件」双 job 全绿；`build-plugins` run `45855397220` 亦 success。此后在线核对无需再追查该 run 状态。
- **未闭环**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段文本选区与视图级行折叠、LSP（语义级大纲/折叠/配对/重命名/跳转/注释/格式化）与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.28 — 大小写转换（Transform Case）：core:editor 文本转换内核 + 编辑器快捷栏/快捷键接线

> 响应 2026-11-26 12:00 巡检日报（12:02 留言）P1「大小写转换」。在线核对 main HEAD `7bdd9151`（源码 `d1e0e019`，RELEASE **v0.3.27**）：`core/editor` 无 `CaseModel.kt`、`EditorArea.kt` 仅有查找栏「Aa」大小写敏感切换，确认未重复；日报 P4「CI `upload-artifact@v5` Node 20 告警」已由上一轮升级 v6 落地并验证告警清零，按幂等跳过；P2 真实 arm64 `libproot.so` 随包需 NDK27 交叉编译 + arm64 真机，沙箱无 SDK/NDK/真机，维持阻塞；P3 BasicTextField 原生多段选区/视图级折叠与 LSP/DAP 工程量大、非单轮可闭环；P5 todo 无 assignee 属非仓库文件。本轮按 P1 落地并递增小版本至 **v0.3.28**，保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/CaseModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：把 VSCode 常用的大小写转换收敛为独立内核。① 支持 7 种操作——转大写 `UPPER`、转小写 `LOWER`、首字母大写（句首式，仅首词）`CAPITALIZE`、标题式（每词首字母）`TITLE`、驼峰 `CAMEL`、蛇形 `SNAKE`、短横线 `KEBAB`；② 有选区时对整段生效，无选区时由 `wordRangeOf` 取光标所在/紧邻左侧的标识符词，落在纯分隔符上则失败安全返回 null；③ 逐行处理选区，CRLF / LF / 孤立 CR 逐字节保留，不跨行合并单词；直接改大小写的操作保留全部非字母字符，词式操作仅重建每行首个词到末个词之间的片段，片段外标点与行尾原样保留；④ 标识符按大小写边界拆分（`helloWorld`、`HTTPServer`、`XMLHttpRequest`、`foo2Bar` 均能正确分词）；⑤ UTF-16 偏移口径、越界夹紧、空输入/非法操作/超 64K 选区失败安全，纯函数幂等，零 Android/Compose/三方依赖，core 不依赖 feature 的约束不变。
- **接线 `app/.../ui/editor/EditorArea.kt`**：工具栏新增「Aa 大小写」开关，展开快捷栏提供 7 个按钮（ABC 大写 / abc 小写 / Aa 首字母 / Aa 标题 / camel 驼峰 / snake 蛇形 / kebab 短横线），平板无物理键盘也可点按；`BasicTextField` 的 `onKeyEvent` 新增 **Ctrl+Shift+U** 转大写、**Ctrl+Shift+L** 转小写，其余风格走快捷栏以免占用常用编辑组合键。工具栏与快捷键共用 `applyCase()`，取当前选区或光标词调用内核，结果经 `MainViewModel.updateContent` 回写——撤销树可整步回退，补全/minimap/查找高亮自动刷新；转换后保持新片段选中，便于连续切换风格。查找栏原有「Aa」仅表示忽略大小写开关，与本文本转换入口互不混淆。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.28 大小写转换条目，标注为纯文本词法处理（非 LSP 语义重命名/重构）。
- **验证**：`CaseModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **102 项断言全通过**（7 种转换、光标词定位、边界与标点/换行保留、中文 UTF-16、大小写边界分词、夹紧与反向区间、空输入/非法操作/超容量失败安全、重复执行幂等）；`EditorArea.kt` 按词法排除注释/字符串后花括号 309/309、圆括号 880/880、方括号 1/1 平衡，`CodeEditor` 调用参数与签名 31/31 一致；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK，完整 Compose/APK 编译以在线 GitHub Actions 为准：最终源码提交 `50a23b5bd4` 的 run `45799393928`「编译安卓 APK」与「构建 .suicj 插件」**双 job success**，产物 `suicoco-debug-apk` 16,629,639 字节、`suicj-plugins` 8,060 字节；日志中无 Node 20 / `upload-artifact@v5` 弃用告警（仅既有 Compose `Icons.Filled.InsertDriveFile` 废弃提示）。中间提交因连续推送出现 2 次 build-plugins 竞态失败/cancelled，以最终 HEAD 双 job 全绿为准。
- **未闭环（仍阻塞/待后续）**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段文本选区与视图级行折叠、LSP（语义级大纲/折叠/配对/重命名/跳转/注释/格式化）与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件，成员仅所有者一人）。本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.27 — CI 运行时升级：`upload-artifact` v5 → v6，清除 Node 20 弃用告警

> 响应 2026-11-26 05:59 巡检日报（06:03 留言）P4「CI 告警」。在线基线 HEAD `0198b523`（源码 `07af48ce`，RELEASE **v0.3.26**）：日报 P1「行操作」已由上一轮 06:13 回复先行落地为 v0.3.26（在线 `LineOperationsModel.kt` 为 200、CI run `45710172502` 双 job success），按幂等跳过；P2 真实 arm64 `libproot.so` 随包仍受缺 NDK27/SDK/真机阻塞；P3 BasicTextField 原生多段选区、视图级行折叠与 LSP/DAP 工程量大、非单轮可闭环。本轮只处理可安全落地的 P4，保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **改动 `.github/workflows/build.yml`**：两处 `uses: actions/upload-artifact@v5` 改为 `@v6`（APK 上传与 `.suicj` 插件包上传）。依据上一轮 run `45710172502` 日志，v5 触发 `Node.js 20 is deprecated ... forced to run on Node.js 24: actions/upload-artifact@v5` 告警；v6 官方发布说明确认 `runs.using: node24` 原生运行时、`name`/`path` 输入不变、最低 Actions Runner 2.327.1（GitHub 托管 `ubuntu-24.04` 满足），并修复 punycode 弃用告警。`actions/checkout@v5`、`actions/setup-java@v5` 已是 node24，未改动；另一条 `.github/workflows/build-plugins.yml` 未使用 upload-artifact，未改动。
- **验证**：本地 YAML 解析通过（jobs: `build-apk` / `build-plugins`）；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。推送提交 `ab5912e8` 后在线 Actions：run `45752897593`（Build suicoco）与 `45752897549`（build-plugins）**双 job success**，产物 `suicoco-debug-apk` 16,614,940 字节、`suicj-plugins` 8,059 字节；两份新日志中检索 `Node.js 20 is deprecated` / `upload-artifact@v5` 命中 **0**，告警已清除。本地无 JDK21/Android SDK，完整 Compose/APK 编译以在线 CI 为准。
- **未闭环**：P2（真实 arm64 proot 随包 + 真机端到端）与 P3（原生多段选区 / 视图级折叠 / LSP+DAP）维持原状；本轮无新阶段版本，按惯例不建 tag/release。

## v0.3.26 — 行操作（Line Operations）：core:editor 移动/复制/删除行内核 + 编辑器快捷键与工具栏接线

> 响应 2026-11-26 00:11 巡检日报（11-25 23:59 轮次）P1「行操作：上下移动行 / 复制行 / 删除行」。在线核对：main HEAD `50162a7`，RELEASE **v0.3.25**，`LineOperationsModel.kt` 在线 404 且 `EditorArea.kt` 无 `moveLine`/`duplicateLine`/`deleteLine` 命中，确认未重复；v0.3.24 自动缩进与 v0.3.25 跳转行均已由前两轮落地，按幂等原则跳过。日报 P0「v0.3.25 CI 收敛」已确认：run `45651148319`（2026-11-25T16:07Z，源码 `f12eba4`/`1428f7a`）两个 job「编译安卓 APK」「构建 .suicj 插件」均 success，`suicoco-debug-apk`（约 16.6 MB）与 `suicj-plugins` 产物齐全，无阻塞。P2「真实 arm64 `libproot.so` 随包」需 NDK27 交叉编译 + arm64 真机，沙箱无 SDK/NDK/真机，维持阻塞；P3「BasicTextField 原生多段选区 / 视图级折叠 / LSP+DAP」与 P4「阶段4/5/6 todo 无 assignee」非单轮可闭环，维持现状。本轮按 P1 落地行操作并递增小版本为 **v0.3.26**，保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/LineOperationsModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：把 VSCode 最高频的基础行编辑收敛为独立内核。① `apply(text, startLine, endLine, caret, op)` 统一支持上移/下移/复制/删除，行号 0-based、选区覆盖的多行整块处理；② 文档拆为「行内容 + 行间换行符」，行操作只重排行内容、换行符留在位置，因此 CRLF / LF / 孤立 CR 混排与行尾换行原样保留，行首缩进随内容整体移动不重算；③ 复制块在块后插入副本并补齐 size 条换行符（模板取块所在位置的原分隔符，末行兜底前一条或 LF）；④ 删除块同步删掉 size 条分隔，块首为 0 时删块内及块后、否则删块前及块内，保持「剩余分隔数 = 剩余行数 - 1」；⑤ 光标随块移动/增删同步——块内光标跟块走、被跨越的光标落到对应位置、列夹紧到新行长度；⑥ 越界行号/光标夹紧，空文本、非法操作、超 4096 行一律返回 null（失败安全幂等），偏移与列按 UTF-16 code unit 计，零 Android/Compose/三方依赖，core 不依赖 feature 约束不变；另提供 `lineCount`/`lineOfOffset`/`lineStartOf`/`offsetOf` 辅助 API。
- **接线 `app/.../ui/editor/EditorArea.kt`**：`BasicTextField` 的 `onKeyEvent` 新增 Alt+↑/↓（上下移动行）、Ctrl+D（复制行）、Ctrl+Shift+K（删除行），工具栏新增「↑ 行 / ↓ 行 / ⧉ 复制 / ✕ 删行」四个按钮（平板无物理键盘时可点按），共用顶层 `LineOperationsModel` 与 `applyLineOp` 执行路径；快捷键与工具栏均取当前选区（或光标）覆盖的首末行，结果经 `MainViewModel.updateContent` 回写——撤销树可整步回退，补全/minimap/查找高亮/大纲/自动缩进/跳转行既有行为全部不变；空输入、边界不可移动（首行上移/末行下移）与非法操作不拦截按键、不改文档。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.26 行操作条目，标注为纯文本行级操作（非 LSP 语义级重构）。
- **验证**：`LineOperationsModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **70 项单测全通过**（上移/下移单块与多块、边界阻断、越界夹紧与反向区间、CRLF/LF/CR 与混排换行保留、复制首行/末行/多行/尾换行、删除首行/末行/全部/唯一行、光标映射与夹紧、UTF-16 中文偏移交叉验证、超容量与非法操作失败安全、复制-删除/移动往返幂等）；`EditorArea.kt` 按词法排除注释/字符串后花括号 286/286、圆括号 823/823、方括号 1/1 平衡，新增符号引用与 `CodeEditor` 调用参数/签名一致性静态核对通过；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK，完整 Compose/APK 编译以在线 GitHub Actions 为准。
- **未闭环（仍阻塞/待后续）**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段文本选区与视图级行折叠、LSP（语义级大纲/折叠/配对/重命名/跳转/注释/格式化）与 DAP、CI `upload-artifact` Node 版本告警评估、阶段4/5/6 todo 无 assignee（非仓库文件，成员仅所有者一人）。

## v0.3.25 — 跳转到指定行（Go to Line）：core:editor 行号内核 + 编辑器 Ctrl+G 输入栏接线

> 响应 2026-11-25 18:08 巡检日报（18:00 轮次）P1「Ctrl+G 跳转到指定行」。在线核对：main HEAD `e3b41d9`（源码 `0f28abba`，RELEASE **v0.3.24**），日报发布后主代理已把 12:00 轮次 P3 的自动缩进以 5 个提交（18:09–18:10）推送上线、`GoToLineModel.kt` 在线不存在，确认 P1 未重复且 v0.3.24 已完成，按幂等原则跳过。P2「真实 arm64 `libproot.so` 随包」需 NDK27 交叉编译 + arm64 真机，沙箱无 SDK/NDK/真机，维持阻塞；P3「BasicTextField 原生多段选区 / LSP+DAP」工程量大、非单轮可闭环，维持后续；P4「CI `upload-artifact@v5` Node 20 告警」双 job 仍 success，升级有破坏已打通构建风险，留专门窗口评估；P5「todo 无 assignee」非仓库文件、成员仅所有者一人，维持现状。本轮按 P1 落地跳转行并递增小版本为 **v0.3.25**，保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/GoToLineModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：把 VSCode 最高频的导航能力「按行号/行:列跳转」收敛为独立内核。① `parse` 解析 `行` 或 `行[:列]`（分隔符 `:` / `,`，列省略取第 1 列），两端空白忽略，1-based 正整数，多分隔符/非数字/0/负数/超长一律失败返回 null；② 1-based → 0-based，`resolve` 按文档行数把行号夹到末行、列夹到该行行尾，并用 `clamped` 标记供 UI 提示；③ CRLF / LF / 孤立 CR 均算一次换行，offset 停在 CRLF 中间仍属上一行行尾；④ 偏移与列均按 UTF-16 code unit 计，与 `CursorLayoutModel` 口径一致；⑤ 空文本、越界行/列、非法输入全部失败安全幂等，无隐藏状态，零 Android/Compose/三方依赖，core 不依赖 feature 约束不变。
- **接线 `app/.../ui/editor/EditorArea.kt`**：编辑器 `onKeyEvent` 拦截 Ctrl+G 打开跳转行输入栏（复用 `FindBar` 同款 `WidgetBg`/`InputBg` 样式与 `FocusRequester`，回车确认、Esc 关闭），工具栏新增「:# 转到行」按钮以便平板无物理键盘时点按；输入经内核解析后仅产出光标偏移，复用 `CursorLayoutModel.lineColumnOf` 反算行号并走查找/大纲同款 `animateScrollTo` 滚动锚点，光标经 `TextFieldValue.selection` 移动——**不改动文本内容**，撤销树/补全/minimap/查找高亮/大纲/自动缩进既有行为全部不变；非法输入只显示提示、不改文档。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.25 跳转行条目，标注为纯内核定位（非 LSP 语义跳转）。
- **验证**：`GoToLineModel` 与 `CursorLayoutModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **71 项单测全通过**（parse 合法/非法输入、CRLF/LF/CR 行数、偏移与行尾夹紧、resolve 标志与幂等、8 组与 `CursorLayoutModel.lineColumnOf` 的交叉验证）；`EditorArea.kt` 按词法排除注释/字符串后花括号 272/272、圆括号 784/784、方括号 1/1 平衡，`CodeEditor` 调用参数与签名（含 `onOpenGoToLine`/`gotoOffset`/`gotoTick`）一致性静态核对通过；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK，完整 Compose/APK 编译以在线 GitHub Actions 为准。
- **未闭环（仍阻塞/待后续）**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段文本选区与视图级行折叠、LSP（语义级大纲/折叠/配对/重命名/跳转/注释/格式化）与 DAP、CI `upload-artifact` Node 版本告警评估、阶段4/5/6 todo 无 assignee（非仓库文件，成员仅所有者一人）。

## v0.3.24 — 自动缩进（Auto Indent）：core:editor 缩进内核 + 编辑器 Enter/Tab/Shift+Tab 接线

> 响应 2026-11-25 12:05 巡检日报（12:00 轮次）P3「编辑器增强余项」。在线核对：main HEAD `125b244`（源码 `846ee14`，RELEASE v0.3.23），`SymbolOutlineModel.kt` 已在线存在、P1「代码大纲」已由 v0.3.23 落地，按幂等原则跳过；P2「真实 arm64 `libproot.so` 随包」需 NDK27 交叉编译 + arm64 真机，沙箱无 SDK/NDK/真机，维持阻塞；P4「CI `upload-artifact@v5` Node 20 告警」两 job 仍 success，升级有破坏已打通构建的风险，留专门窗口评估；P5「todo 无 assignee」非仓库文件、成员仅所有者一人，维持现状。沿用前几轮「从编辑器增强余项挑一个可离线/CI 安全、未重复的 VSCode 基础能力」范式，本轮落地自动缩进并递增小版本为 v0.3.24。保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/AutoIndentModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：把 VSCode 最高频的编辑行为「回车延续缩进 / Tab 缩进 / Shift+Tab 反缩进」落地为独立内核。① 词法级跳过双引号/单引号/反引号字面量与行尾 `//`、`#` 注释（`#` 仅在行首或前有空白时视作注释），避免字符串里的 `{` / `//` 触发误缩进；② 回车时上一行代码以 `{` `[` `(` `->` `=>` 或 `:` 结尾则加一级缩进，光标右侧紧跟 `}` `]` `)` 则退一级，`{|}` 场景拆成「新行+一级缩进」与「闭合行+原缩进」两段并把光标停在前者；③ Tab 在行首空白处对齐下一制表位（tab 行插 tab），代码后插入一级缩进，Shift+Tab 删除当前行一级前导缩进；④ 完整保留 tab/空格风格与 CRLF/LF/CR 换行符（CRLF 只算一次换行），缩进列数上限 64；⑤ `lineOfOffset`/`lineStartOf`/`indentOf`/`newlineOf` 辅助 API，空文本、越界偏移、非法 unit/tabWidth/上限均失败安全幂等，零 Android/Compose/三方依赖，core 不依赖 feature 约束不变。
- **接线 `app/.../ui/editor/EditorArea.kt`**：`BasicTextField` 的 `onKeyEvent` 拦截 Enter / Tab / Shift+Tab（Ctrl 组合与非折叠选区交还默认行为），调用内核算出新文本与新光标后写回 `fieldValue` 并经 `vm.updateContent` 持久化——撤销树可整步回退，补全/minimap/查找高亮/大纲自动刷新；只在内核确实改变文本时消费按键，失败场景不拦截输入。折叠/注释/大纲/查找替换/括号匹配/多光标/caret/选区/minimap 既有行为不变。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.24 自动缩进条目，标注为纯词法级启发式（非 LSP 格式化/语言专属缩进规则）。
- **验证**：`AutoIndentModel` 经 Kotlin 2.2.20 编译器真实编译并运行 **71 项单测全通过**（多语言开括号/冒号/箭头、字符串与注释遮蔽、`{|}` 双行与闭合括号反缩进、CRLF/LF/CR、tab/空格混合、Tab 制表位对齐与 Shift+Tab 反缩进、容量上限、非法配置与越界失败安全、辅助 API）；`EditorArea.kt` 按词法排除注释/字符串后花括号 242/242、圆括号 709/709、方括号 1/1 平衡，新增符号引用与 `CodeEditor` 调用参数/签名一致性静态核对通过；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK，完整 Compose/APK 编译以在线 GitHub Actions 为准。
- **未闭环（仍阻塞/待后续）**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段文本选区与视图级行折叠、LSP（语义级大纲/折叠/配对/重命名/跳转/注释/格式化）与 DAP、CI `upload-artifact` Node 版本告警评估、阶段4/5/6 todo 无 assignee（非仓库文件，成员仅所有者一人）。

## v0.3.23 — 代码大纲（Symbol Outline）：core:editor 符号内核 + 编辑器大纲面板/点击定位接线

> 响应 2026-11-25 06:06 巡检日报（05:59 轮次）P1「代码大纲（Symbol Outline）内核 + 编辑器大纲入口」。在线核对：main HEAD `6526ac0`（产物提交）/ 源码 `5e856ba`，RELEASE v0.3.22，`SymbolOutlineModel.kt` 在线不存在（404）、`CommentModel.kt` 在线存在（v0.3.22 已落地），确认大纲为未重复项，故按日报 P1 落地并将小版本递增为 v0.3.23（v0.3.22 已由上一轮行注释切换占用）。日报 P2「真实 arm64 `libproot.so` 随包」需 NDK27 交叉编译 + arm64 真机，沙箱无 SDK/NDK/真机，维持阻塞；P3「BasicTextField 原生多段选区 / LSP+DAP」工程量大、非单轮可闭环，维持后续；P4「CI `upload-artifact@v5` Node 20 告警」双 job 仍 success、改动有破坏已打通构建风险，本轮不改；P5「todo 无 assignee」非仓库文件、成员仅所有者一人，维持现状。保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/SymbolOutlineModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：把 VSCode 侧栏最高频的「代码大纲 / 符号导航」落地为独立内核。① 词法扫描跳过字符串/字符字面量与 `//`、`/* */` 注释，只识别代码区声明，注释/字符串里的 `class`、`fun` 等词不被误报；② 识别 Kotlin/Java/C/JS 的 `class`/`interface`/`object`/`enum`/`struct`/`record`、Kotlin `fun`、Python `def`/`async def`、`function`/`func`、Go `func`（含 `(s *S) Method` 接收者方法）与 `type X struct/interface`、C#/Kotlin `namespace`、JS `const`/`let`/`var` 箭头函数，输出符号名/种类/行号/符号名偏移/缩进层级；③ 关键字前只允许修饰词与 `@注解`，避免 `Foo::class.java` 之类表达式误报；④ 容量上限 512（可配），空文本/越界/非法配置失败安全幂等；⑤ `symbolAt`/`ofKind` 辅助 API，零 Android/Compose/三方依赖，core 不依赖 feature 约束不变。
- **接线 `app/.../ui/editor/EditorArea.kt`**：编辑工具栏新增「☰ 大纲」开关按钮（有活动文件时可用），开启后编辑器主体右侧显示固定宽度大纲面板，按种类着色图标（类/接口/结构体蓝、对象绿、枚举黄、函数/方法紫、变量橙、命名空间灰）+ 符号名 + 行号，缩进体现层级；符号列表由 `activeContent` 派生，切文件/编辑自动重算。点击某符号经 `outlineJumpLine`/`outlineJumpTick` 传入 `CodeEditor`，复用查找跳转同款滚动锚点（目标行号→像素→`animateScrollTo`）+ 把光标移到目标行首，保持撤销/补全/查找/替换/折叠/注释/括号匹配/多光标/minimap 既有行为不变。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.23 代码大纲条目，标注为纯词法级符号扫描（非 LSP 语义大纲），语义大纲/符号重命名属后续。
- **验证**：`SymbolOutlineModel` 经 Kotlin 编译器（kotlinc 2.2.20）真实编译并运行 **45 项单测全通过**（Kotlin/Python/C++/Go/JS 多语言声明、注释与字符串遮蔽、`data`/`sealed`/`companion` 修饰词、泛型 `fun <T>`、Go 方法接收者、箭头函数变量、普通表达式不误报、符号名 offset 与缩进、CRLF、容量上限与非法配置回退、`symbolAt`/`ofKind` 辅助 API）；`EditorArea.kt` 按词法排除注释/字符串后花括号 237/237、圆括号 698/698、方括号 1/1 平衡，新增符号引用与 `CodeEditor` 调用参数/签名一致性静态核对通过；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK，完整 Compose/APK 编译以在线 GitHub Actions 为准。
- **未闭环（仍阻塞/待后续）**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段文本选区与视图级行折叠、LSP（语义级大纲/折叠/配对/重命名/跳转/注释）与 DAP、CI `upload-artifact` Node 版本告警评估、阶段4/5/6 todo 无 assignee（非仓库文件，成员仅所有者一人）。

## v0.3.22 — 行注释切换（Toggle Line Comment）：core:editor 注释内核 + 编辑器工具栏/Ctrl+/ 接线

> 响应 2026-11-25 00:06 巡检日报（11-24 23:59 轮次）P3「编辑器增强余项」。在线核对：main HEAD `e3a7ccf`（产物提交）/ 源码 `3aa70f6`，RELEASE v0.3.21，`Build suicoco` 与 `build-plugins` 双 job success，tags/Release 仍为里程碑 v0.3.4。日报 P1「代码折叠」已由 v0.3.21 落地，按幂等原则跳过；P2「真实 arm64 `libproot.so` 随包」需 NDK27 交叉编译 + arm64 真机，沙箱无 SDK/NDK/真机，维持阻塞；P4「CI `upload-artifact@v5` Node 20 告警」经核对两 job 仍 success，属评估项、改动 CI 有破坏已打通构建的风险，本轮不改；P5「todo 无 assignee」非仓库文件、成员仅所有者一人，维持现状。沿用前几轮「从编辑器增强余项挑一个可离线/CI 安全、未重复的 VSCode 基础能力」范式，本轮从 P3 中挑出「行注释切换」落地。保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/CommentModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：把 VSCode 最高频的基础编辑能力之一「行注释切换」落地为独立内核。① `tokenFor` 按文件扩展名推断行注释符号——`//`（Kotlin/Java/C/C++/JS/Go/Rust/CSS 等默认）、`#`（Python/Shell/YAML/TOML/Ruby/Perl/Gradle 等）、`--`（Lua/SQL/Haskell）、`REM`（bat/cmd），未识别回退 `//`；② `toggle(text, startLine, endLine, token, caret)` 对光标行或选区涉及的多行，若全部非空白行均已注释则统一去注释、否则把未注释行统一加注释（混合选区一次收敛为全注释），纯空白行跳过、不参与判定；③ 加注释在行首缩进后插入 `token + " "`，去注释仅删 `token` 及紧随的一个空格，完整保留缩进、行尾空格与 CRLF/LF/CR 原换行符；④ 光标偏移随本行增删同步前后移动，落在被删区间内则夹到删除起点；⑤ `lineCount`/`lineOfOffset`/`isLineCommented` 辅助 API，单次处理行数上限 512，空文本/越界行/空 token 均失败安全幂等，零 Android/Compose/三方依赖，core 不依赖 feature 约束不变。
- **接线 `app/.../ui/editor/EditorArea.kt`**：编辑工具栏新增「// 注释」按钮（有活动文件时可用），`EditorArea` 顶层持有 `CommentModel` 实例与 `commentRequest` 递增计数；`CodeEditor` 的 `toggleComment()` 取当前选区（或光标）覆盖的首末行、按 `tab.path` 推断注释符号、调用内核统一切换，结果经 `MainViewModel.updateContent` 回写——撤销树可整步回退，补全/minimap/查找/折叠高亮自动刷新，新光标偏移由内核随增删同步；工具栏按钮（计数递增触发 `LaunchedEffect`）与 Ctrl+/ 快捷键（`Key.Slash`）共用同一切换函数。折叠/查找替换/括号匹配/多光标/caret/选区/minimap 既有行为不变。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.22 行注释切换条目，标注为纯文本行级切换（符号按扩展名启发式、非 LSP 语义），块注释与语义注释属后续。
- **验证**：`CommentModel` 经 Kotlin 编译器（kotlinc 2.2.20）真实编译并运行 **65 项单测全通过**（`tokenFor` 多语言符号与大小写、lineCount/lineOfOffset 夹紧、单行加/去注释与缩进/tab 保留、幂等往返、多行整块判定、混合态一次收敛、空白行跳过、CRLF/LF/CR 保留、尾换行、部分行范围、空文本/空 token/越界/负光标失败安全、光标增删位移与删区间夹紧、`isLineCommented`、容量上限）；`EditorArea.kt` 按词法排除注释/字符串后的花括号 213/213、圆括号 633/633 平衡，新增符号引用静态核对通过；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK，完整 Compose/APK 编译以在线 GitHub Actions 为准。
- **未闭环（仍阻塞/待后续）**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段文本选区与视图级行折叠、LSP（语义级折叠/配对/重命名/跳转/注释）与 DAP、CI `upload-artifact` Node 版本告警评估、阶段4/5/6 todo 无 assignee（非仓库文件，成员仅所有者一人）。

## v0.3.21 — 代码折叠（Code Folding）：core:editor 折叠区间内核 + 编辑器行号栏折叠标记接线

> 响应 2026-11-24 18:00 巡检日报 P1「代码折叠内核 + 编辑器折叠接线」。在线核对：main HEAD `199bf9b8`（源码 `98b7e50a`，RELEASE v0.3.20），`core/editor` 无 `FoldingModel`、RELEASE/ARCHITECTURE 无折叠条目，按幂等原则确认为未落地项。上一轮（18:17 回复）引用的是 12:00 日报 P1「查找替换」（已由 v0.3.19 完成），非本轮 18:00 日报 P1，故本轮补齐代码折叠。P2「真实 arm64 `libproot.so` 随包」需 NDK27 交叉编译 + arm64 真机，沙箱无 SDK/NDK/真机，维持阻塞；P3「编辑器增强余项」中 BasicTextField 原生多段选区、LSP/DAP 工程量大、非单轮可闭环，维持后续；P4「CI `upload-artifact@v5` Node 20 告警」经核对两 job 仍 success，属评估项，改动 CI 有破坏已打通构建的风险，本轮不改、维持现状。P5「todo 无 assignee」非仓库文件、成员仅所有者一人，维持现状。保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/FoldingModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：把 VSCode 最基础的「代码折叠/展开」落地为独立内核。① `regionsOf` 扫描文档识别可折叠区间——花括号配对为主（Kotlin/Java/C/C++/JS 通用，跳过字符串、字符字面量与 `//`、`/* */` 注释，未闭合字面量在换行处容错恢复），缩进块（Python 行尾 `:` 且后续更深缩进）为辅，同一起始行保留覆盖更长者，按起始行升序、容量上限 512；② `fold` 保留区间首行、把 `[start+1, end]` 折为一行占位符 `⋯ (N lines)`，返回新文本并按 path+起始行记快照；③ `unfold` 仅当当前文本与折叠态快照完全一致才还原原文，用户折叠后又编辑则失败安全放弃、不覆盖内容；④ 快照按文件隔离、`isFolded` 供 UI 判定 ▸/▾、`invalidate`/`clear` 供外部清理；⑤ 空文本/越界行/非法配置失败安全幂等，零 Android/Compose/三方依赖，core 不依赖 feature 约束不变。
- **接线 `app/.../ui/editor/EditorArea.kt`**：行号栏每行左侧新增 14.dp 折叠标记区——已折叠行显示 ▸（点击展开），可折叠区间首行显示 ▾（点击折叠），仅占行号栏空白区、不拦截 `BasicTextField` 输入焦点。`foldAt`/`unfoldAt` 调用内核后经 `MainViewModel.updateContent` 回写，撤销树可整步回退，补全/minimap/查找高亮自动刷新；`foldTick` 随折叠/展开自增触发行号栏重组。折叠标记同时读取内核快照态与区间列表，折叠后区间因闭合行折入而消失时仍可由 ▸ 入口展开。查找替换/括号匹配/多光标/caret/选区/minimap 既有行为不变。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.21 折叠条目，标注为纯文本折叠（非 BasicTextField 视图级），LSP 语义级折叠属后续。
- **验证**：`FoldingModel` 经 Kotlin 编译器真实编译并运行 **44 项单测全通过**（花括号简单/嵌套/混合、注释与字符串/字符字面量跳过、转义与未闭合容错、Python 缩进块与空行不打断、`regionAt`、fold/unfold 往返、自定义占位符、幂等、折叠后编辑失败安全、path 隔离、空输入/越界/非法配置、CRLF 保留、容量上限、`minFoldLines` 阈值、`invalidate`/`clear`）；`EditorArea.kt` 按词法排除注释/字符串后的括号平衡（花括号 207/207、圆括号 611/611）与新增符号引用静态核对通过；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK，完整 Compose/APK 编译以在线 GitHub Actions 为准。
- **未闭环（仍阻塞/待后续）**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段文本选区与视图级折叠、LSP（语义级折叠/配对/重命名/跳转）与 DAP、CI `upload-artifact` Node 版本告警评估、阶段4/5/6 todo 无 assignee（非仓库文件，成员仅所有者一人）。

## v0.3.20 — 括号匹配高亮与跳转：core:editor 配对内核 + 编辑器光标接线

> 响应 2026-11-24 12:10 巡检日报 P3「编辑器增强余项」。在线核对：main HEAD `50101b35`（源码 `a818b3be`，RELEASE v0.3.19），`Build suicoco`（run 45325016178）与 `build-plugins`（run 45325016222）双 job success，tags/Release 仍为里程碑 v0.3.4。日报 P1「查找替换」已由 v0.3.19 落地，按幂等原则跳过；P2「真实 arm64 `libproot.so` 随包」需 NDK27 交叉编译 + arm64 真机，沙箱无 SDK/NDK/真机，维持阻塞；P4「阶段4/5/6 todo 无 assignee」成员仅所有者一人，非仓库文件，维持现状。P3 中 BasicTextField 原生多段选区与 LSP/DAP 工程量大、非单轮可闭环，故从同一「编辑器增强余项」中挑出可离线/CI 安全、未重复的 VSCode 基础能力——括号匹配，沿用纯 Kotlin 内核 + 独立单测范式。保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/BracketMatchModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：把光标旁括号的配对计算落地为独立内核。① 扫描文本识别代码区 `()[]{}`，跳过双引号字符串、字符字面量、`//` 行注释与 `/* */` 块注释，未闭合字符串在换行处容错恢复；② 数组栈配对，失配不强行匹配，结果确定可预测；③ `matchAt(text, offset)` 先看左侧 `offset-1` 再看右侧 `offset`，返回一对单字符半开区间，直接复用 `SelectionHighlightModel` 拆矩形；④ `jumpToMatch` 在左右括号间跳转，`unmatchedOf`/`isBalanced` 可供状态提示；⑤ 括号数上限 4096、偏移夹紧、空输入与非法上限失败安全幂等，不处理 `<>`（泛型/比较歧义），零 Android/Compose/三方依赖，core 不依赖 feature 的约束不变。
- **接线 `app/.../ui/editor/EditorArea.kt`**：`BasicTextField` 改用 `TextFieldValue` 重载以读取 `selection.end` 作为光标位置；外部内容变化（撤销/重做/查找替换/多光标回写）经 `LaunchedEffect` 同步文本并夹紧选区，编辑语义不变。光标左右相邻括号由内核求出配对后，在文本域叠加亮黄单字符高亮块（与查找高亮同口径，`Box+offset+background` 稳定 API，不拦截输入）；Ctrl+Shift+\ 跳转到配对括号。补全、撤销/重做、查找/替换、caret/多段选区、多光标、minimap 既有行为不变。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.20 括号匹配条目，标注仍为词法级视觉指示，LSP 语义级配对属后续。
- **验证**：`BracketMatchModel` 经 Kotlin 2.2.20（`kotlin-compiler-embeddable`）真实编译并运行 **35 项单测全通过**（简单/嵌套/混合括号、失配、`matchesOf` 顺序、字符串/字符/行注释/块注释/转义/未闭合字符串/CRLF 容错、光标左右边界优先级、`jumpToMatch` 四方向与幂等、偏移夹紧、中文 UTF-16、tab/换行、`<>` 忽略、容量上限、2000 层深嵌套与幂等）；`EditorArea.kt` 按词法排除注释/字符串后的括号平衡（花括号 193/193、圆括号 582/582）与新增符号引用静态核对通过；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。本地无 JDK21/Android SDK，完整 Compose/APK 编译以在线 GitHub Actions 为准。
- **未闭环（仍阻塞/待后续）**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段文本选区、LSP（语义级配对/重命名/跳转）与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件，成员仅所有者一人）。

## v0.3.19 — 文件内查找替换（Find & Replace）：core:editor 替换内核 + 编辑器替换行接线

> 响应 2026-11-24 06:01 巡检日报 P3「编辑器增强余项」中**可离线/CI 安全、未重复的查找替换闭环**——v0.3.18 已落地 P1 的「找得到、跳得动」，但查找栏只能跳转不能改写；本轮补齐 VSCode 最核心的后续动作「替换当前 / 全部替换」，延续纯 Kotlin 内核 + 独立单测范式，不触碰 BasicTextField 原生多选区与 LSP/DAP 等超出单轮范围的余项。在线核对：HEAD `81efff1`（源码 `4d37066`，v0.3.18），RELEASE 记至 v0.3.18，最终双 job success；`core/editor` 仅有 FindModel 无 ReplaceModel，查找栏无替换控件，确未落地。日报 P2（真实 arm64 `libproot.so` 随包，需 NDK27 交叉编译 + arm64 真机）与 P4（阶段4/5/6 todo 无 assignee，成员仅所有者一人）经核对维持阻塞/现状，不重复；P3 中 LSP/DAP 与 BasicTextField 原生多段选区工程量大，非单轮可闭环。保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/ReplaceModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：把查找结果的改写落地为独立内核。① `replaceAt(text, start, end, replacement)` 替换单个半开区间（UTF-16 code unit 口径），start/end 夹紧、start > end 自动交换、空替换串等价于删除；② `replaceAll(text, matches, replacement)` 对 `FindModel.Match` 列表一次遍历批量替换，先按起点排序、夹紧、丢弃零宽与相互重叠项（保留先出现者），返回 `Result(text, replaced)`，从根本上避免逐项修改导致的偏移漂移；③ 替换串按**字面量**处理，不做正则/`$` 分组/转义解释，不引入命令或 shell 面；④ `caretAfterReplace` 给出替换后的光标位置；⑤ 全部公开方法失败安全（空文本/空列表/非法区间幂等返回原文本与 0）、纯函数无隐藏状态，零 Android/Compose/三方依赖，core 不依赖 feature 的架构约束不变。
- **接线 `app/.../ui/editor/EditorArea.kt`**：查找栏新增 `Ctrl+H` 展开/聚焦替换行——查找输入框按 Ctrl+H 也可展开；替换输入 Enter 或「替换」按钮替换当前匹配，「全部」按钮一次性替换全部匹配，显示「已替换 N 处 / 无可替换匹配」，Esc 关闭整栏；`Aa`/`ab|` 与 ↑↓/F3 选项继续参与匹配计算。内核结果经 `MainViewModel.updateContent` 回写，撤销树快照、补全刷新、minimap 重算与查找高亮自动同步，「全部替换」可被一次撤销整体回退；仅用 `BasicTextField`/`Row`/`ToolbarButton`/稳定 Key 常量（`Key.H`），无实验性 API。补全、撤销/重做、多光标、caret/选区叠加、minimap 原行为不变。
- **文档同步**：`docs/ARCHITECTURE.md` §7 追加 v0.3.19 查找替换条目，标注 LSP 级语义重命名仍属后续。
- **验证**：`ReplaceModel` 连同 `FindModel` 经 Kotlin 2.2.20（`kotlin-compiler-embeddable`）真实编译并运行 **39 项单测全通过**（单区间替换/前后缀/整体/删除/中文与字面量 `$`、空文本/负与超界/反向区间等失败安全；全部替换的单/多/相邻/扩展/空替换串/换行与 CRLF/中文、乱序、重叠去重、越界夹紧、反向匹配、空列表与空文本幂等、与 FindModel 忽略大小写端到端串联、替换后光标位置）；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过；`EditorArea.kt` 按词法排除注释/字符串后的括号平衡（花括号 185/185、圆括号 550/550、方括号 9/9）与新增符号引用/调用点静态核对通过。本地无 JDK21/Android SDK，完整 Compose/APK 编译以在线 GitHub Actions 为准。
- **未闭环（仍阻塞/待后续）**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段文本选区、LSP（语义级重命名/跳转）与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件，成员仅所有者一人）。

## v0.3.18 — 文件内查找（Find-in-file）：core:editor 匹配内核 + 编辑器查找栏接线

> 响应 2026-11-24 06:01 巡检日报 P1（编辑器文件内查找内核 + UI 接线）。在线核对：HEAD `86a5366`（源码 `b260a88`，v0.3.17），RELEASE 记至 v0.3.17，双 job success；`core/editor` 无 FindModel、RELEASE 查找关键词 0 命中，P1 确未落地。日报 P2（真实 arm64 `libproot.so` 随包，需 NDK27 交叉编译 + arm64 真机）与 P4（阶段4/5/6 todo 无 assignee，成员仅所有者一人）经核对维持阻塞/现状，无 SDK/NDK/真机不可完成、非仓库文件，不重复；P3（BasicTextField 原生多段选区、LSP/DAP）工程量大，v0.3.17 已落地选区高亮视觉，LSP/DAP 非单轮可闭环。故本轮落地 P1，沿用纯 Kotlin 内核 + 独立单测范式，保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/FindModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：把文件内查找落地为真实内核。① `findAll(text, query, options)` 返回全部互不重叠、按 start 升序的匹配区间 `[start,end)`（UTF-16 code unit 口径），支持忽略大小写（`Options.ignoreCase`）与全词匹配（`Options.wholeWord`，词字符口径与 `SelectionHighlightModel` token 一致：字母/数字/`_`），命中上限默认 2048（非法上限回退默认）；② `nextIndex` / `previousIndex` 在匹配列表上循环（空列表返回 -1、-1 起点语义明确、超界夹紧），`indexAtOrAfter` / `indexAtOrBefore` 供按光标位置定位查找起点，`matchAt` 安全取当前项；③ `asSelectionPairs` 把匹配映射为 `(start,end)` 对，直接复用 `SelectionHighlightModel` 的高亮矩形内核，不重复实现行列/像素换算；④ 全部公开方法失败安全（空查询/空文本幂等、越界索引安全回退）、纯函数无隐藏状态，零 Android/Compose/三方依赖，core 不依赖 feature 的约束不变。
- **接线 `app/.../ui/editor/EditorArea.kt`**：新增 `FindBar` 查找栏——Ctrl+F 打开并聚焦输入框，输入即时重算并高亮全部匹配，↑/↓ 或 F3/Shift+F3 或回车循环跳转，『Aa』切换忽略大小写、『ab|』切换全词匹配并即时重算，计数字段显示「当前/总数」，Esc 关闭；文本域 `onKeyEvent` 用稳定 Key 常量接入 Ctrl+F/F3/Shift+F3/Esc，与既有 Ctrl+Z/Ctrl+Shift+Z/Ctrl+Y 撤销重做并存不冲突。查找状态提升到 `EditorArea` 顶层供查找栏与代码区共享，切文件自动重算。高亮层把所有匹配画为淡黄底、当前项叠加橙底（复用 `SelectionHighlightModel.highlightOf` 与文本同口径的逐行矩形，仅视觉指示不拦截输入）；跳转经 `CursorLayoutModel.lineColumnOf` 求匹配起点行号后 `animateScrollTo` 平滑定位；仅用 `BasicTextField`/`Box`/`offset`/`background`/`FocusRequester`/`onKeyEvent` 等稳定 API，无实验性接口。补全、撤销/重做、多光标/caret/选区、minimap 既有行为不变。
- **文档同步**：`docs/ARCHITECTURE.md` §7 更新为 v0.3.18 文件内查找已落地（纯内核 + UI 叠加 + 查找栏接线），标注 LSP 级语义查找仍属后续。
- **验证**：`FindModel` 经 kotlinc 2.2.20 独立编译（连带 `SelectionHighlightModel`/`CursorLayoutModel` 一并编译确保符号一致）+ **41 项单测全通过**（子串/多字符/重叠不重叠/中文 code unit；大小写敏感默认与忽略大小写；全词边界与下划线、全词+忽略大小写组合；匹配上限与非法上限回退；next/prev 从 -1、推进、循环回绕、超界夹紧、空列表、单匹配；atOrAfter/atOrBefore 起点与回绕；matchAt 越界 null；asSelectionPairs 与复用高亮矩形；findAll 幂等）。`EditorArea.kt` 括号平衡（花括号 163/163、圆括号 494/494、方括号 9/9）与符号引用静态校验通过（修正一处 `highlightRects`→`highlightOf` 的 Pair/Selection 类型匹配）；Compose BOM 2025.08.00 支持 Key.F3/Escape/Enter。完整 Compose/APK 编译以 GitHub Actions 为准。
- **未闭环（仍阻塞/待后续）**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段文本选区（本轮查找为纯内核高亮叠加视觉）、LSP（语义级查找/跳转）与 DAP、阶段4/5/6 todo 无 assignee（非仓库文件，成员仅所有者一人）。

## v0.3.17 — 逐光标多段选区高亮：core:editor 选区拆分内核 + 编辑器选区块接线

> 响应 2026-11-23 18:00 巡检日报 P3（编辑器增强余项「BasicTextField 原生逐光标多段选区高亮」）。在线核对：HEAD `1dd4921`（源码 HEAD `28fa2f9`），RELEASE 记至 v0.3.16，双 job success。日报 P1（minimap 拖拽连续滑动）已由 v0.3.16 完成，跳过；P2（真实 arm64 `libproot.so` 随包，需 NDK 交叉编译 + arm64 真机）与 P4（阶段4/5/6 todo 无 assignee，成员仅所有者一人）经核对维持阻塞/现状，非仓库文件或无 SDK/NDK/真机不可完成，不重复；P3 中 LSP/DAP 工程量巨大，非单轮可闭环。故本轮落地 P3 中可离线、CI 安全、未重复的「多段选区高亮」，沿用纯 Kotlin 内核 + 独立单测范式，保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/SelectionHighlightModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：把一组选区换算为逐行高亮矩形。① `normalize(text, pairs)` 把 (anchor,active) 偏移对交换/夹紧到 `[0,len]`、丢零宽、升序、合并相邻与重叠区间，避免重复绘制；② `highlightRects` / `highlightOf` 把每个 `[start,end)` 选区拆成逐行 `HighlightRect`（单行一段；跨行=首行 start→行尾 + 中间整行 + 末行行首→end），列按 UTF-16 code unit、tab 加权（默认 4）、CRLF 视为单换行且 offset 停 `\r`/`\n` 之间归本行行尾（与 `CursorLayoutModel` 同口径），像素 `x=startCol*cw`/`width=(endCol-startCol)*cw`/`y=line*lh`，矩形上限 256；③ `tokenRangeOf(text, offset)` 取光标处标识符 token、`occurrencesOf(text, token)` 返回全词匹配的全部出现（供 VSCode「选中所有匹配项」）；④ 全部公开方法失败安全（NaN/负像素回退 0、非法 tab 回退、空输入幂等）、纯函数无隐藏状态，零 Android/Compose/三方依赖，core 不依赖 feature 的约束不变。
- **接线 `app/.../ui/editor/EditorArea.kt`**：`CodeEditor` 在多光标模式且有光标时，取主光标下 token，经 `SelectionHighlightModel` 求全文出现→逐行矩形，在 `decorationBox` 文本层叠加多条半透明紫色选区块（VSCode「选中所有匹配项」视觉）；仅用 `Box`/`offset`/`width`/`background` 稳定 API、无 clickable/pointerInput 不拦截输入，与 caret 竖线、批量编辑、撤销/重做、补全、minimap 既有行为互不干扰；仅按 `cursorTick` 重组。
- **文档同步**：`docs/ARCHITECTURE.md` §7 更新为 caret 竖线 + 多段选区高亮均已落地（并注明仍非 BasicTextField 原生多选区、真正原生选区编辑属后续）。
- **验证**：`SelectionHighlightModel` 经 kotlinc 2.2.20 独立编译 + **96 项单测全通过**（normalize 交换/夹紧/零宽/排序/合并重叠与相邻；与 `CursorLayoutModel.lineColumnOf` 在 6 组文本×全偏移上逐点一致；单行/跨行/全文档/CRLF 跨行/tab 加权/像素换算；NaN 与负尺寸回退、非法 tab 回退、夹紧幂等、矩形上限、高亮幂等；token 边界与全词匹配、端到端同名词三段高亮）。`EditorArea.kt` 括号平衡与符号引用静态校验通过。完整 Compose/APK 编译以 GitHub Actions 为准。
- **未闭环（仍阻塞/待后续）**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生多段文本选区（本轮为纯内核高亮叠加的视觉指示）、LSP/DAP、阶段4/5/6 todo 无 assignee（非仓库文件，成员仅所有者一人）。

## v0.3.16 — minimap 拖拽连续滑动：core:editor 浮点连续锚点内核 + 编辑器拖拽接线

> 响应 2026-11-23 12:00 巡检日报 P1（minimap 拖拽连续滑动，v0.3.14 RELEASE 明确留待后续、唯一可离线/CI 安全且未重复项）。在线核对：HEAD `c44f598`，RELEASE 记至 v0.3.15，源码 HEAD `0036b4d`（v0.3.15）双 job success。日报 P2（真实 arm64 `libproot.so` 随包，需 NDK27 交叉编译 + arm64 真机）与 P4（阶段4/5/6 todo 无 assignee，成员仅所有者一人）经核对维持阻塞/现状，非仓库文件或无 SDK/NDK/真机不可完成，不重复；P3（BasicTextField 原生逐光标多段选区、LSP/DAP）工程量大，v0.3.15 已落地 caret 竖线定位，剩余部分逐项排期，本轮不重复。故本轮落地 P1。沿用 `MinimapModel` 的纯 Kotlin 内核 + 独立单测范式，保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **增强 `core/editor/src/main/java/com/suicoco/core/editor/MinimapModel.kt`（纯 Kotlin 标准库）**：新增 `scrollAnchorFromDrag(layout, yInLines, visibleLines)`——把缩略列上的**连续浮点 y**（以解析行为单位）换算为编辑器应滚动到的首个可见行，使手指所在位置尽量落在视口中央。与点击跳转 `lineAt + scrollAnchorLine` 的整数行不同，这里保留小数、避免拖拽时跳格；截断布局按比例还原回源行号，锚点夹紧到 `[0, sourceLineCount - visibleLines]`；失败安全（空布局/NaN/负数 y/非法可见数均安全回退）、纯函数幂等。既有 `lineAt`/`scrollAnchorLine`/`viewportRect`/`build` 行为不变。
- **接线 `app/.../ui/editor/EditorArea.kt`**：`MinimapRail` 的 Box 挂 `pointerInput` + `detectVerticalDragGestures`（**Compose Foundation 稳定 API，非实验性接口**），`onDragStart`/`onVerticalDrag` 均用指针绝对 y（扣除顶部 padding、按单行像素高换算为连续解析行）调用 `scrollAnchorFromDrag → scrollTo` 即时跟手滚动；pointerInput 置于 `padding` 之前覆盖整条 rail、更易抓取；每行 `clickable` 点击跳转（v0.3.14）保留，父级拖拽仅消费超过 touch slop 的纵向手势，二者互不干扰；键盘输入/撤销/补全/多光标/caret 叠加既有行为不变。
- **文档同步**：`docs/ARCHITECTURE.md` §7 更新 minimap 条目为「点击跳转 + 拖拽连续滑动均已接线」，标注 `scrollAnchorFromDrag` 归 `:core:editor`。
- **验证**：`MinimapModel` 经 kotlinc 2.2.20 独立编译 + **37 项单测全通过**（新增拖拽用例：浮点连续/居中/夹紧/NaN/负数/可见数边界/截断按比例还原/单调性/幂等/整数 y 与点击锚点一致，并回归 v0.3.14 点击锚点、lineAt、viewportRect、build、CRLF）；`EditorArea.kt` 括号平衡（花括号 103/103、圆括号 325/325、方括号 8/8）与符号引用静态校验通过。完整 Compose/APK 编译以 GitHub Actions 为准。
- **未闭环（仍阻塞/待后续）**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生逐光标多段选区高亮、LSP/DAP、阶段4/5/6 todo 无 assignee（非仓库文件，成员仅所有者一人）。

## v0.3.15 — 逐光标 caret 定位渲染：core:editor 偏移→行列内核 + 编辑器多光标竖线接线

> 响应 2026-11-23 05:59 巡检日报 P3（编辑器增强余项「BasicTextField 逐光标选区渲染的多光标文本域，建议先做前者纯 UI 增强」）。在线核对：HEAD `7b260861`，RELEASE 记至 v0.3.14。日报 P1（minimap 点击跳转）已由 v0.3.14 完成、`lineAt/scrollAnchorLine/animateScrollTo/视口高亮`全部落地，跳过；P0（真实 arm64 `libproot.so` 随包，需 NDK27 交叉编译 + arm64 真机）与 P4（阶段4/5/6 todo 无 assignee，成员仅所有者一人）经核对维持阻塞/现状，非仓库文件或无 SDK/NDK/真机不可完成，不重复。故本轮落地 P3 中可离线、CI 安全、未重复的「逐光标定位渲染」：把此前黑盒式的光标偏移集合变成屏幕上可见的 caret 竖线。沿用 `UndoTree`/`MinimapModel`/`MultiCursorModel` 的纯 Kotlin 内核 + 独立单测范式。保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/CursorLayoutModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：把文本偏移映射为可见的光标位置。① `lineColumnOf(text, offset, tabWidth)` 返回 0-based `(line, column)`，列按 UTF-16 code unit 计、tab 按可配置宽度（默认 4，非法值回退）加权，CRLF 视为单换行且 offset 停在 `\r`/`\n` 之间归本行行尾、孤立 `\r` 视为换行；② `carets(text, offsets, lineHeightPx, charWidthPx)` 批量把一组偏移换算为像素坐标 `CaretPoint(offset,line,column,xPx,yPx)`，偏移夹紧去重升序、容量上限默认 64（超出取最小的 cap 个）、NaN/负像素尺寸回退 0、空输入幂等；③ 全部公开方法失败安全、纯函数幂等、无隐藏状态，零 Android/Compose/三方依赖，core 不依赖 feature 的约束不变。
- **接线 `app/.../ui/editor/EditorArea.kt`**：`CodeEditor` 接收 `cursorModel`/`multiMode`/`cursorTick`，在 `decorationBox` 文本层按 `CursorLayoutModel.carets` 的结果叠加多条 2dp×行高的 caret 竖线（等宽字体列宽按字号 0.6 倍近似，与 minimap 行高估算同口径，仅作视觉指示）；仅在多光标模式且有 >1 个光标时显示，按 `cursorTick` 重组，与批量编辑/撤销树/补全/minimap 既有行为互不干扰。仅用 `Box`/`Modifier.offset`/`background` 等稳定 API，未引入实验性接口。
- **文档同步**：`docs/ARCHITECTURE.md` §7 更新为「逐光标 caret 定位渲染已落地（偏移→行列→像素内核 + 竖线叠加），但非 BasicTextField 原生多选区，真正逐光标选区仍属后续」，并补注复用 `MultiCursorModel.cursors()` 的接线说明。
- **验证**：`CursorLayoutModel` 经 kotlinc 2.2.20 独立编译 + **33 项单测全通过**（空文本/负与超长夹紧/单行与多行行列/换行符边界/tab 展开与非法回退/CRLF 中间归行尾/孤立 CR/批量去重排序夹紧/像素换算/非法尺寸回退/容量上限/幂等/中文按 code unit 计列）；单测过程中修正的均为测试期望值（文本长度与容量样本），内核逻辑一次通过。`EditorArea.kt` 括号平衡（花括号 96/96、圆括号 309/309、方括号 6/6）与符号引用静态校验通过；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。完整 Compose/APK 编译以 GitHub Actions 为准。
- **未闭环（仍阻塞/待后续）**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、BasicTextField 原生逐光标多段选区高亮（本轮落地的是 caret 竖线定位）、LSP/DAP、阶段4/5/6 todo 无 assignee（非仓库文件，成员仅所有者一人）。

## v0.3.14 — minimap 点击跳转：core:editor 滚动锚点内核 + 视口高亮接线

> 响应 2026-11-22 23:59 巡检日报 P1（minimap 点击跳转滚动接线）。在线核对：HEAD `367fc90c`，RELEASE 记至 v0.3.13（多光标已由上一轮落地，日报 P2 多光标已完成故跳过），双 job success。P0（真实 arm64 `libproot.so` 随包，需 NDK 交叉编译 + arm64 真机）维持阻塞；日报三条优先级中仅 P1 可离线、CI 安全地落地，故本轮把已就绪的 `MinimapModel.lineAt` 内核接到编辑器滚动。沿用 `UndoTree`/`MinimapModel`/`MultiCursorModel` 的纯 Kotlin 内核 + 独立单测范式。保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **增强 `core/editor/src/main/java/com/suicoco/core/editor/MinimapModel.kt`（纯 Kotlin 标准库）**：新增 `scrollAnchorLine(layout, targetLine, visibleLines)`——把「点击映射出的源行号」换算为编辑器应滚动到的首个可见行，使目标行尽量居中（上移半个视口）并夹紧到 `[0, sourceLineCount - visibleLines]`；失败安全（空布局返回 0、负数/超界夹紧、纯函数幂等）。`lineAt`（截断按比例还原源行号）与 `viewportRect` 既有能力复用，未改动既有行为。
- **接线 `app/.../ui/editor/EditorArea.kt`**：`CodeEditor` 的文本区改由外层 `Box.verticalScroll(scrollState)` 承担滚动（`BasicTextField` 用 `fillMaxWidth` 按内容高度铺开，避免其内部滚动使 `scrollState.maxValue` 为 0），滚动状态提升到编辑器级；`MinimapRail` 每行横杠点击经 `lineAt → scrollAnchorLine → ScrollState.animateScrollTo` 平滑滚动到目标行，并用 `viewportRect` 叠加半透明视口高亮框（当前可见行区间）；可见行数由代码区实测高度/行高估算。仅用 `clickable`/`Box` 等稳定 API，不引入实验性手势接口，键盘输入/撤销重做/补全/多光标/minimap 既有行为不变。
- **文档同步**：`docs/ARCHITECTURE.md` §7 minimap 条目更新为「点击跳转 + 视口高亮已接线」，滚动锚点内核归属 `:core:editor`。
- **验证**：`MinimapModel` 经 kotlinc 2.2.20 独立编译 + **32 项单测全通过**（新增 scrollAnchorLine 居中/夹紧/边界/视口大于文档/幂等等用例，并回归 lineAt 截断缩放、viewportRect、build 容量截断与 CRLF 归一）；`EditorArea.kt` 括号平衡与符号引用静态校验通过（花括号 88/88、圆括号 284/284）。完整 Compose/APK 编译以 GitHub Actions 为准。
- **未闭环（仍阻塞/待后续）**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、minimap 拖拽连续滑动（本轮先落地点击跳转）、BasicTextField 逐光标选区渲染的多光标文本域、LSP/DAP 维持阻塞/待后续。

## v0.3.13 — 编辑器多光标：core:editor 批量编辑内核 + 列编辑操作条接线

> 响应 2026-11-22 17:59 巡检日报 P1（编辑器增强余项「再排多光标」）+ P2（RELEASE.md 构建 run 引用口径）。在线核对：HEAD `276bd02b`，RELEASE 记至 v0.3.12（minimap 已由上一轮落地），双 job success。P0（真实 arm64 `libproot.so` 随包，需 NDK 交叉编译 + arm64 真机）与 P3（阶段4/5/6 todo 因成员仅所有者一人无法指派）经核对维持阻塞/现状，不重复。故本轮落地日报 P1 的下一项「多光标」，沿用 `UndoTree`/`MinimapModel` 的纯 Kotlin 内核 + 独立单测范式，并补注 P2 的 run 引用口径。保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/MultiCursorModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：把多光标编辑落地为真实内核。① 维护一组升序、去重、夹紧到 `[0, textLength]` 的光标偏移，容量上限默认 64（非法阈值回退到 1），避免长文档光标爆炸；② `insertAtAll` / `deleteBeforeAll`（退格）/ `deleteAfterAll`（删除）在**所有**光标处同时施加编辑，采用「一次遍历构建结果」算法避免逐光标修改导致的偏移漂移与重叠删除，并把结果光标写回内核支持连续输入；③ `columnDown`/`columnUp` 提供同列上/下放置光标（短行夹紧、不越行）；④ `reconcile` 供外部文本变化后夹紧去重；⑤ 全部公开方法失败安全（非法偏移夹紧、非法数量幂等、空输入原样返回），确定性无隐藏状态副作用。零 Android/Compose/三方依赖，core 不依赖 feature 的约束不变。
- **接线 `app/.../ui/editor/EditorArea.kt`**：工具栏新增「⋮ 多光标」开关（显示当前光标数），开启后展示操作条：`＋下行同列`/`＋上行同列` 放置光标，`插入`/`退格`/`删除` 把缓冲文本或删除操作批量应用到所有光标，`清空`/`退出` 收尾。批量结果经 `MainViewModel.updateContent` 回写，因此与撤销树快照、补全刷新、minimap 重算天然同步。补全弹层、撤销/重做、行号栏、minimap 等既有行为不变。
- **RELEASE.md P2 补注**：v0.3.11 条目所引 run `44955161878/44955161774` 系 v0.3.10 撤销树提交的构建记录，补注「功能小版本不逐个绑定单一 run、以最近一次双 job success 为准」，消除追溯歧义（见 v0.3.11 条目）。
- **文档同步**：`docs/ARCHITECTURE.md` §7 更新为多光标内核已落地 + 操作条接线说明，标注 BasicTextField 多光标文本域（逐光标选区渲染）仍属后续阶段。
- **验证**：`MultiCursorModel` 经 kotlinc 2.2.20 独立编译 + **48 项单测全通过**（单光标/夹紧/去重/容量/主光标/批量插入偏移稳定/开头与末尾光标/退格与删除语义/重叠删除/非法数量幂等/列编辑上下移动含短行夹紧/reconcile/移除保底/确定性幂等/连续插入推进）；单测中发现并修复两处真实缺陷（`deleteAfterAll` 光标左移误算、`columnDown` 短行越界）。改动文件括号平衡与符号引用静态校验通过。完整 Compose/APK 编译以 GitHub Actions 为准。
- **未闭环（仍阻塞/待后续）**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、minimap 点击跳转滚动接线（`lineAt` 内核已就绪）、BasicTextField 逐光标选区渲染的多光标文本域（当前以「缓冲 + 批量应用」交互落地）、LSP/DAP 维持阻塞/待后续。

## v0.3.12 — 编辑器 minimap：core:editor 代码缩略图内核 + 右侧密度条接线

> 响应 2026-11-22 12:00 巡检日报 P3「编辑器增强余项（minimap 排期）」。在线核对：HEAD `9f372220`，RELEASE 记至 v0.3.11，双 job success；P0（补 tag v0.3.10）已由 v0.3.11 的「仅里程碑建标」惯例书面收口、P1（架构文档第 93 行）在线已是目标文案、P2（arm64 proot 随包）需 NDK+真机维持阻塞。故本轮落地 12:20 轮次明确「留待后续」的 minimap，沿用 `UndoTree` 的纯 Kotlin 内核 + 独立单测范式。保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **新增 `core/editor/.../MinimapModel.kt`（纯 Kotlin 标准库，可独立编译单测）**：把整篇文档压成一列缩略信息。① 逐行解析前导空白（tab 记 4）与有效长度，按 `// /* * # <!--` 判定注释/空行/代码；② 代码密度按长度分 1..4 级、深缩进（≥12 列）再进一级并夹紧，供 UI 着色；③ **容量上限**默认 2000 行，超大文件只解析前 N 行并置 `truncated`，避免长文件卡顿；④ 提供 `viewportRect`（视口高亮矩形）与 `lineAt`（点击位置→源行号，截断时按比例放大回源文档），供后续滚动定位接线；⑤ 全部公开方法失败安全（非法阈值回退默认、负数/NaN 夹紧）、纯函数幂等。零 Android/Compose/三方依赖，core 不依赖 feature 的约束不变。
- **接线 `app/.../ui/editor/EditorArea.kt`**：编辑器主体改为 `Row`，右侧新增 `MinimapRail`（48.dp 竖条）——每行渲染为 2.dp 细横杠，注释偏黄、代码灰阶随密度增亮、空行留白、缩进做左侧 margin；计算全部由内核 `remember(content)` 驱动，UI 无状态可幂等重组。补全弹层、撤销/重做、行号栏等既有行为不变。
- **验证**：`MinimapModel` 经 kotlinc 2.2.20 独立编译 + **49 项单测全通过**（空文档/CRLF 归一/缩进与 tab/类别判定/密度分级/容量截断与非法阈值回退/视口矩形边界/点击映射含截断缩放/像素换算/幂等）；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过，全部 `scripts/*.sh` `bash -n` 通过，改动文件括号平衡与符号引用静态校验通过。完整 Compose/APK 编译以 GitHub Actions 为准。
- **未闭环（仍阻塞）**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、minimap 点击跳转滚动接线（`lineAt` 内核已就绪）、多光标/LSP/DAP 维持阻塞/待后续。

## v0.3.11 — PTY 会话内核统一：向导与终端复用同一套 fail-closed 会话 + 版本惯例说明

> 响应 2026-11-22 05:59 巡检日报 P0（PTY 会话内核统一复用到安装向导，消除两套执行实现）+ P1（版本追溯断层收口）。在线核对：HEAD `b0f6154d`，RELEASE 记至 v0.3.10，双 job success（run 44955161878/44955161774）；P2（minimap）本轮按优先级让位 P0/P1，留待后续。保持三条不变量（无 host root / 官方源 / 仅 arm64）。本轮把向导从独立的 ProcessBuilder 执行路径收敛到与终端共享的 PTY 会话内核，core/feature 不依赖 native 叶子模块的架构约束不变。
>
> **构建 run 引用口径补注（v0.3.13，回应 2026-11-22 17:59 巡检日报 P2）**：上句所引 run `44955161878/44955161774` 实为 v0.3.10 撤销树提交（`c280469`…`9c1ca6a`）的 Actions 记录，非本 v0.3.11 源码 HEAD 的独立构建号。v0.3.11 及后续功能小版本按「仅里程碑建 tag/release、功能小版本随 main 提交」惯例，不逐个绑定单一 run，统一以 `.github/workflows/build.yml` 最近一次双 job success 为准；本补注用于消除追溯歧义，非功能变更。

- **新增 `core/term/src/main/java/com/suicoco/core/term/CommandExecutor.kt`（纯 Kotlin 契约）**：定义统一的命令执行接口 `CommandExecutor`（`run` / `cancel` / `cancelAll`）与值对象 `CommandResult(exitCode)`，作为"一套执行、两处复用"的抽象基点。core:term 仅持有契约，不依赖 native；消除了向导（`ProcessRunner`/ProcessBuilder）与终端（`PtySessionController`）各一套、互不复用的历史分裂。
- **`ProcessRunner` 实现 `CommandExecutor`**：保留 ProcessBuilder 路径作为默认纯 JVM 后端，`Result` 统一为 `CommandResult`；feature/onboarding 零 native 依赖、可独立单测的属性不变。
- **新增 `app/src/main/java/com/suicoco/terminal/PtyCommandExecutor.kt`（app 层适配器）**：把 `PtySessionController` 会话内核包装为 `CommandExecutor`，native 优先 + 进程降级 + fail-closed + 幂等 close 全继承；按 tag 维护句柄映射支持向导取消；逐行读取按 `0x0A` 切行并做 UTF-8 跨块保护、读取总量封顶（32 MiB）、30 分钟保护性上限。env 参数因会话内核已继承进程环境而忽略（SUICOCO_PROOT 来自 System.getenv），避免 shell 拼接注入面。
- **接线 `MainViewModel` + `Overlays.kt`**：创建**共享** `PtySessionController` 实例，同时注入 `TerminalCommandExecutor` 与 `PtyCommandExecutor`，终端与向导共用同一会话池；`onCleared` 统一回收。`InstallerController` 改为接受可注入 `CommandExecutor`（默认仍 ProcessRunner），`Overlays` 注入 `vm.installerExecutor`。
- **P1 版本惯例收口**：RELEASE.md 顶部补一句版本标记惯例说明（仅对外里程碑建 tag/release，功能小版本随 main 提交），止住历轮重复的"版本追溯断层"提示；不补建历史 tag，维持既有事实。
- **文档同步**：`docs/ARCHITECTURE.md` §7 更新向导执行路径为 `CommandExecutor` 契约注入 + 会话统一；修正"无撤销树"为 v0.3.10 已落地。
- **验证**：`CommandExecutor` / `ProcessRunner` / `PtySessionController` / `PtyCommandExecutor` / `TerminalCommandExecutor` 经 kotlinc 2.2.20 独立编译 + 单测（详见回复），`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过，全部 `scripts/*.sh` `bash -n` 通过。完整 Compose/APK 编译以 GitHub Actions 为准。
- **未闭环（仍阻塞）**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、真机端到端验收、minimap/多光标/LSP/DAP 等编辑器增强维持阻塞/待后续。

## v0.3.10 — 编辑器撤销树：core:editor 从占位落地为分支撤销内核 + 终端接线

> 响应 2026-11-22 00:13 巡检日报中历轮延续的 P2「编辑器增强余项（撤销树/多光标等）」。本轮日报 P0「收敛 v0.3.9 CI」与 P1「补齐 RELEASE.md v0.3.9」经在线核对均已闭环（双 job success、条目完整），P2「版本标记约定」维持既有惯例（纯文档/运维小版本不逐个建 tag/release），P3「阶段5 核心」需 NDK 交叉编译 + arm64 真机维持阻塞。故本轮落地唯一可离线、CI 安全、未重复的 P2 增强：**分支撤销树**。保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **新增 `core/editor/src/main/java/com/suicoco/core/editor/UndoTree.kt`（纯 Kotlin 标准库，可独立编译单测）**：把此前的空壳 `core:editor` 模块落地为真实撤销内核。① **分支树语义**（对标 VSCode 撤销树）：撤销到历史节点后继续编辑会形成新分支，旧分支完整保留，`history()` 返回全部快照供 UI 绘制树，`jumpTo(id)` 可跳任意节点；② **线性 undo/redo**：沿最近访问分支回退/前进，分叉处 redo 自动回到上次所在分支；③ **连续输入合并** `recordTyped()`：同一 key、800ms 窗口内的逐字输入合并为单一撤销步骤；④ **容量上限**：默认 500 节点，超出后优先裁剪最老的非当前路径叶子，纯线性链则提升最老祖先为新根，避免内存无限增长；⑤ **失败安全**：所有公开方法对非法 id/空值返回 null/false/-1，绝不抛异常。零 Android/Compose/三方依赖，core 不依赖 feature 的架构约束不变。
- **接入 `app/src/main/java/com/suicoco/viewmodel/MainViewModel.kt`**：每个标签页按 path 维护一棵独立撤销树；`openFile()` 以初始内容建根（幂等，重开不重建）、`closeTab()` 清理、`updateContent()` 记录快照并刷新状态；新增 `undo()`/`redo()` 回填内容并同步补全；新增 `undoState`（canUndo/canRedo）StateFlow 驱动 UI 按钮启用态。
- **接入 `app/src/main/java/com/suicoco/ui/editor/EditorArea.kt`**：新增撤销/重做工具按钮（随 `undoState` 置灰）与键盘快捷键（`Ctrl+Z` 撤销 / `Ctrl+Shift+Z` 或 `Ctrl+Y` 重做）；新增 `ToolbarButton` 组件（disabled 不响应点击）。
- **验证**：`UndoTree` 经 kotlinc 2.2.20 独立编译 + **53 项单测全通过**（线性撤销重做/分支保留/分叉 redo/任意跳转/幂等/连续输入合并/容量裁剪/clear/边界与失败安全/快照结构）；模拟 MainViewModel 包装流程（app 层调用同构）**15 项全通过**（逐字合并/撤销禁用态/分支/多标签隔离/关闭清理）；单测中发现并修复两处真实缺陷（`recordTyped` 合并状态被 `record` 重置、纯线性链容量裁剪失效）。`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过。完整 Compose/APK 编译以 GitHub Actions 为准。
- **未闭环（仍阻塞）**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）、终端向导复用会话内核与真机端到端验收、多光标/LSP/DAP 等其余编辑器增强维持阻塞/待后续。

## v0.3.9 — 构建脚本现代化：jvmTarget 从废弃 kotlinOptions 迁移到 compilerOptions DSL

> 响应 2026-11-21 17:59 巡检日报 P2「各模块 build.gradle.kts 的 jvmTarget 迁至 compilerOptions DSL」。KGP 2.2.20 / AGP 8.13.0 下 `android { kotlinOptions { jvmTarget = "21" } }` 已废弃，本轮统一迁移到官方推荐的 `kotlin { compilerOptions { jvmTarget.set(JvmTarget.JVM_21) } }`。语义等价、零功能变更，保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **20 个模块构建脚本统一迁移**：`app`、`core:*`（11 个）、`feature:*`（6 个）、`native/proot`、`native/pty`，共 20 个含 `jvmTarget` 的 `build.gradle.kts`，把 `android { kotlinOptions { jvmTarget = "21" } }` 迁移为顶层 `kotlin { compilerOptions { jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21) } }`。使用 fully-qualified 类名避免 import 顺序问题；迁移前后 `{}`/`()` 括号平衡校验通过，未改动任何 dependencies / namespace / compileOptions / native 配置。
- **语义等价性**：原 `jvmTarget = "21"` 与新 `JvmTarget.JVM_21` 均为 Java 21 目标字节码，与 `compileOptions` 的 `VERSION_21` 保持一致；新 DSL 为 KGP 1.9.20+ 稳定 API，对 Android 全部 compilation 生效，消除废弃 API 告警。
- **验证**：20 个文件替换计数与残留检查通过（`kotlinOptions` 全部清除）、括号平衡校验通过；完整 Compose/APK 编译以 GitHub Actions 为准。
- **未闭环（仍阻塞）**：真实 arm64 proot 二进制随包、终端向导复用与真机端到端验收维持阻塞（需 NDK 交叉编译 + arm64 平板），与历轮一致。

## v0.3.8 — PTY 会话内核接入终端执行层：模拟响应升级为真实命令执行

> 响应 2026-11-21 12:00 巡检日报 P0「PTY 会话链接线到进程执行层」+ P1「同步设计文档滞后状态」。v0.3.7 已落地会话编排内核但终端 UI 仍是模拟响应，本轮把内核接到命令执行层，属阶段5 可离线落地部分。保持三条不变量（无 host root / 官方源 / 仅 arm64）。接线位于 app 层，native 叶子模块定位与 core 不依赖 feature 的约束均不变。

- **新增 `app/src/main/java/com/suicoco/terminal/TerminalCommandExecutor.kt`（app 层适配器，纯 Kotlin/JDK 标准库）**：把 `PtySessionController` 会话内核包装为终端可用的命令执行器。① **安全分词** `tokenize()`：shell-like 单/双引号 + 反斜杠转义，不展开变量、不做 glob、不解释元字符，不经 shell、不拼接命令字符串，引号未闭合/含 NUL/空输入一律 fail-closed；② **no-root 前置校验** `isAllowed()`：与 `ProotManager.assertNoHostRoot` 同语义，拒绝裸 su/sudo 与 shizuku/--host-root/libsu 等危险标记；③ **真实执行** `execute()`：命令字符串→argv 交给会话内核，native 可用走 forkpty、不可用自动降级直接进程，非阻塞轮询读 + `\n` 分行逐行回调，超时上限 + `shouldContinue` 协程取消钩子，finally 幂等 close 回收会话。
- **改造 `app/src/main/java/com/suicoco/viewmodel/MainViewModel.kt`**：`execTerminalCommand` 从模拟响应（help/pwd/ls 硬编码）改为经执行器真实执行；内置 help/clear 仍本地处理，其余命令分词后走会话内核，IO 线程执行、逐行回传真实输出，并显示当前会话模式（native PTY / 进程降级）；`onCleared()` 统一 `closeAll()` 释放会话资源。
- **`docs/ARCHITECTURE.md` §7**：修正 native/pty 滞后描述——从「仅 /dev/ptmx 探测、完整 forkpty 未完成」更新为「v0.3.6 完整 forkpty 会话链 + v0.3.7 会话编排内核 + v0.3.8 终端接线」，剩余 proot 二进制随包与向导复用维持阻塞标注。
- **验证**：`TerminalCommandExecutor` + `PtySessionController` + `PtyBridge` 经 kotlinc 2.2.20 独立编译并运行单测全通过（分词/引号转义/no-root 拒绝/native 委托/降级执行/逐行回传/幂等 close/超时与取消）；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过；全部 `scripts/*.sh` `bash -n` 通过。完整 Compose/APK 编译以 GitHub Actions 为准。
- **未闭环（仍阻塞）**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH，需 NDK 交叉编译 + arm64 真机）；会话内核到向导 `ProcessRunner` 的统一复用与真机端到端验收维持阻塞。

## v0.3.7 — native/pty 会话编排内核：裸 JNI 桥升级为 fail-closed 会话 API + 进程降级

> 响应 2026-11-21 05:59 巡检日报 P0「native 完整实体化」历轮延续项。v0.3.6 已落地 forkpty 的 8 个 JNI 方法，但 PtyBridge 仍是「裸桥」——native 库加载失败时 `safeOpen` 直接返回 -1、上层无法真正执行命令，且无会话生命周期管理。本轮补齐会话编排内核，属阶段5 的可离线落地部分。保持三条不变量（无 host root / 官方源 / 仅 arm64）。真实 proot 二进制随包仍待 NDK 交叉编译 + 真机验证。

- **新增 `native/pty/.../PtySessionController.kt`（纯 Kotlin/JDK 标准库，可独立编译单测）**：把 PtyBridge 的 8 个 JNI 方法封装为生命周期安全的高层会话 API。① **统一句柄**：调用方拿到内核分配的单调递增 handle，内部映射到 native sid 或降级进程，永不暴露裸 sid，杜绝跨会话串扰与重复 close；② **native 优先 + 进程降级**：native 可用走 forkpty；不可用时降级到 `ProcessBuilder(argv)`（不经 shell、不拼接字符串、argv 逐元素传入，杜绝命令注入），使上层在纯 JVM / 未打包 .so 环境也能真实执行命令而非得到 -1；③ **fail-closed**：空 argv / 空元素 / 含 NUL 一律拒绝；每个 JNI 调用与 `available()` 均做异常兜底，JNI 抛异常时降级到进程路径而非崩溃；④ **幂等 close**：重复关闭返回 true、回收子进程、`closeAll()` 批量清理。降级路径 pump 线程非阻塞分块读 stdout/stderr、直写 stdin、waitFor 返回退出码。
- **依赖与架构**：新增类位于既有 `native:pty` 叶子模块（app 已依赖），零新依赖、无 Android/Compose/三方引用，core 不依赖 feature 的约束不变；只执行调用方 argv、不提权、不注入命令，no-root 仍由上层 `ProotManager.assertNoHostRoot` 保证。
- **验证**：PtySessionController + PtyBridge 经 kotlinc 2.2.20 独立编译（生成可执行 jar），**30 项单测全通过**（参数 fail-closed / native 委托读写-resize-isAlive-wait / 句柄与 sid 解耦 / 幂等 close / JNI 抛异常降级为真实进程且读到输出 / 纯 native 不可用降级 / 多会话隔离 / closeAll / 异常兜底）；单测过程中发现并修复两处真实健壮性缺口（`open`/`available` 未吞 JNI 异常，已补 try-catch 降级）。`pty.cpp` / `proot.cpp` 经 `g++ -std=c++17 -fsyntax-only -Wall`（补全 JNI mock）语法检查通过；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过；全部 `scripts/*.sh` `bash -n` 通过。完整 Compose/APK 编译以 GitHub Actions 为准。
- **未闭环（仍阻塞）**：会话编排内核到终端 UI（`MainViewModel.execTerminalCommand` 当前仍为模拟响应）与 `ProcessRunner` 的接线属阶段5 后续，待 proot 实体化后一并接通；真实 arm64 proot 二进制随包（SHA256 + RUNPATH 补丁）需 NDK 交叉编译 + arm64 真机，维持阻塞。

## v0.3.6 — native/pty 实体化：arm64 forkpty 伪终端会话链（8 JNI 方法）

> 响应 2026-11-20 23:59 巡检日报 P0「native 完整实体化」中唯一不依赖真机/NDK 运行时的可落地部分。保持三条不变量（无 host root / 官方源 / 仅 arm64）。属分阶段推进：本轮落地 PTY 会话链，真实 arm64 proot 二进制随包仍待 NDK 交叉编译 + 真机验证。

- **`native/pty/src/main/cpp/pty.cpp` 从「仅探测 /dev/ptmx」升级为真实 forkpty 会话链**，补齐 8 个 JNI 方法：① `nativeAvailable`（PTY 设备探测，保留）；② `nativeOpen(cols,rows,argv)` 以 `forkpty` 创建伪终端并在子进程 `execvp` 调用方传入的 argv；③ `nativeWrite` 向 master 写输入；④ `nativeRead` 用 `poll` 非阻塞读输出（短超时，避免 JNI 线程 hang，EIO 视为从端关闭）；⑤ `nativeResize` 走 `TIOCSWINSZ` 同步窗口尺寸；⑥ `nativeIsAlive` 以 `waitpid(WNOHANG)` 非阻塞探测并回收；⑦ `nativeWait` 阻塞等待并解析退出码；⑧ `nativeClose` 关闭 master + SIGHUP/SIGKILL 回收子进程，杜绝 fd 泄漏与僵尸进程。
- **安全不变量**：全局会话表 `unordered_map<id, shared_ptr<Session>>` 由 mutex 保护；argv 解析 fail-closed（任一元素异常整体拒绝）；本桥只执行调用方 argv、不自行提权、不注入命令，no-root 约束继续由上层 ProotManager 保证；master 设 `O_NONBLOCK`，输出读取由上层循环驱动。
- **`PtyBridge.kt` 补全 8 个 external 声明 + JVM 降级入口**：`safeAvailable()` / `safeOpen()` 在 native 库加载失败（纯 JVM 测试环境）时降级为 `/dev/ptmx` 探测与 `-1`，避免 `UnsatisfiedLinkError` 崩溃；`isNativeLoaded()` 供上层决定路径。此前该类仅有一个 `nativeAvailable`，`init{}` 直接 `loadLibrary` 会在 JVM 环境抛异常，本轮一并修复。
- **验证**：C++ 会话链经本地 `g++ -std=c++17 -fsyntax-only`（真实 jni.h + android/log.h mock）语法检查通过；Kotlin 侧经 kotlinc 2.2.20 独立编译通过；JNI 方法名/签名与 Kotlin external 声明逐一核对匹配。完整 Compose/APK 编译以 GitHub Actions 为准。**未做 arm64 真机端到端验证**（当前无真机、无 NDK 本地交叉编译环境）。
- **未闭环（仍阻塞）**：真实 arm64 proot 二进制随包（SHA256 + RUNPATH 补丁）需 NDK 交叉编译 + arm64 真机，维持阻塞；PTY 会话链到 `ProcessRunner` 的接线属阶段5，待 proot 实体化后一并接通。

## v0.3.5 — 设计文档同步：修正已知限制滞后状态（P1）

> 响应 2026-11-20 18:00 巡检日报 P1「同步设计文档滞后状态」。本轮为文档同步，无源码/功能变更，保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **`docs/ARCHITECTURE.md` §7 修正两处滞后描述**：①「安装向导原型为模拟执行」→ 更新为 v0.2.5 起 `ProcessRunner`+`InstallerController` 真实执行（proot 用户空间跑 debootstrap/apt，逐行日志、可取消）；②「补全为前缀过滤简版」→ 更新为 v0.3.1 起 `CompletionEngine` 智能模糊补全（三级打分/类型加权/文档词提取/token 区间计算），但仍未接入 LSP（P2 余项）。二者此前与已落地代码冲突，会误导开发者。
- **`docs/PLUGIN_SPEC.md` §8 补充一键安装闭环与清单 SHA 自洽机制**：新增 v0.3.4 官方插件「一键下载 + 自动安装」编排链路（含网页 URL→raw 直链、受控重定向 SSRF 防护、SHA256 校验、复用导入校验、登记 OFFICIAL）与 `scripts/sync-catalog-sha.py` 摘要回写机制说明，与 v0.3.4 实际代码对齐。
- **验证**：`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过；文档为纯 Markdown 变更，无 APK/插件字节改动，构建以在线 Actions 为准。

## v0.3.4 — 阶段6 收官：官方插件「一键下载 + 自动安装」闭环 + 修复清单摘要失配

> 响应 2026-11-20 06:03 巡检日报 P0「基于清单的官方插件一键下载 + 自动安装 UI 交互（内核与 downloadUrl() 已就绪，UI 未接）」。这是 v0.3.2 RELEASE.md 明确留待后续的阶段6 最后余项，本轮首次真正接通。保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **补挂 v0.3.4 APK asset（2026-11-20 22:10 轮次）**：v0.3.4 Release（id 452262006）此前仅附 4 个 `.suicj`，因沙箱到 GitHub blob 存储带宽不稳定未能在发布时随包。本轮通过断点续传从成功 CI run 44673088993 取回 `suicoco-debug-apk` 工件（zip 16,260,839 字节，`unzip -t` 无错误），解出 `app-debug.apk`（60,497,843 字节，SHA256 `e2e8aa5b221ffea3…`，含 `AndroidManifest.xml`、`classes.dex` 及 arm64-v8a 的 `libsuicoco_proot.so` / `libsuicoco_pty.so`），经 Release Asset API 补挂（HTTP 201）。至此 **v0.3.4 Release 具备 5 个可下载产物**（APK + 4 个 `.suicj`），与 v0.2.2~v0.3.3 完全一致，发布一致性缺口消除；三条不变量不变。

- **新增 `OfficialInstallController.kt`（feature:marketplace，可独立编译单测）**：编排内核——① `loadCatalog()` 把清单解析为展示条目并按宿主版本标注引擎兼容；② `resolveDownloadUrl()` / `resolveCatalogUrl()` 先复用 `PluginCatalog` 的文件名与仓库白名单校验，再把 github.com 网页 URL 安全转换为 raw.githubusercontent.com 二进制直链（**修复网页 URL 直接下载只得到 HTML 的真实缺陷**）；③ `fetchWithGuardedRedirects()` 受控重定向状态机，每次跟随前用 `isAllowedDownloadTarget()` 做白名单判定，杜绝「官方源 302 到内网/仿冒站」的 SSRF；④ `verifyDownloaded()` 复用内核常量时间 SHA-256 比对；⑤ `networkFetch()` 基于标准库 HttpURLConnection、关闭自动重定向。全程 fail-closed，不抛异常。
- **UI 接线 `MarketplaceScreen` + `PluginMarketplaceOverlay`**：市场面板新增官方插件清单（名称/版本/描述/依赖环境/引擎兼容标记）与「一键安装」按钮、清单刷新与安装反馈；浮层读取跨会话持久化的仓库地址，在 IO 线程执行「加载清单 → 点安装 → 受控下载 → SHA256 校验 → 复用 `ImportController` 完整安全校验 → 登记为 OFFICIAL」。第三方导入链路保持不变，业务规则不重复实现（单一真源 SuicjImportPolicy / OfficialInstallController）。
- **修复真实 bug：清单 SHA256 失配导致一键安装必然全被拒**。根因：`build-plugin.sh` 用 `zip -r` 打包会写入 mtime，CI 每次 `[skip ci]` 重打包后 `.suicj` 字节/SHA256 都变，而清单摘要写死不变。本轮按仓库真实产物回写 `release/suicj-catalog.json` 四个摘要；并新增 `scripts/sync-catalog-sha.py`，在 `build-plugins.yml` 打包后自动按真实产物回写清单摘要——从此「清单摘要 == 用户实际下载字节」长期自洽，不再随重打包漂移。
- **依赖**：`feature:marketplace` 增加 `implementation(project(":core:config"))`（feature→core，无架构回退；core 不依赖 feature）。
- **验证**：`OfficialInstallController` 经 kotlinc 2.2.20 独立编译并运行 **45 项单测全通过**（清单解析/引擎过滤/网页→raw 转换/路径穿越与非法文件名拒绝/SSRF 重定向拦截/重定向环上限/取数异常 fail-closed/SHA256 真实插件字节与篡改样本）；发现并修复 raw URL 漏 `release/` 段的真实 bug；`bash scripts/verify-plugin.sh` 4 个官方 `.suicj` 全通过（用在线真实字节）；全部安装脚本 `bash -n` 通过。Compose/APK 编译以 GitHub Actions 为准。

## v0.3.3 — 发布一致性补齐：v0.3.1 / v0.3.2 补建 tag+Release，v0.3.0 补挂 APK

> 响应 2026-11-19 23:59 巡检日报 P0「补建 v0.3.1 tag/release」与「补挂 v0.3.0 APK asset」。本轮为发布运维，无源码变更，保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **补建 tag / Release**：为 `6df8436`（v0.3.1 编辑器增强）创建 tag `v0.3.1` + Release（id 451986193），为 `6a362aeb`（v0.3.2 阶段6 后续）创建 tag `v0.3.2` + Release（id 451986266）；两者各附 5 个产物（`app-debug.apk` + hello/C-C++/Java/Python 四个 `.suicj`）。
- **补挂历史 APK**：为 v0.3.0 Release（id 450880483）补挂 `app-debug.apk`，此前其仅含 4 个 `.suicj`。至此 **v0.3.0 / v0.3.1 / v0.3.2 三个 Release 均具备 5 个可下载产物**，与 v0.2.2~v0.2.9 一致。
- **产物取证**：三个 APK 分别取自对应 success 的 CI run（v0.3.0 RUN 44458174373 / v0.3.1 RUN 44502837159 / v0.3.2 RUN 44563216331），逐一 `unzip -t` 通过、含 `AndroidManifest.xml` 与 `classes.dex`，大小递增（60,394,411 / 60,411,287 / 60,435,999 字节）与各自源码提交对应；四个 `.suicj` 经 `verify-plugin.sh` 全部通过。
- **版本一致性**：RELEASE.md / tag / Release 三处对齐至 v0.3.2 源码 + v0.3.3 发布运维记录，消除日报头号阻塞项「RELEASE.md 记 v0.3.x 但 tag/release 停在 v0.3.0」。
- **未闭环项**：native 完整实体化（真实 arm64 proot 二进制随包 + 完整 forkpty 会话链）需 NDK 交叉编译 + arm64 真机，本地无 SDK/NDK/真机且 seccomp 限制嵌套 ptrace，阻塞；阶段4/5/6 assignee 因项目成员仅所有者一人，无法指派；proot 端到端真机验证无设备；编辑器 LSP/DAP、minimap、多光标、撤销树及 `jvmTarget` DSL 迁移工程量大 / 无法本地编译验证，留待后续。

## v0.3.2 — 阶段6 后续：官方插件仓库清单内核 + 仓库地址跨会话持久化

> 响应 18:00 巡检日报 P0「阶段6 后续功能」。把 v0.3.0 的「输入框实时校验 / 保存按钮占位」升级为「清单可解析、可下载、可校验 + 地址真正落盘」。保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **新增 `release/suicj-catalog.json`（官方插件清单）**：列出 4 个官方 `.suicj`（hello / C-C++ / Java / Python）的 id、名称、版本、描述、文件名 `file`、真实 SHA256、`engine` 版本范围、`requiresEnv` 依赖环境。清单 URL 由 `PluginRepositoryConfig.catalogUrl()` 构造（`<仓库根>/release/suicj-catalog.json`）。
- **新增 `PluginCatalog.kt`（core:config，可独立编译单测）**：纯 Kotlin/Java 标准库、无 Android/网络/JSON 三方依赖的清单安全内核。① 自带极简 JSON 解析（递归下降）；② fail-closed 校验：清单大小上限 512 KiB、条目 ≤128、结构版本=1、id 格式/唯一、version 语义化、`file` 必须安全 `.suicj`（拒绝路径穿越/斜杠/反斜杠/控制字符）、SHA256 必须 64 位 hex、engine 范围合法、`requiresEnv` 白名单、file 唯一；③ `downloadUrl()` 复用 `PluginRepositoryConfig` 白名单构造下载地址，`catalogUrl()` 提供清单地址；④ `verifyChecksum()` 常量时间比对 SHA256，`isEngineCompatible()` 支持 `*`/精确/`^`/`>=`。任何非法输入返回 Failure、不抛异常。
- **仓库地址跨会话持久化（feature:settings）**：`RepositoryConfigController` 增 `normalizeOrNull()`（保存前规范化）与 `sanitizeLoaded()`（加载后再次白名单净化，防篡改存储值注入恶意源）；新增 `RepositoryConfigStore`（SharedPreferences，零新依赖，Android framework API）；`SettingsScreen` 用 `LocalContext` 读取已保存地址回填输入框，「保存」按钮真正落盘并显示「已保存，将在重启后生效」，输入变更清除提示。
- **验证**：内核经 kotlinc 2.2.20 独立编译 **50 项单测全通过**（解析合法/畸形/超限/重复 id/路径穿越/非法 sha/engine/env、下载 URL 白名单绕过拦截、SHA256 已知向量、引擎兼容矩阵、持久化净化）；真实 `suicj-catalog.json` 经内核解析成功、4 条目 SHA256 与引擎兼容逐一核对一致；`bash scripts/verify-plugin.sh` 4 个官方 .suicj 全通过；两安装脚本 `bash -n` 通过。Compose/APK 编译以 GitHub Actions 为准。
- **范围说明**：本轮落地清单内核、清单文件与地址持久化；基于清单的「官方插件一键下载 + 自动安装」UI 交互留待后续轮次（内核与下载 URL 已就绪）。

## v0.3.1 — 编辑器增强：补全从前缀过滤升级为智能模糊补全 + 修复插入错位 bug

> 响应 12:00 巡检日报 P2「补全从前缀过滤升级」。保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **新增 `CompletionEngine.kt`（core:syntax）**：此前 `core:syntax` 为 Placeholder。纯 Kotlin 标准库、无 Android/Compose 依赖、可独立编译单测的补全内核：① 三级模糊打分（精确 > 前缀 > 子串 > 子序列 fuzzy，大小写不敏感，短标签与高价值类型优先）；② 从当前文档已输入标识符动态提取「文档词」作为补全来源（对标 VSCode word-based suggestions）；③ 提供当前 token 提取与替换区间计算。
- **app 接线**：`MainViewModel.updateCompletions()` 由原 `label.startsWith(prefix)` 纯前缀过滤改为调用内核 `suggest()`（静态词库 + 文档词 + 三级打分）；`SNIPPETS`/`COMMON_WORDS` 词库保持不变，映射为内核候选。
- **修复真实 bug**：原 `acceptCompletion()` 把 `token.length` 当作光标列位置，在缩进或行中触发补全时插入错位（如 `    pri` + `print` 会变成 `   print pri`）。改为由内核计算 `[token 起始列, token 结束列)` 区间精确替换当前 token，缩进与行尾其它字符均正确保留。
- **架构**：未改任何依赖，`core:syntax` 仍为叶子 core 模块（app 原已依赖），无回退。
- **验证**：内核经 kotlinc 2.2.20 独立编译并跑多组单测（精确/前缀/子串/子序列/大小写/文档词/去重/插入区间/缩进 bug 回归）全通过；`bash scripts/verify-plugin.sh` 4 个官方 .suicj 全通过；Compose/APK 编译以 GitHub Actions 为准。

## v0.3.0 — 阶段6 收尾：第三方导入入口 UI + 仓库地址配置 UI

> 响应 06:00 巡检日报 P0「阶段6 收尾（可本地验证 / CI 安全）」：v0.2.9 已落地校验内核与仓库地址配置内核，但入口 UI 仍为 Placeholder。本轮把第三方 `.suicj` 导入入口与官方仓库地址配置落到真实 UI 并完成 app 层接线，消除死代码。保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **第三方导入入口 `feature:marketplace`**：新增 `ImportController`（纯逻辑，复用 `SuicjPackage`/`SuicjImportPolicy` 的完整安全校验，异常一律 fail-closed 映射为拒绝原因）与 `MarketplaceScreen`（VSCode Dark Modern 风格：导入按钮 + 成功摘要 + 拒绝原因展示）。app 层 `PluginMarketplaceOverlay` 用 `ActivityResultContracts.GetContent()` 选文件 → 复制到私有 cache → 交 `ImportController` 校验 → 成功登记到已安装列表（来源标记 `THIRD_PARTY`）。
- **仓库地址配置 UI `feature:settings`**：新增 `RepositoryConfigController`（纯逻辑，复用 `core:config` 的 `PluginRepositoryConfig`）与 `SettingsScreen`（实时 fail-closed 校验、合法地址显示规范化结果与 `release/suicj-catalog.json` 清单路径）。设置页内保留环境安装向导入口。
- **app 层接线**：活动栏齿轮 → 设置视图；扩展视图「官方插件下载 / 第三方 .suicj 导入」入口与命令面板「导入第三方 .suicj」→ 插件市场浮层；替换原模拟提示。所有 UI 均可达，无 Placeholder 死代码。
- **验证**：两个 controller 经 kotlinc 2.2.20 独立编译并跑单测——`RepositoryConfigController` 11 项（合法/仿冒域名/IP/异端口/凭证注入/fragment/ftp/路径穿越）、`ImportController` 6 项（成功映射/非 .suicj/空文件/SuicjException 原因透传/通用异常 fail-closed）全通过；`bash scripts/verify-plugin.sh` 4 个官方 .suicj 全通过；两安装脚本 `bash -n` 通过。Compose 编译以 GitHub Actions 为准。
- **范围说明**：本轮仅完成 UI 呈现与接线，仓库地址暂未做跨会话持久化（输入框实时校验、合法时按钮可用），如后续需要可接入 DataStore；官方仓库清单下载逻辑留待后续轮次。

## v0.2.9 — 历史 Release 产物补齐 + 官方插件仓库地址配置（阶段6 前置）

> 响应 23:59 巡检日报 P1「补齐 v0.2.5~v0.2.7 Release assets」与 P2「阶段6 官方插件仓库地址配置」。补齐四个 Release 的可下载产物，并为设置页仓库地址配置落地可 fail-closed 的安全校验内核。保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **补齐历史 Release assets**：为 v0.2.5 / v0.2.6 / v0.2.7 / v0.2.8 四个 GitHub Release 各补挂 5 个产物（`app-debug.apk` + hello / C-C++ / Java / Python 四个 `.suicj`），共 20 个。APK 取自各版本对应的 success Actions run（44235715828 / 44283667575 / 44320825401 / 44344585859），逐一确认含 `AndroidManifest.xml`；插件包经 `verify-plugin.sh` 全部校验通过。至此 v0.2.2~v0.2.8 全部 Release 均具备可下载产物。
- **新增 `PluginRepositoryConfig.kt`（core/config）**：纯标准库、可独立编译单测的官方插件仓库地址校验对象，对应 `docs/PLUGIN_SPEC.md` §8「设置中可配置仓库地址」。强制 https、域名白名单（github.com / raw / objects.githubusercontent.com）、拒绝 IP 字面量与私网/环回（SSRF）、拒绝 user:pass 凭证注入、端口仅允许缺省或 443、拒绝 fragment 与路径穿越，非法一律 fail-closed；`catalogUrl()` 由合法根地址构造 `release/suicj-catalog.json` 清单路径，为 feature:settings 配置 UI 与 feature:marketplace 官方下载提供基础。
- **验证**：`PluginRepositoryConfig` 经 kotlinc 2.2.20 真实编译，32 项单测（含 http/ftp/file 协议、仿冒域名、IPv4/IPv6/内网/元数据地址、凭证注入、异端口、fragment、路径穿越等样本）全通过；`bash scripts/verify-plugin.sh` 4 个官方 .suicj 全通过。core:config 无新增依赖，CI 编译安全。

## v0.2.8 — 第三方插件导入沙箱校验（阶段6 前置）

> 响应 18:00 巡检日报 P2「第三方 .suicj 导入沙箱校验（严格限定自有格式）」。第三方来源的 .suicj 是不可信输入，本轮把校验从「解压后补救」升级为「解压前拦截」，并修复引擎版本兼容判断的硬编码缺陷。保持三条不变量（无 host root / 官方源 / 仅 arm64）。

- **新增 `SuicjImportPolicy.kt`（core/extengine）**：纯标准库、可独立编译单测的安全判定对象，不依赖 Android/zip4j。提供 `review()` 解压前条目审查（空包 / 条目数 ≤512 / 单文件 ≤16 MiB / 解压总量 ≤32 MiB / 压缩比 >200:1 判为解压炸弹）、`unsafeNameReason()`（拒绝绝对路径、盘符、反斜杠、`..`/`.` 段、双斜杠、NUL/控制字符）、`isSafeMain()`（安全路径且必须 `.js`）、语义化版本比较 `compareVersion()` 与 `isEngineCompatible()`（支持 `*`/精确/`^x.y.z`/`>=x.y.z`，无法解析一律 fail-closed）。
- **`SuicjPackage.kt` 关键安全修复**：原实现在 `extractAll()` **之后**才 `walkTopDown` 校验路径，此时 zip-slip 恶意文件已写出到目标目录之外、校验形同虚设。改为解压前用 `ZipFile.getFileHeaders()` 映射为 `EntryInfo` 并调用 `review()` 预检，不安全即拒绝、不落盘；解压后再做一次 canonical 路径越界 + 符号链接拒绝的二次防御。
- **修复真实版本判断 bug**：原 `isVersionSupported()` 硬编码宿主版本 `0.1.0`、`^` 只比 major 导致高 minor 不兼容判断错误；改为接入策略的 `isEngineCompatible()`，宿主版本常量 `HOST_VERSION=0.2.8`，官方插件 `>=0.1.0` 仍兼容、声明 `>=9.9.9`/`^9.x` 的恶意或不兼容插件被拒。
- **main 入口强化**：从「存在即可」改为「安全路径 + `.js` 后缀 + 必须是普通文件（非目录/非符号链接）」。
- **`verify-plugin.sh` 对齐**：内嵌 Python 校验补齐与 Kotlin 策略一致的沙箱项（路径穿越/绝对路径/反斜杠/条目数/单文件/总量/压缩比/入口类型/id·version 格式/引擎兼容），CI 与每晚巡检复用同一套判定。
- **验证**：`SuicjImportPolicy` 经 kotlinc 2.2.20 真实编译并跑 37 项单测全通过；`SuicjPackage`+策略用依赖 stub 完整语义编译零错误（13 class），zip4j `getFileHeaders/getFileName/getUncompressedSize/getCompressedSize/isDirectory` API 经 javap 逐一核对；4 个官方 .suicj 全部通过，6 类自制恶意样本（zip-slip/绝对路径/反斜杠/伪装入口/不兼容引擎/解压炸弹）全部被拒；`bash -n` 通过。APK 编译以 GitHub Actions 为准。

## v0.2.7 — native 层实体化（ELF 校验 + PTY 能力探测）

> 阶段5 native 去骨架化的第一步：把 `:native:proot` / `:native:pty` 从返回固定字符串的 JNI 骨架，实体化为具备真实能力的实现。仅用标准 C/POSIX 调用，保持 native 叶子模块定位与三条不变量（无 host root / 官方源 / 仅 arm64）。

- **`:native:proot` 实体化**：`proot.cpp` 新增真实 ELF64 头校验——以二进制读取文件头，校验 ELF magic、`ELFCLASS64`、小端字节序、`e_machine == EM_AARCH64(183)`，用于注入的 proot/libproot.so 随包自检；`nativeProotVersion()` 不再伪造二进制版本，改为返回桥实现版本标识。
- **`ProotBridge.kt` 接口增强**：新增 `nativeValidateElf(path)` / `safeValidateArm64Elf(path)` / `safeVersion()`；native 库不可用时（纯 JVM 测试环境）自动降级为 JVM 侧等价校验（ByteBuffer 解析前 20 字节），避免 `UnsatisfiedLinkError` 崩溃。保留原 `nativeProotVersion()` public API 向后兼容。
- **`:native:pty` 实体化**：`pty.cpp.nativeAvailable()` 由硬编码 `JNI_TRUE` 改为真实探测 `/dev/ptmx`（`open(O_RDWR|O_CLOEXEC)` + `close`），设备不可用/权限受限时返回 false，供上层决定是否回退到 JVM 进程执行路径；保持 `nativeAvailable(): Boolean` API 不变。
- **验证**：两个 C++ 文件经 `g++ -std=c++17 -Wall -Wextra -Werror` 严格编译零错误零警告；JNI 签名经 `javac -h` 逐一核对一致；ELF 校验算法用真实 arm64 ELF（termux proot 5.1.107.102）、伪造 x86-64 ELF、垃圾文件、不存在路径四类样本测试，判定全部符合预期，并与 `readelf -h` 交叉验证一致；`bash scripts/verify-plugin.sh` 4 个 .suicj 全部通过；两个安装脚本 `bash -n` 语法通过。
- **范围说明**：本轮为 native 桥的能力实体化，未随包真实 proot 二进制、未实现完整 forkpty 会话链（需 NDK 交叉编译 + arm64 真机验证，受当前环境限制，留待后续真机阶段）；APK 编译以 GitHub Actions 为准。

## v0.2.6 — CI 依赖升级（消除 Node 20 deprecated 与 runner 迁移风险）

- **P2 CI 依赖升级**（2026-11-18 12:00 巡检日报新发现项）：
  1. `actions/checkout@v4` → `@v5`、`actions/setup-java@v4` → `@v5`、`actions/upload-artifact@v4` → `@v5`，统一迁移到 Node 24 运行时，消除 GitHub Actions 对 Node 20 的 deprecated 告警与被强制跑在 Node 24 的警告；
  2. 两个 job 的 `runs-on: ubuntu-latest` 固定为 `ubuntu-24.04`，避免 ubuntu-latest 迁移至 Ubuntu 26 带来的工具链（NDK 27 / CMake 3.31）兼容不确定性；
  3. `build-plugins.yml` 同步升级 `checkout@v5` + `ubuntu-24.04`，并新增 `concurrency` 组串行化产物提交——修复本轮暴露的真实问题：多个 commit 紧邻推送时，两次产物提交 job 并发 `git push` 导致非快进冲突（其中一次失败）；加并发组后改为排队，消除该竞态；
  4. 升级前已通过 GitHub REST API 确认 checkout@v5 / setup-java@v5 / upload-artifact@v5 三个 major tag 均存在（HTTP 200），升级后由 GitHub Actions 实跑验证。
- 本轮为纯 CI 配置改动，无 Kotlin/Compose 源码变更，APK 构建逻辑与 4 个插件产物不变。

## v0.2.5 — 阶段4 收尾：安装向导对接真实 PTY 执行

- **P0 阶段4 收尾（向导对接真实进程执行）**：将 `:feature:onboarding` 从占位实现为真实的 Compose 安装向导，取代早期"点击即完成"模拟：
  1. `core/term` 新增 `ProcessRunner`：用 ProcessBuilder 真实启动 proot 命令、合并 stdout/stderr 并**逐行回传日志**，支持按 tag 取消子进程；不依赖需 NDK 交叉编译的 native/pty JNI 骨架，CI 可编译验证。
  2. `feature/onboarding` 新增 `InstallerController`（下载→解压→apt 更新→工具链安装状态机，幂等锁、Mutex 保护、取消支持、日志上限 500 行）与 `OnboardingWizard`（VSCode Dark Modern 风格 Compose UI：步骤/进度条/逐行日志自动滚动/开始·取消按钮）。
  3. `ProotManager` 支持 `SUICOCO_PROOT` 环境变量注入 libproot.so 绝对路径（阶段5 实体化路径），否则回退 app nativeLibraryDir。
  4. **修复真实 bug**：`assertNoHostRoot` 旧版对整条 argv 做 `"su"` 子串匹配，会把 proot 路径 `com.suicoco` 内的 "su" 误判为提权、导致向导必然失败；改为跳过 argv[0] 并对裸 su/sudo 整词匹配、危险标记子串匹配。
- 本轮为纯 Kotlin/Compose 改动，native 真实 arm64 libproot.so 实体化仍属阶段5（需 NDK 交叉编译，本地无 Android SDK，留待后续）。
- 验证：`bash scripts/verify-plugin.sh` 4 个 .suicj 全部通过；Compose/Kotlin API 静态核对与括号配平通过；APK 编译以 GitHub Actions 为准。

## v0.2.4 — 阶段4 第一步：安装脚本 proot 化 + rootfs 真实解压

- **P0 阶段4 真实安装落地（第一步）**：
  1. `scripts/install-ubuntu-minimal.sh` 重写为 **proot 版**：弃用 debootstrap + sudo chroot（需 host root，违反不变量），改为下载 Ubuntu 官方 base rootfs（cdimage.ubuntu.com，arm64）+ 官方 SHA256SUMS 校验 + proot fake-root（`-0`）执行 apt-get update，全程无 su/sudo；
  2. `scripts/install-lang-env.sh` 同步重写为 proot 版：在容器内以 apt 官方源安装语言工具链，无 chroot；
  3. `core/distro` `RootfsManager.extract` 从空壳 stub 实现为真实解压：纯 Kotlin 解析 ustar/PAX/GNU tar（符号链接/硬链接/权限位），含路径穿越防护，无需外部 tar 二进制；
  4. **修复失效下载源**：`DistroProfile.UBUNTU_2404` 原 `partner-images.canonical.com` 地址已 404，改用 cdimage.ubuntu.com 官方 ubuntu-base 24.04.5 arm64 并内置 SHA-256 校验值（`download()` 下载后强制校验）；
  5. `docs/INSTALLER_DESIGN.md` 同步更新脚本迁移与解压说明。
- 本轮未替换 `:feature:onboarding` 模拟执行（Compose 向导对接 PTY 为下一步），native proot/pty 实体化仍为待办。

## v0.2.3 — v0.2.2 正式 Release 发布，阶段5 定义修订

- **P0 落地**：创建 `v0.2.2` tag 与 GitHub Release，附 `app-debug.apk` 与 4 个官方 `.suicj` 插件包（hello / C-C++ / Java / Python），产物取自 Actions RUN 44207560406 / 44207560401（双 job success）。
- **P1 阶段5 定义修订**：随 v0.2.x 弃用 Electron/Web 原型，阶段5 由「Electron 桌面壳」修订为「安卓 proot 运行时与真实环境安装对接」（native proot/pty 实体化、安装脚本 proot PTY 执行）；`docs/INSTALLER_DESIGN.md`、`docs/ARCHITECTURE.md` 同步更新。
- 本轮未改动源码，CI 保持双 job success。

## v0.2.2 — CI 全链路修复，APK 构建打通

- **CI 修复链**（连续 5 次失败的根因逐一排除）：
  1. 移除持续故障的第三方 action `android-actions/setup-android@v3`；
  2. 修复 `sdkmanager: command not found`——自包含下载 Android cmdline-tools 到 `$RUNNER_TEMP/android-sdk` 并显式加入 PATH；
  3. 补推缺失的 `gradle/wrapper/gradle-wrapper.jar`（此前二进制漏推，导致 `GradleWrapperMain` 找不到）；
  4. **补齐 37 个漏推文件**：全模块的 `AndroidManifest.xml`、`CMakeLists.txt`、`themes.xml`、`proguard-rules.pro` 及 `release/*.suicj`——这是 `processDebugMainManifest` 失败的真正根因，仓库此前从未推全。
- **验证**：GitHub Actions 两个 job 全部 success，`app-debug.apk` 成功产出，4 个 `.suicj` 校验通过。
- 后续建议（详见项目讨论区 2026-11-18 日报）：发布正式 tag 与 GitHub Release；阶段4 真实安装脚本对接；native proot 实体化。

## v0.2.1 — 修复 CI APK 构建

- 移除持续故障的第三方 action `android-actions/setup-android@v3`（连续 5 次构建失败），改用预装 SDK + 许可证接受（后因 sdkmanager 不在 PATH 由 v0.2.2 进一步完善）

## v0.2.0 — 安卓原生架构重建

> **重大方向修正**：从早期 Web/Electron 原型（已归档至 `legacy-web-prototype/`）重建为面向安卓平板的原生 APK，架构借鉴 JCode。

- **软件本体**：Kotlin + Jetpack Compose 多模块工程（20 个模块，沿用 JCode 依赖规则），VSCode Dark Modern 工作台 UI（活动栏/资源管理器/编辑器标签/面包屑/终端面板/命令面板/补全弹层/状态栏，无 AI 入口）
- **插件引擎**：`.suicj` 自有格式（zip + manifest + main.js），Rhino JS 引擎执行，manifest 强校验 + engines 兼容性 + 目录穿越防护；仅此一种格式，不兼容其他
- **语言插件**：C/C++、Python、Java + 示例，4 个 `.suicj` 产物全部通过校验
- **运行时**：proot 命令构建器（硬性无 host root）、Ubuntu 24.04 ARM64 官方 rootfs 下载器、apt 官方源工具链目录、图形化安装向导
- **native 层**：proot / pty JNI 桥骨架（arm64-v8a）
- **产物**：`app-debug.apk` + `release/*.suicj`

构建环境：JDK 21 / Android SDK platform 36 / NDK 27.0.12077973 / CMake 3.31.6 / Gradle 8.14.3。

### 已知限制（后续阶段）

- native 层为 JNI 骨架，真实 proot .so 需随包集成
- 安装向导原型为模拟执行，真实 proot/apt 脚本待对接
- 语法高亮为基础着色，补全为前缀过滤，未接入 LSP/DAP
- 编辑器为 Compose 文本域，无 minimap/多光标/撤销树

## v0.1.0 — Web 原型（已归档）

早期的 Electron/Web 原型，已移至 `legacy-web-prototype/`，仅作 UI 参考，非交付物。因方向错误（PC 桌面而非安卓平板 APK）弃用。

