# Ority Launcher 1.0.1

### New
- In-game menus redesigned: Game Menu opens with three quick actions (Force Close, Log Output, Screen Recorder) and groups the rest under Overlay and Display
- Control menu regrouped into Input, Layout, Display and Performance, with left-aligned rows and rounder cards
- Home screen: one-line account pill at the top left (tap to switch or add an account)
- Home screen: Latest log button next to the About (i) button
- Home screen: active instance shown big at the bottom right with a compact Launch button
- About page with a side menu: Overview, What's new, Libraries and GPL-3.0
- Settings and other option screens redesigned: calmer grouped cards with hairline separators, rounder outer corners, a clearer font size and weight hierarchy and more room between groups
- Update notice redesigned: shows the new and current version, download size, a mobile-data warning and the release notes from GitHub

### Fixed
- Changing the launcher background shows the new image right away, and a failed import keeps your current background
- CurseForge error message no longer shows a raw "%s"
- The About side menu can now be scrolled
- Home screen laid out like the design and now adapts to any screen size, keeping clear of the status bar and cutouts, with larger minimum touch targets and clearer version text
- Latest log button always responds; without a log it tells you so
- With no installed version the home screen shows an empty state and the button opens the install page instead of launching
- Liquid glass off now looks clearly different from liquid glass on
- Mod and resource search no longer waits 30 s on a stuck source before trying the next one, and leaving the page stops the search immediately
- Slightly smaller APK: build-tool metadata that is never used at runtime is no longer packaged
- Faster startup: the loading screen now does its checks off the main thread and in parallel, and loads renderers and plugins while it runs instead of afterwards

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
