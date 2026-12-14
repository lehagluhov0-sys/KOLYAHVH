# ZeroVisual 1.21.4 visual parity audit

Audit date: 2026-12-14  
Target: Minecraft Java Edition 1.21.4 / Fabric  
Reference: ZeroVisual `1.21.4` source tree  
Destination: KOLYA CLIENT (EnoughVisuals-derived)

## Result

The reference ZeroVisual 1.21.4 branch contains 29 visual modules. KOLYA CLIENT already has a broader visual module set; exact-name comparison alone is not enough because several features are implemented under different module names.

### Already present in KOLYA CLIENT

The following ZeroVisual features have matching modules or an existing equivalent in the current project:

- Ambience, Animations, Aspect Ratio, Block Outline, China Hat
- Cinematic Camera, Crosshair, Damage Numbers, Free Look, Full Bright
- Hit Color, Hitbox Color, Item Physics, Item Zoom, Jump Circles
- Low Fire, Motion Blur, Smooth Swap, View Model, Zoom

The project also already contains additional visual features not in the ZeroVisual visual-module list, including Shader Player, TargetESP, Trails, Particles, Jump Circle/Jump Effect, Kill Effect, Attack Effect, ColorPlus, SkyBox, Prediction, Atmosphere-related effects, and other visual/HUD modules. Keep these implementations; do not replace them with upstream copies.

### Existing equivalents under different names

| ZeroVisual feature | KOLYA CLIENT implementation |
|---|---|
| TimeChanger | WorldTweaks → client-side custom time |
| NoWeather | WorldTweaks → custom client weather |
| NoHurtCam | NoRender → hurt camera toggle |
| CustomSky | SkyBox / WorldTweaks sky-color controls |
| TargetEsp | TargetESP |
| JumpCircles | JumpCircle / JumpEffect |

These are overlap notes, not claims that every rendering detail is identical.

### Remaining candidates for a dedicated integration

- **GlintColor** — implemented in this branch as a native module with theme/custom/rainbow color, brightness control, and render-state restoration.
- **Nametags** — styled player labels. Must preserve vanilla visibility/team rules and avoid drawing hidden labels through walls.
- **Seasons** — ambient seasonal particles (leaves, snow, petals). Needs a world-render particle system and cleanup on world/module changes.
- **ShieldColor** — shield-state tint. Needs a verified 1.21.4 overlay/render hook and safe per-world state cleanup.

The remaining three are not marked complete. Each should be implemented as a native KOLYA CLIENT module, with its own settings, render lifecycle, and tests, rather than copying the upstream module framework. GlintColor is implemented in this branch but still requires a successful CI build and in-game visual verification before it is considered complete.

## Integration rules

1. Preserve the existing EnoughVisuals modules, settings, GUI, and assets.
2. Keep the target at Minecraft 1.21.4, Fabric, Java 21.
3. Do not duplicate a feature when a current module already provides the same user-facing behavior.
4. Any adapted ZeroVisual source remains subject to its GPL-3.0 license and attribution requirements. Prefer a clean native implementation where practical; retain required notices for any adapted code.
5. Keep rendering client-side and restore render state after each pass.
6. Verify with the repository's `remapJar` GitHub Actions workflow before calling a feature complete.

## Next implementation order

1. Seasons
2. Nametags
3. ShieldColor

The order prioritizes contained visual rendering work before features that replace or customize player labels.
