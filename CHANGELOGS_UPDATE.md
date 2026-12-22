# Ority Launcher 1.2.2

### Changed
- The launcher is now always in dark mode. The Dark Mode setting was removed, so there is no light mode and no "follow system" anymore
- Liquid Glass mode is now on by default for new installs (it can still be turned off in Settings > Launcher)
- Account Manager redesigned: a full-height stage with the 3D skin doll on the left, and add / export / import buttons above the account list on the right
- Version Manager redesigned: game folder chip with menu, category pills, and a grid of version cards with an active badge
- Task Menu redesigned as a floating dock with gradient progress rings; new game loading screen with orbiting dots and a gliding line
- AI Crash Analyzer: when the game crashes, an AI (Gemini, then Groq, then FreeModel as backup) finds the real cause and gives one-tap fixes: install the right mod build, disable a bad mod, open Renderer, Game or Java settings. The raw crash detail was replaced by it. Your own API keys can be set in Settings > Launcher
- Auto renderer: new "Auto" option in Settings > Renderer, now the default. It picks the best renderer for your phone and game version and sets a safe MobileGlues profile
- In-game Menu redesigned again as two cards (navigation and content), light on FPS
- Install dialog redesigned as a step timeline with an overall progress bar
- Smoother games: batched game log, ring-buffered log lines, launcher UI idles and image memory is released while a game runs
- Custom gradient colors can now be picked with a color picker (tap the color dot), besides typing the hex
- Vulkan Mode: a switch above Global Renderer runs the game on Vulkan (Zink) for smoother play on any Minecraft version, with automatic fallback if the phone has no Vulkan
- AI Crash Analyzer is now the only crash detail: the generic message and the local analysis are gone, and a Copy log button stays available if the AI is wrong. The real reason a provider failed is now shown instead of a generic server error
- Hotbar touch area (Adaptive) now follows the real Minecraft hotbar: 182x22 GUI pixels, the GUI Scale option, Force Unicode Font and the resolution scale, so it stays aligned when any of them changes
- In-game menu: new X button next to Force Close (tapping outside still closes the menu)
- Screen recordings are now saved as Ority Recordings (old Zeryth Recordings are still listed)
- About > Libraries now credits the Chakra Petch font (SIL Open Font License 1.1)
- Zero-risk speed ups, all fail-silent: Mojang endpoint pre-warm for online accounts, optional CDS archive (-Xshare:auto only), touch thread priority and background priority for the log drainer, safe JVM property trims, duplicate JVM argument cleanup, and a size and modification time cache so unchanged game files are not hashed again
- Release builds skip debug logcat output and keep StrictMode off
