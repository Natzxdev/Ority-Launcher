# Made by Ority

What Natzxdev built in this repository, the license it falls under, and the rules for whoever takes over the handoff. **Read this before changing anything.**

## License

- The whole project is licensed under **GPL-3.0** (see [LICENSE](LICENSE), [NOTICE.md](NOTICE.md), [LIBRARY.md](LIBRARY.md)). Do not change LICENSE.
- Ority is a fork of Zalith Launcher 2. Copyright of the original parts stays with their authors.
- New files made for Ority carry the GPL header with `Ority Launcher` / `Copyright (C) 2026 Natzxdev`.
- Modified upstream files keep their original header and add `Modifications Copyright (C) 2026 Natzxdev`.
- Upstream files that never had a header are left as they are.

## Natzxdev's work

| Work | Main location |
|---|---|
| The Ority look: gradient themes, liquid glass (including popups and dropdowns), shapes, buttons, entrance animations, ring loader | `ority/theme/`, `ority/ui/` |
| Home screen, side rail, category bar, version card, install dialog, About and changelog | `ority/ui/` |
| In-game menu (game deck) and HUD | `ority/ui/OrityGameDeck.kt`, `ority/ui/OrityHud.kt` |
| AI Crash Analyzer and AI Auto Custom JVM | `ority/ai/`, `game/crash_analysis/` |
| Automatic renderer | `game/renderer/renderers/OrityAutoRenderer.kt` |
| Focus Mode, Experimental Mode, maximum refresh rate | `ority/`, `ui/screens/content/settings/ExperimentalSettingsScreen.kt` |
| Optimizations and classpath/natives caches | `ority/perf/`, `ority/Ority*Cache.kt` |
| SDL3 / LWJGL 3.4.1 support (Minecraft 26.3+) | `game/launch/SdlLwjgl.kt` |
| `default` (joystick) and `WASD_default` control layouts | `OrityLauncher/src/main/assets/` |
| In-game resource pack downloads (still being tested on branch `test/ingame-resourcepack`) | `ui/screens/game/elements/GameResourcePackStore.kt` |

Code paths are relative to `OrityLauncher/src/main/java/com/natzxdev/oritylauncher/`.
Full list of original files: `grep -rlE "^ \* Copyright \(C\) 2026 Natzxdev" --include=*.kt .`

## Working rules

1. Reply to Natzxdev in Indonesian, short and casual.
2. Finish everything that was asked. Do not add or change anything else without asking first.
3. Be honest: say when something has not been tested or compiled.
4. Do not remove animations. A layout redesign means the layout only.
5. Keep it light: no blur, no stutter on taps or when opening menus, and in-game features cost nothing while closed.
6. Optimizations: no change to looks or behavior, no new dependencies, no writes to saves/mods/assets/version.json, no resetting player preferences.
7. The default control layout stays the joystick one.

## Git and releases

- Normal changes: push to `main` after checking. Never force-push. Features to be tested first go on a `test/...` branch.
- Commit author: `Natzxdev <itzmeraxz@gmail.com>`, with no AI tool attribution lines.
- Documentation-only commits end with `[skip ci]`.
- Builds and compile checks run in GitHub Actions (Build CI).
- Version bumps, tags and releases only when asked. Natzxdev publishes releases.
- Changelog only when asked, listing only what is new since the previous version: `CHANGELOGS_UPDATE.md`, `CHANGELOGS_UPDATE_ID.md`, `OrityLauncher/src/main/assets/ority_changelog.md`.

## Other

- New strings go into every language folder (`res/values*`).
- UI, strings and changelogs never name an AI provider.
- Never ask for or show tokens, API keys or passwords.
- Adding or replacing a library, binary, font or image: update `library/_Libraries.kt`, `res/raw/` and `LIBRARY.md`, and check its license.
- Worker changes must stay compatible with released versions of the app (v1.2.2 and up).
