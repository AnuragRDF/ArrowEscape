# Upgrade to Musical Escape 1.1.0

Version code 2; same package ID com.arrowescape.tapsolve. The existing Room database schema is unchanged. Sound and vibration default on and persist using existing key-value storage.

## Existing GitHub repository (browser)
1. Extract the update-only ZIP. Open its root containing app, .github, README.md, GITHUB-SETUP.md, UPDATE-V1.1.md, docs.
2. On your repository Code tab, choose Add file > Upload files. Drag the extracted app and docs folders and the three Markdown files into the upload area. Verify full paths, then commit directly to main. If the browser cannot replace files, use their individual Edit buttons or GitHub Desktop.
3. Important: upload the two workflow files separately if .github is skipped. Open .github/workflows/build-apk.yml in GitHub, click Edit, replace the entire content with the new local file, and commit. For build-release.yml, edit it if present or create it at .github/workflows/build-release.yml. Both are in the extracted update ZIP. Do not use the old v3 SDK setup.
4. Go to Actions, select Build debug APK, and open the latest run on main. If necessary use Run workflow. Download ArrowEscape-debug-APK from Artifacts when successful. Extract app-debug.apk.
5. Install for testing. GitHub debug signing keys may differ between runs; if Android refuses an update, uninstall the old debug app first (this deletes local progress) or use a consistent private signing key.

## Behavior
Successful arrows cycle C4 D4 E4 F4 G4 A4 B4 C5. Undo rewinds note position; restart resets it. Blocked taps play a distinct knock and reset the combo. Eight consecutive successful moves trigger a text celebration. Level completion plays an original arpeggio after the final note; perfect clears use a distinct melody. Settings include sound, vibration, and a scale preview. Audio is bundled locally. Android SoundPool is released with the ViewModel, and playback stops on activity stop.

## Verification and limits
Pure Kotlin engine: 1,000 campaign levels and 10,000 additional seeds passed. WAV sample frequencies were checked against the eight scale notes. Android SDK and Gradle are not available locally; Android compilation, runtime audio, haptics, and ads/billing remain unverified. The workflows rely on the preinstalled SDK path on GitHub ubuntu-latest, observed in the supplied build log. Existing V1.0 incomplete features are not addressed in this update. This is a development candidate, not a signed release.
