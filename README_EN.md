<p align="center">
  <img src="OrityLauncher/src/main/res/drawable/img_launcher.png" width="140" alt="Ority Launcher logo">
</p>

<h1 align="center">Ority Launcher</h1>

<p align="center">
  <a href="README.md"><img alt="Bahasa Indonesia" src="https://img.shields.io/badge/Bahasa-Indonesia-lightgrey"></a>
  <img alt="English" src="https://img.shields.io/badge/Language-English-blue">
</p>

<p align="center">
  A light and beautiful Minecraft: Java Edition launcher for Android: no blur, no heavy effects, with gradient themes, clean liquid glass, and a home screen you can arrange yourself.
</p>

<p align="center">
  <a href="LICENSE"><img alt="License: GPL-3.0" src="https://img.shields.io/badge/license-GPL--3.0-blue"></a>
  <img alt="Platform: Android 8.0+" src="https://img.shields.io/badge/platform-Android%208.0%2B-3DDC84">
  <img alt="Language: Kotlin" src="https://img.shields.io/badge/built%20with-Kotlin%20%2B%20Compose-7F52FF">
</p>

<p align="center">
  <a href="https://ority.site">Website</a> ·
  <a href="#features">Features</a> ·
  <a href="#installation">Installation</a> ·
  <a href="#documentation">Wiki</a> ·
  <a href="#build-from-source">Build</a> ·
  <a href="#-acknowledgements--credits">Credits</a>
</p>

> Ority Launcher is an unofficial community project. It is not affiliated with and is not endorsed by Mojang or Microsoft.
> Minecraft is a trademark of Mojang AB. To play online, you must own a copy of Minecraft: Java Edition.

## Highlights

- **Light**: no blur at all, short and cheap animations, lazy lists, downscaled images, a cached game classpath, and minified release builds
- **Beautiful**: gradient themes, a clean liquid glass look, and a home screen you can arrange yourself
- **Free and open source**: GPL-3.0, no ads

## Features

Ority keeps all the features of its base launcher, then changes the look, the feel, and the layout.

### Look and layout

| | |
|---|---|
| **Side icon rail** | A slim rail on the left (Home, Download, Files, Recordings, Multiplayer, Settings). The active menu is marked with your gradient. |
| **Gradient themes** | Blue (default), Pink, Purple, Green, Yellow, or three colors of your choice. Primary buttons and the active menu follow the gradient. |
| **Gradient controls** | Switches, radio buttons, checkboxes, and choice chips fill with the gradient when active, and follow liquid glass mode when inactive. The dialog shown before recording uses the same look. |
| **Liquid glass mode** | Nearly clear cards with a thin white edge and **no blur**, so the wallpaper stays sharp. |
| **Clean home screen** | An account pill, a latest log button, and a large Launch panel over the wallpaper. The changelog is in About. |
| **Settings with top tabs** | Renderer, Game, Control, Launcher, and other categories are in a scrollable tab row above the content. |
| **Ority touches** | A ring loading animation in the theme color, a black splash screen, the Ority ring as the in-game menu button, and a built-in wallpaper. |
| **Two languages** | Indonesian and English. |

### Launcher features

- Install and manage game versions, mod loaders, mods, and modpacks
- Many renderer and Java runtime choices
- Full on-screen controls with an editor, plus gamepad support
- Screen recording
- Download resource packs from Modrinth straight from the in-game menu, without leaving the game or going back to the launcher, with search, filters and pages
- Built-in file manager
- Multiplayer helper
- Account support (Microsoft, offline, and others as in the base launcher)

### Smart features

#### Automatic renderer

**Settings > Renderer > Auto** is the default choice. This mode picks the best renderer for your phone and game version with
safe settings and minimal bugs. You can still pick another renderer yourself.

#### AI Crash Analyzer

When the game crashes, the analyzer shows the likely cause, how to fix it, and a confidence score, complete with one-tap actions:

- Install a missing mod or the correct mod version
- Disable a problematic mod (moved to `mods_backup`, never deleted)
- Open the Renderer, Game, or Java settings
- Turn off Experimental Mode, or restart the game

If one AI service is busy or out of quota, a backup is tried automatically. You can turn the analyzer off or use
your own API key in **Settings > Launcher**.

**Privacy:** to analyze a crash, a short summary of it (environment, error lines, the end of the log, and the mod list) is sent
to an AI provider through the Ority proxy, unless you use your own key. AI answers can be wrong.

#### AI Auto Custom JVM

**Settings > Game > AI Auto Custom JVM** has AI put together JVM arguments and a RAM size for your phone.

