# Ority Launcher 1.2.2

### Changed
- The launcher is now always in dark mode. The Dark Mode setting was removed, so there is no light mode and no "follow system" anymore
- Liquid Glass mode is now on by default for new installs (it can still be turned off in Settings > Launcher)
- Account Manager redesigned: account list on the left, a profile stage on the right with the skin doll and labelled actions for the selected account
- Version Manager redesigned: game folder chip with menu, category pills, and a grid of version cards with an active badge
- Task Menu redesigned as a floating dock with gradient progress rings; new game loading screen with orbiting dots and a gliding line
- AI Crash Analyzer: when the game crashes, an AI (Gemini, then Groq, then FreeModel as backup) finds the real cause and gives one-tap fixes: install the right mod build, disable a bad mod, open Renderer, Game or Java settings. The raw crash detail was replaced by it. Your own API keys can be set in Settings > Launcher
- Auto renderer: new "Auto" option in Settings > Renderer, now the default. It picks the best renderer for your phone and game version and sets a safe MobileGlues profile
- In-game Menu redesigned again as two cards (navigation and content), light on FPS
- Install dialog redesigned as a step timeline with an overall progress bar
- Smoother games: batched game log, ring-buffered log lines, launcher UI idles and image memory is released while a game runs
- Custom gradient colors can now be picked with a color picker (tap the color dot), besides typing the hex
- Vulkan Mode: a switch above Global Renderer runs the game on Vulkan (Zink) for smoother play on any Minecraft version, with automatic fallback if the phone has no Vulkan
