# Timekeeper

See what time it is in **CET, PT, UTC** and friends at a glance, without doing math, and check how accurate your phone's clock really is.

An Android app in Jetpack Compose. Mint on black by default, with Material You and custom colors.

> **Status: early development.** Timezones (with a zone picker and a day/night map), Calibrate and About work. The Timemaster view is still to come.

## Features

**Timezones**
- A pinned UTC card, plus one block per timezone code (CET/CEST, ACST/ACDT, PST/PDT...)
- The active half (standard or daylight) is highlighted, with the date of the next switch
- Both offsets shown (UTC+1 / UTC+2), and a small **+** or **−** when the zone's date differs from UTC's
- Cities in each zone scroll by underneath
- **+** opens a searchable picker (code, city or UTC offset); long-press a zone to move or remove it
- A world map with the night side shaded, following the corrected time
- Works offline, using the timezone rules built into Android
- The clocks follow the corrected time from Calibrate

**Calibrate**
- Measures your phone's clock against an NTP server (PTB, Germany's national time institute, by default)
- Big clock with milliseconds, the offset (positive means the phone is ahead) and the estimated error
- Tap the server name to pick another one or type your own; tap the numbers to choose how often to measure
- Polite by design: never more than one request per server every 15 s, measures only while the app is open, and backs off after errors or when a server says to slow down

**About and appearance**
- **Mint** (the default look), **Material You** (follows your wallpaper, Android 12+) or **Custom**
- Custom lets you pick a primary color (cards, pills) and a secondary color (text, icons) with hue / saturation / brightness bars or a hex code, and warns when a color is hard to read
- Optional pure black background
- Credits and links

**Later**
- **Timemaster** view: many NTP servers at once, with graphs

## Install

There is no need for Android Studio. Every push runs a GitHub Actions workflow that builds a signed release APK:

1. Open the **Actions** tab and pick the latest run.
2. Download **Timekeeper-apk** from Artifacts (the run summary shows its SHA-256 and the signing fingerprint).
3. Install it on your phone (Android may ask to allow installs from your browser or file manager).

If you fork this repo, add your own signing key as repository secrets (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`). Without them the build falls back to the debug key, and updates won't install over builds signed with another key.

To build locally you need JDK 17 and Gradle 9.6 or newer, then run `gradle assembleRelease`.

## Tech

Kotlin, Jetpack Compose with Material 3, Android Gradle Plugin 9.5, minSdk 26. Timekeeper includes its own small SNTP client; there are no other runtime dependencies besides AndroidX.

## Credits

- Time reference: [PTB](https://www.ptb.de) time servers.
- Icons: [Material Icons](https://fonts.google.com/icons) by Google, Apache 2.0.
- Day/night map: inspired by [world-daylight-map](https://github.com/pauljnoble/world-daylight-map) by Paul Noble (MIT), whose land outlines (Natural Earth) it uses. The license notice is in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

## A note on how it's made

Timekeeper is vibe-coded: designed by hand (the mockups and the icon are made on a phone!) and written together with [Claude](https://claude.ai). Expect rough edges.

## License

MIT
