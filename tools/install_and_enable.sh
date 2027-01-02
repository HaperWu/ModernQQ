#!/usr/bin/env bash
# 安装 ModernQQ 到设备，并在 LSPosed 里注册 + 启用（作用域 = com.tencent.mobileqq）。
#
#   ./tools/install_and_enable.sh [serial]
#   未传 serial 时依次取 $ANDROID_SERIAL；再否则若 adb devices 恰好有 1 台在线设备则自动选它；多台在线时报错并提示显式传入。
#
# 原理（与 qqmoremd 同款流程）：
#   LSPosed v2.x 把「模块是否启用 / 作用域」记在 /data/adb/lspd/config/modules_config.db 里。
#   设备上没有 sqlite3，所以流程是：
#     设备 → 拉取 db(+wal+shm) → 本机 python 改写 → 推回单个 db → 删掉残留 -wal/-shm
#     → 重启手机让 LSPosed 重新加载配置。
#
# 只做「安装 + 注册 + 启用 + 重启」；重启后可通过 input tap/swipe 等模拟交互或手动方式验收界面。
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
resolve_serial() {
  local s="${1:-${ANDROID_SERIAL:-}}"
  if [ -z "$s" ]; then
    local online
    online="$(command adb devices | awk 'NR > 1 && $2 == "device" {print $1}')"
    if [ "$(printf '%s\n' "$online" | sed '/^$/d' | wc -l)" -eq 1 ]; then
      s="$(printf '%s\n' "$online" | sed '/^$/d' | head -1)"
    fi
  fi
  if [ -z "$s" ]; then
    echo "未指定目标设备序列号。请先运行 adb devices -l，然后执行：$0 <serial>（或设置 ANDROID_SERIAL）。" >&2
    command adb devices >&2
    exit 1
  fi
  printf '%s' "$s"
}
SERIAL="$(resolve_serial "${1:-}")"
PKG="io.github.haperwu.modernqq"
SCOPE="com.tencent.mobileqq"
APK="${ROOT}/app/build/outputs/apk/release/app-release.apk"
WORK="/tmp/modernqq-lspd"
LSPD_DB="/data/adb/lspd/config/modules_config.db"

adb_() { command adb -s "$SERIAL" "$@"; }

echo "==> 1/6 检查 APK"
if [ ! -f "$APK" ]; then
  echo "没有找到 $APK，先执行 ./gradlew :app:assembleRelease" >&2
  exit 1
fi
ls -la "$APK"

echo "==> 2/6 安装"
adb_ install -r "$APK"

echo "==> 3/6 取得设备上的 APK 路径"
APK_PATH="$(adb_ shell pm path "$PKG" | head -1 | tr -d '\r' | sed 's/^package://')"
echo "    $APK_PATH"

echo "==> 4/6 拉取 LSPosed 数据库"
rm -rf "$WORK"; mkdir -p "$WORK"
for f in modules_config.db modules_config.db-wal modules_config.db-shm; do
  adb_ shell su -c "cp $LSPD_DB${f#modules_config.db} /data/local/tmp/$f 2>/dev/null || true"
  adb_ pull "/data/local/tmp/$f" "$WORK/$f" >/dev/null 2>&1 || true
done
ls -la "$WORK"

echo "==> 5/6 注册并启用模块"
python3 "$ROOT/tools/lspd_enable.py" "$WORK/modules_config.db" "$PKG" "$APK_PATH" "$SCOPE"

echo "==> 6/6 推回数据库并重启设备"
adb_ push "$WORK/modules_config.db" /data/local/tmp/modules_config.db >/dev/null
adb_ shell su -c "cp /data/local/tmp/modules_config.db $LSPD_DB && rm -f $LSPD_DB-wal $LSPD_DB-shm /data/local/tmp/modules_config.db* && ls -la /data/adb/lspd/config/"

echo "    重启手机…"
adb_ reboot
adb_ wait-for-device
echo "    等待开机完成…"
until [ "$(adb_ shell getprop sys.boot_completed 2>/dev/null | tr -d '\r')" = "1" ]; do sleep 3; done
echo "==> 完成。开机后启动 QQ 即可看到效果。"
echo "    查看日志: adb -s $SERIAL logcat -s ModernQQ LSPosed"
