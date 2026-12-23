# Shiero — Interactive ASCII Live Wallpaper

A lightweight, zero-dependency Android live wallpaper featuring an animated ASCII cat whose eyes follow your touch, phone tilt, and bouncing yarn balls.

```text
        /\                        /\
       /  \                      /  \
      / /\ \                    / /\ \
     / /::\ \    _..----.._    / /::\ \
    | |::::\ `--'  \\||//  '--` /::::| |
    | |:::::\     \\\||///     /:::::| |
   /   \:::::`-..__\\||//__..-':::::/   \
  /  ~~ `-.          ||          .-' ~~  \
 |  ~~    .-----.          .-----.    ~~  |
 |       |  ▓█▓  |        |  ▓█▓  |       |
 |  ~~    '-----'    /\    '-----'    ~~  |
  \  ~~~            \  /            ~~~  /
---\  ~~             \/             ~~  /---
```

## Features
- **Interactive Eyes & Play:** Follows your touch, phone tilt, and launcher page swipes. Tap to pet for purr hearts, or double-tap empty space to toss a bouncing yarn ball he'll bat away.
- **Dedicated Lock Screen Modes:** Choose **Curled-Up Loaf** (sleeping with `z Z z`, peeks one eye on tap), **Bottom Peeker** (peeks from the bottom edge to leave clock/notifications clean), or **Night Guard**, with an optional `#000000` AMOLED dimmer and custom lock note.
- **Make It Your Cat:** Customize the cat's name, coat pattern (*Tabby*, *Void*, *Tuxedo*, *Calico*), ASCII accessories (*Headphones*, *Glasses*, *Beanie*, *Crown*, *Wizard Hat*), color swatches or custom hex, ambient FX (*Time-of-Day Sky*, *Stars*, *Snow*, *Rain*, *Sakura*, *Matrix*, *Fireflies*, *Minimal*), size, and vertical position.
- **Battery-Aware & Lean:** Drowsy yawns below 15% battery, subtle `⚡` sparks while charging, configurable `15 / 30 / 60` FPS cap, and automatic pause when the screen is off or another app is open. No root and no internet permission required.

## Install on Android
1. Download `ShieroLiveWallpaper.apk` from the latest [**Releases**](../../releases) page.
2. Tap the APK to install (allow *Install unknown apps* if prompted).
3. Open **Shiero Wallpaper**, customize your **Home** and **Lock Screen** tabs, and tap **Set as Live Wallpaper** → **Home screen and lock screen**.

<details>
<summary>For developers: building & signing</summary>

GitHub Actions builds the APK automatically on push and publishes a GitHub Release on `v*` tags. To sign releases with your own persistent keystore, add `KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, and `KEY_PASSWORD` under **Settings → Secrets and variables → Actions**.

</details>

## License
[MIT](LICENSE)
