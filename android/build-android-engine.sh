#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ENGINE_DIR="${ROOT}/engine/speed-dreams-code"
VCPKG_ROOT="${VCPKG_ROOT:-${ROOT}/.vcpkg}"
NDK_DIR="${ANDROID_NDK_HOME:-${ANDROID_NDK:-}}"
BUILD_DIR="${ROOT}/build/android-engine-arm64"
GL4ES_DIR="${ROOT}/third_party/gl4es"
FREESOLID_DIR="${ENGINE_DIR}/freesolid"

DATA_DIR="${ROOT}/assets/vendor/speed-dreams-data"
if [[ ! -d "${DATA_DIR}/data" ]]; then
    echo "Pinned Speed Dreams base-data submodule is missing: ${DATA_DIR}/data" >&2
    exit 2
fi
if [[ -e "${ENGINE_DIR}/speed-dreams-data" && ! -L "${ENGINE_DIR}/speed-dreams-data" ]]; then
    echo "Unexpected non-symlink engine speed-dreams-data path already exists." >&2
    exit 2
fi
ln -sfn "${DATA_DIR}" "${ENGINE_DIR}/speed-dreams-data"

readonly GL4ES_REV="afa2a3466a91b6e84c284e95e7586107c4cbd869"
readonly FREESOLID_REV="2c0071923be6afb487ed4e3b84da501f0a2e7e2d"

for tool in cmake python3 git ninja; do
    if ! command -v "${tool}" >/dev/null 2>&1; then
        echo "Required tool not found: ${tool}" >&2
        exit 2
    fi
done

if [[ -z "${NDK_DIR}" || ! -f "${NDK_DIR}/build/cmake/android.toolchain.cmake" ]]; then
    echo "Set ANDROID_NDK_HOME to an installed Android NDK directory." >&2
    exit 2
fi
if [[ ! -x "${VCPKG_ROOT}/vcpkg" ]]; then
    echo "Pinned vcpkg is missing at ${VCPKG_ROOT}; bootstrap it before building." >&2
    exit 2
fi
if [[ ! -f "${ENGINE_DIR}/CMakeLists.txt" ]]; then
    echo "Vendored engine source is missing: ${ENGINE_DIR}" >&2
    exit 2
fi
if [[ ! -d "${GL4ES_DIR}/.git" ]]; then
    echo "Pinned GL4ES checkout is missing: ${GL4ES_DIR}" >&2
    exit 2
fi
if [[ ! -d "${FREESOLID_DIR}/.git" ]]; then
    echo "Pinned FreeSOLID checkout is missing: ${FREESOLID_DIR}" >&2
    exit 2
fi

actual_gl4es="$(git -C "${GL4ES_DIR}" rev-parse HEAD)"
actual_freesolid="$(git -C "${FREESOLID_DIR}" rev-parse HEAD)"
if [[ "${actual_gl4es}" != "${GL4ES_REV}" ]]; then
    echo "Wrong GL4ES revision: ${actual_gl4es} (expected ${GL4ES_REV})" >&2
    exit 2
fi
if [[ "${actual_freesolid}" != "${FREESOLID_REV}" ]]; then
    echo "Wrong FreeSOLID revision: ${actual_freesolid} (expected ${FREESOLID_REV})" >&2
    exit 2
fi

python3 "${ROOT}/android/patch-engine.py" "${ENGINE_DIR}"

cmake -S "${ROOT}/android" -B "${BUILD_DIR}" -G Ninja \
    -DCMAKE_TOOLCHAIN_FILE="${VCPKG_ROOT}/scripts/buildsystems/vcpkg.cmake" \
    -DVCPKG_CHAINLOAD_TOOLCHAIN_FILE="${NDK_DIR}/build/cmake/android.toolchain.cmake" \
    -DVCPKG_TARGET_TRIPLET=arm64-android \
    -DVCPKG_OVERLAY_TRIPLETS="${ROOT}/android/vcpkg-triplets" \
    -DVCPKG_OVERLAY_PORTS="${ROOT}/android/vcpkg-overlay-ports" \
    -DVCPKG_INSTALLED_DIR="${ROOT}/vcpkg_installed" \
    -DVCPKG_MANIFEST_MODE=OFF \
    -DCMAKE_MAKE_PROGRAM="$(command -v ninja)" \
    -DFETCHCONTENT_SOURCE_DIR_GL4ES="${GL4ES_DIR}" \
    -DANDROID_ABI=arm64-v8a \
    -DANDROID_PLATFORM=android-28 \
    -DANDROID_STL=c++_shared \
    -DANDROID_SUPPORT_FLEXIBLE_PAGE_SIZES=ON \
    -DSD_ANDROID_BUILD_ENGINE=ON \
    -DCMAKE_BUILD_TYPE=Release \
    -DCMAKE_INSTALL_PREFIX="${BUILD_DIR}/staging"

cmake --build "${BUILD_DIR}" --parallel "${BUILD_JOBS:-2}"

echo "Native Android shared-library outputs:"
find "${BUILD_DIR}" -type f \
    \( -name 'libmain.so' -o -name 'libGL.so' -o -name 'ssggraph.so' -o -name 'snddefault.so' \
       -o -name 'simuv5.so' -o -name 'legacymenu.so' -o -name 'dandroid.so' \) -print
for library in libmain.so libGL.so ssggraph.so snddefault.so simuv5.so legacymenu.so dandroid.so; do
    find "${BUILD_DIR}" -type f -name "${library}" -print -quit | grep -q . || {
        echo "Missing required Android library: ${library}" >&2
        exit 1
    }
done
