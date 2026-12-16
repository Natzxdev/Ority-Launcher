# Ority Launcher 1.1.1

### New
- Screen Recorder: choose resolution (same as game, 480p, 720p, 1080p, 1440p), frame rate (24, 30, 60 FPS) and quality (low, medium, high) in Settings > Game
- Screen Recorder can now record audio: microphone, or the game's own audio (Android 10+, asks for screen capture permission each time recording starts)
- Crash screen now explains the cause (missing mod, wrong mod version, renderer error, out of memory, wrong Java) in your language, with a one-tap Modrinth download for missing mods (old file kept in mods_backup) and an expandable log
- WhatsApp Channel button in About, for update info and announcements (https://channel.ority.site)

### Fixed
- Recorder no longer leaks its output file handle and reuses one frame buffer instead of allocating one per frame
- Recorder frame pacing no longer drifts below the chosen FPS

---

# Ority Launcher 1.1.0

### New
- Chakra Petch font across the launcher (logs, changelogs, licenses and code keep the plain system font so they stay easy to read)
- In-game FPS and RAM readout redesigned: a status dot for FPS and a slim gradient RAM bar
- The "game is running" loading popup redesigned, without any effect on loading speed
- In-game menus redesigned: Game Menu opens with three quick actions (Force Close, Log Output, Screen Recorder) and groups the rest under Overlay and Display; the control menu is grouped into Input, Layout, Display and Performance
- Account list, download categories and file manager follow the gradient theme instead of plain colors
- Home screen: account pill at the top left, Latest log and About at the top right, active instance with a compact Launch button at the bottom right; it adapts to any screen size and keeps clear of the status bar and cutouts
- About page with a side menu: Overview, What's new, Libraries and GPL-3.0
- Update notice redesigned: shows the new and current version, download size, a mobile-data warning and the release notes from GitHub
- Settings and other option screens: calmer grouped cards with hairline separators and a clearer text hierarchy
- Settings now has a calm side panel for its categories instead of top tabs
- Account list and version list: the active entry is framed and washed with the theme gradient
- Sliders, their value badges and the Run Benchmark button follow the gradient theme
- The Multiplayer button moved from the side rail to the top right, next to Latest log
- Liquid glass is a little darker, so text stays easy to read on bright wallpapers

### Fixed
- Startup no longer blinks: the splash logo keeps the same size and the home screen fades its wallpaper in
- Settings tabs now follow the liquid glass switch
- Control editor dialogs are solid, so buttons behind them no longer show through the text and sliders
- Changing the launcher background shows the new image right away, and a failed import keeps your current background
- Text that was missing in other languages: Indonesian is now complete, and the launcher's own screens are translated into 14 more languages
- Latest log button always responds; without a log it tells you so
- With no installed version the home screen shows an empty state and the button opens the install page instead of launching
- Liquid glass off now looks clearly different from liquid glass on
- Startup is faster: the loading screen does its checks off the main thread and in parallel, and loads renderers and plugins while it runs
- Mod and resource search no longer waits 30 s on a stuck source before trying the next one
- CurseForge error message no longer shows a raw "%s"
- The About side menu can now be scrolled
- The game-class cache is stricter: it is dropped and rebuilt on any doubt (changed libraries, missing jar, unreadable file) without showing an error
- File manager: the search field no longer collapses into stacked letters, and sizes no longer show their number twice
- In-game RAM readout is compact again (it had stretched across the screen)
- The new font now also applies to the home screen, buttons and labels that were still using the system font
- Lists feel smoother to touch: the per-item pop-in animation that ran on every row was removed
- The credits dialog no longer says Star1xr made Ority Launcher: Natzxdev is listed as its creator, Star1xr and MovTery as authors of the Zalith Launcher versions it builds on

### Highlights
- Light: no blur, short animations and a cached game classpath
- Gradient themes: Blue (default), Pink, Purple, Green, Yellow and a custom 3-color gradient
- Gradient buttons and a clean liquid glass mode
- Slim icon-only side rail and settings categories as top tabs
- Black splash screen, ring loading animation and the Ority ring as the in-game menu button
- Microsoft sign-in works in the official releases

### Removed
- Play time tracking and statistics
- Picture panel, live game log and changelog cards on the home screen (the changelog moved to About)
