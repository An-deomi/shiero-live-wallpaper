package com.an.shierowallpaper

import android.content.Context
import android.graphics.Color
import android.util.Base64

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
    val accent: Int,
    val isLight: Boolean = false
)

object ShieroPrefs {
    const val PREFS_NAME = "shiero_wallpaper_prefs"
    const val KEY_PALETTE = "palette"
    const val KEY_COMPANION = "companion_style"
    const val KEY_COAT = "coat_pattern"
    const val KEY_ACCESSORY = "accessory"
    const val KEY_FX = "fx_mode"
    const val KEY_TOY = "toy_mode"
    const val KEY_CRT = "crt_scanlines"
    const val KEY_PARALLAX = "parallax_enabled"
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
            key = "amoled",
            name = "AMOLED Pitch",
            bg = Color.parseColor("#000000"),
            bgDot = Color.parseColor("#13171E"),
            fx = Color.parseColor("#435666"),
            fxBright = Color.parseColor("#8FB5CC"),
            fur = Color.parseColor("#D4C9BC"),
            stripe = Color.parseColor("#807163"),
            earInner = Color.parseColor("#D1968E"),
            whisker = Color.parseColor("#8E9AA8"),
            eyeRing = Color.parseColor("#E8EEF5"),
            iris = Color.parseColor("#E2B460"),
            pupil = Color.parseColor("#000000"),
            glint = Color.parseColor("#FFFFFF"),
            nose = Color.parseColor("#DB8E8E"),
            heart = Color.parseColor("#E896A0"),
            accent = Color.parseColor("#8FD4C0")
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
        ),
        ShieroPalette(
            key = "nord",
            name = "Nord Frost",
            bg = Color.parseColor("#1C2029"),
            bgDot = Color.parseColor("#2A303E"),
            fx = Color.parseColor("#4C566A"),
            fxBright = Color.parseColor("#88C0D0"),
            fur = Color.parseColor("#D8DEE9"),
            stripe = Color.parseColor("#6B7A94"),
            earInner = Color.parseColor("#D08770"),
            whisker = Color.parseColor("#94A3B8"),
            eyeRing = Color.parseColor("#ECEFF4"),
            iris = Color.parseColor("#88C0D0"),
            pupil = Color.parseColor("#1C2029"),
            glint = Color.parseColor("#FFFFFF"),
            nose = Color.parseColor("#BF616A"),
            heart = Color.parseColor("#B48EAD"),
            accent = Color.parseColor("#8FBCBB")
        ),
        ShieroPalette(
            key = "gruvbox",
            name = "Gruvbox Warm",
            bg = Color.parseColor("#1D2021"),
            bgDot = Color.parseColor("#2E2B29"),
            fx = Color.parseColor("#665C54"),
            fxBright = Color.parseColor("#D79921"),
            fur = Color.parseColor("#EBDBB2"),
            stripe = Color.parseColor("#A89984"),
            earInner = Color.parseColor("#D65D0E"),
            whisker = Color.parseColor("#BDAE93"),
            eyeRing = Color.parseColor("#FBF1C7"),
            iris = Color.parseColor("#FABD2F"),
            pupil = Color.parseColor("#1D2021"),
            glint = Color.parseColor("#FBF1C7"),
            nose = Color.parseColor("#FB4934"),
            heart = Color.parseColor("#D3869B"),
            accent = Color.parseColor("#B8BB26")
        ),
        ShieroPalette(
            key = "eink",
            name = "E-Ink Paper",
            bg = Color.parseColor("#F2EFE9"),
            bgDot = Color.parseColor("#DBD4C7"),
            fx = Color.parseColor("#9C9385"),
            fxBright = Color.parseColor("#5E564C"),
            fur = Color.parseColor("#2E2A25"),
            stripe = Color.parseColor("#6E655A"),
            earInner = Color.parseColor("#B56F6A"),
            whisker = Color.parseColor("#574F46"),
            eyeRing = Color.parseColor("#1F1C18"),
            iris = Color.parseColor("#B57614"),
            pupil = Color.parseColor("#1A1715"),
            glint = Color.parseColor("#FFFFFF"),
            nose = Color.parseColor("#B85C5C"),
            heart = Color.parseColor("#C2616D"),
            accent = Color.parseColor("#3F6B5B"),
            isLight = true
        )
    )

    val COMPANIONS = listOf(
        "shiero" to "Shiero (Fluffy)",
        "minimal" to "Minimal Cat",
        "shiba" to "Little Shiba",
        "fox" to "Sleepy Fox"
    )

    val COAT_PATTERNS = listOf(
        "tabby" to "Tabby",
        "void" to "Void (Black)",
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
        "auto" to "Time-of-Day",
        "stars" to "Night Stars",
        "snow" to "Winter Snow",
        "rain" to "Soft Rain",
        "sakura" to "Sakura",
        "matrix" to "Matrix Rain",
        "fireflies" to "Fireflies",
        "minimal" to "Minimal"
    )

    val TOY_MODES = listOf(
        "yarn" to "Yarn Ball",
        "laser" to "Laser Dot",
        "fish" to "Floating Fish"
    )

    val LOCK_POSES = listOf(
        "loaf" to "Curled-Up Loaf (Sleeping Zzz)",
        "peeker" to "Bottom Peeker (Clears Clock)",
        "guard" to "Night Guard (Glowing Eyes)"
    )

    val LOCK_FX_MODES = listOf(
        "same" to "Same as Home",
        "minimal" to "Minimal",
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

    val BG_SWATCHES = listOf("#000000", "#101216", "#1C2029", "#1D2021", "#131017", "#F2EFE9")
    val FUR_SWATCHES = listOf("#C4B6A6", "#E6DED3", "#D89A64", "#8A8F99", "#2E2A25", "#F0E6EE")
    val IRIS_SWATCHES = listOf("#D8A85C", "#7CC98E", "#88C0D0", "#C88EE0", "#E88B9C", "#FABD2F")
    val ACCENT_SWATCHES = listOf("#A6C4B5", "#8FD4C0", "#D9A7B8", "#8FBCBB", "#B8BB26", "#3F6B5B")

    fun isLightColor(color: Int): Boolean {
        val lum = 0.299 * Color.red(color) + 0.587 * Color.green(color) + 0.114 * Color.blue(color)
        return lum > 150.0
    }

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
        val lightBg = isLightColor(bg)
        val pupilColor = if (lightBg) Color.parseColor("#1A1715") else bg
        return base.copy(
            bg = bg,
            pupil = pupilColor,
            fur = fur,
            iris = iris,
            accent = accent,
            isLight = lightBg
        )
    }

    fun getCompanion(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_COMPANION, "shiero") ?: "shiero"

    fun getCoatPattern(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_COAT, "tabby") ?: "tabby"

    fun getAccessory(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_ACCESSORY, "none") ?: "none"

    fun getFxMode(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_FX, "auto") ?: "auto"

    fun getToyMode(context: Context): String =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getString(KEY_TOY, "yarn") ?: "yarn"

    fun isCrtEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_CRT, false)

    fun isParallaxEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_PARALLAX, true)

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

    fun exportPresetCode(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val pairs = listOf(
            "pal" to (prefs.getString(KEY_PALETTE, "veyra") ?: "veyra"),
            "cmp" to getCompanion(context),
            "coat" to getCoatPattern(context),
            "acc" to getAccessory(context),
            "fx" to getFxMode(context),
            "toy" to getToyMode(context),
            "crt" to if (isCrtEnabled(context)) "1" else "0",
            "par" to if (isParallaxEnabled(context)) "1" else "0",
            "fps" to getFpsCap(context).toString(),
            "scl" to getScaleKey(context),
            "hy" to getHomeYPct(context).toString(),
            "ly" to getLockYPct(context).toString(),
            "lp" to getLockPose(context),
            "la" to if (isLockAmoledDim(context)) "1" else "0",
            "lfx" to getLockFxMode(context),
            "name" to getCatName(context).replace("|", "").replace("=", ""),
            "note" to getLockNote(context).replace("|", "").replace("=", ""),
            "cbg" to (prefs.getString(KEY_CUSTOM_BG, "") ?: ""),
            "cfur" to (prefs.getString(KEY_CUSTOM_FUR, "") ?: ""),
            "ciri" to (prefs.getString(KEY_CUSTOM_IRIS, "") ?: ""),
            "cacc" to (prefs.getString(KEY_CUSTOM_ACCENT, "") ?: "")
        )
        val payload = pairs.joinToString("|") { "${it.first}=${it.second}" }
        val encoded = Base64.encodeToString(payload.toByteArray(Charsets.UTF_8), Base64.NO_WRAP or Base64.URL_SAFE)
        return "SHIERO1:$encoded"
    }

    fun importPresetCode(context: Context, rawCode: String): Boolean {
        val trimmed = rawCode.trim()
        if (!trimmed.startsWith("SHIERO1:")) return false
        val b64 = trimmed.removePrefix("SHIERO1:")
        val decoded = try {
            String(Base64.decode(b64, Base64.URL_SAFE or Base64.NO_WRAP), Charsets.UTF_8)
        } catch (_: Exception) {
            return false
        }
        val map = mutableMapOf<String, String>()
        decoded.split("|").forEach { part ->
            val idx = part.indexOf('=')
            if (idx > 0) {
                map[part.substring(0, idx)] = part.substring(idx + 1)
            }
        }
        if (map.isEmpty()) return false
        val ed = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit()
        map["pal"]?.let { v -> if (PALETTES.any { it.key == v }) ed.putString(KEY_PALETTE, v) }
        map["cmp"]?.let { v -> if (COMPANIONS.any { it.first == v }) ed.putString(KEY_COMPANION, v) }
        map["coat"]?.let { v -> if (COAT_PATTERNS.any { it.first == v }) ed.putString(KEY_COAT, v) }
        map["acc"]?.let { v -> if (ACCESSORIES.any { it.first == v }) ed.putString(KEY_ACCESSORY, v) }
        map["fx"]?.let { v -> if (FX_MODES.any { it.first == v }) ed.putString(KEY_FX, v) }
        map["toy"]?.let { v -> if (TOY_MODES.any { it.first == v }) ed.putString(KEY_TOY, v) }
        map["crt"]?.let { ed.putBoolean(KEY_CRT, it == "1") }
        map["par"]?.let { ed.putBoolean(KEY_PARALLAX, it == "1") }
        map["fps"]?.toIntOrNull()?.let { if (it in FPS_OPTIONS) ed.putInt(KEY_FPS, it) }
        map["scl"]?.let { v -> if (SCALE_OPTIONS.any { it.first == v }) ed.putString(KEY_SCALE, v) }
        map["hy"]?.toIntOrNull()?.let { ed.putInt(KEY_HOME_Y, it.coerceIn(25, 75)) }
        map["ly"]?.toIntOrNull()?.let { ed.putInt(KEY_LOCK_Y, it.coerceIn(35, 80)) }
        map["lp"]?.let { v -> if (LOCK_POSES.any { it.first == v }) ed.putString(KEY_LOCK_POSE, v) }
        map["la"]?.let { ed.putBoolean(KEY_LOCK_AMOLED, it == "1") }
        map["lfx"]?.let { v -> if (LOCK_FX_MODES.any { it.first == v }) ed.putString(KEY_LOCK_FX, v) }
        map["name"]?.let { if (it.isNotBlank()) ed.putString(KEY_CAT_NAME, it.take(18)) }
        map["note"]?.let { ed.putString(KEY_LOCK_NOTE, it.take(36)) }
        map["cbg"]?.let { if (it.isEmpty()) ed.remove(KEY_CUSTOM_BG) else ed.putString(KEY_CUSTOM_BG, it) }
        map["cfur"]?.let { if (it.isEmpty()) ed.remove(KEY_CUSTOM_FUR) else ed.putString(KEY_CUSTOM_FUR, it) }
        map["ciri"]?.let { if (it.isEmpty()) ed.remove(KEY_CUSTOM_IRIS) else ed.putString(KEY_CUSTOM_IRIS, it) }
        map["cacc"]?.let { if (it.isEmpty()) ed.remove(KEY_CUSTOM_ACCENT) else ed.putString(KEY_CUSTOM_ACCENT, it) }
        ed.apply()
        return true
    }
}
