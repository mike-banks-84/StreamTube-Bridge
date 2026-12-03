# StreamTube Bridge (Material 3 / Material You)

Lightweight Android link-routing bridge using package ID `com.google.android.youtube` to forward YouTube links and shares directly to **StreamTube Beta**.

## Features
- **Material 3 Dynamic Color (`DynamicColors.applyToActivitiesIfAvailable`)**: Pulls your live wallpaper palette automatically on Android 12+.
- **Light / Dark / System Mode**: Instant day/night switching via `Theme.Material3.DayNight.NoActionBar` and edge-to-edge layout.
- **Material You Themed Adaptive Icon**: Includes `<monochrome>` vector layer in `mipmap-anydpi-v26` so the launcher icon tints with your wallpaper when *Themed icons* is enabled.
- **Headless Link & Share Interceptor (`BridgeActivity`)**: Catches `VIEW` and `SEND` intents with zero UI flash and hands off straight to StreamTube.
- **GitHub Actions Auto-Build**: Push to `main` (or trigger **Run workflow** in the Actions tab) to download the compiled debug APK artifact.

## Pre-Install Note
If stock YouTube is still registered on your user profile, uninstall it for `user 0` first so Android allows installing an APK with `com.google.android.youtube`:
```bash
pm uninstall -k --user 0 com.google.android.youtube
```
