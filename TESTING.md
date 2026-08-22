# Testing BenchBoost

## Verified matrix

Verified on 2026-08-22 on a Ryzen 5 5625U system with integrated Radeon
graphics and 16 GB DDR4-3200 memory.

| Minecraft | Forge | Java | Unit tests | Forge GameTest |
|---|---:|---:|---:|---:|
| 1.21.11 | 61.2.0 | Temurin 21.0.12 | 4 passed | 1 integration scenario passed |
| 26.2 | 65.1.0 | Temurin 25.0.4 | 4 passed | 1 integration scenario passed |

The integration scenario verifies that the optimized crafting container and
result slot mixins are active, waits for the queued recipe update, shift-clicks
64 oak logs, checks that the grid is empty, and checks for exactly 256 planks.

## Commands

Minecraft 26.2:

```powershell
./gradlew.bat clean test runGameTestServer build packageRelease --warning-mode=all
```

Minecraft 1.21.11:

```powershell
cd versions/1.21.11
./gradlew.bat clean test runGameTestServer build packageRelease --warning-mode=all
```

The required Java versions are documented in [README.md](README.md). Gradle's
Foojay resolver can provision missing toolchains.

## Scope

These tests cover vanilla inventory/crafting-table behavior and BenchBoost's
recovery machinery. They do not prove compatibility with every modded crafting
menu or recipe implementation. Compatibility reports should include the full
`latest.log`, the affected recipe, and a minimal mod list.
