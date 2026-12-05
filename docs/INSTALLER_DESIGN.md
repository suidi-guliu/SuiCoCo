# 图形化安装向导设计

## 1. 目标

让使用者通过**纯图形化操作**完成两层安装，无需命令行、无需 root：

1. **Ubuntu 精简系统**（L1）：下载官方 ARM64 rootfs，经 proot 在安卓用户空间运行
2. **语言环境**（L4）：apt 官方源安装 C/C++、Python、Java 工具链

## 2. 分层依赖

```
[系统未安装] → 语言环境安装按钮禁用
[系统已安装] → 可安装任意语言环境
```

强约束：未安装 Ubuntu 底座时，不允许安装语言环境。

## 3. 向导步骤

| 步骤 | 标题 | 来源 | 执行 |
|---|---|---|---|
| 1 | 下载 Ubuntu 24.04 LTS (ARM64) | cdimage.ubuntu.com 官方 ubuntu-base（SHA-256 强校验） | RootfsManager.download + extract |
| 2 | C/C++ 工具链 | Ubuntu apt 官方源 | apt-get install gcc g++ gdb cmake make |
| 3 | Python 环境 | Ubuntu apt 官方源 | apt-get install python3 python3-pip python3-dev |
| 4 | Java 环境 | Ubuntu apt 官方源 | apt-get install openjdk-17-jdk maven |

每步显示：标题、来源徽标（🔒 官方源）、状态（待安装/安装中/完成）、进度。

> **步骤 1 来源说明**：rootfs 固定取自 `cdimage.ubuntu.com` 的 `ubuntu-base-24.04.5-base-arm64.tar.gz`（`DistroProfile.UBUNTU_2404.downloadUrl`），与 `scripts/install-ubuntu-minimal.sh` 的下载源一致；官方 `SHA256SUMS` 校验值内置于 `DistroProfile.UBUNTU_2404.sha256`，`RootfsManager.download` 下载完成后强制比对，不匹配即删除归档并抛错（非「尽力而为」校验）。`archive.ubuntu.com` 仅作为步骤 2～4 的 apt 软件包源，不是 rootfs 镜像来源。

## 4. 无 root 实现

- 隔离完全在 proot 用户空间，`-0` 提供 guest 内的 fake root（apt 需要）
- 无 su、无 libsu、无 Shizuku
- rootfs 存放于 app 私有目录 `filesDir/distro/ubuntu-24.04`

## 5. proot 命令（ProotManager.buildCommand）

```
libproot.so -r <rootfs> -0 \
  -b /dev:/dev -b /proc:/proc -b /sys:/sys \
  -w /workspace --kill-on-exit --link2symlink --sysvipc \
  -k 6.1.0 --verbose=-1 <command...>
```

### 5.1 随包 libproot.so 验收清单（v0.4.1 落地自动化部分）

真实 arm64 `libproot.so` 仍受 NDK 27 交叉编译 + arm64 平板真机条件限制（issue #1），但以下静态校验已可由 `scripts/verify-proot-elf.sh` 自动执行，并在 `.github/workflows/build.yml` 中于 `release/libproot.so` 存在时强制运行：

```bash
bash scripts/verify-proot-elf.sh release/libproot.so [期望SHA256]
```

校验通过后可用 `scripts/package-proot.sh` 完成随包步骤（同样仅在真实二进制存在时执行，缺失即 fail-closed）：

```bash
bash scripts/package-proot.sh release/libproot.so [期望SHA256]
```

- 脚本先复跑上述静态校验，再把二进制复制到 `app/src/main/jniLibs/arm64-v8a/libproot.so` 并写入 `release/libproot.sha256`；前者是 `ProotManager.resolveProotPath()` 在 `SUICOCO_PROOT` 未注入时的 `nativeLibraryDir` 回退路径，后者用于发布产物溯源；
- **期望 SHA256 自洽（v0.3.59）**：权威登记值放在 `RELEASE.md` 的 `PROOT_EXPECTED_SHA256:` 行（首个合法 64 位小写 hex）。`.github/workflows/build.yml` 校验步骤读取该值作为第二参数传入 `verify-proot-elf.sh` 做逐字节比对，并注入 `SUICOCO_PROOT_SHA256` 供 `package-proot.sh` 复用同一基准；登记值缺失 / 非法时 fail-closed，真实二进制落地时须同步登记其 SHA256（CI 取首个合法登记行，新版本追加时置顶）。当前未登记，与「无真实 `.so` 不伪造产物」口径一致；
- `.github/workflows/build.yml` 在 `release/libproot.so` 存在时依次运行校验与打包步骤；无真实二进制时两步均条件跳过，仓库不伪造随包 `.so`；
- ELF64 / 小端 / `ET_DYN` / `EM_AARCH64`（e_machine=183），magic 与文件头字段逐项校验；
- SHA256 计算输出，传入期望值时严格比对，不一致即失败；
- `RUNPATH` / `RPATH` 仅允许 `$ORIGIN` / `${ORIGIN}` 及其子路径，禁止 host 绝对路径或外链目录；
- `NEEDED` 不得含路径分隔符、glibc 风格 `*.so.6`、`ld-linux`、`libsu*` / `Shizuku*` 等 host root / root 栈依赖；
- 本脚本**不产出也不伪装** libproot.so：仓库当前 `:native:proot` 仍为 arm64 ELF 校验 JNI 桥，真实 proot 二进制需在具备 NDK 27 的环境交叉编译后放入 `release/` 并登记 SHA256，再经真机完成「启动 proot → apt 官方源安装 → 四语言工具链可用」验收。

## 6. 原型与真实执行

- 网页/原型阶段：向导步骤为模拟（点击即标记完成）
- 安卓真机阶段（阶段5，2026-11-18 修订）：每步通过 proot PTY 执行真实脚本，逐行回传日志与进度；由 `:core:distro` 的 RootfsManager / ProotManager 驱动，`:native:proot` / `:native:pty` 提供真实 arm64-v8a JNI 桥
- 原定「Electron 桌面壳」方案已随 v0.2.0 方向修正弃用（归档于 `legacy-web-prototype/`），不再作为执行载体
- 脚本已随 v0.2.4 从 legacy-web-prototype 迁移并适配为 **proot 版**：`scripts/install-ubuntu-minimal.sh`（下载 cdimage.ubuntu.com 官方 ubuntu-base rootfs + SHA256 校验 + proot fake-root 刷新 apt 索引）与 `scripts/install-lang-env.sh`（proot 内 apt 官方源装工具链），全程无 su/sudo/chroot；真机由 app 经 PTY 执行并通过 `SUICOCO_PROOT` 注入释放的 `libproot.so`（arm64-v8a），输出逐行回传向导日志
- rootfs 下载由 `:core:distro` `RootfsManager.download` 完成并对内置官方 SHA256SUMS 值做强校验（不匹配即删除并抛错），解压由 `RootfsManager.extract` 完成（纯 Kotlin ustar/PAX/GNU tar 解析 + 路径穿越防护），与脚本下载源（`DistroProfile.UBUNTU_2404`，cdimage.ubuntu.com ubuntu-base 24.04.5 arm64）保持一致
