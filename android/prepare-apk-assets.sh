#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
BUILD_DIR="${ROOT}/build/android-engine-arm64"
DATA_SOURCE="${ROOT}/assets/vendor/speed-dreams-data"
ASSET_ROOT="${ROOT}/android/app/src/main/assets"
DATA_DEST="${ASSET_ROOT}/speed-dreams-data"
LIB_DEST="${ASSET_ROOT}/speed-dreams-libs"

[[ -d "${DATA_SOURCE}/data" ]] || { echo "Pinned base data missing: ${DATA_SOURCE}/data" >&2; exit 2; }
[[ -d "${BUILD_DIR}" ]] || { echo "Native build output missing: ${BUILD_DIR}" >&2; exit 2; }

rm -rf "${DATA_DEST}" "${LIB_DEST}"
mkdir -p "${DATA_DEST}" "${LIB_DEST}"
cp -a "${DATA_SOURCE}/data/." "${DATA_DEST}/"

python3 "${ROOT}/android/download-materials.py" \
    --manifest "${ROOT}/android/texture-materials.txt" \
    --output "${DATA_DEST}"

mkdir -p "${DATA_DEST}/licenses"
while IFS= read -r -d '' license; do
    rel="${license#${DATA_SOURCE}/}"
    mkdir -p "${DATA_DEST}/licenses/$(dirname "${rel}")"
    cp "${license}" "${DATA_DEST}/licenses/${rel}"
done < <(find "${DATA_SOURCE}" -type f \
    \( -iname 'LICENSE*' -o -iname 'COPYING*' -o -iname 'NOTICE*' \) -print0)

MODULES="$(find "${BUILD_DIR}" -type d -path '*/modules' -print -quit)"
DRIVERS="$(find "${BUILD_DIR}" -type d -path '*/drivers' -print -quit)"
[[ -n "${MODULES}" && -d "${MODULES}" ]] || { echo "Built module tree not found." >&2; exit 3; }
[[ -n "${DRIVERS}" && -d "${DRIVERS}" ]] || { echo "Built driver tree not found." >&2; exit 3; }
cp -a "${MODULES}" "${LIB_DEST}/modules"
cp -a "${DRIVERS}" "${LIB_DEST}/drivers"

for required in \
    "${LIB_DEST}/modules/graphic/ssggraph.so" \
    "${LIB_DEST}/modules/sound/snddefault.so" \
    "${LIB_DEST}/modules/simu/simuv5.so" \
    "${LIB_DEST}/modules/userinterface/legacymenu.so" \
    "${LIB_DEST}/drivers/dandroid/dandroid.so"; do
    [[ -s "${required}" ]] || { echo "Missing runtime plugin: ${required}" >&2; exit 4; }
done

echo "Staged $(find "${DATA_DEST}" -type f | wc -l) base-data files."
echo "Staged $(find "${LIB_DEST}" -type f -name '*.so' | wc -l) runtime plugin libraries."
