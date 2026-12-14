# ZeroVisual 1.21.4 visual parity audit

Audit date: 2026-12-14  
Target: Minecraft Java Edition 1.21.4 / Fabric  
Reference: ZeroVisual `1.21.4` source tree  
Destination: KOLYA Visuals (EnoughVisuals-derived)

## Result

The reference ZeroVisual 1.21.4 branch contains 29 visual modules. KOLYA Visuals already has a broader visual module set; exact-name comparison alone is not enough because several features are implemented under different module names.

### Already present in KOLYA Visuals

The following ZeroVisual features have matching modules or an existing equivalent in the current project:

- Ambience, Animations, Aspect Ratio, Block Outline, China Hat
- Cinematic Camera, Crosshair, Damage Numbers, Free Look, Full Bright
- Hit Color, Hitbox Color, Item Physics, Item Zoom, Jump Circles
- Low Fire, Motion Blur, Smooth Swap, View Model, Zoom

The project also already contains additional visual features not in the ZeroVisual visual-module list, including Shader Player, TargetESP, Trails, Particles, Jump Circle/Jump Effect, Kill Effect, Attack Effect, ColorPlus, SkyBox, Prediction, Atmosphere-related effects, and other visual/HUD modules. Keep these implementations; do not replace them with upstream copies.

### Existing equivalents under different names

| ZeroVisual feature | KOLYA Visuals implementation |
|---|---|
| TimeChanger | WorldTweaks → client-side custom time |
| NoWeather | WorldTweaks → custom client weather |
| NoHurtCam | NoRender → hurt camera toggle |
| CustomSky | SkyBox / WorldTweaks sky-color controls |
| TargetEsp | TargetESP |
| JumpCircles | JumpCircle / JumpEffect |

These are overlap notes, not claims that every rendering detail is identical.

### Integrated in this branch

- **GlintColor** — native module with theme/custom/rainbow color and brightness control. CI build passed; in-game visual verification is still required.
- **Seasons** — client-side ambient seasonal particles with Auto / Spring / Summer / Autumn / Winter modes, density and radius settings.
- **Nametags** — optional accent color and decorative marker applied to the vanilla player label. The vanilla label renderer remains responsible for visibility, depth testing, teams, and distance rules; no through-wall labels are added.
- **ShieldColor** — first-person held-shield tint with adjustable color and strength. Other shield render paths are not modified.

## Integration rules

1. Preserve the existing EnoughVisuals modules, settings, GUI, and assets.
2. Keep the target at Minecraft 1.21.4, Fabric, Java 21.
3. Do not duplicate a feature when a current module already provides the same user-facing behavior.
4. Any adapted ZeroVisual source remains subject to its GPL-3.0 license and attribution requirements. Prefer a clean native implementation where practical; retain required notices for any adapted code.
5. Keep rendering client-side and restore render state after each pass.
6. Verify with the repository's `remapJar` GitHub Actions workflow before calling a feature complete.

## Verification status

All four candidate modules are now present in the integration branch. The previous CI run verified GlintColor only. The new Seasons, Nametags, and ShieldColor changes must pass a fresh Minecraft 1.21.4 Fabric remapJar build, followed by in-game testing for particle appearance, label visibility, and shield tint restoration.
