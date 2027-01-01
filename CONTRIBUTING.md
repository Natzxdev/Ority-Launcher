# Reporting Bugs in Ority Launcher

Ority Launcher is developed and controlled by its owner, **Natzxdev**. It does **not accept contributors or pull requests**.

The only thing accepted from others is a **bug report** through [GitHub Issues](https://github.com/Natzxdev/Ority-Launcher/issues/new/choose).

## What to Include

- What went wrong, and what you expected to happen
- Steps to reproduce it
- Device model and Android version
- Launcher version and game version
- The game log (`latestlog`) or crash log, and screenshots if they help

## License

Ority Launcher is an **unofficial fork** of [ZalithLauncher2Plus](https://github.com/Star1xr/ZalithLauncher2Plus), which is based on [Zalith Launcher 2](https://github.com/ZalithLauncher/ZalithLauncher2). It is licensed under **[GPL-3.0](LICENSE)**.

## Licensed Components

This applies to every change, whether written by a person or an AI assistant. When something with its own
license is added, replaced or removed (library, native `.so`, `.jar`, `.aar`, runtime, font, image, icon,
logo, sound, shader, copied code), do all of this in the same change:

1. Update the app list **Settings > About > Libraries**:
   `OrityLauncher/src/main/java/com/natzxdev/oritylauncher/library/_Libraries.kt` (alphabetical), with its
   license text in `OrityLauncher/src/main/res/raw/`.
2. Update [LIBRARY.md](LIBRARY.md) so it matches the app list.
3. Verify the license and copyright holder from the project or its published metadata. Never guess: if it
   cannot be confirmed, list it under "Shipped, license not verified yet" in LIBRARY.md and tell the owner.
4. Keep existing copyright headers and notices.
