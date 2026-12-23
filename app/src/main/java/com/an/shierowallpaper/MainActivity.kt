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
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {

    private lateinit var rootLayout: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        renderUI()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    private fun roundedBg(fillColor: Int, strokeColor: Int, radiusDp: Int = 12): GradientDrawable =
        GradientDrawable().apply {
            setColor(fillColor)
            setStroke(dp(1), strokeColor)
            cornerRadius = dp(radiusDp).toFloat()
        }

    private fun renderUI() {
        val prefs = getSharedPreferences(ShieroPrefs.PREFS_NAME, Context.MODE_PRIVATE)
        val palette = ShieroPrefs.getPalette(this)
        val currentFx = ShieroPrefs.getFxMode(this)
        val currentFps = ShieroPrefs.getFpsCap(this)
        val tiltOn = ShieroPrefs.isTiltEnabled(this)
        val lockSleepOn = ShieroPrefs.isLockSleepEnabled(this)
        val batteryMoodOn = ShieroPrefs.isBatteryMoodEnabled(this)

        val surfaceColor = Color.parseColor("#181B22")
        val borderColor = Color.parseColor("#2E3542")
        val textColor = Color.parseColor("#DCE3EC")
        val mutedColor = Color.parseColor("#8A95A5")

        val scroll = ScrollView(this).apply {
            setBackgroundColor(palette.bg)
            isFillViewport = true
        }

        rootLayout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(44), dp(20), dp(36))
        }

        rootLayout.addView(TextView(this).apply {
            text = "Shiero ASCII Wallpaper v2"
            textSize = 22f
            typeface = Typeface.MONOSPACE
            setTextColor(textColor)
        })
        rootLayout.addView(TextView(this).apply {
            text = "Tap Shiero to pet him. Double-tap empty space to toss a bouncing yarn ball."
            textSize = 13f
            setTextColor(mutedColor)
            setPadding(0, dp(6), 0, dp(20))
        })

        rootLayout.addView(Button(this).apply {
            text = "Set Shiero as Live Wallpaper"
            isAllCaps = false
            textSize = 15f
            typeface = Typeface.MONOSPACE
            setTextColor(palette.bg)
            background = roundedBg(palette.accent, palette.accent, 14)
            setPadding(dp(16), dp(14), dp(16), dp(14))
            setOnClickListener { openLiveWallpaperPicker() }
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(24) }
        })

        addSectionTitle("PALETTE", mutedColor)
        val paletteRow = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(18) }
        }
        ShieroPrefs.PALETTES.forEach { p ->
            val selected = p.key == palette.key
            paletteRow.addView(Button(this).apply {
                text = if (selected) "●  ${p.name}" else "○  ${p.name}"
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
                setOnClickListener {
                    prefs.edit().putString(ShieroPrefs.KEY_PALETTE, p.key).apply()
                    renderUI()
                }
            })
        }
        rootLayout.addView(paletteRow)

        addSectionTitle("AMBIENT FX", mutedColor)
        val fxRow = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { bottomMargin = dp(18) }
        }
        ShieroPrefs.FX_MODES.forEach { (key, label) ->
            val selected = key == currentFx
            fxRow.addView(Button(this).apply {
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
                setOnClickListener {
                    prefs.edit().putString(ShieroPrefs.KEY_FX, key).apply()
                    renderUI()
                }
            })
        }
        rootLayout.addView(fxRow)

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
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginEnd = dp(8)
                }
                setOnClickListener {
                    prefs.edit().putInt(ShieroPrefs.KEY_FPS, fps).apply()
                    renderUI()
                }
            })
        }
        rootLayout.addView(fpsRow)

        addToggleRow("Tilt Eyes (Gyroscope / Gravity)", tiltOn, surfaceColor, borderColor, textColor) { checked ->
            prefs.edit().putBoolean(ShieroPrefs.KEY_TILT, checked).apply()
        }
        addToggleRow("Sleep on Lock Screen (Zzz)", lockSleepOn, surfaceColor, borderColor, textColor) { checked ->
            prefs.edit().putBoolean(ShieroPrefs.KEY_LOCK_SLEEP, checked).apply()
        }
        addToggleRow("Battery-Aware Moods (<=15% / Charging)", batteryMoodOn, surfaceColor, borderColor, textColor) { checked ->
            prefs.edit().putBoolean(ShieroPrefs.KEY_BATTERY_MOOD, checked).apply()
        }

        scroll.addView(rootLayout)
        setContentView(scroll)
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
            textSize = 14f
            typeface = Typeface.MONOSPACE
            setTextColor(textColor)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        box.addView(Switch(this).apply {
            isChecked = checked
            setOnCheckedChangeListener { _, isChecked -> onToggle(isChecked) }
        })
        rootLayout.addView(box)
    }

    private fun addSectionTitle(title: String, color: Int) {
        rootLayout.addView(TextView(this).apply {
            text = title
            textSize = 12f
            typeface = Typeface.MONOSPACE
            setTextColor(color)
            setPadding(0, 0, 0, dp(8))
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
