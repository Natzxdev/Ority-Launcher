<p align="center">
  <img src="OrityLauncher/src/main/res/drawable/img_launcher.png" width="140" alt="Ority Launcher logo">
</p>

<h1 align="center">Ority Launcher</h1>

<p align="center">
  A light and beautiful Minecraft: Java Edition launcher for Android: no blur, no heavy effects, plus gradient themes, clean liquid glass and a home screen you can make your own.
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
  <a href="#ority-server">Server</a> ·
  <a href="#documentation">Wiki</a> ·
  <a href="#building-from-source">Build</a> ·
  <a href="#credits">Credits</a>
</p>

> Ority Launcher is an unofficial community project. It is not affiliated with or endorsed by Mojang or Microsoft.
> Minecraft is a trademark of Mojang AB. You need your own copy of Minecraft: Java Edition for online play.

## Highlights

- **Light**: no blur anywhere, short and cheap animations, lazy lists, downscaled images, a cached game classpath and a minified release build
- **Beautiful**: gradient themes, a clean liquid glass look and a calm home screen where the wallpaper does the talking
- **Free and open source**: GPL-3.0, no ads

## Features

Ority keeps the full feature set of the launcher it is built on and changes how it looks, feels and is laid out.

### Look and layout

| | |
|---|---|
| **Icon side rail** | A slim rail on the left (Home, Download, Files, Recordings, Multiplayer, Settings). The active item is marked with your gradient. |
| **Gradient themes** | Blue (default), Pink, Purple, Green, Yellow, or three colors of your own. Main buttons and the active menu item follow the gradient. |
| **Liquid glass mode** | Almost clear cards with a thin white edge and **no blur**, so your wallpaper stays sharp. |
| **Clean home screen** | Your wallpaper stays in front: an account pill, the active instance in big type with one wide Launch button, and a Latest log chip. |
| **Settings as top tabs** | Renderer, Game, Control, Launcher and the other categories sit in a scrollable tab row above the content. |
| **Ority touches** | Ring loading animation tinted by your theme, black splash screen, the Ority ring as the in-game menu button, bundled default wallpaper. |
| **Bilingual** | Indonesian and English. |

### Launcher features

- Install and manage game versions, mod loaders, mods and modpacks
- Multiple renderers and Java runtimes
- On-screen controls with an editor, gamepad support
- Screen recordings
- Built-in file manager
- Multiplayer helper
- Account support (Microsoft, offline and more, as in the base launcher)

### Built to stay light

- No blur effects anywhere
- Short, cheap animations
- Lazy lists and downscaled images
- The game classpath of a version is cached between launches and rebuilt automatically when anything changes

## Gradient themes

Pick one in **Settings > Launcher**. Every theme uses three colors, strong to soft.

| Theme | Colors |
|---|---|
| Blue (default) | `#00AEFF` `#4DDDEE` `#D8FFFF` |
| Pink | `#FF0044` `#EE5C8C` `#FFD0F0` |
| Purple | `#B000FF` `#DC5AE8` `#F6D8FF` |
| Green | `#00FF66` `#88F59A` `#D2FFE4` |
| Yellow | `#FFFC00` `#EFF788` `#FFFCD1` |
| Custom | any 3 colors in `#RRGGBB` |

## Home screen

- **Account pill** (top left): your face and name. Tap it to switch account or open account management.
- **Latest log** and **About** (top right): the log chip opens the log of the selected game version, the info button opens the About page.
- **Active instance** (bottom right): the version name in big type, its game version and loader below, a gear for version settings and one wide **Launch** button. Long press the name for a quick version list.
- The Ority wallpaper is installed on first launch. Change it any time in **Settings > Launcher**.

The **About** page has a side menu: Summary, What's new (the changelog), Libraries and GPL-3.0.

## Installation

