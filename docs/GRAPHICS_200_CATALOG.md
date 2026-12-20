# 200-item photoreal material catalogue

Updated: 20 December 2026

The Android texture manifest contains exactly **200 distinct 2K diffuse-map
material entries** selected from pinned CC0-1.0 source repositories. The
paths are validated by `android/patch-engine.py` and the generated SSG
selector supports all nine categories.

| Category | Entries | Pinned source |
|---|---:|---|
| Asphalt | 23 | [ambientcg asphalt](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7) |
| Painted metal | 18 | [ambientcg painted metal](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal/tree/ad9485911accd969cb11a7dbc67251cdef08aab5) |
| Tiles | 30 | [ambientcg tiles](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea) |
| Ground / terrain | 29 | [Poly Haven ground and terrain](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e) |
| Stone | 20 | [Poly Haven stone](https://github.com/zuujis-cc0/polyhaven-textures-stone-4/tree/76baa16421e3102fbd8a4c0009d9a569205a81f9) |
| Concrete | 20 | [ambientcg concrete](https://github.com/zuujis-cc0/ambientcg-materials-concrete/tree/d1ceaaa85373c38fa812616db114e285edd8365a) |
| Plastic | 20 | [ambientcg plastic](https://github.com/zuujis-cc0/ambientcg-materials-plastic/tree/8ac6c87f154ba9428b1d4deaa81bd7354a197ad5) |
| Fabric | 20 | [ambientcg fabric](https://github.com/zuujis-cc0/ambientcg-materials-fabric/tree/e4c532a86293402c73d0af8a5152fa03bba8c745) |
| Wood | 20 | [ambientcg wood](https://github.com/zuujis-cc0/ambientcg-materials-wood/tree/570ac46375400284215a535b863f34044aa6acde) |
| **Total** | **200** | |

## Additional official game content

The official-content importer independently verified **147** package entries:
**73 car packages and 74 track packages**. It skipped 19 entries that did
not pass the repository's inclusion checks. The verified download set was
2.86 GiB and was uploaded as a GitHub Actions artifact; the asset-release
workflow also completed its own import step and included available downloads
in the chunked bundle.

- The manifest points to real 2K diffuse texture files in the pinned source
  trees; the 100 new entries were checked against those trees before commit.
- The material selector has deterministic category-based selection and
  leaves vehicle artwork, logos, windows, tyres and other protected texture
  names untouched.
- The Android APK staging script downloads the 200 pinned diffuse maps directly
  from their source commits. Their GitHub blob sizes total about 678 MiB; the
  builder validates JPEG signatures and size limits and writes per-file
  SHA-256 checksums before packaging.
- The asset release packages the pinned CC0 source trees in seven chunks:
  [photorealism asset release](https://github.com/worstpossibleuserlol/Speed-Dreams-Android/releases/tag/photorealism-assets-f6359664e3e1).

## Important implementation boundary

The 200 entries are a verified material catalogue, not 200 completed
renderer features or 200 drivable cars. The separately verified 73 car and
74 track package entries are additional content, not a claim that all 147
have been converted to Android-ready runtime assets. The current SSG selector is an
optional diffuse-map replacement path. Normal, roughness, AO, displacement,
metalness, HDRI lighting, car clearcoat and wet reflections still need
runtime material staging and renderer integration. The Gradle app shell also
needs the licensed base-game data, module loading and device launch tests
before it is playable.
