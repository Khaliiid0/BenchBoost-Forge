<p align="center">
  <img src="common/src/main/resources/benchboost.png" width="180" alt="BenchBoost icon">
</p>

# BenchBoost

**Fast, safe crafting recipe matching for modern Minecraft Forge.**

BenchBoost reduces repeated crafting-grid work in the player inventory and
crafting table. It remembers the last matching recipe, coalesces duplicate grid
changes, and handles shift-click batch crafting without recalculating the same
matrix after every item.

## Supported versions

| Minecraft | Forge | Java | Status |
|---|---:|---:|---|
| 1.21.11 | 61.2.0 | 21 | Tested beta |
| 26.2 | 65.1.0 | 25 | Tested beta |

Use the JAR whose filename contains your exact Minecraft version. BenchBoost is
for **Forge**, not Fabric or NeoForge, and should be installed on both the client
and server. It has no required library mod.

## What it improves

- Caches the last crafting recipe and reuses it while it still matches.
- Coalesces repeated changes to the same crafting grid into one server update.
- Batch-processes shift-click crafting while suppressing redundant lookups.
- Synchronizes only the relevant result slot and rejects stale screen packets.
- Restores crafting state after a third-party recipe error instead of leaving a
  permanently frozen grid.
- Places a hard safety limit on unexpected batch-crafting loops.
- Uses native Forge configuration and networking; **Placebo is not required**.

BenchBoost deliberately stays focused. It does not change recipe balance,
crafting outputs, or the recipe book UI.

## Installation

1. Install the matching Minecraft Forge version.
2. Download the BenchBoost JAR for your Minecraft version.
3. Put the JAR in the instance's `mods` folder.
4. For multiplayer, install the same BenchBoost build on the server and every
   connecting client.

Do not combine BenchBoost with another FastWorkbench/FastBench-style crafting
cache on the same Forge instance. Mods which completely replace vanilla
crafting menu classes may need specific compatibility work; please report those
cases with a log and mod list.

## Configuration

Forge creates `config/benchboost-common.toml` after the first launch.

- `gridUpdateInterval` — server ticks between queued grid updates, from 1 to
  20. The default of 1 keeps vanilla-like responsiveness.
- `logRecipeErrors` — includes full stack traces when a third-party recipe
  throws. Disabled by default to keep logs readable.

## Verification

Every supported build is compiled with all Java lint checks and Gradle
`--warning-mode=all`. The automated test suite covers newest-update coalescing,
re-entrant queueing, failure isolation, and clearing pending work. Forge
GameTests then launch a real Minecraft server, verify all menu mixins, and craft
64 oak logs into exactly 256 planks through the optimized shift-click path.

See [TESTING.md](TESTING.md) for the latest verified matrix and commands.

## Project status

`1.0.0-beta.1` is the first public beta. The vanilla crafting paths are tested;
the beta label allows the wider Forge mod ecosystem to uncover menu and recipe
implementations that cannot be reproduced in a small test pack.

Report BenchBoost bugs through the
[BenchBoost issue tracker](https://github.com/Khaliiid0/BenchBoost-Forge/issues).
Do not send BenchBoost support requests to FastWorkbench's maintainers.

## License and provenance

BenchBoost is an independent, unofficial MIT-licensed derivative of
[FastWorkbench](https://github.com/Shadows-of-Fire/FastWorkbench). It is not an
official FastWorkbench release and is not affiliated with Shadows_of_Fire,
Forge, Mojang Studios, CurseForge, or Modrinth.

The audited upstream commit and the material changes are documented in
[UPSTREAM.md](UPSTREAM.md). Original and derivative copyright notices are
preserved in [LICENSE](LICENSE) and [NOTICE](NOTICE). Complete source code is
published in this repository, and every release includes a matching sources
JAR.