1. Open the [Releases](https://github.com/Natzxdev/Ority-Launcher/releases) page.
2. Download the APK that matches your phone (most modern phones use `arm64-v8a`).
3. Allow "Install unknown apps" for your browser or file manager, then open the APK.
4. Allow storage access when asked, add an account, then install a game version from **Download**.

Requirements: Android 8.0 (API 26) or newer. Large modpacks need more RAM and free storage.
Only download Ority from this repository's Releases page.

## Ority server

Play with the community on the Ority Minecraft server (Java and Bedrock).

- IP: `ority.xyz`
- Port: `19244`
- Website: https://web.ority.xyz

## Support the project

Ority Launcher is free. If you like it, you can support development:

- https://sociabuzz.com/natzxdev/give (works for everyone, including international supporters)

## Documentation

Website: https://ority.site

Guides and FAQ: https://github.com/Natzxdev/Ority-Launcher/wiki

Found a bug or have an idea? Open an [issue](https://github.com/Natzxdev/Ority-Launcher/issues).
See [CONTRIBUTING.md](CONTRIBUTING.md) before sending a pull request.

## Building from source

Requirements: Android Studio (recent), JDK 17, Android SDK 37, NDK 25.2.9519653.

```bash
git clone https://github.com/Natzxdev/Ority-Launcher.git
cd Ority-Launcher
./gradlew OrityLauncher:assembleDebug
```

The APK is written to `OrityLauncher/build/outputs/apk/`.

### Project layout

| Path | What it is |
|---|---|
| `OrityLauncher/` | Main Android app |
| `OrityLauncher/src/main/java/com/natzxdev/oritylauncher/ority/` | Ority-specific code: themes, side rail, glass, home panels, gradient button, ring loader |
| `LWJGL/`, `LayerController/`, `ColorPicker/`, `Terracotta/` | Supporting modules |

Namespace and application id: `com.natzxdev.oritylauncher`.

### Microsoft login

Microsoft sign-in needs an OAuth client ID. Builds made without one show a clear "not set up" message and the
other account types keep working.

1. In the Microsoft Entra admin center, register an app for **personal Microsoft accounts** and enable
   **Allow public client flows**.
2. Request approval for the app from Mojang (the "Minecraft app ID review" form), otherwise the sign-in fails at
   the Minecraft step.
3. Provide the client ID as the GitHub Actions secret `OAUTH_CLIENT_ID`, or put it in a local `.oauth_client_id.txt`
   file (ignored by git) for local builds.

### Signing a release

Without signing secrets, release builds are signed with the standard Android debug key. That is fine for testing but
not for distribution. To sign a real release, set these environment variables (or the matching GitHub Actions
secrets) and keep the keystore out of git:

```
ORITY_KEYSTORE_FILE=/path/to/ority-release.jks
STORE_PASSWORD=...
KEY_ALIAS=...
KEY_PASSWORD=...
```

On GitHub Actions the keystore is the secret `KEYSTORE_BASE64`. Optional: `oauth_client_id` and `curseforge_api_key`
go in your local `~/.gradle/gradle.properties`, never in the repository.

## Security

- No keystore, password or API key is stored in this repository
- App data backup is disabled so saved account tokens are not copied to cloud backups
- The in-app update check only reads releases from this repository

Report vulnerabilities privately, see [SECURITY.md](SECURITY.md).

## License

Ority Launcher is free software licensed under the **GNU General Public License v3.0 or later**.
See [LICENSE](LICENSE). If you distribute a modified build, you must publish its source under the same license and
keep the original copyright notices.

## Credits

Ority Launcher is based on [ZalithLauncher2Plus](https://github.com/Star1xr/ZalithLauncher2Plus),
which is based on [ZalithLauncher2](https://github.com/ZalithLauncher/ZalithLauncher2) and
[PojavLauncher](https://github.com/PojavLauncherTeam/PojavLauncher).

Ority Launcher is an unofficial project and is not affiliated with Zalith or PojavLauncher.

Thanks to the authors and contributors of those projects. Full attribution and third-party licenses are in
[NOTICE.md](NOTICE.md) and in **Settings > About** inside the app.
