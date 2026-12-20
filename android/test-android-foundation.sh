#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ENGINE_DIR="${ROOT}/engine/speed-dreams-code"
NDK_DIR="${ANDROID_NDK_HOME:-${ANDROID_NDK:-}}"
BUILD_DIR="${ROOT}/build/android-foundation-arm64"

if [[ ! -f "${ENGINE_DIR}/CMakeLists.txt" ]]; then
    echo "Vendored Speed Dreams engine source is missing: ${ENGINE_DIR}" >&2
    exit 2
fi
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

cmake -S "${ROOT}/android" -B "${BUILD_DIR}" \
    -DCMAKE_TOOLCHAIN_FILE="${NDK_DIR}/build/cmake/android.toolchain.cmake" \
    -DANDROID_ABI=arm64-v8a \
    -DANDROID_PLATFORM=android-26 \
    -DCMAKE_BUILD_TYPE=Release

cmake --build "${BUILD_DIR}" --parallel "${BUILD_JOBS:-2}"

echo "Android graphics foundation build completed."
echo "This is GL4ES + the GLU compatibility shim, not the full game engine or an APK."