- Pick **Power saver**, **Balanced**, or **Performance**, then check the preview before applying it
- Applies to all versions that do not have their own JVM arguments
- The result is locked so it is not edited by accident; you can still remove it, edit manually, and then restore it
- One result every 90 hours; failed or rejected requests do not reduce the quota
- Only options from a safe list are accepted

**Privacy:** only device and game specifications are sent (such as RAM, CPU, GPU, Android, Java, Minecraft version, loader, and
renderer) along with an anonymous installation code. No accounts or file paths.

### Designed to stay light

- No blur effects anywhere
- Short and cheap animations
- Lazy lists and downscaled images
- Each version's game classpath is cached between launches and rebuilt automatically when something changes

## Gradient themes

Pick one in **Settings > Launcher**. Each theme uses three colors, from intense to soft.

| Theme | Colors |
|---|---|
| Blue (default) | `#00AEFF` `#4DDDEE` `#D8FFFF` |
| Pink | `#FF0044` `#EE5C8C` `#FFD0F0` |
| Purple | `#B000FF` `#DC5AE8` `#F6D8FF` |
| Green | `#00FF66` `#88F59A` `#D2FFE4` |
| Yellow | `#FFFC00` `#EFF788` `#FFFCD1` |
| Custom | Any 3 colors in `#RRGGBB` format |

## Home screen

- **Account pill** (top left): tap to switch or add an account.
- **Latest log** and **About (i)** (top right): the log of the selected version, and About with Overview, What's new, Libraries, and GPL-3.0.
- **Active instance** (bottom right): game version and loader, a gear icon for version settings, and a wide **Launch** button.
- The Ority wallpaper is set on first launch. You can change it at any time in **Settings > Launcher**.

## Installation

