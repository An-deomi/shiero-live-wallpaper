# Shiero ASCII Live Wallpaper

A lean, zero-dependency Android live wallpaper featuring an interactive ASCII companion that tracks your finger, responds to phone tilt, plays with toys, and curls up to sleep on your lock screen.

```text
        /\                        /\
       /  \                      /  \
     / /::\ \    _..----.._    / /::\ \
    |  ~~    .-----.          .-----.    ~~  |
    |       |  ▓▓▓  |        |  ▓▓▓  |       |
     \  ~~   '-----'    /\    '-----'   ~~  /
   ---\  ~~             \/             ~~  /---
```

## Features

- **4 ASCII Companions**: Choose between **Shiero (Fluffy Tabby)**, **Minimal Cat**, **Little Shiba**, and **Sleepy Fox**—plus 4 coat patterns and 5 ASCII accessories (Headphones, Glasses, Beanie, Crown, Wizard Hat).
- **8 Built-In Themes + Custom Hex**: Includes **Veyra Slate**, **AMOLED Pitch**, **Sakura Dusk**, **Matcha Moss**, **Amber CRT**, **Nord Frost**, **Gruvbox Warm**, and **E-Ink Paper** (light mode), plus tap-to-pick swatches and optional **CRT Scanlines**.
- **Interactive & Playful**: Tap to pet for purr hearts, double-tap empty space to launch a **Yarn Ball**, **Red Laser Dot**, or **Floating Fish**, plus natural blinking, yawns, ear flicks, and optional launcher swipe parallax.
- **Lock Screen Studio**: Dedicated swipeable Lock Screen tab with 3 poses (**Curled-Up Loaf**, **Bottom Peeker**, **Night Guard**), **AMOLED `#000000` Dimmer**, separate lock FX, height slider, and custom lock note.
- **Live Preview & 1-Tap Preset Codes**: Preview changes live inside the app and copy/import single-line setup codes to share your exact style with friends.
- **Battery-Friendly**: Pure Android `Canvas` + `WallpaperService` (~800 KB APK, zero third-party dependencies, no internet permission, selectable 15/30/60 FPS cap).

## Install on Android (No Root Needed)

1. Download `ShieroLiveWallpaper.apk` from the latest [Releases](../../releases) page.
2. Tap the APK to install (allow *Install unknown apps* if prompted).
3. Open **Shiero Wallpaper**, customize your companion in the live studio, and tap **Set as Live Wallpaper**.

<details>
<summary>For Developers: Building &amp; Signing</summary>

GitHub Actions builds the APK automatically on every push and publishes a GitHub Release on `v*` tags. To sign releases with a permanent key (so updates install in place without uninstalling), add these four repository secrets under **Settings → Secrets and variables → Actions**:

- `KEYSTORE_BASE64`
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

</details>

## License

[MIT](LICENSE)
