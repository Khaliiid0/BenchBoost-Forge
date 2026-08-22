# CurseForge and Modrinth publishing checklist

Complete the GitHub steps before submitting either platform project. This
prevents the missing-source problem that caused the previous Modrinth rejection.

## GitHub first

- [ ] Repository is public: `https://github.com/Khaliiid0/BenchBoost-Forge`
- [ ] Default branch is `main` and contains the complete buildable source.
- [ ] `LICENSE`, `NOTICE`, and `UPSTREAM.md` are visible at repository root.
- [ ] Tag/release `v1.0.0-beta.1` exists.
- [ ] Release contains both production JARs, both sources JARs, and SHA-256
      sidecars.
- [ ] Repository Issues are enabled.

## Shared project settings

- Name: `BenchBoost`
- Summary: `Fast, safe crafting recipe matching and batch crafting for modern Forge.`
- License: `MIT`
- Source: `https://github.com/Khaliiid0/BenchBoost-Forge`
- Issues: `https://github.com/Khaliiid0/BenchBoost-Forge/issues`
- Environment: `Client and server`
- Categories: `Performance`, `Server Utility`, `Utility & QoL`
- Do not label the source link as Discord, donation, wiki, or any other type.
- Do not use the upstream FastWorkbench repository as BenchBoost's source link.

## Upload Minecraft 1.21.11

- Main file: `BenchBoost-Forge-1.21.11-1.0.0-beta.1.jar`
- Additional file: `BenchBoost-Forge-1.21.11-1.0.0-beta.1-sources.jar`
- Loader: Forge
- Game version: 1.21.11
- Release channel: Beta
- No required project dependencies; Forge itself is the loader.

## Upload Minecraft 26.2

- Main file: `BenchBoost-Forge-26.2-1.0.0-beta.1.jar`
- Additional file: `BenchBoost-Forge-26.2-1.0.0-beta.1-sources.jar`
- Loader: Forge
- Game version: 26.2
- Release channel: Beta
- No required project dependencies; Forge itself is the loader.

## Modrinth review

- [ ] Paste `MODRINTH_DESCRIPTION.md` into the description.
- [ ] Confirm the Source link opens without signing in.
- [ ] Confirm the selected project license says MIT.
- [ ] Add the matching sources JAR to each version as an additional file.
- [ ] Open the source link in a private/incognito browser before resubmitting.
- [ ] Address every moderator message before requesting another review.

## CurseForge

- [ ] Paste `CURSEFORGE_DESCRIPTION.md` into the description.
- [ ] Upload `common/src/main/resources/benchboost.png` as the project icon.
- [ ] Use `CHANGELOG.md` for the first beta's file changelog.
- [ ] Add the public GitHub source and issues links.

Never upload a JAR whose matching source has not already been pushed publicly.
