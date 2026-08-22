# Changelog

All notable changes to BenchBoost are documented here.

## 1.0.0-beta.1 — 2026-08-22

First public beta.

### Added

- Forge support for Minecraft 1.21.11 and 26.2 from one shared codebase.
- Cached recipe matching for inventory and crafting-table menus.
- Coalesced server-side crafting-grid updates.
- Optimized shift-click batch crafting with a 4,096-iteration safety limit.
- Container-ID-checked result synchronization to ignore delayed packets for a
  screen that is no longer open.
- Native Forge common configuration with no Placebo dependency.
- Deterministic production and sources JARs with SHA-256 sidecars.
- Unit coverage for queue coalescing, re-entrant updates, failure isolation,
  and cleanup.
- Forge GameTest coverage for mixin application and a 64-log batch craft.

### Stability

- Crafting change checks are always restored with `finally`, including when a
  modded recipe throws.
- Forge's crafting-player context is always cleared with `finally`.
- A failed queued update cannot prevent unrelated crafting grids from updating.
- Stale menus are rejected before their queued work runs.
- A recipe which fails during result calculation is safely cleared and logged.

### Build and publishing

- Gradle 9.3.1 wrapper with configuration-cache validation and
  `--warning-mode=all` verification.
- Full MIT license, upstream provenance, security policy, source JAR, and public
  repository metadata included for CurseForge and Modrinth review.
