#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ENGINE_DIR="${ROOT}/engine/speed-dreams-code"
NDK_DIR="${ANDROID_NDK_HOME:-${ANDROID_NDK:-}}"

if [[ -z "${NDK_DIR}" || ! -f "${NDK_DIR}/build/cmake/android.toolchain.cmake" ]]; then
    echo "Set ANDROID_NDK_HOME to an installed Android NDK directory." >&2
    exit 2
fi
if ! command -v cmake >/dev/null 2>&1; then
    echo "CMake is required." >&2
    exit 2
fi
if ! command -v python3 >/dev/null 2>&1; then
    echo "Python 3 is required to apply the pinned engine patch." >&2
    exit 2
fi

python3 "${ROOT}/android/patch-engine.py" "${ENGINE_DIR}"

cmake -S "${ROOT}/android" -B "${ROOT}/build/android-arm64" \
    -DCMAKE_TOOLCHAIN_FILE="${NDK_DIR}/build/cmake/android.toolchain.cmake" \
    -DANDROID_ABI=arm64-v8a \
    -DANDROID_PLATFORM=android-26 \
    -DCMAKE_BUILD_TYPE=RelWithDebInfo

cmake --build "${ROOT}/build/android-arm64" --parallel

# Install the selected material files into a predictable staging tree.
cmake --install "${ROOT}/build/android-arm64" \
    --prefix "${ROOT}/build/android-arm64/staging"