1. Open the [Releases](https://github.com/Natzxdev/Ority-Launcher/releases) page.
2. Download the APK that matches your phone (most modern phones use `arm64-v8a`).
3. Allow "Install unknown apps" for your browser or file manager, then open the APK.
4. Grant storage permission when asked, add an account, then install a game version from the **Download** menu.

Requirements: Android 8.0 (API 26) or newer. Large modpacks need more RAM and free space.
Download Ority only from this repository's Releases page.

## Support this project

Ority Launcher is free. If you like it, you can support its development:

- https://sociabuzz.com/natzxdev/tribe (open to anyone, including supporters from abroad)

## Documentation

- Website: https://ority.site
- WhatsApp channel: https://channel.ority.site
- Guides and FAQ: https://github.com/Natzxdev/Ority-Launcher/wiki

Found a bug? Open an [issue](https://github.com/Natzxdev/Ority-Launcher/issues).
This launcher does not accept contributors or pull requests, only bug reports through Issues. See [CONTRIBUTING.md](CONTRIBUTING.md).

## Project map

Main folder layout:

```
Ority-Launcher/
├── OrityLauncher/          The main app
│   ├── libs/               Prebuilt native libraries (.aar)
│   └── src/main/
│       ├── java/com/natzxdev/oritylauncher/
│       │   ├── ui/         Screens, dialogs and the in-game menu
│       │   ├── ority/      Ority's own features and look
│       │   ├── game/       Versions, mods, accounts, downloads and game launching
│       │   ├── bridge/     Link between Java/Kotlin and native code
│       │   ├── setting/    Launcher settings
│       │   ├── components/ Component and Java runtime installation
│       │   └── utils/      General helpers
│       ├── jni/            Native C/C++ code (JVM, input, graphics)
│       ├── assets/         Runtimes, default layouts and changelog
│       └── res/            Translated text, icons and themes
├── LayerController/        On-screen control buttons and their editor
├── ColorPicker/            Color picker
├── LWJGL/                  LWJGL adapted for Android
├── Terracotta/             Multiplayer through Terracotta
└── .github/workflows/      Automated builds
```

## Build from source

Requirements: Android Studio (latest), JDK 17, Android SDK 37, NDK 25.2.9519653.

```bash
git clone https://github.com/Natzxdev/Ority-Launcher.git
cd Ority-Launcher
./gradlew OrityLauncher:assembleDebug
```

The built APKs are in `OrityLauncher/build/outputs/apk/`.

### Project structure

| Path | Contents |
|---|---|
| `OrityLauncher/` | Main Android application |
| `OrityLauncher/src/main/java/com/natzxdev/oritylauncher/ority/` | Ority-specific code: themes, side rail, glass, home screen panels, gradient buttons, ring loader |
| `LWJGL/`, `LayerController/`, `ColorPicker/`, `Terracotta/` | Supporting modules |

Namespace and application id: `com.natzxdev.oritylauncher`.

### Microsoft login

Microsoft login is supported and works in official releases. If you build the launcher yourself, you need your own OAuth
client ID (other account types still work without it).

1. In the Microsoft Entra admin center, register an application for **personal Microsoft accounts** and enable
   **Allow public client flows**.
2. Request approval for the application from Mojang (the "Minecraft app ID review" form). Without it, login will fail at
   the Minecraft step.
3. Set the client ID as the GitHub Actions secret `OAUTH_CLIENT_ID`, or save it in a local file `.oauth_client_id.txt`
   (ignored by git) for local builds.

### Signing releases

Without signing secrets, release builds are signed with Android's default debug key. That is fine for testing, but not for
distribution. For real releases, set the following environment variables (or the matching GitHub Actions secrets) and
do not commit the keystore to git:

```
ORITY_KEYSTORE_FILE=/path/to/ority-release.jks
STORE_PASSWORD=...
KEY_ALIAS=...
KEY_PASSWORD=...
```

In GitHub Actions, the keystore is stored in the `KEYSTORE_BASE64` secret. Optional: `oauth_client_id` and `curseforge_api_key`
are stored in your local `~/.gradle/gradle.properties`, never in the repository.

## Security

- No keystore, password, or API key is stored in this repository
- App data backup is disabled so that saved account tokens do not end up in cloud backups
- The in-app update check only reads releases from this repository

Report security vulnerabilities privately, see [SECURITY.md](SECURITY.md).

## License

Ority Launcher is free software licensed under the **GNU General Public License v3.0 or later**.
See [LICENSE](LICENSE). If you distribute a modified build, you must publish its source
under the same license and keep the original copyright notices.

Third-party libraries and other licensed components are listed in [LIBRARY.md](LIBRARY.md).

## 💖 Acknowledgements & Credits

Huge thanks to the open source developers who make Ority Launcher possible:

- [**ZalithLauncher2Plus**](https://github.com/Star1xr/ZalithLauncher2Plus) — Created by **Star1xr** and contributors. The direct base of Ority Launcher. Licensed under **GNU GPL-3.0**.
- [**ZalithLauncher2**](https://github.com/ZalithLauncher/ZalithLauncher2) — Created by **MovTery** and contributors. The base of the architecture and runtime system. Licensed under **GNU GPL-3.0**.
- [**PojavLauncher**](https://github.com/PojavLauncherTeam/PojavLauncher) — Created by the **PojavLauncher Team**. The pioneering project for running Minecraft: Java Edition on Android. Licensed under **GNU LGPL-3.0**.
- [**Fold Craft Launcher**](https://github.com/FCL-Team/FoldCraftLauncher) — Created by the **FCL Team**. Licensed under **GNU GPL-3.0**.
- [**Hello Minecraft! Launcher**](https://github.com/HMCL-dev/HMCL) — Created by the **HMCL** team. Licensed under **GNU GPL-3.0**.
- [**Plain Craft Launcher 2**](https://github.com/Meloong-Git/PCL) — Has its own license, see its project page.
- [**MobileGlues**](https://github.com/MobileGL-Dev/MobileGlues-release) — Created by **MobileGL-Dev**. An OpenGL to OpenGL ES translator for modern Minecraft versions. Licensed under **GNU LGPL-2.1**.
- [**gl4es_extra_extra**](https://github.com/PojavLauncherTeam/gl4es_extra_extra) and [**NG-GL4ES**](https://github.com/BZLZHH/NG-GL4ES) — GL4ES derivatives by **Sebastien Chevalier (ptitSeb)**, **Ryan Hileman**, and **BZLZHH**. Licensed under **MIT**.
- [**Mesa**](https://mesa3d.org/) — Created by **The Mesa Authors**. A graphics library for the renderers. Licensed under **MIT**.
- [**LWJGL**](https://github.com/LWJGL/lwjgl3) — The Java game library used by Minecraft. Licensed under **BSD 3-Clause**.
- [**authlib-injector**](https://github.com/yushijinhun/authlib-injector) — Created by **yushijinhun** and contributors. For logging in to alternative authentication servers. Licensed under **AGPL-3.0**.
- [**Terracotta**](https://github.com/burningtnt/Terracotta) — Created by **Burning_TNT**. A multiplayer helper. Licensed under **AGPL-3.0**.
- [**Ely.by**](https://ely.by) — An alternative skin and authentication service.
- [**Modrinth**](https://modrinth.com) — A public API for searching and downloading mods and community content.

Ority Launcher is an unofficial project and is not affiliated with Zalith or PojavLauncher.

Full attribution and third-party licenses are in [NOTICE.md](NOTICE.md) and in **Settings > About** inside the app.

<h2 align="center">Developed and Maintained by Natzxdev</h2>
