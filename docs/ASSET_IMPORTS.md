# Imported HDR environment packs

## 1. polyhaven-hdri-pure-skies
- Source: https://github.com/zuujis-cc0/polyhaven-hdris-pure-skies.git
- Pinned commit: `fe4e7f18f2f4f589354a9b83a7ac3ba3b9495d6d`
- License: **CC0-1.0**
- Approximate size: about 195 MiB
- Intended use: pure-sky HDR environment maps for outdoor lighting
- Local path: `assets/vendor/polyhaven-hdri-pure-skies`
- Checkout: `git submodule update --init assets/vendor/polyhaven-hdri-pure-skies`

## 2. polyhaven-hdri-studio
- Source: https://github.com/zuujis-cc0/polyhaven-hdris-studio.git
- Pinned commit: `60c8462667cdfbd03dd63b8600e6ab0c3cf1de90`
- License: **CC0-1.0**
- Approximate size: about 530 MiB
- Intended use: studio HDR environment maps for car paint and material look-development
- Local path: `assets/vendor/polyhaven-hdri-studio`
- Checkout: `git submodule update --init assets/vendor/polyhaven-hdri-studio`

## Integration notes

These are high-dynamic-range environment images, not finished game lighting. Use the pure-sky set for outdoor sky/ambient environment and the studio set for material and car-paint look-development. Build an appropriate runtime environment/reflection path in the actual renderer, validate colour space and rotation, and avoid loading every HDRI into memory at once. The source packs are pinned, but no in-game shader integration has been completed.
