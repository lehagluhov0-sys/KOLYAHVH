# Upstream acknowledgements

## EnoughVisuals

The main Minecraft 1.21.4 Fabric client foundation is based on
[EnoughVisuals](https://github.com/Wounsee/enoughvisuals-1.21).
The upstream visual modules, GUI, HUD, resources and embedded components
are retained. The source project is licensed under GNU GPL v3.
The original package/resource namespaces are kept where needed for compatibility.

## ZeroVisual

The following ZeroVisual 1.21.4 module implementations were adapted to the
EnoughVisuals module framework:

- `CinematicCamera`
- `ItemZoom`
- `LowFire`
- `SmoothSwap`
- `DamageNumbers`
- `ChatHeads`

Upstream source: https://github.com/ZeroCoder407/ZeroVisual/tree/main/1.21.4

The adapted modules remain under GNU GPL v3. A copy of the GPL text is included
at `LICENSES/ZEROVISUAL-GPL-3.0.txt`. The ZeroVisual name and logo are not used
as KOLYA CLIENT branding.

## Third-party components

Third-party component notices and license files from the EnoughVisuals source
are retained in `cosmetic-build/` and `libs/`. Review those notices and the
applicable licenses before redistributing a compiled build.
