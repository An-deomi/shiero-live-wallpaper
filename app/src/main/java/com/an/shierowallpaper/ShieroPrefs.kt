package com.an.shierowallpaper

import android.content.Context
import android.graphics.Color

data class ShieroPalette(
    val key: String,
    val name: String,
    val bg: Int,
    val bgDot: Int,
    val fx: Int,
    val fxBright: Int,
    val fur: Int,
    val stripe: Int,
    val earInner: Int,
    val whisker: Int,
    val eyeRing: Int,
    val iris: Int,
    val pupil: Int,
    val glint: Int,
    val nose: Int,
    val heart: Int,
    val accent: Int
)

object ShieroPrefs {
    const val PREFS_NAME = "shiero_wallpaper_prefs"
    const val KEY_PALETTE = "palette"
    const val KEY_FX = "fx_mode"
    const val KEY_FPS = "fps_cap"
    const val KEY_TILT = "tilt_enabled"
    const val KEY_LOCK_SLEEP = "lock_sleep_enabled"
    const val KEY_BATTERY_MOOD = "battery_mood_enabled"

    val PALETTES = listOf(
        ShieroPalette(
            key = "veyra",
            name = "Veyra Slate",
            bg = Color.parseColor("#101216"),
            bgDot = Color.parseColor("#1D222A"),
            fx = Color.parseColor("#4F6272"),
            fxBright = Color.parseColor("#8EA8B8"),
            fur = Color.parseColor("#C4B6A6"),
            stripe = Color.parseColor("#7D6D5D"),
            earInner = Color.parseColor("#C9968C"),
            whisker = Color.parseColor("#8A96A3"),
            eyeRing = Color.parseColor("#DCE3EC"),
            iris = Color.parseColor("#D8A85C"),
            pupil = Color.parseColor("#101216"),
            glint = Color.parseColor("#FFFFFF"),
            nose = Color.parseColor("#D48C8C"),
            heart = Color.parseColor("#E09696"),
            accent = Color.parseColor("#A6C4B5")
        ),
        ShieroPalette(
            key = "sakura",
            name = "Sakura Dusk",
            bg = Color.parseColor("#131017"),
            bgDot = Color.parseColor("#221C29"),
            fx = Color.parseColor("#624F6E"),
            fxBright = Color.parseColor("#C89BB0"),
            fur = Color.parseColor("#D4C3C8"),
            stripe = Color.parseColor("#856A78"),
            earInner = Color.parseColor("#E09EB0"),
            whisker = Color.parseColor("#9B8AA3"),
            eyeRing = Color.parseColor("#F0E4EA"),
            iris = Color.parseColor("#E2B878"),
            pupil = Color.parseColor("#131017"),
            glint = Color.parseColor("#FFFFFF"),
            nose = Color.parseColor("#E394A6"),
            heart = Color.parseColor("#F09EB5"),
            accent = Color.parseColor("#D9A7B8")
        ),
        ShieroPalette(
            key = "matcha",
            name = "Matcha Moss",
            bg = Color.parseColor("#0E1310"),
            bgDot = Color.parseColor("#1A241E"),
            fx = Color.parseColor("#445C4B"),
            fxBright = Color.parseColor("#8DB894"),
            fur = Color.parseColor("#C7C4B4"),
            stripe = Color.parseColor("#747864"),
            earInner = Color.parseColor("#C99A8A"),
            whisker = Color.parseColor("#829486"),
            eyeRing = Color.parseColor("#E2EBE4"),
            iris = Color.parseColor("#D9B968"),
            pupil = Color.parseColor("#0E1310"),
            glint = Color.parseColor("#FFFFFF"),
            nose = Color.parseColor("#CF928A"),
            heart = Color.parseColor("#D99B91"),
            accent = Color.parseColor("#9EC49F")
        ),
        ShieroPalette(
            key = "amber",
            name = "Amber CRT",
            bg = Color.parseColor("#120F0C"),
            bgDot = Color.parseColor("#241D17"),
            fx = Color.parseColor("#665038"),
            fxBright = Color.parseColor("#C99E63"),
            fur = Color.parseColor("#DEC49E"),
            stripe = Color.parseColor("#8F6F47"),
            earInner = Color.parseColor("#CF8C6B"),
            whisker = Color.parseColor("#A88F6D"),
            eyeRing = Color.parseColor("#F5E3C6"),
            iris = Color.parseColor("#F0BE59"),
            pupil = Color.parseColor("#120F0C"),
            glint = Color.parseColor("#FFF6E5"),
            nose = Color.parseColor("#D9886A"),
            heart = Color.parseColor("#EBB26C"),
            accent = Color.parseColor("#DEB068")
        )
    )

    val FX_MODES = listOf(
        "auto" to "Time-of-Day Sky",
        "stars" to "Night Stars",
        "rain" to "Soft Rain",
        "fireflies" to "Fireflies",
        "minimal" to "Minimal"
    )

    val FPS_OPTIONS = listOf(15, 30, 60)

    fun getPalette(context: Context): ShieroPalette {
        val key = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_PALETTE, "veyra") ?: "veyra"
        return PALETTES.firstOrNull { it.key == key } ?: PALETTES.first()
    }

    fun getFxMode(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_FX, "auto") ?: "auto"

    fun getFpsCap(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_FPS, 30)

    fun isTiltEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_TILT, true)

    fun isLockSleepEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_LOCK_SLEEP, true)

    fun isBatteryMoodEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_BATTERY_MOOD, true)
}
