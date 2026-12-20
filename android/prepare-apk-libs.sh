#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
BUILD_DIR="${ROOT}/build/android-engine-arm64"
DEST="${ROOT}/android/app/src/main/jniLibs/arm64-v8a"
NDK_DIR="${ANDROID_NDK_HOME:-${ANDROID_NDK:-}}"
[[ -d "${BUILD_DIR}" ]] || { echo "Native engine build not found: ${BUILD_DIR}" >&2; exit 2; }
[[ -n "${NDK_DIR}" ]] || { echo "ANDROID_NDK_HOME must point to the pinned NDK." >&2; exit 2; }
mkdir -p "${DEST}"
find "${DEST}" -maxdepth 1 -type f -name '*.so' -delete
declare -A copied
while IFS= read -r -d '' source; do
    name="$(basename "${source}")"
    target="${DEST}/${name}"
    if [[ -n "${copied[${name}]:-}" ]]; then
        cmp -s "${source}" "${target}" || { echo "Conflicting native library: ${name}" >&2; exit 3; }
        continue
    fi
    cp "${source}" "${target}"
    copied["${name}"]=1
done < <(find "${BUILD_DIR}" -type f -name '*.so' \
    ! -path '*/modules/*' ! -path '*/drivers/*' -print0)
STL="${NDK_DIR}/toolchains/llvm/prebuilt/linux-x86_64/sysroot/usr/lib/aarch64-linux-android/libc++_shared.so"
[[ -f "${STL}" ]] || { echo "NDK shared C++ runtime not found: ${STL}" >&2; exit 4; }
cp "${STL}" "${DEST}/libc++_shared.so"
for library in libmain.so libGL.so ssggraph.so snddefault.so simuv5.so legacymenu.so libc++_shared.so; do
    [[ -s "${DEST}/${library}" ]] || { echo "Missing packaged library: ${library}" >&2; exit 5; }
done
echo "Prepared $(find "${DEST}" -maxdepth 1 -type f -name '*.so' | wc -l) ARM64 shared libraries."
