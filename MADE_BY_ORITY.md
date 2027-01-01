# Made by Ority

What Natzxdev built in this repository and the license it falls under.

## License

- The whole project is licensed under **GPL-3.0** (see [LICENSE](LICENSE), [NOTICE.md](NOTICE.md), [LIBRARY.md](LIBRARY.md)). Do not change LICENSE.
- Ority is an unofficial fork of ZalithLauncher2Plus, which is based on Zalith Launcher 2. Copyright of the original parts stays with their authors.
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
| Experimental Mode, maximum refresh rate | `ority/`, `ui/screens/content/settings/ExperimentalSettingsScreen.kt` |
| Optimizations and classpath/natives caches | `ority/perf/`, `ority/Ority*Cache.kt` |
| SDL3 / LWJGL 3.4.1 support (Minecraft 26.3+) | `game/launch/SdlLwjgl.kt` |
| `default` (joystick) and `WASD_default` control layouts | `OrityLauncher/src/main/assets/` |
| In-game downloads: resource packs, worlds and shaders (Modrinth and CurseForge) | `ui/screens/game/elements/GameDownloadStore.kt` |
| Joystick follows the control layout opacity | `ui/control/joystick/JoystickControl.kt` |

Code paths are relative to `OrityLauncher/src/main/java/com/natzxdev/oritylauncher/`.
Full list of original files: `grep -rlE "^ \* Copyright \(C\) 2026 Natzxdev" --include=*.kt .`
