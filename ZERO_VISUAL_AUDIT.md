# ZeroVisual 1.21.4 feature-gap audit

This audit compares features with the EnoughVisuals base and tracks the first
selected ports. Similar module names are not automatically treated as proof
that two implementations are identical; the comparisons below consider the
feature purpose as well as the module names.

## Adapted into KOLYA CLIENT

| ZeroVisual module | KOLYA CLIENT module | Status |
|---|---|---|
| CinematicCamera | Cinematic Camera | Adapted and registered |
| ItemZoom | Item Zoom | Adapted and registered |
| LowFire | Low Fire | Adapted and registered |
| SmoothSwap | Smooth Swap | Adapted and registered |
| DamageNumbers | Damage Numbers | Adapted and registered |
| ChatHeads | Chat Heads | Adapted and registered |

## Already covered by EnoughVisuals

These features are not duplicated as separate ZeroVisual modules:

- Ambience, Animations, AspectRatio, ChinaHat, Crosshair, Freelook, FullBright,
  HitColor, HitParticles, ItemPhysics, JumpCircles, KillEffect, MotionBlur,
  TargetESP, Trails, ViewModel and Zoom.
- NoHurtCam functionality is covered by the existing NoRender hurt-camera setting.
- CustomSky, NoWeather and TimeChanger overlap the existing SkyBox, Ambience and
  Custom World systems.
- BlockOutline and HitboxColor overlap the existing BlockOverlay and
  CustomHitbox functionality.
- HUD components such as ArmorHud, Cooldowns, TargetHud, Watermark and
  Notifications overlap widgets already provided by the EnoughVisuals HUD.
- ParticleLimit overlaps the particle controls in the existing Optimization module.
- EmoteMenu, Pet, Cape and Wings overlap existing EnoughVisuals cosmetics and
  character/emotion systems.

## Remaining candidates for review

These are not yet integrated. Each requires code-level porting and testing against
the EnoughVisuals framework before it can be considered part of the client:

- ChatHeads, ChatTweaks
- Minimap, Nametags
- DamageNumbers, GlintColor, Seasons, ShieldColor
- SmoothSwap, ScreenshotPlus
- MusicMenu
- CrystalOptimizer, EntityCulling, LiteDrops

## Excluded from this visual-first integration

- PlayWithFriends: depends on a separate relay/network feature set and is outside
  the current visual-module scope.
- AutoTool and other automation-oriented features are not part of this visual-first
  port.

## Sources

- EnoughVisuals: https://github.com/Wounsee/enoughvisuals-1.21
- ZeroVisual 1.21.4: https://github.com/ZeroCoder407/ZeroVisual/tree/main/1.21.4
