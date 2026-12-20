#!/usr/bin/env python3
"""
Packages a clean copy of the BurnVisuals source (plus the Gradle Wrapper) into
BurnVisuals-1.21.11-Project.zip.

Temporary folders (.gradle/, build/, out/, run/, .idea/, .git/) are stripped.

Usage:
    python build_and_zip.py            # just create the zip
    python build_and_zip.py --build    # run `gradlew build` first, then zip
"""

import os
import subprocess
import sys
import zipfile

ZIP_NAME = "BurnVisuals-1.21.11-Project.zip"
ROOT = os.path.dirname(os.path.abspath(__file__))

EXCLUDED_DIRS = {".gradle", "build", "out", "run", ".idea", ".vscode", ".git", "bin", "eclipse", "__pycache__"}
EXCLUDED_FILES = {ZIP_NAME, ".DS_Store", "Thumbs.db"}
EXCLUDED_SUFFIXES = (".iml", ".ipr", ".iws", ".pyc")


def run_gradle_build():
    wrapper = "gradlew.bat" if os.name == "nt" else "./gradlew"
    print(f"[BurnVisuals] Running {wrapper} build ...")
    result = subprocess.run([wrapper, "build"], cwd=ROOT, shell=(os.name == "nt"))
    if result.returncode != 0:
        print("[BurnVisuals] Gradle build FAILED - zip not created.")
        sys.exit(result.returncode)


def should_skip_file(name):
    return name in EXCLUDED_FILES or name.endswith(EXCLUDED_SUFFIXES)


def make_zip():
    zip_path = os.path.join(ROOT, ZIP_NAME)
    if os.path.exists(zip_path):
        os.remove(zip_path)

    count = 0
    with zipfile.ZipFile(zip_path, "w", zipfile.ZIP_DEFLATED) as zf:
        for current, dirs, files in os.walk(ROOT):
            dirs[:] = [d for d in dirs if d not in EXCLUDED_DIRS]
            for file_name in files:
                if should_skip_file(file_name):
                    continue
                full_path = os.path.join(current, file_name)
                rel_path = os.path.relpath(full_path, ROOT).replace(os.sep, "/")
                info = zipfile.ZipInfo.from_file(full_path, os.path.join("BurnVisuals", rel_path))
                # Keep the Unix executable bit on the wrapper script.
                if rel_path == "gradlew":
                    info.external_attr = (0o755 & 0xFFFF) << 16
                info.compress_type = zipfile.ZIP_DEFLATED
                with open(full_path, "rb") as handle:
                    zf.writestr(info, handle.read())
                count += 1

    print(f"[BurnVisuals] Wrote {ZIP_NAME} ({count} files).")


if __name__ == "__main__":
    if "--build" in sys.argv:
        run_gradle_build()
    make_zip()
