# Shiero ASCII Live Wallpaper (Android — No Root Needed)

Native Kotlin `WallpaperService` that draws Shiero directly on Android's native `Canvas`:
- Smooth touch tracking + tap-to-pet purr hearts
- Gyroscope / gravity tilt eye tracking
- 4 muted palettes (Veyra Slate, Sakura Dusk, Matcha Moss, Amber CRT)
- 4 ambient FX (Night Stars, Soft Rain, Fireflies, Minimal) + 15/30/60 FPS cap
- Automatically pauses rendering and unregisters sensors when your screen is off or another app is open

## Easiest way to build the APK (no Android Studio needed)
1. Create a new GitHub repo (private or public) and push the contents of this folder.
2. Open the **Actions** tab on GitHub and wait ~1–2 minutes for **Build Shiero Wallpaper APK** to finish.
3. Download the **ShieroLiveWallpaper-debug-apk** artifact, unzip it, and install `app-debug.apk` on your Mi 11T Pro (enable "Install unknown apps" if prompted — no root needed).
4. Open **Shiero Wallpaper** and tap **Set Shiero as Live Wallpaper**.
