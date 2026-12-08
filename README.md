# DORA-MENU

A personal, Android-native VIT Vellore upcoming-meal widget with a playful 4D-pocket / gadget-world interface.

**Scope:** menu only. The home-screen widget shows one item: the meal currently being served, or the next upcoming meal. It does not show a full-day or weekly menu, calories, reviews, or other dashboard features.

## What is included

- Native Android home-screen widget built with Jetpack Glance.
- Full-screen Jetpack Compose companion interface with a rotating portal backdrop and an original pocket-companion illustration.
- First-launch setup for hostel and mess type.
- Public MessIT menu JSON integration.
- Time-aware next-meal selection using VIT's published meal windows.
- Local cache for the last successfully fetched menu, so the widget can keep showing saved data offline.
- Manual refresh in the app and a periodic WorkManager refresh.
- Unit tests for the meal-window selection logic.

## VIT menu data

The public MessIT web client reads static JSON files from:

```text
https://messit.vinnovateit.com/menu-data/hostel-{hostel}-mess-{mess}.json
```

The mapping used by the public client is:

| Setting | Value |
|---|---:|
| Men's Hostel | `hostel=1` |
| Ladies' Hostel | `hostel=2` |
| Special Mess | `mess=1` |
| Veg Mess | `mess=2` |
| Non-Veg Mess | `mess=3` |

The JSON has a `menu` array of dated entries. Each date contains meal items with `type` values `1` (Breakfast), `2` (Lunch), `3` (Snacks), and `4` (Dinner). The app reads these published fields; it does not use a private endpoint, login, or screen scraping.

The schedule in this MVP follows the timings exposed by MessIT's public web client:

| Meal | Weekdays | Weekends |
|---|---|---|
| Breakfast | 7:00–9:00 AM | 7:30–9:30 AM |
| Lunch | 12:30–2:30 PM | 12:30–2:30 PM |
| Snacks | 4:30–6:15 PM | 4:30–6:15 PM |
| Dinner | 7:00–9:00 PM | 7:00–9:00 PM |

Times are evaluated in `Asia/Kolkata` because the menu is for VIT Vellore.

### Meal-selection rule

1. If a meal exists in the feed and the current time falls within its serving window, show it as **NOW SERVING**.
2. Otherwise, show the earliest future meal that exists in the feed as **UP NEXT**.
3. If no future entry is published, show a clear empty state. The app does not repeat an older meal or invent a prediction.

## Build and run

1. Install Android Studio with Android SDK Platform 37 and JDK 17.
2. Open this `dora-menu` folder in Android Studio.
3. Allow Gradle sync to download dependencies.
4. Run the `app` configuration on an Android phone or emulator.
5. On first launch, choose your hostel and mess type.
6. Long-press the Android home screen → Widgets → DORA-MENU → add the medium widget.

The project targets Android API 37 and has a minimum SDK of 26. It uses AGP 9.5.0, Gradle 9.6.0, Kotlin built into AGP, Compose BOM 2026.12.00, and Jetpack Glance 1.2.0.

## Refresh and offline behaviour

- Opening the app triggers a menu refresh.
- The Sync button forces another fetch.
- WorkManager attempts a background menu refresh every six hours when network access is available.
- The widget host re-renders periodically from the local cache; Android may defer background work during battery-saving modes.
- If the network is unavailable, the last saved menu remains available. The app labels it as cached/offline data.

## Privacy

The selected hostel/mess combination and the last downloaded public menu JSON are stored locally in app-private preferences. There is no account, analytics SDK, advertising SDK, or custom server in this MVP. The only network request is the public MessIT static menu file.

## Design and character art

The visual language uses Doraemon-style gadget-world motifs (4D pocket, portal/time-machine rings, bright blue and cyan panels, gold gadget accents). The bundled image is an original blue pocket-companion placeholder rather than official Doraemon artwork. Replace `app/src/main/res/drawable-nodpi/pocket_companion.png` with artwork you have permission to use if you want the recognisable Doraemon character in your private build.

Jetpack Glance home-screen widgets are system-rendered surfaces, so the widget itself stays light and mostly static. The richer animated portal experience lives in the app screen. This keeps the launcher widget readable and battery-conscious.

## Important note

DORA-MENU is an unofficial personal companion. It is not developed, operated, or endorsed by VIT, MessIT, or VinnovateIT. The menu content remains owned and maintained by its source publisher. The app displays only what the public feed publishes.

### Windows wrapper bootstrap

This source bundle includes the Gradle wrapper configuration but not the generated wrapper binary. On Windows, run this once from PowerShell:

```powershell
Set-ExecutionPolicy -Scope Process Bypass
.\scripts\bootstrap-gradle.ps1
.\gradlew.bat :app:assembleDebug
```

The bootstrap script downloads Gradle 9.6.0, generates the standard wrapper files in this project, and leaves them in place for later builds. Android Studio can then import the project using the wrapper.
