# Ority Launcher 1.1.1

### New
- Screen Recorder: tapping it in the Game Menu now opens an options menu first - resolution (same as game, 480p, 720p, 1080p, 1440p), frame rate (24, 30, 60 FPS), quality (low, medium, high) and audio (none, microphone or game audio). The same options are in Settings > Game
- Screen Recorder can record only the game's own audio (Android 10+, asks for screen capture permission each time recording starts)
- Crash screen explains the cause (missing mod, wrong mod version, renderer error, out of memory, wrong Java) in the launcher language, with a one-tap Modrinth download for missing mods (the old file is kept in mods_backup) and an expandable log
- WhatsApp Channel button in About, for update info and announcements
- Switches, radio buttons, checkboxes and selection chips in Settings and the rest of the launcher are now filled with your gradient when on, and follow your gradient color and custom colors
- When off, these controls follow Liquid Glass mode (clear glass with a thin edge), or a solid surface when Liquid Glass is off
- MobileGlues settings now match MobileGlues 2.0: the multi-draw option uses the new "multidrawOrder" setting

### Changed
- The Ority server promo (IP, port, Copy IP and Website buttons) was removed from About

### Fixed
- Recording no longer lowers the game's FPS as much: frames are scaled straight to the recording size, the capture thread runs at low priority and the frame rate stays steady
- MobileGlues settings written by MobileGlues itself (text values) are no longer lost when you save from the launcher
