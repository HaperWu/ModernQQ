#!/usr/bin/env python3
"""Build the native Zygisk module and package a Magisk/KernelSU flashable ZIP.

Usage: python3 tools/package_zygisk.py [--skip-apk] [--skip-native]
Output: app/build/outputs/zygisk/ModernQQ-v<versionName>-zygisk.zip
"""
import argparse
import hashlib
import json
import os
import re
import shutil
import subprocess
import sys
import zipfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent.parent
APK = ROOT / "app/build/outputs/apk/release/app-release.apk"
GRADLE = ROOT / "gradlew"
CMAKE_SOURCE = ROOT / "app/src/main/cpp"
BUILD_ROOT = ROOT / "build/zygisk-native"
STAGE = ROOT / "build/zygisk-package"
OUTPUT_DIR = ROOT / "app/build/outputs/zygisk"
LSPlANT_DIR = ROOT / "app/src/main/cpp/third_party/lsplant/libs"

ABIS = ["arm64-v8a"]
ANDROID_PLATFORM = "android-26"


def run(cmd, **kwargs):
    print("+", " ".join(str(x) for x in cmd), flush=True)
    subprocess.run([str(x) for x in cmd], check=True, **kwargs)


def android_sdk() -> Path:
    for key in ("ANDROID_HOME", "ANDROID_SDK_ROOT"):
        value = os.environ.get(key)
        if value and Path(value).is_dir():
            return Path(value)
    default = Path.home() / "android-sdk"
    if default.is_dir():
        return default
    raise SystemExit("Android SDK not found (set ANDROID_HOME)")


def ndk_dir(sdk: Path) -> Path:
    for key in ("ANDROID_NDK_HOME", "ANDROID_NDK_ROOT"):
        value = os.environ.get(key)
        if value and Path(value).is_dir():
            return Path(value)
    ndk_root = sdk / "ndk"
    candidates = sorted(ndk_root.iterdir(), reverse=True) if ndk_root.is_dir() else []
    if not candidates:
        raise SystemExit("Android NDK not found")
    # Prefer NDK 30, which is what LSPlant master's C++23 modules require.
    for candidate in candidates:
        if candidate.name.startswith("30."):
            return candidate
    return candidates[0]


def cmake_dir(sdk: Path) -> Path:
    if os.environ.get("CMAKE_BIN"):
        return Path(os.environ["CMAKE_BIN"]).parent
    root = sdk / "cmake"
    candidates = sorted(root.iterdir(), reverse=True) if root.is_dir() else []
    if not candidates:
        raise SystemExit("Android SDK CMake not found")
    return candidates[0]


def version_info():
    text = (ROOT / "app/build.gradle.kts").read_text(encoding="utf-8")
    code = re.search(r"versionCode\s*=\s*(\d+)", text)
    name = re.search(r'versionName\s*=\s*"([^"]+)"', text)
    if not code or not name:
        raise SystemExit("Could not read versionCode/versionName from app/build.gradle.kts")
    return code.group(1), name.group(1)


def build_native(abi: str) -> Path:
    sdk = android_sdk()
    ndk = ndk_dir(sdk)
    cdir = cmake_dir(sdk)
    cmake = cdir / "bin" / "cmake"
    ninja = cdir / "bin" / "ninja"
    build_dir = BUILD_ROOT / abi
    build_dir.mkdir(parents=True, exist_ok=True)
    configure = [
        cmake, "-S", CMAKE_SOURCE, "-B", build_dir, "-G", "Ninja",
        f"-DCMAKE_MAKE_PROGRAM={ninja}",
        f"-DCMAKE_TOOLCHAIN_FILE={ndk}/build/cmake/android.toolchain.cmake",
        f"-DANDROID_ABI={abi}", f"-DANDROID_PLATFORM={ANDROID_PLATFORM}",
        "-DCMAKE_BUILD_TYPE=Release", "-DANDROID_STL=c++_static",
        f"-DANDROID_NDK={ndk}",
    ]
    run(configure)
    run([cmake, "--build", build_dir, "-j4"])
    output = build_dir / "libmodernqq_zygisk.so"
    if not output.is_file():
        raise SystemExit(f"Native output missing: {output}")
    return output


