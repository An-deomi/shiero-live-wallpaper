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
    const val KEY_COAT = "coat_pattern"
    const val KEY_ACCESSORY = "accessory"
    const val KEY_FX = "fx_mode"
    const val KEY_FPS = "fps_cap"
    const val KEY_TILT = "tilt_enabled"
    const val KEY_LOCK_SLEEP = "lock_sleep_enabled"
    const val KEY_LOCK_POSE = "lock_pose"
    const val KEY_LOCK_AMOLED = "lock_amoled_dim"
    const val KEY_LOCK_FX = "lock_fx_mode"
    const val KEY_LOCK_NOTE = "lock_custom_note"
    const val KEY_BATTERY_MOOD = "battery_mood_enabled"
    const val KEY_CAT_NAME = "cat_name"
    const val KEY_SHOW_CAPTION = "show_caption"
    const val KEY_SCALE = "cat_scale"
    const val KEY_HOME_Y = "home_y_pct"
    const val KEY_LOCK_Y = "lock_y_pct"
    const val KEY_CUSTOM_BG = "custom_bg"
    const val KEY_CUSTOM_FUR = "custom_fur"
    const val KEY_CUSTOM_IRIS = "custom_iris"
    const val KEY_CUSTOM_ACCENT = "custom_accent"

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

    val COAT_PATTERNS = listOf(
        "tabby" to "Tabby (Shiero)",
        "void" to "Void (Black Cat)",
        "tuxedo" to "Tuxedo",
        "calico" to "Calico"
    )

    val ACCESSORIES = listOf(
        "none" to "None",
        "headphones" to "Headphones",
        "glasses" to "Glasses",
        "beanie" to "Beanie",
        "crown" to "Crown",
        "wizard" to "Wizard Hat"
    )

    val FX_MODES = listOf(
        "auto" to "Time-of-Day Sky",
        "stars" to "Night Stars",
        "snow" to "Winter Snow",
        "rain" to "Soft Rain",
        "sakura" to "Sakura Petals",
        "matrix" to "Matrix Rain",
        "fireflies" to "Fireflies",
        "minimal" to "Minimal"
    )

    val LOCK_POSES = listOf(
        "loaf" to "Curled-Up Loaf (Sleeping Zzz)",
        "peeker" to "Bottom Peeker (Clean Clock Space)",
        "guard" to "Night Guard (Calm Glowing Eyes)"
    )

    val LOCK_FX_MODES = listOf(
        "same" to "Same as Home Screen",
        "minimal" to "Minimal (Clean)",
        "stars" to "Night Stars",
        "snow" to "Winter Snow",
        "fireflies" to "Fireflies"
    )

    val FPS_OPTIONS = listOf(15, 30, 60)

    val SCALE_OPTIONS = listOf(
        "small" to "Small",
        "normal" to "Normal",
        "large" to "Large"
    )

    val BG_SWATCHES = listOf("#000000", "#101216", "#131017", "#0E1310", "#120F0C", "#0D1520")
    val FUR_SWATCHES = listOf("#C4B6A6", "#E6DED3", "#D89A64", "#8A8F99", "#4B505C", "#F0E6EE")
    val IRIS_SWATCHES = listOf("#D8A85C", "#7CC98E", "#75B8E6", "#C88EE0", "#E88B9C", "#F2D16B")
    val ACCENT_SWATCHES = listOf("#A6C4B5", "#D9A7B8", "#9EC49F", "#DEB068", "#7FB4E0", "#B99CE6")

    fun parseHexOrNull(raw: String?): Int? {
        val clean = raw?.trim().orEmpty()
        if (clean.isEmpty()) return null
        val normalized = if (clean.startsWith("#")) clean else "#$clean"
        if (normalized.length != 7 && normalized.length != 9) return null
        return try {
            Color.parseColor(normalized)
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    fun getPalette(context: Context): ShieroPalette {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = prefs.getString(KEY_PALETTE, "veyra") ?: "veyra"
        val base = PALETTES.firstOrNull { it.key == key } ?: PALETTES.first()
        val bg = parseHexOrNull(prefs.getString(KEY_CUSTOM_BG, null)) ?: base.bg
        val fur = parseHexOrNull(prefs.getString(KEY_CUSTOM_FUR, null)) ?: base.fur
        val iris = parseHexOrNull(prefs.getString(KEY_CUSTOM_IRIS, null)) ?: base.iris
        val accent = parseHexOrNull(prefs.getString(KEY_CUSTOM_ACCENT, null)) ?: base.accent
        return base.copy(bg = bg, pupil = bg, fur = fur, iris = iris, accent = accent)
    }

    fun getCoatPattern(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_COAT, "tabby") ?: "tabby"

    fun getAccessory(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ACCESSORY, "none") ?: "none"

    fun getFxMode(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_FX, "auto") ?: "auto"

    fun getLockPose(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LOCK_POSE, "loaf") ?: "loaf"

    fun isLockAmoledDim(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_LOCK_AMOLED, true)

    fun getLockFxMode(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LOCK_FX, "stars") ?: "stars"

    fun getLockNote(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_LOCK_NOTE, "")?.trim().orEmpty().take(36)

    fun getFpsCap(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_FPS, 30)

    fun getScaleKey(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_SCALE, "normal") ?: "normal"

    fun getScaleMultiplier(context: Context): Float = when (getScaleKey(context)) {
        "small" -> 0.80f
        "large" -> 1.14f
        else -> 1.0f
    }

    fun getHomeYPct(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_HOME_Y, 50).coerceIn(25, 75)

    fun getLockYPct(context: Context): Int =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getInt(KEY_LOCK_Y, 64).coerceIn(35, 80)

    fun getCatName(context: Context): String {
        val raw = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_CAT_NAME, "Shiero")?.trim().orEmpty()
        return if (raw.isEmpty()) "Shiero" else raw.take(18)
    }

    fun isShowCaption(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_SHOW_CAPTION, true)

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
