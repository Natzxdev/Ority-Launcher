# Building from Source

## Requirements

- Android Studio (recent)
- JDK 17
- Android SDK 37
- NDK 25.2.9519653

## Build

```bash
git clone https://github.com/Natzxdev/Ority-Launcher.git
cd Ority-Launcher
./gradlew OrityLauncher:assembleDebug
```

The APK is written to `OrityLauncher/build/outputs/apk/`.

## Project layout

| Path | What it is |
|---|---|
| `OrityLauncher/` | Main Android app |
| `OrityLauncher/src/main/java/com/natzxdev/oritylauncher/ority/` | Ority-specific code |
| `LWJGL/`, `LayerController/`, `ColorPicker/`, `Terracotta/` | Supporting modules |

Namespace and application id: `com.natzxdev.oritylauncher`.

## Microsoft login

Microsoft sign-in is supported and works in the official releases. If you build the launcher yourself, you need your own OAuth client ID (other account types work without it).

1. In the Microsoft Entra admin center, register an app for **personal Microsoft accounts** and enable **Allow public client flows**.
2. Request approval for the app from Mojang (the "Minecraft app ID review" form). Without it the sign-in fails at the Minecraft step.
3. Provide the client ID as the GitHub Actions secret `OAUTH_CLIENT_ID`, or put it in a local `.oauth_client_id.txt` file (ignored by git) for local builds.

## Signing a release

Without signing secrets, release builds are signed with the standard Android debug key. That is fine for testing, not for distribution. To sign a real release, set these environment variables and keep the keystore out of git:

```
ORITY_KEYSTORE_FILE=/path/to/ority-release.jks
STORE_PASSWORD=...
KEY_ALIAS=...
KEY_PASSWORD=...
```

On GitHub Actions the keystore is the secret `KEYSTORE_BASE64`, together with `STORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD`.

## License

GPL-3.0 or later. If you distribute a modified build, publish its source under the same license and keep the original copyright notices.
