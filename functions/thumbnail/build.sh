#!/usr/bin/env bash
# Builds the Lambda package into functions/thumbnail/build/ (Terraform zips that folder).
# Pillow has native code, so we download the Linux x86_64 wheel for the Lambda runtime
# (Python 3.13) even when building on another OS. boto3 is already in the Lambda runtime.
# --no-compile keeps the package identical between builds (no .pyc), so Terraform only
# updates the Lambda when the code really changed.
set -euo pipefail
cd "$(dirname "$0")"
rm -rf build && mkdir build
python3 -m pip install -q --no-compile -r requirements.txt --target build \
  --platform manylinux_2_28_x86_64 --implementation cp --python-version 3.13 --only-binary=:all:
cp handler.py build/
# Same file permissions everywhere (local umask 002 vs. CI 022), so the zip is identical on
# every machine and Terraform does not see a "change" that is only file modes.
chmod -R u=rwX,go=rX build
echo "built: $(du -sh build | cut -f1)"
