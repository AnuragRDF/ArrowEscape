# V1.2 Colorful Musical Escape

Candy Pop is the default. See UPDATE-V1.2.md for the current change list and upload steps. Historical instructions below may describe earlier features.

## Version 1.2.0 - Musical Escape

Marimba audio, independent sound and vibration switches, preview, and eight-move combos. Both workflows use the runner preinstalled SDK instead of the obsolete setup-android v3 action. Default version code 2, version name 1.2.0. See UPDATE-V1.2.md for upgrade steps. Android compilation and audio playback are not yet verified.

# GitHub-ready edition

**Start here:** [GITHUB-SETUP.md](GITHUB-SETUP.md) for cloud APK/AAB builds without Android Studio. The debug workflow runs on main pushes and pull requests; the signed commercial release workflow is manual and requires production environment secrets and AdMob variables.

# Arrow Escape: Tap & Solve — 1.0 development source

Native Kotlin / Jetpack Compose Android project, package `com.arrowescape.tapsolve`, min API 26, target/compile API 36. This is a development candidate, NOT a verified production release. Pure Kotlin engine compiled and exercised successfully; Android sources and SDK integration have not been compiled or run in this environment.

## Windows / Android Studio setup
1. Extract the ZIP to a short path, e.g. C:\Android\ArrowEscape. Open the folder containing settings.gradle.kts in Android Studio.
2. Install Android SDK Platform 36, platform tools and emulator through SDK Manager. Set Gradle JDK to JDK 17 (or a compatible bundled JDK). Use Gradle 8.13. If the wrapper JAR/scripts are absent, install official Gradle 8.13 and run `gradle wrapper --gradle-version 8.13` from the project root. Do not use a random wrapper download.
3. Sync Gradle. Dependency downloads require internet. Resolve any SDK/version or source compatibility errors; these dependencies were not resolved in the build environment.
4. Create a Pixel emulator (API 36, Google Play system image). Select app and Run. Use a physical Android device as well before release.
5. On Windows run `gradlew.bat :game-engine:test :app:assembleDebug :app:lintDebug` after sync. Debug APK: app/build/outputs/apk/debug/app-debug.apk.
6. Generate signed bundle through Build > Generate Signed Bundle / APK > Android App Bundle. Use your own private upload key. Output is typically app/build/outputs/bundle/release/app-release.aab. Do not commit keys/passwords.

## Engine verification without Android
`kotlinc game-engine/src/main/kotlin/escape/Engine.kt game-engine/Verify.kt -include-runtime -d verify.jar`
`java -Xmx512m -jar verify.jar`
See docs/engine-test-results.txt for actual results. JUnit source is included, but Gradle/JUnit were not run here.

## Commercial configuration
Debug ad units are forced to Google test IDs. Release defaults also use test units until overridden. Never publish with test IDs or click your own live ads. Add ADMOB_APP_ID, INTERSTITIAL_ID, REWARDED_ID to your private Gradle user properties (not this repository); then rebuild. Create the non-consumable product `premium_upgrade` in Play Console. Set price there. Use internal testing and license testers. No purchase credentials or signing secrets are supplied. See docs/RELEASE.md.

## Implemented source scope
Pure Kotlin deterministic generator, curved grid arrows with head-ray collision, greedy solver, undo, hints, star scoring, 1000 indexed campaign levels generated on demand, basic Compose screens, five modes, theme palette selection, Room key/value persistence, first-clear/star improvement rewards, test-ad integrations with UMP, premium client integration.

## Known gaps / release blockers
- Android build, UI, database and SDK behavior are unverified. No APK/AAB produced. No emulator/SDK/Gradle available in authoring environment.
- Generator creates levels on demand, not bundled JSON assets. No hand-curated tutorial levels, independent collision implementation, difficulty calibration or 20x20 expert boards. Tested geometry uniqueness is exact, not rotation/reflection invariant. Generator version migration is not implemented.
- No animated arrow exits, zoom/pan, sound/haptics, full TalkBack canvas semantics, Hindi translation, adaptive icon, tablet-specific layouts, or performance measurements.
- Daily mode uses UTC seed but lacks calendar/streak/replay history. Endless mode creates a new seed per start; cannot restore a prior endless session. Challenge recovery is basic. Relax uses campaign puzzles separately. No detailed timer, achievement catalog, premium-exclusive themes, or reset UI. Six palette rotations, three achievement indicators only.
- Room persists a single key/value table, not the proposed normalized schema. Writes are queued asynchronously; abrupt process death before a queued write commits can lose recent progress. No migration tests. No cloud backup.
- Interstitial caps are in-memory per Activity and can reset on recreation; repeated visits to completion can reuse eligibility. Reward flow is client-only and not durable across process death. Rewarded loading retry/backoff and consent lifecycle need further validation. Billing reconnect and secure purchase validation not complete. No analytics integration.
- Store graphics, actual screenshots, production privacy policy URL, support details, app-ads.txt publisher line, and legal declarations remain to be finalized. No guarantee of Play approval.

Do not publish this candidate until these blockers are addressed and the release checklist passes.
