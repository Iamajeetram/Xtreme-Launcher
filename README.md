# Xtreme Launcher (3-in-1 Hybrid Android Launcher)

A superfast, lag-free Android Home Launcher built in **Kotlin + Jetpack Compose** that combines the best of **Niagara**, **Nova**, and **Lawnchair** in one lightweight engine.

## Features Included
- **3-in-1 Instant Mode Switcher:**
  - **Niagara Focus Mode:** One-handed vertical favorites list + interactive right-edge A–Z wave alphabet scroller with haptic feedback.
  - **Nova Custom Mode:** Customizable 4/5/6-column home grid, frosted glass dock, custom gestures (swipe up for drawer, swipe down / double-tap for search, long-press for Studio Settings).
  - **Lawnchair Pixel Mode:** Material You dynamic wallpaper colors, clean At a Glance header, bottom Pixel search pill.
- **Zero-Lag Core Engine:**
  - Async `PackageManager` loading via Coroutines + live `BroadcastReceiver` for installs/uninstalls.
  - Memory-bounded `LruCache` (`IconCache.kt`) decoding icons off the main thread for smooth 60/120Hz scrolling.
- **Premium Icons & Third-Party Icon Packs:**
  - Adaptive icon shapes (Squircle, Circle, Rounded, Teardrop).
  - Icon themes (Original, Material Monochrome, Glass Badge) + `appfilter.xml` parser for Play Store icon packs.
- **Built-in Premium Widgets + Real Android `AppWidgetHost`:**
  - Built-in At a Glance, Glass Clock + live Battery/RAM/Storage pill, Quick Search Pill.
  - Full Android `AppWidgetHost` support to add widgets from any installed app.

## How to Build APK

### Option 1: GitHub Actions (No PC Needed)
1. Push this folder to a GitHub repository.
2. Open the **Actions** tab → **Build Xtreme Launcher APK** → **Run workflow**.
3. Download `XtremeLauncher-debug-apk` from the build artifacts and install on Android.

### Option 2: Android Studio
1. Open the `XtremeLauncher` folder in Android Studio (Ladybug or newer, JDK 17).
2. Let Gradle sync, then run **Build → Build Bundle(s) / APK(s) → Build APK(s)**.
