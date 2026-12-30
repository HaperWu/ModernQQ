#!/usr/bin/env bash
# 打包热更新插件（只含 xposed 包：hook / 桥接逻辑，不含 UI 与资源）。
#
# 用法：
#   tools/build-plugin.sh [版本号] [输出zip路径]
#
# 前提：已经编译过 release 的 Kotlin 类（./gradlew :app:compileReleaseKotlin）。
# 输出 zip 内包含 classes.dex 和 manifest.json，直接在模块「设置 → 热更新插件」中导入。
set -euo pipefail

VERSION="${1:-0.1.0}"
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ANDROID_HOME="${ANDROID_HOME:-/opt/android-sdk}"
BUILD_TOOLS_VERSION="${BUILD_TOOLS_VERSION:-37.0.0}"
BUILD_TOOLS="$ANDROID_HOME/build-tools/$BUILD_TOOLS_VERSION"
ANDROID_PLATFORM_JAR="${ANDROID_PLATFORM_JAR:-$ANDROID_HOME/platforms/android-37.2/android.jar}"
D8="$BUILD_TOOLS/d8"

if [ -z "${JAVA_BIN:-}" ] && [ -d /root/.sdkman/candidates/java/21.0.13.1+2-zulu/bin ]; then
    JAVA_BIN=/root/.sdkman/candidates/java/21.0.13.1+2-zulu/bin/java
fi
export JAVA_HOME="${JAVA_HOME:-$(dirname "${JAVA_BIN:-$(command -v java)}")/..}"

CLASSES_DIR="$ROOT/app/build/intermediates/built_in_kotlinc/release/compileReleaseKotlin/classes/io/github/haperwu/modernqq/xposed"
WORK_DIR="$ROOT/build/plugin"
OUT="${2:-$WORK_DIR/ModernQQ-plugin-$VERSION.zip}"

if [ ! -d "$CLASSES_DIR" ]; then
    echo "找不到 $CLASSES_DIR" >&2
    echo "请先执行：./gradlew :app:compileReleaseKotlin" >&2
    exit 1
fi
if [ ! -f "$ANDROID_PLATFORM_JAR" ]; then
    echo "找不到 android.jar：$ANDROID_PLATFORM_JAR" >&2
    exit 1
fi

rm -rf "$WORK_DIR/classes" "$WORK_DIR/dex"
mkdir -p "$WORK_DIR/classes" "$WORK_DIR/dex"
cp "$CLASSES_DIR"/*.class "$WORK_DIR/classes/"
# 壳类 ModernQQModule 留在 APK 中（LSPosed 入口），不能进插件 dex。
rm -f "$WORK_DIR/classes"/ModernQQModule*.class

"$D8" --release --min-api 26 --lib "$ANDROID_PLATFORM_JAR" \
    --output "$WORK_DIR/dex" "$WORK_DIR/classes"/*.class

DEX="$WORK_DIR/dex/classes.dex"
if [ ! -f "$DEX" ]; then
    echo "d8 没有输出 classes.dex" >&2
    exit 1
fi

SHA="$(sha256sum "$DEX" | awk '{print $1}')"
CREATED_AT="$(date -u +%Y-%m-%dT%H:%M:%SZ)"
cat > "$WORK_DIR/manifest.json" <<JSON
{"version":"$VERSION","shell":1,"createdAt":"$CREATED_AT","minShellVersion":1,"sha256":"$SHA"}
JSON

mkdir -p "$(dirname "$OUT")"
rm -f "$OUT"
(cd "$WORK_DIR/dex" && zip -q -j "$OUT" classes.dex)
(cd "$WORK_DIR" && zip -q -j "$OUT" manifest.json)

echo "plugin version: $VERSION"
echo "plugin sha256 : $SHA"
echo "plugin size   : $(du -h "$OUT" | awk '{print $1}') ($(stat -c %s "$OUT") bytes)"
echo "dex size      : $(du -h "$DEX" | awk '{print $1}')"
echo "output        : $OUT"
