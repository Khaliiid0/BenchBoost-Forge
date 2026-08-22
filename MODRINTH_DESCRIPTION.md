# BenchBoost

BenchBoost is a **standalone Forge crafting-performance optimizer** for
Minecraft 1.21.11 and 26.2.

It reduces repeated crafting recipe work by caching the last valid match,
coalescing duplicate grid updates, and optimizing shift-click batch crafting.
It does not alter recipes or item balance.

## Features

- Cached crafting recipe matching
- Coalesced server updates
- Safe high-volume shift-click crafting
- Delayed/stale result packet rejection
- Recovery when a third-party recipe throws
- Native Forge configuration and networking
- No Placebo or other library dependency

## Requirements

| Minecraft | Forge | Java |
|---|---:|---:|
| 1.21.11 | 61.2.0 | 21 |
| 26.2 | 65.1.0 | 25 |

Install BenchBoost on both the client and server. Forge only.

Both targets pass unit tests and a real Forge GameTest which verifies mixin
application and batch-crafts 64 oak logs into exactly 256 planks.

## Source and license

The complete source for every uploaded file is public at
[Khaliiid0/BenchBoost-Forge](https://github.com/Khaliiid0/BenchBoost-Forge).
Every release also includes a matching sources JAR. BenchBoost is licensed
under the MIT License.

BenchBoost is an independent, unofficial derivative of
[FastWorkbench](https://github.com/Shadows-of-Fire/FastWorkbench), used under
MIT. It is not an official FastWorkbench release. Detailed provenance and the
audited upstream commit are in
[UPSTREAM.md](https://github.com/Khaliiid0/BenchBoost-Forge/blob/main/UPSTREAM.md).

[Report BenchBoost issues here](https://github.com/Khaliiid0/BenchBoost-Forge/issues).
