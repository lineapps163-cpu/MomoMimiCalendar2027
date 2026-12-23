# Momo & Mimi Calendar 2027

Android calendar and local reminder app built with Kotlin and Jetpack Compose.

## Website downloads
The GitHub Pages site is published from the `/docs` folder:
- Download page: https://lineapps163-cpu.github.io/MomoMimiCalendar2027/
- Privacy policy: https://lineapps163-cpu.github.io/MomoMimiCalendar2027/privacy-policy.html

The Download APK link points to the latest GitHub Release asset. A signed release is published only after the release workflow succeeds.

## Release signing setup (required once)
Create a private Android release keystore and store it safely outside this repository. Never commit the keystore or passwords.

Add these repository Actions secrets:
- `ANDROID_KEYSTORE_BASE64`: base64-encoded keystore file
- `ANDROID_KEY_ALIAS`: key alias
- `ANDROID_KEYSTORE_PASSWORD`: keystore password
- `ANDROID_KEY_PASSWORD`: key password

Keep at least two secure offline backups of the keystore and credentials. Losing the signing key can prevent existing direct-download users from installing future updates over the current app.

Run the **Signed Android release** workflow with a version tag such as `v0.2.0`, or push that tag. The workflow builds and verifies a signed APK, builds an AAB, creates a SHA-256 checksum, and attaches the files to a GitHub Release.

## Build locally
Use JDK 17 and Android SDK platform 35:
```sh
gradle :app:assembleDebug
```

## Important test checklist
Before public distribution, test on real Android devices:
- Save, edit, and clear notes; force-close and reopen the app.
- Schedule a reminder for a future time and confirm delivery.
- Deny and grant notification permission on Android 13+.
- Check notification behavior with battery optimization and Do Not Disturb settings.
- Confirm notes survive app updates signed with the same key.
- Check offline operation, all three languages, and different screen sizes.

Automated CI build/signature verification is not a substitute for physical-device testing.

## Current version
0.2.0 (release preparation)
