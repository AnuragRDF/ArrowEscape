# Google Play release checklist

1. Verify current target API, billing SDK and policy requirements using https://support.google.com/googleplay/android-developer/ and https://developer.android.com/google/play/requirements/target-sdk. Recheck 16 KB native library compatibility.
2. Confirm package ID and title availability before first upload. Create app as Free / Game / Puzzle. Choose actual audience honestly; teen/adult intended, not an exemption if marketing targets children.
3. Configure AdMob app and ad units; use test ads for development. Configure UMP messages, developer site, app-ads.txt. Test consent granted/denied, offline, failure, reward completion and duplicate callbacks. Verify caps across process recreation before release.
4. Create premium_upgrade one-time product. Verify price, pending, cancel, restore, acknowledgement, refund/revocation using Play license testers. Client-only entitlement verification is susceptible to tampering.
5. Audit merged manifest, SDK data disclosures, actual network behavior and backup settings. Contains ads = Yes. App access = no login. Do not claim no data collected/shared because of AdMob. Complete IARC and Data safety with current SDK facts: https://developers.google.com/admob/android/privacy/play-data-disclosure . Host finalized privacy policy on public HTTPS URL.
6. Create 512x512 icon, 1024x500 feature graphic and real gameplay screenshots. No unimplemented claims in listing.
7. Generate signed AAB with private upload key; enable Play App Signing. Run lint, JUnit, instrumentation, offline, UI/accessibility and low-end device tests. Check Android Vitals and pre-launch report. Test 16 KB page-size emulator.
8. Upload internal track, then closed test if account requires it. Review exact account-specific production eligibility in Console. Submit production only after quality and policy gates pass.

## Source verification
No Android build or SDK calls were executed in authoring environment. See README for blockers. The release instructions are a workflow, not a claim that current policy has been independently verified in this build turn.
