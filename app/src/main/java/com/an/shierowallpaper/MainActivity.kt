package com.an.shierowallpaper

import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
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

class MainActivity : Activity() {

    private var activeTab = 0 // 0 = Home, 1 = Lock Screen, 2 = System
    private val tabScrollY = intArrayOf(0, 0, 0)
    private var currentScrollView: ScrollView? = null
    private lateinit var contentContainer: LinearLayout

    // Swipe gesture tracking
    private var downX = 0f
    private var downY = 0f
    private var swipingSeekBar = false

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

    private fun roundedBg(fillColor: Int, strokeColor: Int, radiusDp: Int = 12): GradientDrawable =
        GradientDrawable().apply {
            setColor(fillColor)
            setStroke(dp(1), strokeColor)
            cornerRadius = dp(radiusDp).toFloat()
        }

    private fun renderUI(preserveScroll: Boolean = true) {
        if (preserveScroll) {
            tabScrollY[activeTab] = currentScrollView?.scrollY ?: tabScrollY[activeTab]
        }

        val prefs = getSharedPreferences(ShieroPrefs.PREFS_NAME, Context.MODE_PRIVATE)
        val palette = ShieroPrefs.getPalette(this)
        val catName = ShieroPrefs.getCatName(this)

        val surfaceColor = Color.parseColor("#181B22")
        val borderColor = Color.parseColor("#2E3542")
        val textColor = Color.parseColor("#DCE3EC")
        val mutedColor = Color.parseColor("#8A95A5")

        val outer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(palette.bg)
        }

