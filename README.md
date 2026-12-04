# StreamTube Bridge (Material Design 3 / Material You)

A modern, lightweight Android link-routing bridge app that forwards YouTube links, deep links, intents, and shares directly to **StreamTube** (`org.smarttube.phone`).

StreamTube is the phone port of SmartTube:  
https://github.com/shreyas-bangera/streamtube

---

## Features

### 1. Material You / Material Design 3 Architecture
- **Strict Material 3 UI**: Clean, minimal, uncluttered design utilizing Material 3 tonal surface hierarchy, rounded cards (`MaterialCardView`), dynamic color extraction (`DynamicColors.applyToActivitiesIfAvailable`), and standard Material 3 typography scale.
- **Automatic System-Synced Theme**: Operates strictly in automatic system-synced Light/Dark mode (`AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM` / `Theme.Material3.DayNight.NoActionBar`). All manual theme toggles/selectors have been removed for a clean, zero-configuration experience.
- **Display Cutout & Edge-to-Edge Support**: Implements `enableEdgeToEdge()`, `WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES` (and `ALWAYS` on supported API levels), and `WindowInsetsCompat` (`systemBars()` + `displayCutout()`) padding. Elements cleanly handle status bars, gesture bars, hole-punch cameras, and display cutouts without overlapping.

### 2. System-Level YouTube Intent & Activity Compatibility
- **Application ID**: `com.banks.android.youtube`
- **Official Activity Aliases**: Exposes standard official YouTube entry-point aliases in `AndroidManifest.xml` targeting the bridge's main and router activities:
  - `com.google.android.youtube.HomeActivity`
  - `com.google.android.youtube.UrlActivity`
  - `com.google.android.youtube.app.honeycomb.Shell$HomeActivity`
  - `com.google.android.youtube.app.honeycomb.Shell$UrlActivity`
  - `com.google.android.youtube.ManageNetworkUsageActivity`
  - `com.google.android.youtube.WatchActivity`
- **Comprehensive Intent Interception**: Registers intent filters with `android:autoVerify="true"` across:
  - **YouTube Domains**: `youtube.com`, `www.youtube.com`, `m.youtube.com`, `youtu.be`, `music.youtube.com`, `gaming.youtube.com`, `kids.youtube.com` (over `http` and `https`)
  - **Custom Schemes**: `vnd.youtube`, `vnd.youtube.launch`, `youtube`
  - **System Actions**: `ACTION_VIEW`, `ACTION_MAIN` (`CATEGORY_LAUNCHER`), `ACTION_SEND` (`text/plain`), `MediaStore.INTENT_ACTION_MEDIA_PLAY_FROM_SEARCH`, and Samsung/Android custom watch actions (`com.google.android.youtube.action.watch`).

### 3. Target App Resolution
The bridge looks for installed apps in this order:
1. **StreamTube** – `org.smarttube.phone` (primary target)
2. SmartTube variants (`org.smarttube.beta`, `org.smarttube.stable`, etc.) as fallback
3. Any package containing "streamtube" or "smarttube"

---

## Important Platform Limitation Note

> **Android Package Manager Limitation**: On non-rooted Android systems, third-party applications assigned a custom package ID (e.g., `com.banks.android.youtube`) cannot alter the result of `PackageManager.getPackageInfo("com.google.android.youtube")` when external components perform an explicit, hardcoded package name query for `com.google.android.youtube`.
> 
> However, by registering all official activity aliases, deep link schemes, domain intent filters with auto-verify, and media play intents, StreamTube Bridge maximizes system routing recognition across Samsung Daily Brief / Now Brief, Smart Select, Bixby, Google Assistant, and system-level link resolvers.

---

## Build & CI Verification

This repository includes automated CI workflows via GitHub Actions (`.github/workflows/build-apk.yml`) that compile and verify the Android application package on every push and pull request.

To build locally:
```bash
./gradlew assembleDebug
```
