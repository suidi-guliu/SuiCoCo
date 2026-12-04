#!/usr/bin/env bash
# 把已在 NDK 27 环境交叉编译并通过静态校验的 arm64 libproot.so 打包进 APK 的 jniLibs。
# 仅完成「校验 → 复制 → SHA256 登记」的可自动化部分，不交叉编译、不替代 arm64 真机端到端验收（issue #1）。
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
SRC="${1:-$ROOT/release/libproot.so}"
DEST_DIR="$ROOT/app/src/main/jniLibs/arm64-v8a"
DEST="$DEST_DIR/libproot.so"
MANIFEST="$ROOT/release/libproot.sha256"
EXPECTED="${2:-${SUICOCO_PROOT_SHA256:-}}"

# fail-closed：没有真实二进制就明确失败并指向阻塞项，绝不生成占位/伪造产物。
if [ ! -f "$SRC" ] || [ ! -s "$SRC" ]; then
  echo "FAIL: 未找到非零大小的 libproot.so: $SRC" >&2
  echo "真实 arm64 二进制需在 NDK 27 环境交叉编译后放入 release/（issue #1），本脚本不伪造产物。" >&2
  exit 1
fi

VERIFY_ARGS=("$SRC")
if [ -n "$EXPECTED" ]; then
  VERIFY_ARGS+=("$EXPECTED")
fi
bash "$ROOT/scripts/verify-proot-elf.sh" "${VERIFY_ARGS[@]}"

SHA="$(sha256sum "$SRC" | cut -d' ' -f1)"
mkdir -p "$DEST_DIR"
if [ -f "$DEST" ] && [ "$(sha256sum "$DEST" | cut -d' ' -f1)" = "$SHA" ]; then
  echo "jniLibs 目标已一致，跳过复制: $DEST"
else
  cp -f "$SRC" "$DEST"
  echo "已打包: $DEST"
fi
printf '%s  %s\n' "$SHA" "libproot.so" > "$MANIFEST"

echo "SHA256 清单: $MANIFEST"
echo "结论: PASS（静态打包完成；仍需 arm64 平板真机端到端验收，issue #1）"
