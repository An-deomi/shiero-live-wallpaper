# Shiero — Interactive ASCII Live Wallpaper

A tiny, zero-dependency native Android live wallpaper (plus a bonus Quickshell QML port for Hyprland) featuring an animated ASCII tabby cat named **Shiero** whose eyes follow your touch, tilt, and bouncing yarn balls.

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
- **Interactive Eyes:** Smoothly tracks your finger on the home screen, follows phone tilt (gravity/gyroscope), blinks naturally, and dilates when you get close.
- **Tap to Pet & Double-Tap Yarn Ball:** Tap Shiero's face for happy squint eyes and floating purr hearts (`♥ ✦ ~`), or double-tap empty space to toss a bouncing ASCII yarn ball (`◉`).
- **Lock Screen Sleep Mode:** Automatically detects your lock screen (`KeyguardManager`), glides lower to clear the clock, sleeps with floating `z Z z`, peeks one eye open when tapped, and wakes up on unlock.
- **Battery-Aware Moods:** Gets drowsy below 15% battery and shows subtle `⚡` charging sparks while plugged in.
- **Fully Customizable:** Rename the cat to your own pet, pick from 4 muted palettes (*Veyra Slate*, *Sakura Dusk*, *Matcha Moss*, *Amber CRT*) or set custom `#RRGGBB` hex colors, choose cat size, toggle caption, pick ambient FX (*Time-of-Day Sky*, *Night Stars*, *Soft Rain*, *Fireflies*, *Minimal*), and cap FPS (`15 / 30 / 60`).
- **Lean & Battery-Friendly:** Pure Android framework `Canvas` + `WallpaperService` (~800 KB APK, zero third-party dependencies, no root, no internet permission). Pauses rendering and unregisters sensors automatically when another app is open or the screen is off.

## Install on Android (No Root Needed)
1. Download `ShieroLiveWallpaper.apk` from the latest [**Releases**](../../releases) page.
2. Tap the APK to install (allow *Install unknown apps* if prompted).
3. Open **Shiero Wallpaper**, customize your cat's name/colors/FX, and tap **Set as Live Wallpaper** → **Home screen and lock screen**.

## Bonus: Hyprland / Quickshell Desktop
Drop `quickshell/ShieroAsciiWallpaper.qml` into your Quickshell setup and bind `surfaceColor`, `accentColor`, `furColor`, and `irisColor` to your `matugen` theme tokens.

## Building & Consistent Signing
GitHub Actions builds the APK automatically on every push and publishes a GitHub Release on `v*` tags. To sign releases with a permanent key (so updates install in place without uninstalling), add these four repository secrets under **Settings → Secrets and variables → Actions**:
- `KEYSTORE_BASE64`
- `KEYSTORE_PASSWORD`
- `KEY_ALIAS`
- `KEY_PASSWORD`

## License
[MIT](LICENSE)
