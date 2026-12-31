#!/usr/bin/env python3
"""Generate C++ constants from the Kotlin HostPaths source of truth."""
import argparse
import pathlib
import re

DEFAULT_ROOT = pathlib.Path(__file__).resolve().parent.parent
DEFAULT_SOURCE = DEFAULT_ROOT / "app/src/main/java/io/github/haperwu/modernqq/xposed/HostPaths.kt"
DEFAULT_OUTPUT = DEFAULT_ROOT / "app/src/main/cpp/generated/host_paths.h"

def read_const(text: str, name: str) -> str:
    match = re.search(r'const\s+val\s+' + re.escape(name) + r'\s*=\s*"([^"]+)"', text)
    if not match:
        raise SystemExit(f"HostPaths.kt missing const val {name}")
    return match.group(1)

def main() -> None:
    parser = argparse.ArgumentParser()
    parser.add_argument("--source", default=str(DEFAULT_SOURCE))
    parser.add_argument("--output", default=str(DEFAULT_OUTPUT))
    args = parser.parse_args()
    text = pathlib.Path(args.source).read_text(encoding="utf-8")
    values = {
        "kPackage": read_const(text, "PACKAGE"),
        "kModulePackage": read_const(text, "MODULE_PACKAGE"),
        "kHostPrefs": read_const(text, "HOST_PREFS"),
    }
    output = pathlib.Path(args.output)
    output.parent.mkdir(parents=True, exist_ok=True)
    lines = ["#pragma once", "", "// Generated from HostPaths.kt by tools/gen_host_paths_header.py.", "namespace modernqq::host_paths {"]
    for name, value in values.items():
        lines.append(f'constexpr char {name}[] = "{value}";')
    lines.extend(["}  // namespace modernqq::host_paths", ""])
    output.write_text("\n".join(lines), encoding="utf-8")
    print(f"generated {output}")

if __name__ == "__main__":
    main()