def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--skip-apk", action="store_true")
    parser.add_argument("--skip-native", action="store_true")
    parser.add_argument("--notes-file", help="Optional markdown changelog file used for update.json changelog asset")
    args = parser.parse_args()

    version_code, version_name = version_info()
    if not args.skip_apk:
        run([GRADLE, ":app:assembleRelease", "--console=plain"], cwd=ROOT)
    if not APK.is_file():
        raise SystemExit(f"APK missing: {APK}")

    if STAGE.exists():
        shutil.rmtree(STAGE)
    STAGE.mkdir(parents=True)

    # Payload APK is the exact same single APK.
    payload = STAGE / "payload"
    payload.mkdir()
    shutil.copy2(APK, payload / "modernqq.apk")
    with zipfile.ZipFile(APK) as zf:
        dex_names = sorted(
            name for name in zf.namelist()
            if re.fullmatch(r"classes\d*\.dex", name)
        )
        if not dex_names:
            raise SystemExit("APK has no classes.dex")
        for index, name in enumerate(dex_names, start=1):
            out_name = "classes.dex" if index == 1 else f"classes{index}.dex"
            (payload / out_name).write_bytes(zf.read(name))
        print("payload dex:", dex_names)

    include_abis = []
    for abi in ABIS:
        so = build_native(abi) if not args.skip_native else BUILD_ROOT / abi / "libmodernqq_zygisk.so"
        if not so.is_file():
            raise SystemExit(f"Native library missing: {so}")
        zygisk_dir = STAGE / "zygisk"
        zygisk_dir.mkdir(exist_ok=True)
        shutil.copy2(so, zygisk_dir / f"{abi}.so")
        lsplant = LSPlANT_DIR / abi / "liblsplant.so"
        if not lsplant.is_file():
            raise SystemExit(f"LSPlant library missing: {lsplant}")
        # One ABI is packaged for now; the native loader knows its own ABI.
        shutil.copy2(lsplant, payload / "liblsplant.so")
        include_abis.append(abi)

    repo_slug = os.environ.get("MODERNQQ_GITHUB_REPO", "HaperWu/ModernQQ")
    release_tag = f"{version_code}-{version_name}"
    release_base_url = f"https://github.com/{repo_slug}/releases/download/{release_tag}"
    update_json_url = f"https://raw.githubusercontent.com/{repo_slug}/main/update.json"
    zip_name = f"ModernQQ-v{version_name}-zygisk.zip"

    (STAGE / "module.prop").write_text(
        "\n".join([
            "id=modernqq_zygisk",
            "name=ModernQQ Zygisk",
            f"version=v{version_name}",
            f"versionCode={version_code}",
            "author=HaperWu",
            "description=ModernQQ Zygisk loader (LSPlant + Dobby); LSPosed is not required.",
            f"updateJson={update_json_url}",
            "",
        ]),
        encoding="utf-8",
        newline="\n",
    )
    (STAGE / "customize.sh").write_text(
        "\n".join([
            "#!/system/bin/sh",
            "SKIPMOUNT=false",
            "PROPFILE=false",
            "POSTFSDATA=false",
            "LATESTARTSERVICE=false",
            "ui_print '- ModernQQ Zygisk'",
            "set_perm_recursive $MODPATH 0 0 0755 0644",
            "for f in $MODPATH/zygisk/*.so; do [ -f \"$f\" ] && set_perm \"$f\" 0 0 0644; done",
            "",
        ]),
        encoding="utf-8",
    )
    os.chmod(STAGE / "customize.sh", 0o755)

    OUTPUT_DIR.mkdir(parents=True, exist_ok=True)
    output = OUTPUT_DIR / f"ModernQQ-v{version_name}-zygisk.zip"
    with zipfile.ZipFile(output, "w", compression=zipfile.ZIP_DEFLATED, compresslevel=9) as zf:
        for path in sorted(STAGE.rglob("*")):
            if path.is_file():
                zf.write(path, path.relative_to(STAGE).as_posix())
    digest = hashlib.sha256(output.read_bytes()).hexdigest()
    (output.with_suffix(".zip.sha256")).write_text(f"{digest}  {output.name}\n", encoding="utf-8")
    print(f"built {output} size={output.stat().st_size} sha256={digest} abis={include_abis}")

    # Magisk / KernelSU update.json metadata (single schema shared by both managers).
    # Stable URL in module.prop points at raw main/update.json (tracked in git);
    # zipUrl and changelog point at immutable per-tag release assets.
    notes_text = None
    if args.notes_file:
        notes_text = Path(args.notes_file).read_text(encoding="utf-8").strip()
    if not notes_text:
        notes_text = f"- ModernQQ v{version_name}（versionCode {version_code}）\n- 完整更新日志见 Release 页面"
    first_line = notes_text.splitlines()[0].lstrip("# ").strip() if notes_text else ""
    header = f"ModernQQ v{version_name}（versionCode {version_code}）"
    if first_line == header:
        notes_text = notes_text.splitlines()[2:] if len(notes_text.splitlines()) > 1 else []
        notes_text = "\n".join(notes_text).lstrip("\n")
    changelog_text = f"# {header}\n\n{notes_text}\n"
    changelog_path = OUTPUT_DIR / "changelog.md"
    changelog_path.write_text(changelog_text, encoding="utf-8", newline="\n")

    update_payload = {
        "version": f"v{version_name}",
        "versionCode": int(version_code),
        "zipUrl": f"{release_base_url}/{zip_name}",
        "changelog": f"{release_base_url}/changelog.md",
    }
    update_text = json.dumps(update_payload, ensure_ascii=False, indent=2) + "\n"
    for target in (ROOT / "update.json", OUTPUT_DIR / "update.json"):
        target.write_text(update_text, encoding="utf-8", newline="\n")
    print(f"wrote {ROOT / 'update.json'} and release assets {changelog_path} ({output.name})")


if __name__ == "__main__":
    main()
