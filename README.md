# Timekeeper

See what time it is in **CET, PT, UTC** and friends at a glance, without doing math, and check how accurate your phone's clock really is.

An Android app in Jetpack Compose. Mint-on-black by default, with Material You and custom colors planned.

> **Status: early development.** Only the Timezones tab exists so far.

## Features

**Timezones** (in progress)
- A pinned UTC card, plus one block per timezone code (CET/CEST, ACST/ACDT, PST/PDT...)
- The active half (standard or daylight) is highlighted, with the date of the next switch
- Both offsets shown (UTC+1 / UTC+2), and a small **+** or **−** when the zone's date differs from UTC's
- Cities in each zone scroll by underneath
- Works fully offline, using the timezone rules built into Android

**Calibrate** (planned)
- Measures your phone's clock against NTP servers (starting with PTB, Germany's national time institute)
- Shows the corrected time, the offset (positive means the phone is ahead) and the estimated error
- Choose the server and how often to measure, with a polite 15 s minimum

**Later**
- Day/night world map in your theme colors
- Theming: Material You, custom hex color, pure-black option
- **Timemaster** view: many NTP servers at once, with graphs

## Build

There is no need for Android Studio. Every push runs a GitHub Actions workflow that builds a debug APK:

1. Open the **Actions** tab and pick the latest run.
2. Download **Timekeeper-debug-apk** from Artifacts (the run summary shows its SHA-256).
3. Install it on your phone (Android may ask to allow installs from your browser or file manager).

To build locally you need JDK 17 and Gradle 9.6 or newer, then run `gradle assembleDebug`.

## Tech

Kotlin, Jetpack Compose with Material 3, Android Gradle Plugin 9.5, minSdk 26.

## Credits

- Day/night map idea and shadow calculation: [world-daylight-map](https://github.com/pauljnoble/world-daylight-map) by Paul Noble, MIT license (planned; its license notice will be kept in the repo and on the About screen).
- Time reference: [PTB](https://www.ptb.de) time servers.

## A note on how it's made

Timekeeper is vibe-coded: designed by hand (the mockups are made on a phone!) and written together with [Claude](https://claude.ai). Expect rough edges.

## License

MIT
