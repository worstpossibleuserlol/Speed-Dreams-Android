# Imported cockpit material sources

## 1. ambientcg-plastic
- Source: https://github.com/zuujis-cc0/ambientcg-materials-plastic.git
- Pinned commit: `8ac6c87f154ba9428b1d4deaa81bd7354a197ad5`
- License: **CC0-1.0**
- Approximate size: about 536 MiB
- Contents: plastic, polymer and trim PBR material sets for dashboards and cockpit trim
- Local path: `assets/vendor/ambientcg-plastic`
- Checkout: `git submodule update --init assets/vendor/ambientcg-plastic`

## 2. ambientcg-fabric
- Source: https://github.com/zuujis-cc0/ambientcg-materials-fabric.git
- Pinned commit: `e4c532a86293402c73d0af8a5152fa03bba8c745`
- License: **CC0-1.0**
- Approximate size: about 792 MiB
- Contents: fabric PBR material sets for seats and interior upholstery
- Local path: `assets/vendor/ambientcg-fabric`
- Checkout: `git submodule update --init assets/vendor/ambientcg-fabric`

## Material guidance

Use plastic maps for dashboards, switches and trim and fabric maps for seats/door inserts. Keep material scale realistic; avoid using a surface just because it is included in the pack. Match color space and normal-map convention to the renderer. These are source assets only; a GLB/vehicle import pipeline and renderer material mapping are still required.
