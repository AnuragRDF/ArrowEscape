# Version 1.2 — Colorful Musical Escape
Version code 3; version name 1.2.0. Package ID unchanged.

Candy Pop default on new installs and first upgrade. Previous theme purchases migrate to equivalent palettes; coins, progress and sound preferences are retained. Subsequent theme selections persist. Free: Candy Pop, Rainbow Melody, Ocean Splash, Midnight Dark. Paid with coins: Tropical 300, Sunset 500, Neon 750. Daily gift: 25 coins per UTC date, device clock based. Optional rewarded video in theme shop grants 30 coins. Animated floating arrows, logo entrance, gradient play button, music decorations, completion confetti, menu Marimba and animation toggle. Theme colors apply to board and menus. All V1.1 audio files retained.

## GitHub update
Use the update ZIP if the repository has V1.0 or V1.1. Extract it and drag the app, game-engine, docs folders and Markdown files into the repository root upload page, preserving paths. Commit. Manually replace .github/workflows/build-apk.yml and build-release.yml with the included files (create the latter if missing). The workflow uses the preinstalled Android SDK instead of setup-android@v3. Open Actions and select the newest Build debug APK run. Download ArrowEscape-debug-APK artifact and extract app-debug.apk. Release workflow requires existing signing and AdMob configuration; version code must exceed previous Play uploads.

## Verification
Standalone Kotlin engine and theme rule tests passed; see docs/engine-test-results.txt. Android SDK/Gradle/emulator unavailable locally; Android compilation, animations, device persistence, audio, billing and ads not verified. Earlier V1.0 omissions remain. Daily rewards use local time and are not tamper-proof. No new server. Visual theme design is implemented in Compose, not a device screenshot. If updating a previous debug APK, signature must match; otherwise uninstalling can erase progress.
