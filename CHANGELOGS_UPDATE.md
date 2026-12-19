# Ority Launcher 1.2.1

### New
- Your skin now stands on the home screen as an animated 3D doll, right above the active instance, with a transparent background (no card)

### Fixed
- Experimental Mode crashed the game on many devices. It no longer forces the C1-only compiler, disabled bytecode verification, G1 tuning, heap pre-touch, a fixed OpenGL version or a fixed present mode. It now keeps the safe parts: cached game file check, mods folder cache, background pre-warm, thread priority and big-core affinity
- The Settings icon in the side rail looked like a sun, it is now a gear
- Settings tabs show their name again (1.2.0 hid the name until a tab was tapped), and the Game tab icon is a rocket instead of a star
- Side menu labels on the home screen were cut off ("Pengat..."), the menu is wider and long names end with "..."
- Page changes felt laggy or stuck for a moment. The old page now fades out and the new one fades in right after (same fade, same total time), the size animation was removed, and the home skin doll loads after the page has appeared
