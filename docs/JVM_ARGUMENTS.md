# JVM arguments for KOLYA Visuals

These JVM arguments are an optional starting profile for a PC with **16 GB of total system RAM** running Minecraft Java Edition 1.21.4, Fabric, and KOLYA Visuals.

## Recommended profile — 16 GB system RAM

Copy into the JVM arguments field in your Minecraft launcher:

```text
-Xms2G -Xmx6G -XX:+UseG1GC -XX:MaxGCPauseMillis=100 -XX:+ParallelRefProcEnabled
```

- `-Xms2G` — initial Java heap size: 2 GB.
- `-Xmx6G` — maximum Java heap size: 6 GB.
- `-XX:+UseG1GC` — use the G1 garbage collector.
- `-XX:MaxGCPauseMillis=100` — G1 pause-time target; not a hard guarantee.
- `-XX:+ParallelRefProcEnabled` — process references in parallel.

This leaves roughly 10 GB of system memory for Windows, background applications, drivers, and other processes. Close memory-heavy applications if the game still stutters.

## Important notes

- These are **launcher/JVM arguments**, not settings embedded in the mod. They do not need to be added to the mod's Java source code.
- Use Java 21 for this Minecraft/Fabric setup.
- Do not allocate all physical RAM to Minecraft.
- More allocated memory does not automatically mean higher FPS or zero stuttering. If freezes continue, investigate resource packs, shaders, drivers, background processes, and the actual game log.
- The 100 ms G1 pause target is a tuning hint, not a promise that every pause will stay below 100 ms.
