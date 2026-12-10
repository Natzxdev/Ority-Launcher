# Security policy

## Reporting a vulnerability

Please do **not** open a public issue for security problems. Use GitHub's private
"Report a vulnerability" feature on this repository (Security tab) or contact NatzxDev privately.

## What this repository does to be safe to publish

- No keystore, signing password, OAuth client id or API key is committed. Release signing uses
  environment variables / CI secrets only (`ORITY_KEYSTORE_FILE`, `STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`).
- `*.jks`, `*.keystore` and `.env` are in `.gitignore`.
- Android auto-backup is disabled so saved account tokens are not copied to cloud backups.
- The in-app update check only reads releases of `Natzxdev/Ority-Launcher`. Android additionally
  refuses to install an update that is signed with a different key.

## Known trade-offs

- Cleartext (http) traffic is still permitted because custom authentication servers, mirrors and LAN play
  need it. Prefer https servers.
- Releases built without the official key are signed with the public Android debug key. Only install APKs
  from this repository's Releases page and compare the SHA-256 shown in the release notes.

## Distribution

Only trust downloads from https://github.com/Natzxdev/Ority-Launcher/releases and https://ority.site.
