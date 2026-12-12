# V1.2 Colorful Musical Escape

Candy Pop is the default. See UPDATE-V1.2.md for the current change list and upload steps. Historical instructions below may describe earlier features.

## Version 1.2.0 - Musical Escape

Marimba audio, independent sound and vibration switches, preview, and eight-move combos. Both workflows use the runner preinstalled SDK instead of the obsolete setup-android v3 action. Default version code 2, version name 1.2.0. See UPDATE-V1.2.md for upgrade steps. Android compilation and audio playback are not yet verified.

# Arrow Escape — GitHub build guide (Windows, no Android Studio)

## 1. Create a private repository
1. Extract this ZIP. Open the extracted ArrowEscape folder (the one containing settings.gradle.kts).
2. Sign in at https://github.com/new. Create a private repository named ArrowEscape. Do not add a README, license or .gitignore yet.
3. Install Git for Windows from https://git-scm.com/download/win if using the recommended upload method. Android Studio is not needed.
4. Open PowerShell in the extracted ArrowEscape folder and run the following, replacing YOUR_USERNAME:

```powershell
 git init -b main
 git add .
 git commit -m "Initial Arrow Escape V1.0"
 git remote add origin https://github.com/YOUR_USERNAME/ArrowEscape.git
 git push -u origin main
```

If Git requests identity, configure `git config --global user.name "Your Name"` and `git config --global user.email "your-email"`, then retry the commit. Sign in through Git Credential Manager when prompted. Alternatively use GitHub Desktop (https://desktop.github.com/) to add the extracted local folder and publish privately. If using browser upload, upload the contents, not the ZIP or enclosing ArrowEscape folder, and verify the hidden .github/workflows directory is present. Never upload a signing key or passwords.

## 2. Get a test APK (no credentials needed)
- The push to main triggers **Build debug APK** automatically. Or go to Actions > Build debug APK > Run workflow > main > Run workflow.
- If Actions is disabled, enable it in the repository's Settings > Actions > General. Ensure official actions and Gradle/Android setup actions are allowed.
- Open the run and inspect the steps. A green result means the engine tests, full generator stress test, Android lint, debug compilation and APK signature verification passed.
- Under Artifacts, download `ArrowEscape-debug-APK`, extract its ZIP, and transfer `app-debug.apk` to your Android phone. Allow installation from the particular trusted file manager when prompted. Turn that permission off afterward.
- The debug build uses test ad IDs. It is not a Play Store release. Fresh GitHub runners may use different debug certificates, so uninstalling a previous debug build may be required (local progress is lost).
- If a build fails, open the first failing step, download logs and `debug-test-reports` if present, and share the error text with the developer. Do not share signing secrets.

## 3. Set up signed release builds
You need a private upload key. If you already registered this package with Play Console, use its existing upload key rather than creating another. For a new app, install JDK 17 (https://adoptium.net/) on a trusted computer to create a key once; this is not needed for debug builds. Run PowerShell in a PRIVATE folder OUTSIDE your Git repository:

```powershell
keytool -genkeypair -v -keystore arrow-upload.jks -storetype JKS -alias arrowupload -keyalg RSA -keysize 2048 -validity 10000
```

Enter strong passwords when prompted. Back up the keystore and passwords securely in separate protected storage. Do not use the Google Play app-signing key in CI; use your upload key. The base64 value is a reversible representation of the key, not encryption.

Copy the base64 value directly to the clipboard:

```powershell
[Convert]::ToBase64String([IO.File]::ReadAllBytes((Resolve-Path .\arrow-upload.jks).Path)) | Set-Clipboard
```

In GitHub go to Settings > Environments > New environment, name it `production`. Restrict deployment branches to main and enable required reviewers if your plan supports it. Under Environment secrets add:

| Name | Value |
|---|---|
| ANDROID_KEYSTORE_BASE64 | Paste the clipboard value |
| ANDROID_KEYSTORE_PASSWORD | Keystore password |
| ANDROID_KEY_ALIAS | arrowupload (or your actual alias) |
| ANDROID_KEY_PASSWORD | Key password |

Clear your clipboard after pasting (`Set-Clipboard -Value ''`). If environment secrets are unavailable, repository Actions secrets can be used, but environment protection is preferable. Review changes to workflows before running releases; anyone who can modify trusted release code may be able to misuse secrets.

## 4. Add AdMob IDs
Create the app and ad units at https://admob.google.com/. In the production environment's Variables section (or Settings > Secrets and variables > Actions > Variables), add these non-secret identifiers:

| Variable | Value format |
|---|---|
| ADMOB_APP_ID | ca-app-pub-...~... |
| INTERSTITIAL_ID | ca-app-pub-.../... |
| REWARDED_ID | ca-app-pub-.../... |

The signed commercial workflow intentionally rejects missing or Google sample ad IDs. Never click your own live ads; use AdMob test-device configuration when testing release builds. Complete privacy consent setup and app-ads.txt verification before enabling public monetization.

## 5. Generate signed APK and AAB
Go to Actions > Build signed release APK and AAB > Run workflow. Choose main, version code 1 (only if never uploaded), version name 1.0.0. Increase version code for every subsequent Play upload. This workflow is manual by design so normal commits do not expose signing credentials. Approve the environment if requested.

Download `ArrowEscape-signed-release` from Artifacts after a green run. It contains ArrowEscape-release.apk, ArrowEscape-release.aab and SHA256SUMS.txt. A separate reports artifact contains available test/lint reports and release R8 mapping. Keep the mapping for diagnosing crashes.

The APK is for direct installation; the AAB is for Play Console. Apps installed from Play may be signed with a different app-signing key and cannot necessarily be updated by the upload-key-signed APK. Do not uninstall a production app unless you accept losing local data.

## 6. Upload to Google Play
Create the Puzzle game in Play Console, enroll in Play App Signing, upload the AAB to internal testing, configure the premium_upgrade one-time product, test ads/billing and gameplay, complete app content declarations, publish an accurate privacy policy and use actual screenshots. Complete any account-specific closed testing requirement before production. See docs/RELEASE.md for the broader checklist. A signed build is not evidence of production readiness.

## What was actually verified here
The standalone Kotlin engine was compiled and its verification harness executed successfully. See docs/engine-test-results.txt. YAML was parsed locally. Android SDK, Gradle and an emulator are not available in the preparation environment, so the GitHub workflows have not been executed and Android compilation, lint, APK/AAB signing, device testing and live monetization remain unverified. The first GitHub run may reveal further errors. Existing feature gaps from README.md remain. GitHub Actions quotas and environment protection features depend on your account/plan.
