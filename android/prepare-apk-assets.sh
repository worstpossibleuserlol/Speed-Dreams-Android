#!/usr/bin/env bash
set -euo pipefail
ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
BUILD_DIR="${ROOT}/build/android-engine-arm64"
DATA_SOURCE="${ROOT}/assets/vendor/speed-dreams-data"
DATA_DEST="${ROOT}/build/android-game-data"

[[ -d "${DATA_SOURCE}/data" ]] || { echo "Pinned base data missing: ${DATA_SOURCE}/data" >&2; exit 2; }
[[ -d "${BUILD_DIR}" ]] || { echo "Native build output missing: ${BUILD_DIR}" >&2; exit 2; }
rm -rf "${DATA_DEST}"
mkdir -p "${DATA_DEST}"
cp -a "${DATA_SOURCE}/data/." "${DATA_DEST}/"
OFFICIAL_MANIFEST="${ROOT}/build/android-official-content/official-content.json"
if [[ -s "${OFFICIAL_MANIFEST}" ]]; then
    python3 "${ROOT}/tools/install_speed_dreams_content.py" \
        --manifest "${OFFICIAL_MANIFEST}" \
        --data-root "${DATA_DEST}"
fi
for required in cars tracks drivers config data; do
    [[ -d "${DATA_DEST}/${required}" ]] || {
        echo "Base-data install root is missing ${required}/ after staging." >&2
        exit 3
    }
done

TEXTURE_DEST="${DATA_DEST}/textures"
mkdir -p "${TEXTURE_DEST}"

python3 "${ROOT}/android/download-materials.py" \
    --manifest "${ROOT}/android/texture-materials.txt" \
    --output "${TEXTURE_DEST}" \
    --source-root "${ROOT}/assets/vendor"

# Generate a real relief-mesh island circuit after its pinned CC0 maps are staged.
python3 "${ROOT}/tools/generate_festival_island.py" --data-root "${DATA_DEST}"

mkdir -p "${DATA_DEST}/licenses"
while IFS= read -r -d '' license; do
    rel="${license#${DATA_SOURCE}/}"
    mkdir -p "${DATA_DEST}/licenses/$(dirname "${rel}")"
    cp "${license}" "${DATA_DEST}/licenses/${rel}"
done < <(find "${DATA_SOURCE}" -type f \
    \( -iname 'LICENSE*' -o -iname 'COPYING*' -o -iname 'NOTICE*' \) -print0)

# Preserve the CC0 license texts beside the imported material maps.
for vendor in \
    ambientcg-asphalt polyhaven-ground-terrain ambientcg-painted-metal \
    ambientcg-tiles polyhaven-stone ambientcg-concrete ambientcg-plastic \
    ambientcg-fabric ambientcg-wood; do
    source_dir="${ROOT}/assets/vendor/${vendor}"
    license_file="$(find "${source_dir}" -maxdepth 1 -type f \
        \( -iname 'LICENSE*' -o -iname 'COPYING*' -o -iname 'NOTICE*' \) -print -quit)"
    [[ -n "${license_file}" ]] || { echo "Missing license for ${vendor}" >&2; exit 5; }
    license_dest="${DATA_DEST}/licenses/CC0/${vendor}"
    mkdir -p "${license_dest}"
    cp "${license_file}" "${license_dest}/"
done

# Shared libraries and engine plug-ins are packaged as native JNI libraries.
# Do not copy executable .so files into assets/private writable storage.
ABI_LIBS="${ROOT}/android/app/src/main/jniLibs/arm64-v8a"
for required in \
    "${ABI_LIBS}/libmain.so" \
    "${ABI_LIBS}/libGL.so" \
    "${ABI_LIBS}/ssggraph.so" \
    "${ABI_LIBS}/snddefault.so" \
    "${ABI_LIBS}/simuv5.so" \
    "${ABI_LIBS}/legacymenu.so" \
    "${ABI_LIBS}/dandroid.so"; do
    [[ -s "${required}" ]] || { echo "Missing installed native library: ${required}" >&2; exit 4; }
done
python3 - "${TEXTURE_DEST}/sd-enhanced/MANIFEST.json" "${TEXTURE_DEST}" <<'PY'
import json
import pathlib
import sys

manifest_path = pathlib.Path(sys.argv[1])
root = pathlib.Path(sys.argv[2]).resolve()
manifest = json.loads(manifest_path.read_text(encoding="utf-8"))
assert manifest.get("count") == 200, manifest.get("count")
assert len(manifest.get("materials", [])) == 200
checked = 0
for material in manifest["materials"]:
    for detail in material["downloaded_maps"].values():
        target = (root / detail["target"]).resolve()
        if root not in target.parents or not target.is_file():
            raise SystemExit(f"Missing or unsafe staged material map: {detail['target']}")
        checked += 1
print(f"Verified all {checked} staged material maps for 200 materials.")
PY

# Stage pinned CC0 male/female character models and the offline 3D preview runtime.
python3 "${ROOT}/android/stage-festival-character-assets.py" \
    --output-dir "${ROOT}/android/app/src/main/assets"

echo "Staged $(find "${DATA_DEST}" -type f | wc -l) game-data files."
python3 "${ROOT}/android/package-game-data-obb.py" \
    --data-dir "${DATA_DEST}" \
    --output "${ROOT}/android/app/build/outputs/expansion/main.1.org.speed_dreams.android.obb"