        // Pinned top header + 3-tab bar
        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(42), dp(20), dp(12))
            setBackgroundColor(palette.bg)
        }
        header.addView(TextView(this).apply {
            text = "$catName ASCII v2.3"
            textSize = 20f
            typeface = Typeface.MONOSPACE
            setTextColor(textColor)
        })
        header.addView(TextView(this).apply {
            text = "Swipe left/right to switch tabs"
            textSize = 11.5f
            setTextColor(mutedColor)
            setPadding(0, dp(2), 0, dp(12))
        })

        val tabBar = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            background = roundedBg(surfaceColor, borderColor, 12)
            setPadding(dp(4), dp(4), dp(4), dp(4))
        }
        val tabLabels = listOf("Home", "Lock Screen", "System")
        tabLabels.forEachIndexed { idx, label ->
            val selected = idx == activeTab
            tabBar.addView(Button(this).apply {
                text = label
                isAllCaps = false
                textSize = 12.5f
                typeface = Typeface.MONOSPACE
                setTextColor(if (selected) palette.bg else mutedColor)
                background = if (selected) roundedBg(palette.accent, palette.accent, 9) else null
                setPadding(dp(6), dp(8), dp(6), dp(8))
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
                setOnClickListener { switchTab(idx) }
            })
        }
        header.addView(tabBar)
        outer.addView(header)

        // Scrollable tab content (preserves scrollY cleanly!)
        val scroll = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f)
            isFillViewport = true
        }
        currentScrollView = scroll

        contentContainer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(8), dp(20), dp(24))
        }

        when (activeTab) {
            0 -> buildHomeTab(prefs, palette, surfaceColor, borderColor, textColor, mutedColor)
            1 -> buildLockTab(prefs, palette, surfaceColor, borderColor, textColor, mutedColor)
            else -> buildSystemTab(prefs, palette, surfaceColor, borderColor, textColor, mutedColor)
        }

        scroll.addView(contentContainer)
        outer.addView(scroll)

        // Sticky bottom Apply button
        val footer = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(10), dp(20), dp(18))
            setBackgroundColor(palette.bg)
        }
        footer.addView(Button(this).apply {
            text = "Set as Live Wallpaper"
            isAllCaps = false
            textSize = 14.5f
            typeface = Typeface.MONOSPACE
            setTextColor(palette.bg)
            background = roundedBg(palette.accent, palette.accent, 14)
            setPadding(dp(16), dp(13), dp(16), dp(13))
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
        surfaceColor: Int,
        borderColor: Int,
        textColor: Int,
        mutedColor: Int
    ) {
        val catName = ShieroPrefs.getCatName(this)
        val currentCoat = ShieroPrefs.getCoatPattern(this)
        val currentAcc = ShieroPrefs.getAccessory(this)
        val currentFx = ShieroPrefs.getFxMode(this)
        val currentScale = ShieroPrefs.getScaleKey(this)
        val homeYPct = ShieroPrefs.getHomeYPct(this)

        addSectionTitle("CAT NAME", mutedColor)
        val nameRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(18) }
        }
        val nameInput = EditText(this).apply {
            setText(catName)
            hint = "Shiero"
            setHintTextColor(mutedColor)
            setTextColor(textColor)
            typeface = Typeface.MONOSPACE
            textSize = 14f
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
            background = roundedBg(surfaceColor, borderColor, 10)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginEnd = dp(8)
            }
        }
        nameRow.addView(nameInput)
        nameRow.addView(Button(this).apply {
            text = "Save"
            isAllCaps = false
            typeface = Typeface.MONOSPACE
            setTextColor(palette.bg)
            background = roundedBg(palette.accent, palette.accent, 10)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            setOnClickListener {
                val cleaned = nameInput.text.toString().trim().ifEmpty { "Shiero" }.take(18)
                prefs.edit().putString(ShieroPrefs.KEY_CAT_NAME, cleaned).apply()
                Toast.makeText(this@MainActivity, "Saved: $cleaned", Toast.LENGTH_SHORT).show()
                renderUI()
            }
        })
        contentContainer.addView(nameRow)

        addSectionTitle("CAT COAT PATTERN", mutedColor)
        addOptionList(ShieroPrefs.COAT_PATTERNS, currentCoat, palette, surfaceColor, borderColor, textColor) { key ->
            prefs.edit().putString(ShieroPrefs.KEY_COAT, key).apply()
            renderUI()
        }

        addSectionTitle("ASCII ACCESSORY", mutedColor)
        addOptionList(ShieroPrefs.ACCESSORIES, currentAcc, palette, surfaceColor, borderColor, textColor) { key ->
            prefs.edit().putString(ShieroPrefs.KEY_ACCESSORY, key).apply()
            renderUI()
        }

        addSectionTitle("PALETTE PRESET", mutedColor)
        addOptionList(
            ShieroPrefs.PALETTES.map { it.key to it.name },
            palette.key,
            palette,
            surfaceColor,
            borderColor,
            textColor
        ) { key ->
            prefs.edit().putString(ShieroPrefs.KEY_PALETTE, key).apply()
            renderUI()
        }

        addSectionTitle("QUICK COLOR SWATCHES & CUSTOM HEX", mutedColor)
        val bgInput = makeHexField("Background (e.g. #000000 for AMOLED)", prefs.getString(ShieroPrefs.KEY_CUSTOM_BG, "").orEmpty(), surfaceColor, borderColor, textColor, mutedColor)
        addSwatchRow(ShieroPrefs.BG_SWATCHES, borderColor) { hex ->
            prefs.edit().putString(ShieroPrefs.KEY_CUSTOM_BG, hex).apply()
            renderUI()
        }
        val furInput = makeHexField("Fur color (e.g. #C4B6A6)", prefs.getString(ShieroPrefs.KEY_CUSTOM_FUR, "").orEmpty(), surfaceColor, borderColor, textColor, mutedColor)
        addSwatchRow(ShieroPrefs.FUR_SWATCHES, borderColor) { hex ->
            prefs.edit().putString(ShieroPrefs.KEY_CUSTOM_FUR, hex).apply()
            renderUI()
        }
        val irisInput = makeHexField("Eye color (e.g. #D8A85C)", prefs.getString(ShieroPrefs.KEY_CUSTOM_IRIS, "").orEmpty(), surfaceColor, borderColor, textColor, mutedColor)
        addSwatchRow(ShieroPrefs.IRIS_SWATCHES, borderColor) { hex ->
            prefs.edit().putString(ShieroPrefs.KEY_CUSTOM_IRIS, hex).apply()
            renderUI()
        }
        val accentInput = makeHexField("Accent / Accessories (e.g. #A6C4B5)", prefs.getString(ShieroPrefs.KEY_CUSTOM_ACCENT, "").orEmpty(), surfaceColor, borderColor, textColor, mutedColor)
        addSwatchRow(ShieroPrefs.ACCENT_SWATCHES, borderColor) { hex ->
            prefs.edit().putString(ShieroPrefs.KEY_CUSTOM_ACCENT, hex).apply()
            renderUI()
        }

        val colorBtnRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(20) }
        }
        colorBtnRow.addView(Button(this).apply {
            text = "Apply Hex"
            isAllCaps = false
            typeface = Typeface.MONOSPACE
            setTextColor(palette.bg)
            background = roundedBg(palette.accent, palette.accent, 10)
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
            setTextColor(textColor)
            background = roundedBg(surfaceColor, borderColor, 10)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 0.6f)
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
        contentContainer.addView(colorBtnRow)

        addSectionTitle("HOME SCREEN AMBIENT FX", mutedColor)
        addOptionList(ShieroPrefs.FX_MODES, currentFx, palette, surfaceColor, borderColor, textColor) { key ->
            prefs.edit().putString(ShieroPrefs.KEY_FX, key).apply()
            renderUI()
        }

        addSectionTitle("SIZE & HOME POSITION", mutedColor)
        val scaleRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(12) }
        }
        ShieroPrefs.SCALE_OPTIONS.forEach { (key, label) ->
            val selected = key == currentScale
            scaleRow.addView(Button(this).apply {
                text = label
                isAllCaps = false
                typeface = Typeface.MONOSPACE
                setTextColor(if (selected) palette.accent else textColor)
                background = roundedBg(surfaceColor, if (selected) palette.accent else borderColor, 10)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(8) }
                setOnClickListener {
                    prefs.edit().putString(ShieroPrefs.KEY_SCALE, key).apply()
                    renderUI()
                }
            })
        }
        contentContainer.addView(scaleRow)

        addSliderRow("Home Screen Height", homeYPct, 25, 75, surfaceColor, borderColor, textColor) { pct ->
            prefs.edit().putInt(ShieroPrefs.KEY_HOME_Y, pct).apply()
        }
    }

    private fun buildLockTab(
        prefs: android.content.SharedPreferences,
        palette: ShieroPalette,
        surfaceColor: Int,
        borderColor: Int,
        textColor: Int,
        mutedColor: Int
    ) {
        val lockSleepOn = ShieroPrefs.isLockSleepEnabled(this)
        val lockPose = ShieroPrefs.getLockPose(this)
        val lockAmoled = ShieroPrefs.isLockAmoledDim(this)
        val lockFx = ShieroPrefs.getLockFxMode(this)
        val lockYPct = ShieroPrefs.getLockYPct(this)
        val lockNote = ShieroPrefs.getLockNote(this)

        contentContainer.addView(TextView(this).apply {
            text = "Apply the wallpaper to Home & Lock screen so Shiero transforms automatically when your phone locks."
            textSize = 12.5f
            setTextColor(mutedColor)
            setPadding(0, 0, 0, dp(14))
        })

        addToggleRow("Enable Custom Lock Screen Mode", lockSleepOn, surfaceColor, borderColor, textColor) { checked ->
            prefs.edit().putBoolean(ShieroPrefs.KEY_LOCK_SLEEP, checked).apply()
        }
        addToggleRow("AMOLED Lock Screen Dimmer (#000000)", lockAmoled, surfaceColor, borderColor, textColor) { checked ->
            prefs.edit().putBoolean(ShieroPrefs.KEY_LOCK_AMOLED, checked).apply()
        }

        addSectionTitle("LOCK SCREEN POSE", mutedColor)
        addOptionList(ShieroPrefs.LOCK_POSES, lockPose, palette, surfaceColor, borderColor, textColor) { key ->
            prefs.edit().putString(ShieroPrefs.KEY_LOCK_POSE, key).apply()
            renderUI()
        }

        addSectionTitle("LOCK SCREEN AMBIENT FX", mutedColor)
        addOptionList(ShieroPrefs.LOCK_FX_MODES, lockFx, palette, surfaceColor, borderColor, textColor) { key ->
            prefs.edit().putString(ShieroPrefs.KEY_LOCK_FX, key).apply()
            renderUI()
        }

        addSectionTitle("LOCK SCREEN POSITION", mutedColor)
        addSliderRow("Lock Screen Height", lockYPct, 35, 80, surfaceColor, borderColor, textColor) { pct ->
            prefs.edit().putInt(ShieroPrefs.KEY_LOCK_Y, pct).apply()
        }

        addSectionTitle("CUSTOM LOCK SCREEN NOTE (OPTIONAL)", mutedColor)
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
            setHintTextColor(mutedColor)
            setTextColor(textColor)
            typeface = Typeface.MONOSPACE
            textSize = 13f
            inputType = InputType.TYPE_CLASS_TEXT
            background = roundedBg(surfaceColor, borderColor, 10)
            setPadding(dp(12), dp(10), dp(12), dp(10))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(8) }
        }
        noteRow.addView(noteInput)
        noteRow.addView(Button(this).apply {
            text = "Save"
            isAllCaps = false
            typeface = Typeface.MONOSPACE
            setTextColor(palette.bg)
            background = roundedBg(palette.accent, palette.accent, 10)
            setPadding(dp(14), dp(10), dp(14), dp(10))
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
        surfaceColor: Int,
        borderColor: Int,
        textColor: Int,
        mutedColor: Int
    ) {
        val currentFps = ShieroPrefs.getFpsCap(this)
        val showCaption = ShieroPrefs.isShowCaption(this)
        val tiltOn = ShieroPrefs.isTiltEnabled(this)
        val batteryMoodOn = ShieroPrefs.isBatteryMoodEnabled(this)

        addSectionTitle("FPS CAP (BATTERY SAVER)", mutedColor)
        val fpsRow = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(18) }
        }
        ShieroPrefs.FPS_OPTIONS.forEach { fps ->
            val selected = fps == currentFps
            fpsRow.addView(Button(this).apply {
                text = "$fps FPS"
                isAllCaps = false
                typeface = Typeface.MONOSPACE
                setTextColor(if (selected) palette.accent else textColor)
                background = roundedBg(surfaceColor, if (selected) palette.accent else borderColor, 10)
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply { marginEnd = dp(8) }
                setOnClickListener {
                    prefs.edit().putInt(ShieroPrefs.KEY_FPS, fps).apply()
                    renderUI()
                }
            })
        }
        contentContainer.addView(fpsRow)

        addSectionTitle("BEHAVIOR & SENSORS", mutedColor)
        addToggleRow("Show Name / Mood Caption", showCaption, surfaceColor, borderColor, textColor) { checked ->
            prefs.edit().putBoolean(ShieroPrefs.KEY_SHOW_CAPTION, checked).apply()
        }
        addToggleRow("Tilt Eyes (Gyroscope / Gravity)", tiltOn, surfaceColor, borderColor, textColor) { checked ->
            prefs.edit().putBoolean(ShieroPrefs.KEY_TILT, checked).apply()
        }
        addToggleRow("Battery-Aware Moods (<=15% / Charging)", batteryMoodOn, surfaceColor, borderColor, textColor) { checked ->
            prefs.edit().putBoolean(ShieroPrefs.KEY_BATTERY_MOOD, checked).apply()
        }

        addSectionTitle("TIPS", mutedColor)
        contentContainer.addView(TextView(this).apply {
            text = "• Tap cat to pet (purr hearts)\n• Double-tap empty space to toss a yarn ball\n• Swipe launcher pages for subtle parallax\n• Rendering pauses automatically when screen is off"
            textSize = 12.5f
            setTextColor(mutedColor)
            setPadding(dp(4), 0, dp(4), dp(20))
        })

        contentContainer.addView(Button(this).apply {
            text = "Reset All Settings to Defaults"
            isAllCaps = false
            typeface = Typeface.MONOSPACE
            setTextColor(palette.heart)
            background = roundedBg(surfaceColor, borderColor, 10)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            setOnClickListener {
                prefs.edit().clear().apply()
                Toast.makeText(this@MainActivity, "Reset to defaults", Toast.LENGTH_SHORT).show()
                renderUI(preserveScroll = false)
            }
        })
    }

    private fun addOptionList(
        options: List<Pair<String, String>>,
        selectedKey: String,
        palette: ShieroPalette,
        surfaceColor: Int,
        borderColor: Int,
        textColor: Int,
        onSelect: (String) -> Unit
    ) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(18) }
        }
        options.forEach { (key, label) ->
            val selected = key == selectedKey
            box.addView(Button(this).apply {
                text = if (selected) "●  $label" else "○  $label"
                isAllCaps = false
                gravity = Gravity.START or Gravity.CENTER_VERTICAL
                typeface = Typeface.MONOSPACE
                setTextColor(if (selected) palette.accent else textColor)
                background = roundedBg(surfaceColor, if (selected) palette.accent else borderColor, 10)
                setPadding(dp(14), dp(10), dp(14), dp(10))
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { bottomMargin = dp(8) }
                setOnClickListener { onSelect(key) }
            })
        }
        contentContainer.addView(box)
    }

    private fun addSwatchRow(hexList: List<String>, borderColor: Int, onPick: (String) -> Unit) {
        val row = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(12) }
        }
        hexList.forEach { hex ->
            val dot = View(this).apply {
                background = roundedBg(Color.parseColor(hex), borderColor, 16)
                layoutParams = LinearLayout.LayoutParams(dp(32), dp(32)).apply { marginEnd = dp(10) }
                setOnClickListener { onPick(hex) }
            }
            row.addView(dot)
        }
        contentContainer.addView(row)
    }

    private fun addSliderRow(
        label: String,
        current: Int,
        minVal: Int,
        maxVal: Int,
        surfaceColor: Int,
        borderColor: Int,
        textColor: Int,
        onChanged: (Int) -> Unit
    ) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(surfaceColor, borderColor, 12)
            setPadding(dp(14), dp(10), dp(14), dp(10))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(12) }
        }
        val title = TextView(this).apply {
            text = "$label: ${current}%"
            textSize = 13f
            typeface = Typeface.MONOSPACE
            setTextColor(textColor)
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

    private fun makeHexField(
        hintText: String,
        initial: String,
        surfaceColor: Int,
        borderColor: Int,
        textColor: Int,
        mutedColor: Int
    ): EditText {
        val field = EditText(this).apply {
            setText(initial)
            hint = hintText
            setHintTextColor(mutedColor)
            setTextColor(textColor)
            typeface = Typeface.MONOSPACE
            textSize = 13f
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            background = roundedBg(surfaceColor, borderColor, 10)
            setPadding(dp(12), dp(9), dp(12), dp(9))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(8) }
        }
        contentContainer.addView(field)
        return field
    }

    private fun addToggleRow(
        label: String,
        checked: Boolean,
        surfaceColor: Int,
        borderColor: Int,
        textColor: Int,
        onToggle: (Boolean) -> Unit
    ) {
        val box = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(surfaceColor, borderColor, 12)
            setPadding(dp(14), dp(12), dp(14), dp(12))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(10) }
        }
        box.addView(TextView(this).apply {
            text = label
            textSize = 13.5f
            typeface = Typeface.MONOSPACE
            setTextColor(textColor)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        box.addView(Switch(this).apply {
            isChecked = checked
            setOnCheckedChangeListener { _, isChecked -> onToggle(isChecked) }
        })
        contentContainer.addView(box)
    }

    private fun addSectionTitle(title: String, color: Int) {
        contentContainer.addView(TextView(this).apply {
            text = title
            textSize = 12f
            typeface = Typeface.MONOSPACE
            setTextColor(color)
            setPadding(0, dp(4), 0, dp(8))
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
}
