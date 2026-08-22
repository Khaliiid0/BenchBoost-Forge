# Upstream provenance

BenchBoost is an independent derivative of
[FastWorkbench](https://github.com/Shadows-of-Fire/FastWorkbench), used under
the MIT License.

- Upstream author: Brennan Ward (`Shadows_of_Fire`)
- Audited upstream branch: `26.1`
- Audited upstream commit: `1dd2f314b48e8210f4c40b5336b13dd0b93d3809`
- Snapshot date: 2026-08-22
- License: MIT; the original notice is preserved in [LICENSE](LICENSE)

## Material BenchBoost changes

- Ported the implementation from NeoForge to modern Minecraft Forge.
- Replaced the Placebo configuration and networking dependency with native
  Forge APIs, making BenchBoost standalone.
- Uses its own project name, mod ID, Java package, network channel, icon, and
  documentation to avoid implying that this is an official FastWorkbench
  release.
- Adds container-session IDs to result synchronization so a delayed packet
  cannot update a different crafting screen.
- Coalesces the latest pending grid update and isolates failed updates.
- Restores crafting-grid state with `finally` blocks after recipe or mod errors.
- Adds a batch-craft safety limit and automated unit/GameTest coverage.

Please report BenchBoost problems to the BenchBoost issue tracker, not to the
FastWorkbench project.

