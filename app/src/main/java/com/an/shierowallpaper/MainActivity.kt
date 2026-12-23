package com.an.shierowallpaper

import android.app.Activity
import android.app.AlertDialog
import android.app.WallpaperManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import kotlin.math.abs
import kotlin.math.min

class MainActivity : Activity() {

    private var activeTab = 0 // 0 = Home, 1 = Lock, 2 = System
    private val tabScrollY = intArrayOf(0, 0, 0)
    private var currentScrollView: ScrollView? = null
    private lateinit var contentContainer: LinearLayout
    private var previewView: ShieroPreviewView? = null

    private var downX = 0f
    private var downY = 0f
    private var swipingSeekBar = false

    private data class UiTheme(
        val bg: Int,
        val surface: Int,
        val surfaceAlt: Int,
        val border: Int,
        val text: Int,
        val muted: Int,
        val accent: Int,
        val onAccent: Int,
        val danger: Int,
        val isLight: Boolean
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        renderUI(preserveScroll = false)
    }

    override fun dispatchTouchEvent(ev: MotionEvent?): Boolean {
        if (ev != null) {
            when (ev.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    downX = ev.x
                    downY = ev.y
                    swipingSeekBar = isTouchOnSeekBar(window.decorView, ev.rawX, ev.rawY)
                }
                MotionEvent.ACTION_UP -> {
                    if (!swipingSeekBar) {
                        val dx = ev.x - downX
                        val dy = ev.y - downY
                        val threshold = dp(64).toFloat()
                        if (abs(dx) > threshold && abs(dx) > abs(dy) * 1.6f) {
                            if (dx < 0 && activeTab < 2) {
                                switchTab(activeTab + 1)
                                return true
                            } else if (dx > 0 && activeTab > 0) {
                                switchTab(activeTab - 1)
                                return true
                            }
                        }
                    }
                }
            }
        }
        return super.dispatchTouchEvent(ev)
    }

    private fun isTouchOnSeekBar(view: View, rawX: Float, rawY: Float): Boolean {
        if (view is SeekBar) {
            val loc = IntArray(2)
            view.getLocationOnScreen(loc)
            return rawX >= loc[0] && rawX <= loc[0] + view.width &&
                rawY >= loc[1] && rawY <= loc[1] + view.height
        }
        if (view is ViewGroup) {
            for (i in 0 until view.childCount) {
                if (isTouchOnSeekBar(view.getChildAt(i), rawX, rawY)) return true
            }
        }
        return false
    }

    private fun switchTab(newTab: Int) {
        tabScrollY[activeTab] = currentScrollView?.scrollY ?: 0
        activeTab = newTab.coerceIn(0, 2)
        renderUI(preserveScroll = true)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun roundedBg(fillColor: Int, strokeColor: Int, radiusDp: Int = 12, strokeDp: Int = 1): GradientDrawable =
        GradientDrawable().apply {
            setColor(fillColor)
            setStroke(dp(strokeDp), strokeColor)
            cornerRadius = dp(radiusDp).toFloat()
        }

    private fun buildUiTheme(palette: ShieroPalette): UiTheme {
        val light = palette.isLight
        val surface = if (light) Color.parseColor("#E8E3D9") else Color.parseColor("#181C24")
        val surfaceAlt = if (light) Color.parseColor("#DDD6C8") else Color.parseColor("#202632")
        val border = if (light) Color.parseColor("#C9C0B0") else Color.parseColor("#2E3645")
        val text = if (light) Color.parseColor("#1F1C18") else Color.parseColor("#E2E8F0")
        val muted = if (light) Color.parseColor("#6B6358") else Color.parseColor("#8B96A8")
        val onAccent = if (ShieroPrefs.isLightColor(palette.accent)) Color.parseColor("#12151C") else Color.parseColor("#F8FAFC")
        return UiTheme(
            bg = palette.bg,
            surface = surface,
            surfaceAlt = surfaceAlt,
            border = border,
            text = text,
            muted = muted,
            accent = palette.accent,
            onAccent = onAccent,
            danger = palette.heart,
            isLight = light
        )
    }

    @Suppress("DEPRECATION")
    private fun applySystemBars(theme: UiTheme) {
        window.statusBarColor = theme.bg
        window.navigationBarColor = theme.bg
        val flags = window.decorView.systemUiVisibility
        window.decorView.systemUiVisibility = if (theme.isLight) {
            flags or View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR
        } else {
            flags and View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR.inv()
        }
    }

    private fun renderUI(preserveScroll: Boolean = true) {
        if (preserveScroll) {
            tabScrollY[activeTab] = currentScrollView?.scrollY ?: tabScrollY[activeTab]
        }

        val prefs = getSharedPreferences(ShieroPrefs.PREFS_NAME, Context.MODE_PRIVATE)
        val palette = ShieroPrefs.getPalette(this)
        val theme = buildUiTheme(palette)
        applySystemBars(theme)

        val catName = ShieroPrefs.getCatName(this)

        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(theme.bg)
        }

        // Top Header
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(36), dp(18), dp(10))
            setBackgroundColor(theme.bg)
        }

        val titleRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10) }
        }
        titleRow.addView(TextView(this).apply {
            text = "$catName Studio"
            textSize = 19f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setTextColor(theme.text)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        titleRow.addView(TextView(this).apply {
            text = "v2.4"
            textSize = 11f
            typeface = Typeface.MONOSPACE
            setTextColor(theme.accent)
            background = roundedBg(theme.surface, theme.border, 8)
            setPadding(dp(8), dp(3), dp(8), dp(3))
        })
        header.addView(titleRow)

        // Live Interactive Mini-Preview Card
        val preview = ShieroPreviewView(this, showLockMode = (activeTab == 1)).apply {
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(158)
            ).apply { bottomMargin = dp(10) }
        }
        previewView = preview
        header.addView(preview)

        // 3-Tab Segmented Bar
        val tabBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = roundedBg(theme.surface, theme.border, 12)
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        val tabLabels = listOf("Home", "Lock Screen", "System")
        tabLabels.forEachIndexed { idx, label ->
            val selected = idx == activeTab
            tabBar.addView(Button(this).apply {
                text = label
                isAllCaps = false
                textSize = 12.5f
                typeface = if (selected) Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) else Typeface.MONOSPACE
                setTextColor(if (selected) theme.onAccent else theme.muted)
                background = if (selected) roundedBg(theme.accent, theme.accent, 9) else null
                setPadding(dp(6), dp(8), dp(6), dp(8))
                stateListAnimator = null
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                setOnClickListener { switchTab(idx) }
            })
        }
        header.addView(tabBar)
        outer.addView(header)

        // Scrollable Content
        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
            isFillViewport = true
            isVerticalScrollBarEnabled = false
        }
        currentScrollView = scroll

        contentContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(6), dp(18), dp(22))
        }

        when (activeTab) {
            0 -> buildHomeTab(prefs, palette, theme)
            1 -> buildLockTab(prefs, palette, theme)
            else -> buildSystemTab(prefs, palette, theme)
        }

        scroll.addView(contentContainer)
        outer.addView(scroll)

        // Sticky Bottom CTA Bar
        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(18), dp(8), dp(18), dp(16))
            setBackgroundColor(theme.bg)
        }
        footer.addView(Button(this).apply {
            text = "Set as Live Wallpaper"
            isAllCaps = false
            textSize = 14.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setTextColor(theme.onAccent)
            background = roundedBg(theme.accent, theme.accent, 14)
            setPadding(dp(16), dp(13), dp(16), dp(13))
            stateListAnimator = null
            setOnClickListener { openLiveWallpaperPicker() }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        })
        outer.addView(footer)

        setContentView(outer)

        val restoreY = tabScrollY[activeTab]
        if (preserveScroll && restoreY > 0) {
            scroll.post { scroll.scrollTo(0, restoreY) }
        }
    }

    private fun buildHomeTab(
        prefs: android.content.SharedPreferences,
        palette: ShieroPalette,
        theme: UiTheme
    ) {
        val catName = ShieroPrefs.getCatName(this)
        val currentCompanion = ShieroPrefs.getCompanion(this)
        val currentCoat = ShieroPrefs.getCoatPattern(this)
        val currentAcc = ShieroPrefs.getAccessory(this)
        val currentFx = ShieroPrefs.getFxMode(this)
        val currentToy = ShieroPrefs.getToyMode(this)
        val currentScale = ShieroPrefs.getScaleKey(this)
        val homeYPct = ShieroPrefs.getHomeYPct(this)

        // Companion Name Card
        addSectionTitle("COMPANION & NAME", theme.muted)
        val nameRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(12) }
        }
        val nameInput = EditText(this).apply {
            setText(catName)
            hint = "Shiero"
            setHintTextColor(theme.muted)
            setTextColor(theme.text)
            typeface = Typeface.MONOSPACE
            textSize = 14f
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            background = roundedBg(theme.surface, theme.border, 10)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = dp(8)
            }
        }
        nameRow.addView(nameInput)
        nameRow.addView(Button(this).apply {
            text = "Save"
            isAllCaps = false
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setTextColor(theme.onAccent)
            background = roundedBg(theme.accent, theme.accent, 10)
            setPadding(dp(16), dp(10), dp(16), dp(10))
            stateListAnimator = null
            setOnClickListener {
                val cleaned = nameInput.text.toString().trim().ifEmpty { "Shiero" }.take(18)
                prefs.edit().putString(ShieroPrefs.KEY_CAT_NAME, cleaned).apply()
                Toast.makeText(this@MainActivity, "Saved: $cleaned", Toast.LENGTH_SHORT).show()
                renderUI()
            }
        })
        contentContainer.addView(nameRow)

        addChipGrid(ShieroPrefs.COMPANIONS, currentCompanion, theme) { key ->
            prefs.edit().putString(ShieroPrefs.KEY_COMPANION, key).apply()
            renderUI()
        }

        addSectionTitle("COAT PATTERN", theme.muted)
        addChipGrid(ShieroPrefs.COAT_PATTERNS, currentCoat, theme) { key ->
            prefs.edit().putString(ShieroPrefs.KEY_COAT, key).apply()
            renderUI()
        }

        addSectionTitle("ASCII ACCESSORY", theme.muted)
        addChipGrid(ShieroPrefs.ACCESSORIES, currentAcc, theme) { key ->
            prefs.edit().putString(ShieroPrefs.KEY_ACCESSORY, key).apply()
            renderUI()
        }

        addSectionTitle("THEME PALETTE", theme.muted)
        addPaletteGrid(ShieroPrefs.PALETTES, palette.key, theme) { key ->
            prefs.edit()
                .putString(ShieroPrefs.KEY_PALETTE, key)
                .remove(ShieroPrefs.KEY_CUSTOM_BG)
                .remove(ShieroPrefs.KEY_CUSTOM_FUR)
                .remove(ShieroPrefs.KEY_CUSTOM_IRIS)
                .remove(ShieroPrefs.KEY_CUSTOM_ACCENT)
                .apply()
            renderUI()
        }

        addSectionTitle("QUICK SWATCHES & CUSTOM HEX", theme.muted)
        val colorCard = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(theme.surface, theme.border, 14)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(18) }
        }
        val curBg = prefs.getString(ShieroPrefs.KEY_CUSTOM_BG, "").orEmpty()
        val curFur = prefs.getString(ShieroPrefs.KEY_CUSTOM_FUR, "").orEmpty()
        val curIris = prefs.getString(ShieroPrefs.KEY_CUSTOM_IRIS, "").orEmpty()
        val curAcc = prefs.getString(ShieroPrefs.KEY_CUSTOM_ACCENT, "").orEmpty()

        val bgInput = makeHexField(colorCard, "Background hex (#000000)", curBg, theme)
        addSwatchRow(colorCard, ShieroPrefs.BG_SWATCHES, curBg, theme) { hex ->
            prefs.edit().putString(ShieroPrefs.KEY_CUSTOM_BG, hex).apply()
            renderUI()
        }
        val furInput = makeHexField(colorCard, "Fur hex (#C4B6A6)", curFur, theme)
        addSwatchRow(colorCard, ShieroPrefs.FUR_SWATCHES, curFur, theme) { hex ->
            prefs.edit().putString(ShieroPrefs.KEY_CUSTOM_FUR, hex).apply()
            renderUI()
        }
        val irisInput = makeHexField(colorCard, "Eye hex (#D8A85C)", curIris, theme)
        addSwatchRow(colorCard, ShieroPrefs.IRIS_SWATCHES, curIris, theme) { hex ->
            prefs.edit().putString(ShieroPrefs.KEY_CUSTOM_IRIS, hex).apply()
            renderUI()
        }
        val accentInput = makeHexField(colorCard, "Accent hex (#A6C4B5)", curAcc, theme)
        addSwatchRow(colorCard, ShieroPrefs.ACCENT_SWATCHES, curAcc, theme) { hex ->
            prefs.edit().putString(ShieroPrefs.KEY_CUSTOM_ACCENT, hex).apply()
            renderUI()
        }

        val colorBtnRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { topMargin = dp(4) }
        }
        colorBtnRow.addView(Button(this).apply {
            text = "Apply Hex"
            isAllCaps = false
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setTextColor(theme.onAccent)
            background = roundedBg(theme.accent, theme.accent, 10)
            stateListAnimator = null
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(8) }
            setOnClickListener {
                prefs.edit()
                    .putString(ShieroPrefs.KEY_CUSTOM_BG, bgInput.text.toString().trim())
                    .putString(ShieroPrefs.KEY_CUSTOM_FUR, furInput.text.toString().trim())
                    .putString(ShieroPrefs.KEY_CUSTOM_IRIS, irisInput.text.toString().trim())
                    .putString(ShieroPrefs.KEY_CUSTOM_ACCENT, accentInput.text.toString().trim())
                    .apply()
                Toast.makeText(this@MainActivity, "Colors updated", Toast.LENGTH_SHORT).show()
                renderUI()
            }
        })
        colorBtnRow.addView(Button(this).apply {
            text = "Reset"
            isAllCaps = false
            typeface = Typeface.MONOSPACE
            setTextColor(theme.text)
            background = roundedBg(theme.surfaceAlt, theme.border, 10)
            stateListAnimator = null
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.55f)
            setOnClickListener {
                prefs.edit()
                    .remove(ShieroPrefs.KEY_CUSTOM_BG)
                    .remove(ShieroPrefs.KEY_CUSTOM_FUR)
                    .remove(ShieroPrefs.KEY_CUSTOM_IRIS)
                    .remove(ShieroPrefs.KEY_CUSTOM_ACCENT)
                    .apply()
                renderUI()
            }
        })
        colorCard.addView(colorBtnRow)
        contentContainer.addView(colorCard)

        addSectionTitle("AMBIENT FX", theme.muted)
        addChipGrid(ShieroPrefs.FX_MODES, currentFx, theme) { key ->
            prefs.edit().putString(ShieroPrefs.KEY_FX, key).apply()
            renderUI()
        }

        addSectionTitle("DOUBLE-TAP TOY", theme.muted)
        addSegmentedRow(ShieroPrefs.TOY_MODES, currentToy, theme) { key ->
            prefs.edit().putString(ShieroPrefs.KEY_TOY, key).apply()
            renderUI()
        }

        addSectionTitle("SIZE & POSITION", theme.muted)
        addSegmentedRow(ShieroPrefs.SCALE_OPTIONS, currentScale, theme) { key ->
            prefs.edit().putString(ShieroPrefs.KEY_SCALE, key).apply()
            renderUI()
        }

        addSliderRow("Home Screen Height", homeYPct, 25, 75, theme) { pct ->
            prefs.edit().putInt(ShieroPrefs.KEY_HOME_Y, pct).apply()
        }
    }

    private fun buildLockTab(
        prefs: android.content.SharedPreferences,
        palette: ShieroPalette,
        theme: UiTheme
    ) {
        val lockSleepOn = ShieroPrefs.isLockSleepEnabled(this)
        val lockPose = ShieroPrefs.getLockPose(this)
        val lockAmoled = ShieroPrefs.isLockAmoledDim(this)
        val lockFx = ShieroPrefs.getLockFxMode(this)
        val lockYPct = ShieroPrefs.getLockYPct(this)
        val lockNote = ShieroPrefs.getLockNote(this)

        addToggleRow(
            "Custom Lock Screen Mode",
            "Automatically switch pose when your phone locks",
            lockSleepOn,
            theme
        ) { checked ->
            prefs.edit().putBoolean(ShieroPrefs.KEY_LOCK_SLEEP, checked).apply()
            previewView?.invalidate()
        }
        addToggleRow(
            "AMOLED Lock Screen Dimmer",
            "Pure #000000 background and softer glow on lock",
            lockAmoled,
            theme
        ) { checked ->
            prefs.edit().putBoolean(ShieroPrefs.KEY_LOCK_AMOLED, checked).apply()
            previewView?.invalidate()
        }

        addSectionTitle("LOCK SCREEN POSE", theme.muted)
        addOptionList(ShieroPrefs.LOCK_POSES, lockPose, theme) { key ->
            prefs.edit().putString(ShieroPrefs.KEY_LOCK_POSE, key).apply()
            renderUI()
        }

        addSectionTitle("LOCK SCREEN AMBIENT FX", theme.muted)
        addChipGrid(ShieroPrefs.LOCK_FX_MODES, lockFx, theme) { key ->
            prefs.edit().putString(ShieroPrefs.KEY_LOCK_FX, key).apply()
            renderUI()
        }

        addSectionTitle("LOCK SCREEN POSITION", theme.muted)
        addSliderRow("Lock Screen Height", lockYPct, 35, 80, theme) { pct ->
            prefs.edit().putInt(ShieroPrefs.KEY_LOCK_Y, pct).apply()
        }

        addSectionTitle("CUSTOM LOCK SCREEN NOTE", theme.muted)
        val noteRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(18) }
        }
        val noteInput = EditText(this).apply {
            setText(lockNote)
            hint = "e.g. shiero is guarding this phone"
            setHintTextColor(theme.muted)
            setTextColor(theme.text)
            typeface = Typeface.MONOSPACE
            textSize = 13f
            inputType = InputType.TYPE_CLASS_TEXT
            background = roundedBg(theme.surface, theme.border, 10)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(8) }
        }
        noteRow.addView(noteInput)
        noteRow.addView(Button(this).apply {
            text = "Save"
            isAllCaps = false
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setTextColor(theme.onAccent)
            background = roundedBg(theme.accent, theme.accent, 10)
            setPadding(dp(16), dp(10), dp(16), dp(10))
            stateListAnimator = null
            setOnClickListener {
                prefs.edit().putString(ShieroPrefs.KEY_LOCK_NOTE, noteInput.text.toString().trim().take(36)).apply()
                Toast.makeText(this@MainActivity, "Lock note saved", Toast.LENGTH_SHORT).show()
                renderUI()
            }
        })
        contentContainer.addView(noteRow)
    }

    private fun buildSystemTab(
        prefs: android.content.SharedPreferences,
        palette: ShieroPalette,
        theme: UiTheme
    ) {
        val currentFps = ShieroPrefs.getFpsCap(this)
        val showCaption = ShieroPrefs.isShowCaption(this)
        val tiltOn = ShieroPrefs.isTiltEnabled(this)
        val parallaxOn = ShieroPrefs.isParallaxEnabled(this)
        val crtOn = ShieroPrefs.isCrtEnabled(this)
        val batteryMoodOn = ShieroPrefs.isBatteryMoodEnabled(this)

        addSectionTitle("FPS CAP (BATTERY SAVER)", theme.muted)
        addSegmentedRow(
            ShieroPrefs.FPS_OPTIONS.map { it.toString() to "$it FPS" },
            currentFps.toString(),
            theme
        ) { key ->
            prefs.edit().putInt(ShieroPrefs.KEY_FPS, key.toInt()).apply()
            renderUI()
        }

        addSectionTitle("BEHAVIOR & VISUALS", theme.muted)
        addToggleRow(
            "Swipe Parallax",
            "Slide companion gently when swiping home pages",
            parallaxOn,
            theme
        ) { checked ->
            prefs.edit().putBoolean(ShieroPrefs.KEY_PARALLAX, checked).apply()
        }
        addToggleRow(
            "Tilt Eyes (Gyroscope)",
            "Eyes follow phone tilt when idle",
            tiltOn,
            theme
        ) { checked ->
            prefs.edit().putBoolean(ShieroPrefs.KEY_TILT, checked).apply()
        }
        addToggleRow(
            "Subtle CRT Scanlines",
            "Soft retro terminal horizontal scanline overlay",
            crtOn,
            theme
        ) { checked ->
            prefs.edit().putBoolean(ShieroPrefs.KEY_CRT, checked).apply()
            previewView?.invalidate()
        }
        addToggleRow(
            "Show Name / Mood Caption",
            "Subtle status text underneath your companion",
            showCaption,
            theme
        ) { checked ->
            prefs.edit().putBoolean(ShieroPrefs.KEY_SHOW_CAPTION, checked).apply()
            previewView?.invalidate()
        }
        addToggleRow(
            "Battery-Aware Moods",
            "Gets drowsy <=15% and shows sparks while charging",
            batteryMoodOn,
            theme
        ) { checked ->
            prefs.edit().putBoolean(ShieroPrefs.KEY_BATTERY_MOOD, checked).apply()
        }

        addSectionTitle("SHARE OR IMPORT SETUP", theme.muted)
        val shareRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(18) }
        }
        shareRow.addView(Button(this).apply {
            text = "Copy Preset Code"
            isAllCaps = false
            textSize = 12.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setTextColor(theme.onAccent)
            background = roundedBg(theme.accent, theme.accent, 11)
            setPadding(dp(12), dp(11), dp(12), dp(11))
            stateListAnimator = null
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(8) }
            setOnClickListener {
                val code = ShieroPrefs.exportPresetCode(this@MainActivity)
                val cm = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                cm.setPrimaryClip(ClipData.newPlainText("Shiero Preset", code))
                Toast.makeText(this@MainActivity, "Setup code copied!", Toast.LENGTH_SHORT).show()
            }
        })
        shareRow.addView(Button(this).apply {
            text = "Import Code"
            isAllCaps = false
            textSize = 12.5f
            typeface = Typeface.MONOSPACE
            setTextColor(theme.text)
            background = roundedBg(theme.surface, theme.border, 11)
            setPadding(dp(12), dp(11), dp(12), dp(11))
            stateListAnimator = null
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { showImportDialog() }
        })
        contentContainer.addView(shareRow)

        addSectionTitle("QUICK GESTURES", theme.muted)
        val tipsBox = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(theme.surface, theme.border, 12)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(16) }
        }
        tipsBox.addView(TextView(this).apply {
            text = "• Tap companion to pet (purr hearts)\n• Double-tap empty space to launch toy\n• Tap sleeping lock screen for a 1-eye peek\n• Tap the live preview card above to test!"
            textSize = 12f
            typeface = Typeface.MONOSPACE
            setTextColor(theme.muted)
        })
        contentContainer.addView(tipsBox)

        contentContainer.addView(Button(this).apply {
            text = "Reset All Settings to Defaults"
            isAllCaps = false
            typeface = Typeface.MONOSPACE
            setTextColor(theme.danger)
            background = roundedBg(theme.surface, theme.border, 11)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            stateListAnimator = null
            setOnClickListener {
                prefs.edit().clear().apply()
                Toast.makeText(this@MainActivity, "Reset to defaults", Toast.LENGTH_SHORT).show()
                renderUI(preserveScroll = false)
            }
        })
    }

    private fun showImportDialog() {
        val input = EditText(this).apply {
            hint = "Paste SHIERO1:... code"
            typeface = Typeface.MONOSPACE
            textSize = 12.5f
            setPadding(dp(16), dp(12), dp(16), dp(12))
        }
        AlertDialog.Builder(this)
            .setTitle("Import Preset Code")
            .setView(input)
            .setPositiveButton("Apply") { _, _ ->
                val ok = ShieroPrefs.importPresetCode(this, input.text.toString())
                if (ok) {
                    Toast.makeText(this, "Preset applied!", Toast.LENGTH_SHORT).show()
                    renderUI()
                } else {
                    Toast.makeText(this, "Invalid preset code", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun addChipGrid(
        options: List<Pair<String, String>>,
        selectedKey: String,
        theme: UiTheme,
        onSelect: (String) -> Unit
    ) {
        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(16) }
        }
        options.chunked(2).forEach { pair ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(8) }
            }
            pair.forEachIndexed { idx, (key, label) ->
                val selected = key == selectedKey
                row.addView(Button(this).apply {
                    text = if (selected) "● $label" else label
                    isAllCaps = false
                    textSize = 12.5f
                    typeface = if (selected) Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) else Typeface.MONOSPACE
                    setTextColor(if (selected) theme.accent else theme.text)
                    background = roundedBg(
                        if (selected) theme.surfaceAlt else theme.surface,
                        if (selected) theme.accent else theme.border,
                        11,
                        if (selected) 2 else 1
                    )
                    setPadding(dp(10), dp(10), dp(10), dp(10))
                    stateListAnimator = null
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                        if (idx == 0 && pair.size == 2) marginEnd = dp(8)
                    }
                    setOnClickListener { onSelect(key) }
                })
            }
            if (pair.size == 1) {
                row.addView(View(this).apply {
                    layoutParams = LinearLayout.LayoutParams(0, 1, 1f)
                })
            }
            wrapper.addView(row)
        }
        contentContainer.addView(wrapper)
    }

    private fun addPaletteGrid(
        palettes: List<ShieroPalette>,
        selectedKey: String,
        theme: UiTheme,
        onSelect: (String) -> Unit
    ) {
        val wrapper = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(16) }
        }
        palettes.chunked(2).forEach { pair ->
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(8) }
            }
            pair.forEachIndexed { idx, pal ->
                val selected = pal.key == selectedKey
                val card = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    background = roundedBg(
                        if (selected) theme.surfaceAlt else theme.surface,
                        if (selected) theme.accent else theme.border,
                        11,
                        if (selected) 2 else 1
                    )
                    setPadding(dp(11), dp(11), dp(11), dp(11))
                    layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                        if (idx == 0 && pair.size == 2) marginEnd = dp(8)
                    }
                    setOnClickListener { onSelect(pal.key) }
                }
                val dots = LinearLayout(this).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER_VERTICAL
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.WRAP_CONTENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT
                    ).apply { marginEnd = dp(8) }
                }
                listOf(pal.bg, pal.fur, pal.accent).forEach { c ->
                    dots.addView(View(this).apply {
                        background = roundedBg(c, theme.border, 8)
                        layoutParams = LinearLayout.LayoutParams(dp(11), dp(11)).apply { marginEnd = dp(3) }
                    })
                }
                card.addView(dots)
                card.addView(TextView(this).apply {
                    text = pal.name
                    textSize = 12f
                    typeface = if (selected) Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) else Typeface.MONOSPACE
                    setTextColor(if (selected) theme.accent else theme.text)
                    maxLines = 1
                })
                row.addView(card)
            }
            wrapper.addView(row)
        }
        contentContainer.addView(wrapper)
    }

    private fun addSegmentedRow(
        options: List<Pair<String, String>>,
        selectedKey: String,
        theme: UiTheme,
        onSelect: (String) -> Unit
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(14) }
        }
        options.forEachIndexed { idx, (key, label) ->
            val selected = key == selectedKey
            row.addView(Button(this).apply {
                text = label
                isAllCaps = false
                textSize = 12f
                typeface = if (selected) Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) else Typeface.MONOSPACE
                setTextColor(if (selected) theme.accent else theme.text)
                background = roundedBg(
                    if (selected) theme.surfaceAlt else theme.surface,
                    if (selected) theme.accent else theme.border,
                    10,
                    if (selected) 2 else 1
                )
                setPadding(dp(6), dp(10), dp(6), dp(10))
                stateListAnimator = null
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    if (idx < options.lastIndex) marginEnd = dp(8)
                }
                setOnClickListener { onSelect(key) }
            })
        }
        contentContainer.addView(row)
    }

    private fun addOptionList(
        options: List<Pair<String, String>>,
        selectedKey: String,
        theme: UiTheme,
        onSelect: (String) -> Unit
    ) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(16) }
        }
        options.forEach { (key, label) ->
            val selected = key == selectedKey
            box.addView(Button(this).apply {
                text = if (selected) "●  $label" else "○  $label"
                isAllCaps = false
                textSize = 12.5f
                gravity = Gravity.START or Gravity.CENTER_VERTICAL
                typeface = if (selected) Typeface.create(Typeface.MONOSPACE, Typeface.BOLD) else Typeface.MONOSPACE
                setTextColor(if (selected) theme.accent else theme.text)
                background = roundedBg(
                    if (selected) theme.surfaceAlt else theme.surface,
                    if (selected) theme.accent else theme.border,
                    11,
                    if (selected) 2 else 1
                )
                setPadding(dp(14), dp(11), dp(14), dp(11))
                stateListAnimator = null
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(8) }
                setOnClickListener { onSelect(key) }
            })
        }
        contentContainer.addView(box)
    }

    private fun addSwatchRow(
        parent: LinearLayout,
        hexList: List<String>,
        currentHex: String,
        theme: UiTheme,
        onPick: (String) -> Unit
    ) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10) }
        }
        hexList.forEach { hex ->
            val active = currentHex.equals(hex, ignoreCase = true)
            val dot = View(this).apply {
                background = roundedBg(
                    Color.parseColor(hex),
                    if (active) theme.accent else theme.border,
                    16,
                    if (active) 2 else 1
                )
                layoutParams = LinearLayout.LayoutParams(dp(30), dp(30)).apply { marginEnd = dp(9) }
                setOnClickListener { onPick(hex) }
            }
            row.addView(dot)
        }
        parent.addView(row)
    }

    private fun makeHexField(
        parent: LinearLayout,
        hintText: String,
        initial: String,
        theme: UiTheme
    ): EditText {
        val field = EditText(this).apply {
            setText(initial)
            hint = hintText
            setHintTextColor(theme.muted)
            setTextColor(theme.text)
            typeface = Typeface.MONOSPACE
            textSize = 12.5f
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            background = roundedBg(theme.bg, theme.border, 9)
            setPadding(dp(11), dp(8), dp(11), dp(8))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(7) }
        }
        parent.addView(field)
        return field
    }

    private fun addSliderRow(
        label: String,
        current: Int,
        minVal: Int,
        maxVal: Int,
        theme: UiTheme,
        onChanged: (Int) -> Unit
    ) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(theme.surface, theme.border, 12)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(14) }
        }
        val title = TextView(this).apply {
            text = "$label: ${current}%"
            textSize = 12.5f
            typeface = Typeface.MONOSPACE
            setTextColor(theme.text)
        }
        val bar = SeekBar(this).apply {
            max = maxVal - minVal
            progress = (current - minVal).coerceIn(0, maxVal - minVal)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                    val v = minVal + progress
                    title.text = "$label: ${v}%"
                    if (fromUser) onChanged(v)
                }
                override fun onStartTrackingTouch(seekBar: SeekBar?) = Unit
                override fun onStopTrackingTouch(seekBar: SeekBar?) = Unit
            })
        }
        box.addView(title)
        box.addView(bar)
        contentContainer.addView(box)
    }

    private fun addToggleRow(
        label: String,
        subtitle: String,
        checked: Boolean,
        theme: UiTheme,
        onToggle: (Boolean) -> Unit
    ) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(theme.surface, theme.border, 12)
            setPadding(dp(14), dp(11), dp(14), dp(11))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(9) }
        }
        val textCol = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = dp(10)
            }
        }
        textCol.addView(TextView(this).apply {
            text = label
            textSize = 13f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setTextColor(theme.text)
        })
        textCol.addView(TextView(this).apply {
            text = subtitle
            textSize = 11f
            setTextColor(theme.muted)
            setPadding(0, dp(2), 0, 0)
        })
        box.addView(textCol)
        box.addView(Switch(this).apply {
            isChecked = checked
            setOnCheckedChangeListener { _, isChecked -> onToggle(isChecked) }
        })
        contentContainer.addView(box)
    }

    private fun addSectionTitle(title: String, color: Int) {
        contentContainer.addView(TextView(this).apply {
            text = title
            textSize = 11.5f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            setTextColor(color)
            setPadding(dp(2), dp(4), 0, dp(8))
        })
    }

    private fun openLiveWallpaperPicker() {
        val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
            putExtra(
                WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                ComponentName(this@MainActivity, ShieroWallpaperService::class.java)
            )
        }
        try {
            startActivity(intent)
        } catch (_: Exception) {
            startActivity(Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER))
        }
    }

    // Live interactive ASCII mini-preview canvas inside Settings
    private inner class ShieroPreviewView(
        context: Context,
        private val showLockMode: Boolean
    ) : View(context) {

        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.MONOSPACE
            textAlign = Paint.Align.LEFT
        }
        private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = dp(1).toFloat()
        }
        private val scanPaint = Paint().apply { strokeWidth = 1f }
        private val rect = RectF()
        private var happyPet = false

        init {
            setOnClickListener {
                happyPet = true
                invalidate()
                postDelayed({
                    happyPet = false
                    invalidate()
                }, 1400L)
            }
        }

        override fun onDraw(canvas: Canvas) {
            super.onDraw(canvas)
            val w = width.toFloat()
            val h = height.toFloat()
            if (w <= 0f || h <= 0f) return

            val palette = ShieroPrefs.getPalette(context)
            val companion = ShieroPrefs.getCompanion(context)
            val coat = ShieroPrefs.getCoatPattern(context)
            val acc = ShieroPrefs.getAccessory(context)
            val lockPose = ShieroPrefs.getLockPose(context)
            val lockAmoled = ShieroPrefs.isLockAmoledDim(context)
            val lockNote = ShieroPrefs.getLockNote(context)
            val crt = ShieroPrefs.isCrtEnabled(context)
            val showCaption = ShieroPrefs.isShowCaption(context)
            val name = ShieroPrefs.getCatName(context)

            val isLockPreview = showLockMode && ShieroPrefs.isLockSleepEnabled(context)
            val radius = dp(14).toFloat()
            rect.set(dp(1).toFloat(), dp(1).toFloat(), w - dp(1), h - dp(1))

            bgPaint.color = if (isLockPreview && lockAmoled) Color.BLACK else palette.bg
            canvas.drawRoundRect(rect, radius, radius, bgPaint)

            // Subtle ambient dot grid
            paint.textSize = dp(8).toFloat()
            paint.color = palette.bgDot
            paint.alpha = 180
            var gy = dp(16).toFloat()
            while (gy < h - dp(8)) {
                var gx = dp(16).toFloat()
                while (gx < w - dp(8)) {
                    canvas.drawText("·", gx, gy, paint)
                    gx += dp(26).toFloat()
                }
                gy += dp(22).toFloat()
            }
            paint.alpha = 255

            val art = when {
                isLockPreview && lockPose == "loaf" -> ShieroArt.loafArt
                isLockPreview && lockPose == "peeker" -> ShieroArt.peekerArt
                else -> ShieroArt.getMainArt(companion)
            }
            val rows = art.size
            val cols = art[0].length

            val availH = if (isLockPreview && lockPose == "peeker") h * 0.72f else h * 0.76f
            val fontSize = min((w * 0.80f) / (cols * 0.62f), availH / (rows * 1.16f)).coerceIn(6f, 16f)
            paint.textSize = fontSize
            val cellW = paint.measureText("M")
            val cellH = fontSize * 1.15f
            val artW = cols * cellW
            val artH = rows * cellH

            val ox = (w - artW) * 0.5f
            val oy = if (isLockPreview && lockPose == "peeker") {
                h - artH + cellH * 0.8f
            } else {
                (h - artH) * 0.5f + cellH * 0.6f
            }

            // Mock subtle lock screen clock when on Lock tab
            if (isLockPreview) {
                paint.textSize = dp(11).toFloat()
                paint.color = palette.whisker
                paint.alpha = 140
                val clk = "12:45"
                canvas.drawText(clk, (w - paint.measureText(clk)) * 0.5f, dp(20).toFloat(), paint)
                paint.textSize = fontSize
            }

            val furAlpha = if (isLockPreview && lockAmoled) 190 else 255
            for (r in art.indices) {
                val line = art[r]
                for (c in line.indices) {
                    val ch = line[c]
                    if (ch == ' ') continue
                    paint.color = ShieroArt.getCharColor(ch, r, c, palette, coat, companion)
                    paint.alpha = furAlpha
                    canvas.drawText(ch.toString(), ox + c * cellW, oy + r * cellH, paint)
                }
            }
            paint.alpha = 255

            // Preview Eyes
            if (!(isLockPreview && lockPose == "loaf")) {
                listOf(13, 30).forEach { col ->
                    val ex = ox + (col - 2) * cellW
                    val ey = oy + 12 * cellH
                    if (happyPet) {
                        paint.color = palette.iris
                        canvas.drawText(".---.", ex, ey, paint)
                    } else {
                        paint.color = palette.iris
                        canvas.drawText("▓▓▓", ex + cellW * 0.7f, ey, paint)
                        paint.color = palette.pupil
                        canvas.drawText("█", ex + cellW * 1.7f, ey, paint)
                    }
                }
                if (!isLockPreview && acc != "none") {
                    paint.color = if (acc == "crown") palette.iris else palette.accent
                    ShieroArt.getAccessoryOverlays(acc).forEach { (rOff, cOff, txt) ->
                        canvas.drawText(txt, ox + cOff * cellW, oy + rOff * cellH, paint)
                    }
                }
            } else {
                paint.color = palette.accent
                canvas.drawText(if (happyPet) "▓█▓" else "z Z", ox + 30 * cellW, oy + 3 * cellH, paint)
            }

            if (happyPet) {
                paint.color = palette.heart
                paint.textSize = dp(12).toFloat()
                canvas.drawText("♥  ✦  ♡", w * 0.68f, dp(26).toFloat(), paint)
            }

            // Preview Caption
            if (showCaption) {
                paint.textSize = dp(9).toFloat()
                paint.color = palette.whisker
                paint.alpha = 165
                val cap = when {
                    happyPet -> "~ purr... ${name.lowercase()} likes that ~"
                    isLockPreview && lockNote.isNotEmpty() -> lockNote
                    isLockPreview -> "z z z · ${name.lowercase()}"
                    else -> name.lowercase().toCharArray().joinToString(" ")
                }
                canvas.drawText(cap, (w - paint.measureText(cap)) * 0.5f, h - dp(8).toFloat(), paint)
                paint.alpha = 255
            }

            // Corner Badge
            paint.textSize = dp(9).toFloat()
            paint.color = palette.accent
            paint.alpha = 180
            val badge = if (isLockPreview) "LOCK PREVIEW · tap" else "LIVE PREVIEW · tap"
            canvas.drawText(badge, dp(12).toFloat(), dp(16).toFloat(), paint)
            paint.alpha = 255

            if (crt) {
                scanPaint.color = if (palette.isLight) Color.argb(14, 0, 0, 0) else Color.argb(34, 0, 0, 0)
                var sy = dp(2).toFloat()
                while (sy < h - dp(2)) {
                    canvas.drawLine(dp(2).toFloat(), sy, w - dp(2), sy, scanPaint)
                    sy += 4f
                }
            }

            borderPaint.color = if (palette.isLight) Color.parseColor("#C9C0B0") else Color.parseColor("#2E3645")
            canvas.drawRoundRect(rect, radius, radius, borderPaint)
        }
    }
}
