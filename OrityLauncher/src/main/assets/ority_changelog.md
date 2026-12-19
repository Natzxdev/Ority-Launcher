# Ority Launcher 1.2.0

### New
- Experimental Mode (Settings > Game): "Turbo Performance & Fast Loading (Beta)". When on, the launcher trusts its cached classpath, skips the game file check once a version has been verified, caches the mods folder scan, pre-warms the selected version in the background, applies turbo JVM flags (G1GC, short GC pauses, compressed oops, pre-touch only when the device has enough RAM), Mesa tweaks (glthread, mailbox present mode) and big-core affinity, raises the game thread priority and silently removes old shader cache and log files (never saves or mods). Off by default, off = standard behavior
- If the game exits with an error while Experimental Mode is on, the crash screen offers "Turn off Experimental Mode and try again"
- New thin-line icon pack and a more compact Settings bar (only the open category shows its name)
- Settings reordered by how often they are used: Game, Renderer, Control, Gamepad, Control Manager, Java Manager, Launcher, About. Settings now opens on Game
- New icons in the side rail, Download categories, Game Menu tabs and actions

### Fixed
- Crash tips showed the text "${ctx.javaVersion}" instead of the Java version
- False "Download Server Error" on logs that merely contained "502" or "504"
- False "Multiple Recipe Mods" and Create/Flywheel tips caused by mod ids matching part of another id
- Crash screen could freeze while a big log was analysed (now done in the background)
- TouchController proxy stayed enabled after the mod was removed
- Possible crash when the device reports no EGL extensions

### Changed
- "-Xshare:auto" is now applied only by Experimental Mode (it is the JVM default anyway)
