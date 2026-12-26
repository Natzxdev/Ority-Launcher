# Ority Launcher 1.2.3

### Added
- New Experimental tab in Settings: Experimental Mode moved there, plus an option to ask your phone for its highest refresh rate
- AI Crash Analyzer now has extra backup providers: if one is busy or out of quota, the next one is tried automatically, and cheap fast models are picked for you
- New default wallpaper (night cherry blossoms) for new installs. Your current wallpaper stays as it is
- Control Editor: the floating menu button is now the Ority ring
- Control Editor: the joystick can now be turned on straight from the editor (the old "Can't create a joystick?" dialog has a button to enable it)
- AI Auto Custom JVM: a button in Game Settings that builds JVM arguments for your phone, usable once every 90 hours. Pick Power saver, Balanced or Performance. The result is locked so it can't be changed by accident

### Changed
- Lighter interface and touch response: scrolling, button presses and looping animations now do much less work per frame, with the same animations as before. The in-game RAM display no longer reads memory on the main thread
- About > Libraries now lists many more of the components the launcher uses
- Experimental Mode: stronger smoothness tuning, with a safer next launch if the game is killed
- Control Editor menu redesigned with the Ority glass look and a gradient accent, still easy to use
- The control style list dialog is now liquid glass with a light, smooth animation
- File Manager and Recordings now have a smooth entrance animation like the other pages
- Settings > Launcher: the AI analysis and own API key cards now sit right under Share Launcher Log, and the provider order text now reads "Gemini → Groq and other backups"
- About: Zalith Launcher 2 Plus and Zalith Launcher 2 moved into Acknowledgements, and the "About Launcher" dialog now simply says Ority Launcher is made by Natzxdev, based on Zalith Launcher 2 Plus, which is based on Zalith Launcher 2
- The unused "Color Theme" setting was removed
- Faster and smoother, all fail-silent: heap start size matches the max heap, the classpath of an already resolved version is kept in RAM for the session, the dashboard warms the game files into the system cache while idle (cancelled the moment you press Play or leave), the game thread runs at display priority, and the log view refreshes at most once per second

### Fixed
- A built-in Java runtime that was installed but can no longer be read (crash: "arch is null") is now unpacked again the next time the launcher opens
- AI crash fixes (install the right mod build / disable a bad mod) now use the mods folder of the version that crashed, not the shared .minecraft folder
