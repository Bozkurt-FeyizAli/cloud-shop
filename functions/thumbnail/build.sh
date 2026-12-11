#!/usr/bin/env bash
# Builds the Lambda package into functions/thumbnail/build/ (Terraform zips that folder).
# Pillow has native code, so we download the Linux x86_64 wheel for the Lambda runtime
# (Python 3.13) even when building on another OS. boto3 is already in the Lambda runtime.
set -euo pipefail
cd "$(dirname "$0")"
rm -rf build && mkdir build
python3 -m pip install -q -r requirements.txt --target build \
  --platform manylinux_2_28_x86_64 --implementation cp --python-version 3.13 --only-binary=:all:
cp handler.py build/
echo "built: $(du -sh build | cut -f1)"
