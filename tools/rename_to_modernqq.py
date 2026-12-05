#!/usr/bin/env python3
"""把 ModernQQ 工程机械迁移为 ModernQQ：目录、文件名、包名、类名、资源引用。

只做枚举式精确替换，禁止裸替换 `Tim`——`TimeUnit`/`Timer`/`TimeSeparator*`/`Timeline`
等标识符必须保持原样。
"""
import os
import re
import shutil
import sys

ROOT = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
SKIP_DIRS = {".git", "build", ".gradle", ".kotlin", "ModernQQ"}

OLD_PKG = "com/modernqq"
NEW_PKG = "io/github/haperwu/modernqq"

# 顺序敏感：长 token 在前。
IDENTIFIERS = [
    ("QqNativeUiSource", "QqNativeUiSource"),
    ("QqVoicePlaybackSource", "QqVoicePlaybackSource"),
    ("QqChatSettingSource", "QqChatSettingSource"),
    ("QqFriendManageSource", "QqFriendManageSource"),
    ("QqGroupCreateSource", "QqGroupCreateSource"),
    ("QqGroupManageSource", "QqGroupManageSource"),
    ("QqGroupFileSource", "QqGroupFileSource"),
    ("QqMessageSource", "QqMessageSource"),
    ("QqContactSource", "QqContactSource"),
    ("QqSearchSource", "QqSearchSource"),
    ("QqAddFriendSource", "QqAddFriendSource"),
    ("QqQrActionSource", "QqQrActionSource"),
    ("QqChatSource", "QqChatSource"),
    ("QqEmojiSource", "QqEmojiSource"),
    ("QqCallSource", "QqCallSource"),
    ("QqBridge", "QqBridge"),
    ("QqUiHook", "QqUiHook"),
    ("QqMonet", "QqMonet"),
    ("ModernQQModule", "ModernQQModule"),
    ("ModernQQApplication", "ModernQQApplication"),
    ("ModernQQRoot", "ModernQQRoot"),
    ("ModernQQ", "ModernQQ"),
    ("ModernQQ", "ModernQQ"),
    ("ModernQQ", "ModernQQ"),
    ("modernqq", "modernqq"),
]

FILE_RENAMES = {
    "ModernQQApplication.kt": "ModernQQApplication.kt",
    "ModernQQRoot.kt": "ModernQQRoot.kt",
    "QqBridge.kt": "QqBridge.kt",
    "QqUiHook.kt": "QqUiHook.kt",
    "ModernQQModule.kt": "ModernQQModule.kt",
}

TEXT_EXT = {
    ".kt", ".kts", ".xml", ".properties", ".pro", ".list", ".prop", ".py",
    ".md", ".json", ".txt", ".yml", ".yaml", ".toml",
}


def walk(root):
    for dirpath, dirnames, filenames in os.walk(root):
        dirnames[:] = [d for d in dirnames if d not in SKIP_DIRS]
        yield dirpath, dirnames, filenames


def main():
    java_root = os.path.join(ROOT, "app/src/main/java")
    old_dir = os.path.join(java_root, OLD_PKG)
    new_dir = os.path.join(java_root, NEW_PKG)
    if os.path.isdir(old_dir):
        os.makedirs(os.path.dirname(new_dir), exist_ok=True)
        shutil.move(old_dir, new_dir)
        print(f"moved {old_dir} -> {new_dir}")

    # 文件改名
    for dirpath, _, filenames in walk(os.path.join(ROOT, "app")):
        for name in filenames:
            target = FILE_RENAMES.get(name)
            if target:
                src = os.path.join(dirpath, name)
                dst = os.path.join(dirpath, target)
                os.rename(src, dst)
                print(f"renamed {src} -> {dst}")

    pattern = re.compile(
        r"(?<![A-Za-z0-9_])(?:%s)(?![A-Za-z0-9_])"
        % "|".join(re.escape(old) for old, _ in IDENTIFIERS)
    )
    table = dict(IDENTIFIERS)
    changed = 0
    for dirpath, _, filenames in walk(ROOT):
        for name in filenames:
            if os.path.splitext(name)[1] not in TEXT_EXT:
                continue
            path = os.path.join(dirpath, name)
            try:
                with open(path, "r", encoding="utf-8") as f:
                    text = f.read()
            except (UnicodeDecodeError, OSError):
                continue
            new_text = pattern.sub(lambda m: table[m.group(0)], text)
            if new_text != text:
                with open(path, "w", encoding="utf-8") as f:
                    f.write(new_text)
                changed += 1
    print(f"rewrote {changed} files")


if __name__ == "__main__":
    sys.exit(main())
