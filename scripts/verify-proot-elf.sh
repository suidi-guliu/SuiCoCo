#!/usr/bin/env bash
# 校验 arm64-v8a libproot.so 的 ELF/ABI 基线，供随包前与 CI 使用。
# 不交叉编译 proot，也不替代真机验收；仅落实 issue #1 中「SHA256 / RUNPATH / 动态依赖」的可自动化部分。
set -euo pipefail

if [ "$#" -lt 1 ] || [ "$#" -gt 2 ]; then
  echo "用法: bash scripts/verify-proot-elf.sh <libproot.so 路径> [期望 SHA256]" >&2
  exit 2
fi

TARGET="$1"
EXPECTED="${2:-}"

if [ ! -f "$TARGET" ]; then
  echo "FAIL: 文件不存在: $TARGET" >&2
  exit 1
fi
if [ ! -s "$TARGET" ]; then
  echo "FAIL: 文件为空: $TARGET" >&2
  exit 1
fi

# 固定头部校验：ELF64 / 小端 / ET_DYN / EM_AARCH64，同时算 SHA256。
python3 - "$TARGET" "$EXPECTED" <<'PY'
import hashlib
import struct
import sys

path = sys.argv[1]
expected = sys.argv[2].strip().lower()

with open(path, "rb") as fh:
    head = fh.read(20)
if len(head) < 20 or head[:4] != b"\x7fELF":
    sys.exit("FAIL: 非 ELF 文件（magic 不匹配）")
if head[4] != 2:
    sys.exit("FAIL: 非 ELFCLASS64")
if head[5] != 1:
    sys.exit("FAIL: 非 ELFDATA2LSB（小端）")

e_type, e_machine = struct.unpack_from("<HH", head, 16)
if e_type != 3:
    sys.exit("FAIL: 非 ET_DYN 共享对象（e_type=%d）" % e_type)
if e_machine != 183:
    sys.exit("FAIL: 非 AArch64（e_machine=%d）" % e_machine)

sha = hashlib.sha256()
with open(path, "rb") as fh:
    for chunk in iter(lambda: fh.read(1 << 20), b""):
        sha.update(chunk)
digest = sha.hexdigest()
if expected and digest != expected:
    sys.exit("FAIL: SHA256 不匹配：期望 %s，实际 %s" % (expected, digest))

print("ELF64 / LSB / ET_DYN / EM_AARCH64: OK")
print("SHA256: %s" % digest)
PY

# 动态段检查依赖 readelf；Ubuntu CI 自带 binutils，缺失时明确降级而非静默通过。
READELF="$(command -v readelf || command -v llvm-readelf || true)"
if [ -z "$READELF" ]; then
  echo "WARN: 未找到 readelf/llvm-readelf，跳过 RUNPATH 与 NEEDED 检查"
  echo "结论: PASS（基础 ELF/SHA256 校验；完整检查请在 CI 环境执行）"
  exit 0
fi

DYNAMIC="$("$READELF" -d "$TARGET" 2>/dev/null || true)"
RUNPATHS="$(printf '%s\n' "$DYNAMIC" | grep -E '\((RUNPATH|RPATH)\)' | sed -nE 's/.*\[(.*)\].*/\1/p' || true)"
NEEDED="$(printf '%s\n' "$DYNAMIC" | grep -E '\(NEEDED\)' | sed -nE 's/.*\[(.*)\].*/\1/p' || true)"

if [ -n "$RUNPATHS" ]; then
  IFS=':' read -ra parts <<< "$RUNPATHS"
  for entry in "${parts[@]}"; do
    [ -z "$entry" ] && continue
    case "$entry" in
      '$ORIGIN'|'${ORIGIN}'|'$ORIGIN/'*|'${ORIGIN}/'*) ;;
      *)
        echo "FAIL: RUNPATH/RPATH 含非 \$ORIGIN 路径，可能依赖 host 文件系统: $entry" >&2
        exit 1
        ;;
    esac
  done
fi

while IFS= read -r lib; do
  [ -z "$lib" ] && continue
  case "$lib" in
    */*)
      echo "FAIL: NEEDED 含绝对路径或相对路径: $lib" >&2
      exit 1
      ;;
    *.so.6|*ld-linux*|*libsu*|*Shizuku*)
      echo "FAIL: NEEDED 含 glibc/host-root/root 栈依赖: $lib" >&2
      exit 1
      ;;
  esac
done <<< "$NEEDED"

echo "RUNPATH/RPATH: ${RUNPATHS:-<empty>}"
echo "NEEDED: $(printf '%s' "$NEEDED" | tr '\n' ' ')"
echo "结论: PASS"
