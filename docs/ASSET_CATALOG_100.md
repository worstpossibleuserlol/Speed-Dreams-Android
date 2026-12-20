# 100-material CC0 graphics catalog

**Status:** integrated into the Android track-texture source path; this is not a
finished PBR renderer or a completed game build.  
**Target:** high-detail surface textures for the Speed Dreams Android port.

## Selection and licensing

The 100 entries below are selected from four pinned GitHub submodules. Each
source repository has a root **CC0 1.0 Universal** license. Exact 2K diffuse
file paths were checked against the pinned Git trees.

| Source group | Integrated materials | Intended use |
|---|---:|---|
| [AmbientCG asphalt](https://github.com/zuujis-cc0/ambientcg-materials-asphalt) | 23 | track tarmac and road surfaces |
| [AmbientCG painted metal](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal) | 18 | barriers, guardrails and metal props |
| [AmbientCG tiles](https://github.com/zuujis-cc0/ambientcg-materials-tiles) | 30 | pit-lane flooring, pavement and concrete |
| [Poly Haven ground and terrain](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4) | 29 | dirt, gravel, verges and runoff |
| **Total** | **100** | |

The canonical manifest is `android/texture-materials.txt`. Both CMake staging
and the engine patcher consume this file, avoiding a second hand-maintained
asset list. The selected 2K diffuse payload is approximately **377.8 MiB**.

## The 100 integrated materials

| # | Material | Intended surface use | Selected 2K diffuse file | Source |
|---:|---|---|---|---|
| 001 | `Asphalt001` | road surface | `2K-JPG/Asphalt001_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt001) |
| 002 | `Asphalt002` | road surface | `2K-JPG/Asphalt002_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt002) |
| 003 | `Asphalt003` | road surface | `2K-JPG/Asphalt003_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt003) |
| 004 | `Asphalt004` | road surface | `2K-JPG/Asphalt004_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt004) |
| 005 | `Asphalt005` | road surface | `2K-JPG/Asphalt005_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt005) |
| 006 | `Asphalt006` | road surface | `2K-JPG/Asphalt006_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt006) |
| 007 | `Asphalt007` | road surface | `2K-JPG/Asphalt007_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt007) |
| 008 | `Asphalt008` | road surface | `2K-JPG/Asphalt008_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt008) |
| 009 | `Asphalt009` | road surface | `2K-JPG/Asphalt009_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt009) |
| 010 | `Asphalt010` | road surface | `2K-JPG/Asphalt010_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt010) |
| 011 | `Asphalt011` | road surface | `2K-JPG/Asphalt011_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt011) |
| 012 | `Asphalt012` | road surface | `2K-JPG/Asphalt012_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt012) |
| 013 | `Asphalt013` | road surface | `2K-JPG/Asphalt013_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt013) |
| 014 | `Asphalt014` | road surface | `2K-JPG/Asphalt014_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt014) |
| 015 | `Asphalt015` | road surface | `2K-JPG/Asphalt015_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt015) |
| 016 | `Asphalt016` | road surface | `2K-JPG/Asphalt016_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt016) |
| 017 | `Asphalt017` | road surface | `2K-JPG/Asphalt017_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt017) |
| 018 | `Asphalt018` | road surface | `2K-JPG/Asphalt018_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt018) |
| 019 | `Asphalt019` | road surface | `2K-JPG/Asphalt019_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt019) |
| 020 | `Asphalt020L` | road surface | `2K-JPG/Asphalt020L_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt020L) |
| 021 | `Asphalt020S` | road surface | `2K-JPG/Asphalt020S_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt020S) |
| 022 | `Asphalt021` | road surface | `2K-JPG/Asphalt021_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt021) |
| 023 | `Asphalt022` | road surface | `2K-JPG/Asphalt022_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-asphalt/tree/0b3aaed053f6d3e0f4cdd450841546e9e6c470a7/Asphalt022) |
| 024 | `PaintedMetal001` | barriers, guardrails and metal track props | `2K-JPG/PaintedMetal001_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal/tree/ad9485911accd969cb11a7dbc67251cdef08aab5/PaintedMetal001) |
| 025 | `PaintedMetal002` | barriers, guardrails and metal track props | `2K-JPG/PaintedMetal002_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal/tree/ad9485911accd969cb11a7dbc67251cdef08aab5/PaintedMetal002) |
| 026 | `PaintedMetal003` | barriers, guardrails and metal track props | `2K-JPG/PaintedMetal003_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal/tree/ad9485911accd969cb11a7dbc67251cdef08aab5/PaintedMetal003) |
| 027 | `PaintedMetal004` | barriers, guardrails and metal track props | `2K-JPG/PaintedMetal004_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal/tree/ad9485911accd969cb11a7dbc67251cdef08aab5/PaintedMetal004) |
| 028 | `PaintedMetal005` | barriers, guardrails and metal track props | `2K-JPG/PaintedMetal005_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal/tree/ad9485911accd969cb11a7dbc67251cdef08aab5/PaintedMetal005) |
| 029 | `PaintedMetal006` | barriers, guardrails and metal track props | `2K-JPG/PaintedMetal006_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal/tree/ad9485911accd969cb11a7dbc67251cdef08aab5/PaintedMetal006) |
| 030 | `PaintedMetal007` | barriers, guardrails and metal track props | `2K-JPG/PaintedMetal007_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal/tree/ad9485911accd969cb11a7dbc67251cdef08aab5/PaintedMetal007) |
| 031 | `PaintedMetal008` | barriers, guardrails and metal track props | `2K-JPG/PaintedMetal008_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal/tree/ad9485911accd969cb11a7dbc67251cdef08aab5/PaintedMetal008) |
| 032 | `PaintedMetal009` | barriers, guardrails and metal track props | `2K-JPG/PaintedMetal009_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal/tree/ad9485911accd969cb11a7dbc67251cdef08aab5/PaintedMetal009) |
| 033 | `PaintedMetal010` | barriers, guardrails and metal track props | `2K-JPG/PaintedMetal010_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal/tree/ad9485911accd969cb11a7dbc67251cdef08aab5/PaintedMetal010) |
| 034 | `PaintedMetal011` | barriers, guardrails and metal track props | `2K-JPG/PaintedMetal011_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal/tree/ad9485911accd969cb11a7dbc67251cdef08aab5/PaintedMetal011) |
| 035 | `PaintedMetal012` | barriers, guardrails and metal track props | `2K-JPG/PaintedMetal012_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal/tree/ad9485911accd969cb11a7dbc67251cdef08aab5/PaintedMetal012) |
| 036 | `PaintedMetal013` | barriers, guardrails and metal track props | `2K-JPG/PaintedMetal013_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal/tree/ad9485911accd969cb11a7dbc67251cdef08aab5/PaintedMetal013) |
| 037 | `PaintedMetal014` | barriers, guardrails and metal track props | `2K-JPG/PaintedMetal014_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal/tree/ad9485911accd969cb11a7dbc67251cdef08aab5/PaintedMetal014) |
| 038 | `PaintedMetal015` | barriers, guardrails and metal track props | `2K-JPG/PaintedMetal015_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal/tree/ad9485911accd969cb11a7dbc67251cdef08aab5/PaintedMetal015) |
| 039 | `PaintedMetal016` | barriers, guardrails and metal track props | `2K-JPG/PaintedMetal016_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal/tree/ad9485911accd969cb11a7dbc67251cdef08aab5/PaintedMetal016) |
| 040 | `PaintedMetal017` | barriers, guardrails and metal track props | `2K-JPG/PaintedMetal017_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal/tree/ad9485911accd969cb11a7dbc67251cdef08aab5/PaintedMetal017) |
| 041 | `PaintedMetal018` | barriers, guardrails and metal track props | `2K-JPG/PaintedMetal018_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-painted-metal/tree/ad9485911accd969cb11a7dbc67251cdef08aab5/PaintedMetal018) |
| 042 | `Tiles001` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles001_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles001) |
| 043 | `Tiles002` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles002_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles002) |
| 044 | `Tiles003` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles003_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles003) |
| 045 | `Tiles004` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles004_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles004) |
| 046 | `Tiles005` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles005_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles005) |
| 047 | `Tiles006` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles006_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles006) |
| 048 | `Tiles007` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles007_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles007) |
| 049 | `Tiles008` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles008_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles008) |
| 050 | `Tiles009` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles009_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles009) |
| 051 | `Tiles010` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles010_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles010) |
| 052 | `Tiles011` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles011_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles011) |
| 053 | `Tiles012` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles012_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles012) |
| 054 | `Tiles013` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles013_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles013) |
| 055 | `Tiles014` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles014_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles014) |
| 056 | `Tiles015` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles015_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles015) |
| 057 | `Tiles016` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles016_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles016) |
| 058 | `Tiles017` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles017_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles017) |
| 059 | `Tiles018` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles018_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles018) |
| 060 | `Tiles019` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles019_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles019) |
| 061 | `Tiles020` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles020_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles020) |
| 062 | `Tiles021` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles021_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles021) |
| 063 | `Tiles022` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles022_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles022) |
| 064 | `Tiles023` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles023_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles023) |
| 065 | `Tiles024` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles024_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles024) |
| 066 | `Tiles025` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles025_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles025) |
| 067 | `Tiles026` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles026_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles026) |
| 068 | `Tiles027` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles027_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles027) |
| 069 | `Tiles028` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles028_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles028) |
| 070 | `Tiles029` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles029_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles029) |
| 071 | `Tiles030` | pit-lane flooring, pavement and concrete | `2K-JPG/Tiles030_2K-JPG_Color.jpg` | [pinned source](https://github.com/zuujis-cc0/ambientcg-materials-tiles/tree/8ac423b0bf6f54b3388a7314d86f29fbf42346ea/Tiles030) |
| 072 | `mud_forest` | dirt, gravel, verges and runoff | `2k/mud_forest_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/mud_forest) |
| 073 | `muddy_tracks` | dirt, gravel, verges and runoff | `2k/muddy_tracks_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/muddy_tracks) |
| 074 | `park_dirt` | dirt, gravel, verges and runoff | `2k/park_dirt_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/park_dirt) |
| 075 | `park_sand` | dirt, gravel, verges and runoff | `2k/park_sand_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/park_sand) |
| 076 | `pebble_ground_01` | dirt, gravel, verges and runoff | `2k/pebble_ground_01_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/pebble_ground_01) |
| 077 | `pebbles` | dirt, gravel, verges and runoff | `2k/pebbles_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/pebbles) |
| 078 | `playground_sand` | dirt, gravel, verges and runoff | `2k/playground_sand_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/playground_sand) |
| 079 | `raked_dirt` | dirt, gravel, verges and runoff | `2k/raked_dirt_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/raked_dirt) |
| 080 | `red_dirt_mud_01` | dirt, gravel, verges and runoff | `2k/red_dirt_mud_01_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/red_dirt_mud_01) |
| 081 | `red_laterite_soil_stones` | dirt, gravel, verges and runoff | `2k/red_laterite_soil_stones_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/red_laterite_soil_stones) |
| 082 | `red_mud_stones` | dirt, gravel, verges and runoff | `2k/red_mud_stones_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/red_mud_stones) |
| 083 | `red_sand` | dirt, gravel, verges and runoff | `2k/red_sand_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/red_sand) |
| 084 | `river_small_rocks` | dirt, gravel, verges and runoff | `2k/river_small_rocks_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/river_small_rocks) |
| 085 | `rock_ground_02` | dirt, gravel, verges and runoff | `2k/rock_ground_02_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/rock_ground_02) |
| 086 | `rock_ground` | dirt, gravel, verges and runoff | `2k/rock_ground_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/rock_ground) |
| 087 | `rock_path` | dirt, gravel, verges and runoff | `2k/rock_path_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/rock_path) |
| 088 | `rocks_ground_01` | dirt, gravel, verges and runoff | `2k/rocks_ground_01_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/rocks_ground_01) |
| 089 | `rocks_ground_03` | dirt, gravel, verges and runoff | `2k/rocks_ground_03_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/rocks_ground_03) |
| 090 | `rocks_ground_04` | dirt, gravel, verges and runoff | `2k/rocks_ground_04_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/rocks_ground_04) |
| 091 | `rocks_ground_05` | dirt, gravel, verges and runoff | `2k/rocks_ground_05_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/rocks_ground_05) |
| 092 | `rocks_ground_06` | dirt, gravel, verges and runoff | `2k/rocks_ground_06_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/rocks_ground_06) |
| 093 | `rocks_ground_08` | dirt, gravel, verges and runoff | `2k/rocks_ground_08_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/rocks_ground_08) |
| 094 | `rocks_ground_09` | dirt, gravel, verges and runoff | `2k/rocks_ground_09_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/rocks_ground_09) |
| 095 | `rocky_gravel` | dirt, gravel, verges and runoff | `2k/rocky_gravel_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/rocky_gravel) |
| 096 | `rocky_terrain_02` | dirt, gravel, verges and runoff | `2k/rocky_terrain_02_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/rocky_terrain_02) |
| 097 | `rocky_terrain_03` | dirt, gravel, verges and runoff | `2k/rocky_terrain_03_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/rocky_terrain_03) |
| 098 | `rocky_terrain` | dirt, gravel, verges and runoff | `2k/rocky_terrain_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/rocky_terrain) |
| 099 | `rocky_trail_02` | dirt, gravel, verges and runoff | `2k/rocky_trail_02_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/rocky_trail_02) |
| 100 | `rocky_trail` | dirt, gravel, verges and runoff | `2k/rocky_trail_diff_2k.jpg` | [pinned source](https://github.com/zuujis-cc0/polyhaven-textures-ground-and-terrain-4/tree/3adff909ed25335d6e8eaa455e9221ff6519a91e/rocky_trail) |

## Runtime integration

The Android SSG loader maps recognized source texture filenames to the
appropriate category. A stable FNV-1a hash chooses a repeatable variant from
that category's list, so different source names can use different textures
without nondeterministic runtime changes. Decals, markings, signs, vegetation,
driver textures and vehicle-specific maps are preserved. Unknown names keep
their original textures.

CMake checks every manifest path and stages exactly 100 diffuse maps under
`data/textures/sd-enhanced`. The current fixed-function renderer samples only
base colour/diffuse textures. Normal, roughness, AO and displacement maps remain
in their CC0 source submodules; they are not yet consumed by a PBR shader.

## Integration notes

1. Diffuse maps are selected at 2K. Mipmaps and texture residency still need
   runtime validation on the target device.
2. The material mapping is based on source filename tokens and must be checked
   against the actual Speed Dreams track-data inventory.
3. Visual texture selection does not change physics, grip coefficients or
   surface friction.
4. The pinned base-data submodule is now built and installed. Its default
   Downloads configuration points to the official Speed Dreams asset feed,
   which currently lists 74 tracks and 92 cars (about 3.2 GiB). Those optional
   packages are fetched in-game when selected, not committed as binaries here.
5. No APK, native library build or in-game visual test has been produced.

## Source pins

- Asphalt: `0b3aaed053f6d3e0f4cdd450841546e9e6c470a7`
- Painted metal: `ad9485911accd969cb11a7dbc67251cdef08aab5`
- Tiles: `8ac423b0bf6f54b3388a7314d86f29fbf42346ea`
- Ground and terrain: `3adff909ed25335d6e8eaa455e9221ff6519a91e`
