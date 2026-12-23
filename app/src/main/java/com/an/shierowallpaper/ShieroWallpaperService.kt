package com.an.shierowallpaper

import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.SharedPreferences
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.service.wallpaper.WallpaperService
import android.view.MotionEvent
import android.view.SurfaceHolder
import java.util.Calendar
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin
import kotlin.random.Random

class ShieroWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine = ShieroEngine()

    private data class Particle(
        var x: Float,
        var y: Float,
        var speed: Float,
        var phase: Float,
        var glyph: String,
        var bright: Boolean
    )

    private data class FloatingGlyph(
        var x: Float,
        var y: Float,
        var vx: Float,
        var vy: Float,
        var life: Float,
        var glyph: String
    )

    private data class YarnBall(
        var x: Float,
        var y: Float,
        var vx: Float,
        var vy: Float,
        var life: Float
    )

    private data class TailSegment(val row: Int, val col: Int, val text: String)

    inner class ShieroEngine : Engine(), SensorEventListener, SharedPreferences.OnSharedPreferenceChangeListener {

        private val handler = Handler(Looper.getMainLooper())
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = Typeface.MONOSPACE
            textAlign = Paint.Align.LEFT
        }
        private val bgPaint = Paint()

        private var keyguardManager: KeyguardManager? = null
        private var sensorManager: SensorManager? = null
        private var gravitySensor: Sensor? = null

        private var visible = false
        private var width = 0
        private var height = 0
        private var cellW = 12f
        private var cellH = 22f
        private var fontSize = 20f

        private var palette = ShieroPrefs.PALETTES.first()
        private var coatPattern = "tabby"
        private var accessory = "none"
        private var fxMode = "auto"
        private var fpsCap = 30
        private var tiltEnabled = true
        private var lockSleepEnabled = true
        private var lockPose = "loaf"
        private var lockAmoledDim = true
        private var lockFxMode = "stars"
        private var lockCustomNote = ""
        private var activeParticleMode = ""
        private var batteryMoodEnabled = true
        private var catName = "Shiero"
        private var showCaption = true
        private var scaleMultiplier = 1.0f
        private var homeYRatio = 0.50f
        private var lockYRatio = 0.63f

        private var batteryPct = 100
        private var isCharging = false
        private var lastBatteryPollMs = 0L

        private var touchX = 0f
        private var touchY = 0f
        private var touchActive = false
        private var lastTouchMs = 0L
        private var lastTapDownMs = 0L

        // Home screen swipe parallax
        private var swipeOffsetX = 0f
        private var targetSwipeOffsetX = 0f
        private var swipeGlanceX = 0f
        private var lastPageX = 0.5f

        private var tiltX = 0f
        private var tiltY = 0f

        private var lookX = 0f
        private var lookY = 0f
        private var targetLookX = 0f
        private var targetLookY = 0f
        private var dilation = 0f

        private var yOffsetRatio = 0.50f
        private var blinkProgress = 0f
        private var blinkDir = 0
        private var nextBlinkAt = SystemClock.uptimeMillis() + 2600L

        // Idle yawn, ear flick, paw bat
        private var yawnTimer = 0f
        private var nextYawnAt = SystemClock.uptimeMillis() + 18000L
        private var earFlickTimer = 0f
        private var earFlickSide = 0
        private var nextEarFlickAt = SystemClock.uptimeMillis() + 6500L
        private var pawBatTimer = 0f
        private var pawBatX = 0f
        private var pawBatY = 0f

        private var petTimer = 0f
        private var peekTimer = 0f
        private var nextZAt = 0L
        private var nextSparkAt = 0L

        private var yarnBall: YarnBall? = null

        private val catBounds = RectF()
        private val particles = mutableListOf<Particle>()
        private val hearts = mutableListOf<FloatingGlyph>()
        private val zzz = mutableListOf<FloatingGlyph>()

        private var lastFrameMs = SystemClock.uptimeMillis()

        private val catArt = arrayOf(
            "        /\\                        /\\            ",
            "       /  \\                      /  \\           ",
            "      / /\\ \\                    / /\\ \\          ",
            "     / /::\\ \\    _..----.._    / /::\\ \\         ",
            "    | |::::\\ `--'  \\\\||//  '--` /::::| |        ",
            "    | |:::::\\     \\\\\\||///     /:::::| |        ",
            "   /   \\:::::`-..__\\\\||//__..-':::::/   \\       ",
            "  /  ~~ `-.          ||          .-' ~~  \\      ",
            " |  ~~~    \\                    /    ~~~  |     ",
            " | ~~~      |                  |      ~~~ |     ",
            " |  ~~    .-----.          .-----.    ~~  |     ",
            " |   ~   /       \\        /       \\   ~   |     ",
            " |      |         |      |         |      |     ",
            " |   ~   \\       /        \\       /   ~   |     ",
            " |  ~~    '-----'    /\\    '-----'    ~~  |     ",
            "  \\  ~~~            \\  /            ~~~  /      ",
            "---\\  ~~             \\/             ~~  /---    ",
            " ---\\   ~       \\    ||    /       ~   /---     ",
            "  ---\\           `--'  `--'           /---      ",
            "      `.            ~~~~            .'          ",
            "        `-.  `-.____________.-'  .-'            ",
            "          /  ~~  \\        /  ~~  \\              ",
            "         /  ~~~   `------'   ~~~  \\             ",
            "        |   ~~   |        |   ~~   |            ",
            "        |  ~~~   |   ||   |   ~~~  |            "
        )


        private val loafArt = arrayOf(
            "             _..----.._                     ",
            "        /\\.-'  \\\\||//  '-.  /\\              ",
            "       /  \\    \\\\\\||///   \\/  \\             ",
            "      | :: \\_..__||__..__/ :: |             ",
            "     /  ~~                   ~~ \\           ",
            "    |  ~~~   ___      ___   ~~~  |          ",
            "    |  ~~   `---' /\\ `---'   ~~  |          ",
            "   --\\  ~        \\  /        ~  /--         ",
            "    --\\   ~   \\   \\/   /   ~   /--          ",
            "      .`-._    `--'`--'    _.-'.            ",
            "     /  ~~~`-.__________. -'~~~  \\   .~.    ",
            "    |   ~~~~    ~~~~~~    ~~~~    | / ~ )   ",
            "    |  ~~~~~   ~~~~~~~~   ~~~~~   || ~ /    ",
            "    |   ~~~~  (  )  (  )  ~~~~    |_/ ~/    ",
            "     \\________(__)__(__)_________/____/     "
        )

        private val peekerArt = arrayOf(
            "        /\\                        /\\            ",
            "       /  \\                      /  \\           ",
            "      / /\\ \\                    / /\\ \\          ",
            "     / /::\\ \\    _..----.._    / /::\\ \\         ",
            "    | |::::\\ `--'  \\\\||//  '--` /::::| |        ",
            "    | |:::::\\     \\\\\\||///     /:::::| |        ",
            "   /   \\:::::`-..__\\\\||//__..-':::::/   \\       ",
            "  /  ~~ `-.          ||          .-' ~~  \\      ",
            " |  ~~~    \\                    /    ~~~  |     ",
            " | ~~~      |                  |      ~~~ |     ",
            " |  ~~    .-----.          .-----.    ~~  |     ",
            " |   ~   /       \\        /       \\   ~   |     ",
            " |      |         |      |         |      |     ",
            " |   ~   \\       /        \\       /   ~   |     ",
            " |  ~~    '-----'    /\\    '-----'    ~~  |     "
        )

        private val catRows = catArt.size
        private val catCols = catArt[0].length

        private val tailSegments = listOf(
            TailSegment(19, 42, "  .~."),
            TailSegment(20, 41, " / ~ )"),
            TailSegment(21, 40, "| ~ /"),
            TailSegment(22, 38, "_/ ~/"),
            TailSegment(23, 36, "\\___/")
        )

        private val drawRunnable = object : Runnable {
            override fun run() {
                if (!visible) return
                drawFrame()
                val delayMs = (1000L / fpsCap.coerceIn(10, 60)).coerceAtLeast(16L)
                handler.postDelayed(this, delayMs)
            }
        }

        override fun onCreate(surfaceHolder: SurfaceHolder?) {
            super.onCreate(surfaceHolder)
            setTouchEventsEnabled(true)
            keyguardManager = getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
            sensorManager = getSystemService(Context.SENSOR_SERVICE) as? SensorManager
            gravitySensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
                ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

            val prefs = getSharedPreferences(ShieroPrefs.PREFS_NAME, Context.MODE_PRIVATE)
            prefs.registerOnSharedPreferenceChangeListener(this)
            reloadPrefs()
            pollBattery(SystemClock.uptimeMillis())
        }

        override fun onDestroy() {
            visible = false
            handler.removeCallbacks(drawRunnable)
            unregisterSensors()
            getSharedPreferences(ShieroPrefs.PREFS_NAME, Context.MODE_PRIVATE)
                .unregisterOnSharedPreferenceChangeListener(this)
            super.onDestroy()
        }

        override fun onSharedPreferenceChanged(sharedPreferences: SharedPreferences?, key: String?) {
            reloadPrefs()
            if (visible) {
                unregisterSensors()
                if (tiltEnabled) registerSensors()
            }
        }

        private fun reloadPrefs() {
            palette = ShieroPrefs.getPalette(this@ShieroWallpaperService)
            coatPattern = ShieroPrefs.getCoatPattern(this@ShieroWallpaperService)
            accessory = ShieroPrefs.getAccessory(this@ShieroWallpaperService)
            val newFx = ShieroPrefs.getFxMode(this@ShieroWallpaperService)
            fpsCap = ShieroPrefs.getFpsCap(this@ShieroWallpaperService)
            tiltEnabled = ShieroPrefs.isTiltEnabled(this@ShieroWallpaperService)
            lockSleepEnabled = ShieroPrefs.isLockSleepEnabled(this@ShieroWallpaperService)
            lockPose = ShieroPrefs.getLockPose(this@ShieroWallpaperService)
            lockAmoledDim = ShieroPrefs.isLockAmoledDim(this@ShieroWallpaperService)
            lockFxMode = ShieroPrefs.getLockFxMode(this@ShieroWallpaperService)
            lockCustomNote = ShieroPrefs.getLockNote(this@ShieroWallpaperService)
            batteryMoodEnabled = ShieroPrefs.isBatteryMoodEnabled(this@ShieroWallpaperService)
            catName = ShieroPrefs.getCatName(this@ShieroWallpaperService)
            showCaption = ShieroPrefs.isShowCaption(this@ShieroWallpaperService)
            homeYRatio = ShieroPrefs.getHomeYPct(this@ShieroWallpaperService) / 100f
            lockYRatio = ShieroPrefs.getLockYPct(this@ShieroWallpaperService) / 100f
            val newScale = ShieroPrefs.getScaleMultiplier(this@ShieroWallpaperService)
            if (newScale != scaleMultiplier) {
                scaleMultiplier = newScale
                if (width > 0 && height > 0) updateGridMetrics()
            }
            if (newFx != fxMode || particles.isEmpty()) {
                fxMode = newFx
                if (width > 0 && height > 0) initParticles()
            }
        }

        private fun pollBattery(now: Long) {
            if (now - lastBatteryPollMs < 15000L) return
            lastBatteryPollMs = now
            val statusIntent = registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED)) ?: return
            val level = statusIntent.getIntExtra(BatteryManager.EXTRA_LEVEL, 100)
            val scale = statusIntent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
            batteryPct = if (scale > 0) (level * 100) / scale else 100
            val status = statusIntent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            isCharging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                status == BatteryManager.BATTERY_STATUS_FULL
        }

        private fun updateGridMetrics() {
            val maxFontByW = (width * 0.90f) / (catCols * 0.62f)
            val maxFontByH = (height * 0.56f) / (catRows * 1.18f)
            fontSize = (min(maxFontByW, maxFontByH) * scaleMultiplier).coerceIn(12f, 52f)
            paint.textSize = fontSize
            cellW = paint.measureText("M")
            cellH = fontSize * 1.18f
        }

        override fun onSurfaceChanged(holder: SurfaceHolder?, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            this.width = width
            this.height = height
            updateGridMetrics()
            initParticles()
        }

        override fun onOffsetsChanged(
            xOffset: Float,
            yOffset: Float,
            xOffsetStep: Float,
            yOffsetStep: Float,
            xPixelOffset: Int,
            yPixelOffset: Int
        ) {
            super.onOffsetsChanged(xOffset, yOffset, xOffsetStep, yOffsetStep, xPixelOffset, yPixelOffset)
            val delta = xOffset - lastPageX
            lastPageX = xOffset
            targetSwipeOffsetX = (0.5f - xOffset) * (width * 0.08f)
            if (abs(delta) > 0.004f) {
                swipeGlanceX = (if (delta > 0f) 0.9f else -0.9f)
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            handler.removeCallbacks(drawRunnable)
            if (visible) {
                lastFrameMs = SystemClock.uptimeMillis()
                lastBatteryPollMs = 0L
                if (tiltEnabled) registerSensors()
                handler.post(drawRunnable)
            } else {
                unregisterSensors()
            }
        }

        private fun registerSensors() {
            gravitySensor?.let { sensor ->
                sensorManager?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
            }
        }

        private fun unregisterSensors() {
            sensorManager?.unregisterListener(this)
        }

        override fun onSensorChanged(event: SensorEvent?) {
            if (event == null || !tiltEnabled) return
            val ax = event.values[0]
            val ay = event.values[1]
            tiltX = (-ax / 5.5f).coerceIn(-1f, 1f)
            tiltY = ((ay - 5.5f) / 5.5f).coerceIn(-1f, 1f)
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

        override fun onTouchEvent(event: MotionEvent?) {
            if (event == null) return
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    val now = SystemClock.uptimeMillis()
                    val isDoubleTap = (now - lastTapDownMs) < 340L
                    lastTapDownMs = now

                    touchX = event.x
                    touchY = event.y
                    touchActive = true
                    lastTouchMs = now

                    val isSleeping = lockSleepEnabled && (keyguardManager?.isKeyguardLocked == true)
                    if (isSleeping) {
                        peekTimer = 2.4f
                    } else if (catBounds.contains(event.x, event.y)) {
                        triggerPet(event.x, event.y)
                    } else if (isDoubleTap) {
                        val vx = (if (Random.nextBoolean()) 1f else -1f) * (240f + Random.nextFloat() * 140f)
                        val vy = -260f - Random.nextFloat() * 140f
                        yarnBall = YarnBall(event.x, event.y, vx, vy, 9.0f)
                    } else if (blinkDir == 0) {
                        blinkDir = 1
                    }
                }
                MotionEvent.ACTION_MOVE -> {
                    touchX = event.x
                    touchY = event.y
                    touchActive = true
                    lastTouchMs = SystemClock.uptimeMillis()
                }
            }
            super.onTouchEvent(event)
        }

        private fun triggerPet(cx: Float, cy: Float) {
            petTimer = 2.6f
            yawnTimer = 0f
            val glyphs = arrayOf("♥", "✦", "~", "·", "♡")
            for (i in 0 until 7) {
                hearts.add(
                    FloatingGlyph(
                        x = cx + (Random.nextFloat() - 0.5f) * (cellW * 12f),
                        y = cy + (Random.nextFloat() - 0.5f) * (cellH * 2f),
                        vx = (Random.nextFloat() - 0.5f) * 40f,
                        vy = -65f - Random.nextFloat() * 60f,
                        life = 1f,
                        glyph = glyphs[i % glyphs.size]
                    )
                )
            }
        }

        private fun effectiveFxMode(isLocked: Boolean = false): String {
            val chosen = if (isLocked && lockSleepEnabled && lockFxMode != "same") lockFxMode else fxMode
            if (chosen != "auto") return chosen
            val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
            return when {
                hour in 6..11 -> "clouds"
                hour in 12..17 -> "fireflies"
                else -> "stars"
            }
        }

        private fun initParticles(isLocked: Boolean = false) {
            particles.clear()
            val mode = effectiveFxMode(isLocked)
            activeParticleMode = mode
            if (mode == "minimal" || width <= 0 || height <= 0) return
            val count = when (mode) {
                "rain" -> 55
                "matrix" -> 42
                "snow" -> 45
                "sakura" -> 28
                "clouds" -> 14
                "fireflies" -> 22
                else -> 48
            }
            val starGlyphs = arrayOf(".", "·", "*", "+", "✦", "°")
            val snowGlyphs = arrayOf("*", "❄", "·", "°", "+")
            val sakuraGlyphs = arrayOf("❀", "✿", "·", "~")
            val matrixGlyphs = arrayOf("0", "1", "ｱ", "ｶ", "ｻ", "ﾀ", "ﾅ", "ﾊ", "ﾏ", "ﾔ")
            val cloudGlyphs = arrayOf("~( )", "~(_)", "(.·)", "~~")
            for (i in 0 until count) {
                particles.add(
                    Particle(
                        x = Random.nextFloat() * width,
                        y = Random.nextFloat() * height,
                        speed = when (mode) {
                            "rain" -> 220f + Random.nextFloat() * 200f
                            "matrix" -> 140f + Random.nextFloat() * 140f
                            "snow" -> 32f + Random.nextFloat() * 38f
                            "sakura" -> 40f + Random.nextFloat() * 35f
                            "clouds" -> 14f + Random.nextFloat() * 14f
                            else -> 18f + Random.nextFloat() * 26f
                        },
                        phase = Random.nextFloat() * (Math.PI.toFloat() * 2f),
                        glyph = when (mode) {
                            "rain" -> if (Random.nextFloat() > 0.35f) "/" else "|"
                            "matrix" -> matrixGlyphs[i % matrixGlyphs.size]
                            "snow" -> snowGlyphs[i % snowGlyphs.size]
                            "sakura" -> sakuraGlyphs[i % sakuraGlyphs.size]
                            "clouds" -> cloudGlyphs[i % cloudGlyphs.size]
                            "fireflies" -> if (Random.nextFloat() > 0.5f) "•" else "✦"
                            else -> starGlyphs[i % starGlyphs.size]
                        },
                        bright = Random.nextFloat() > 0.7f
                    )
                )
            }
        }

        private fun drawFrame() {
            val holder = surfaceHolder ?: return
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    val now = SystemClock.uptimeMillis()
                    val dt = ((now - lastFrameMs) / 1000f).coerceIn(0.001f, 0.1f)
                    lastFrameMs = now
                    val timeSec = now / 1000f
                    pollBattery(now)

                    val isLockedNow = lockSleepEnabled && (keyguardManager?.isKeyguardLocked == true)
                    val desiredFx = effectiveFxMode(isLockedNow)
                    if (desiredFx != activeParticleMode && width > 0 && height > 0) {
                        initParticles(isLockedNow)
                    }
                    drawBackground(canvas, dt, isLockedNow)
                    if (!isLockedNow) updateAndDrawYarnBall(canvas, dt)
                    drawShiero(canvas, dt, timeSec, now, isLockedNow)
                }
            } finally {
                if (canvas != null) {
                    try {
                        holder.unlockCanvasAndPost(canvas)
                    } catch (_: IllegalArgumentException) {
                    }
                }
            }
        }

        private fun updateAndDrawYarnBall(canvas: Canvas, dt: Float) {
            val ball = yarnBall ?: return
            ball.life -= dt
            if (ball.life <= 0f) {
                yarnBall = null
                return
            }
            ball.vy += 420f * dt
            ball.x += ball.vx * dt
            ball.y += ball.vy * dt

            // Paw swipe when the yarn ball enters Shiero's reach!
            if (catBounds.contains(ball.x, ball.y) && pawBatTimer <= 0f) {
                ball.vy = -340f - Random.nextFloat() * 100f
                ball.vx = (if (ball.x < catBounds.centerX()) -1f else 1f) * (240f + Random.nextFloat() * 140f)
                pawBatTimer = 0.55f
                pawBatX = ball.x
                pawBatY = ball.y
                hearts.add(
                    FloatingGlyph(ball.x, ball.y - cellH, 0f, -60f, 0.8f, "✦")
                )
            }

            val marginX = cellW * 2f
            val marginTop = cellH * 3f
            val marginBottom = height - cellH * 3f
            if (ball.x < marginX) {
                ball.x = marginX
                ball.vx = abs(ball.vx) * 0.85f
            } else if (ball.x > width - marginX) {
                ball.x = width - marginX
                ball.vx = -abs(ball.vx) * 0.85f
            }
            if (ball.y < marginTop) {
                ball.y = marginTop
                ball.vy = abs(ball.vy) * 0.85f
            } else if (ball.y > marginBottom) {
                ball.y = marginBottom
                ball.vy = -abs(ball.vy) * 0.78f
                ball.vx *= 0.94f
            }

            paint.color = palette.heart
            paint.alpha = (min(1f, ball.life) * 255).toInt().coerceIn(0, 255)
            canvas.drawText("◉", ball.x, ball.y, paint)
            paint.alpha = 255
        }

        private fun drawBackground(canvas: Canvas, dt: Float, isLocked: Boolean) {
            bgPaint.color = if (isLocked && lockAmoledDim) Color.BLACK else palette.bg
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

            paint.color = palette.bgDot
            paint.alpha = if (isLocked && lockAmoledDim) 105 else 255
            val stepX = max(24f, cellW * 4f)
            val stepY = max(24f, cellH * 2f)
            var y = stepY
            while (y < height) {
                var x = stepX
                while (x < width) {
                    canvas.drawText("·", x, y, paint)
                    x += stepX
                }
                y += stepY
            }

            val mode = effectiveFxMode(isLocked)
            if (mode == "minimal") return

            if (fxMode == "auto" && mode == "stars") {
                paint.color = palette.fxBright
                paint.alpha = 135
                canvas.drawText("☾", width * 0.82f, height * 0.14f, paint)
            }

            for (i in particles.indices) {
                val pt = particles[i]
                when (mode) {
                    "rain" -> {
                        pt.y += pt.speed * dt
                        pt.x -= pt.speed * 0.16f * dt
                        if (pt.y > height + 30f) {
                            pt.y = -30f
                            pt.x = Random.nextFloat() * (width + 120f)
                        }
                        paint.color = if (pt.bright) palette.fxBright else palette.fx
                        paint.alpha = if (pt.bright) 140 else 78
                        canvas.drawText(pt.glyph, pt.x, pt.y, paint)
                    }
                    "matrix" -> {
                        pt.y += pt.speed * dt
                        if (pt.y > height + 24f) {
                            pt.y = -24f
                            pt.x = Random.nextFloat() * width
                        }
                        paint.color = palette.accent
                        paint.alpha = if (pt.bright) 165 else 75
                        canvas.drawText(pt.glyph, pt.x, pt.y, paint)
                    }
                    "snow" -> {
                        pt.phase += dt * 1.4f
                        pt.y += pt.speed * dt
                        pt.x += sin(pt.phase) * 18f * dt
                        if (pt.y > height + 24f) {
                            pt.y = -24f
                            pt.x = Random.nextFloat() * width
                        }
                        paint.color = palette.eyeRing
                        paint.alpha = if (pt.bright) 180 else 95
                        canvas.drawText(pt.glyph, pt.x, pt.y, paint)
                    }
                    "sakura" -> {
                        pt.phase += dt * 1.8f
                        pt.y += pt.speed * dt
                        pt.x += (22f + sin(pt.phase) * 18f) * dt
                        if (pt.y > height + 24f || pt.x > width + 24f) {
                            pt.y = -24f
                            pt.x = Random.nextFloat() * width
                        }
                        paint.color = palette.heart
                        paint.alpha = if (pt.bright) 175 else 100
                        canvas.drawText(pt.glyph, pt.x, pt.y, paint)
                    }
                    "clouds" -> {
                        pt.x += pt.speed * dt
                        if (pt.x > width + 60f) {
                            pt.x = -60f
                            pt.y = Random.nextFloat() * (height * 0.45f)
                        }
                        paint.color = palette.fxBright
                        paint.alpha = 95
                        canvas.drawText(pt.glyph, pt.x, pt.y, paint)
                    }
                    "fireflies" -> {
                        pt.phase += dt * 1.4f
                        pt.x += cos(pt.phase * 0.7f + i) * pt.speed * dt
                        pt.y += sin(pt.phase * 0.9f + i) * pt.speed * dt
                        if (pt.x < 0f) pt.x = width.toFloat()
                        if (pt.x > width) pt.x = 0f
                        if (pt.y < 0f) pt.y = height.toFloat()
                        if (pt.y > height) pt.y = 0f
                        val pulse = 0.25f + 0.65f * (0.5f + 0.5f * sin(pt.phase * 2f))
                        paint.color = palette.accent
                        paint.alpha = (pulse * 255).toInt().coerceIn(0, 255)
                        canvas.drawText(pt.glyph, pt.x, pt.y, paint)
                    }
                    else -> {
                        pt.phase += dt * (1.1f + (i % 3) * 0.4f)
                        pt.y -= 6f * dt
                        if (pt.y < -20f) {
                            pt.y = height + 20f
                            pt.x = Random.nextFloat() * width
                        }
                        val twinkle = 0.18f + 0.72f * (0.5f + 0.5f * sin(pt.phase))
                        paint.color = if (pt.bright) palette.fxBright else palette.fx
                        paint.alpha = (twinkle * 255).toInt().coerceIn(0, 255)
                        canvas.drawText(pt.glyph, pt.x, pt.y, paint)
                    }
                }
            }
            paint.alpha = 255
        }

        private fun getCharColor(ch: Char, row: Int, col: Int): Int {
            if (ch == ':') return palette.earInner
            if (row == 14 && (col == 21 || col == 22)) return palette.nose
            if (row == 15 && (col == 20 || col == 23)) return palette.nose
            if (row == 16 && (col == 21 || col == 22)) return palette.nose
            if (row in 16..18 && (col <= 5 || col >= 41) && ch == '-') return palette.whisker

            return when (coatPattern) {
                "void" -> {
                    if (ch == '~') Color.parseColor("#2A2E38")
                    else Color.parseColor("#474E5E")
                }
                "tuxedo" -> {
                    val isWhiteBib = (row in 16..24 && col in 15..29)
                    if (isWhiteBib) Color.parseColor("#E8ECEF")
                    else Color.parseColor("#4D5566")
                }
                "calico" -> {
                    val gingerPatch = (row <= 8 && col <= 19) || (row in 15..22 && col >= 30)
                    val darkPatch = (row <= 8 && col >= 28) || (row in 16..23 && col <= 14)
                    when {
                        gingerPatch -> Color.parseColor("#D48A5C")
                        darkPatch -> Color.parseColor("#635D66")
                        else -> Color.parseColor("#EAE2D6")
                    }
                }
                else -> {
                    // Tabby (Shiero)
                    if (ch == '~') palette.stripe
                    else if (row in 4..7 && (ch == '\\' || ch == '|' || ch == '/') && col in 16..30) palette.stripe
                    else palette.fur
                }
            }
        }

        private fun drawAccessory(canvas: Canvas, originX: Float, originY: Float) {
            paint.alpha = 255
            when (accessory) {
                "headphones" -> {
                    paint.color = palette.accent
                    canvas.drawText("   .-----------------------.   ", originX + 6 * cellW, originY + 1 * cellH, paint)
                    canvas.drawText(" /                           \\ ", originX + 6 * cellW, originY + 2 * cellH, paint)
                    canvas.drawText("[#]", originX - 1 * cellW, originY + 11 * cellH, paint)
                    canvas.drawText("[#]", originX - 1 * cellW, originY + 12 * cellH, paint)
                    canvas.drawText("[#]", originX + 43 * cellW, originY + 11 * cellH, paint)
                    canvas.drawText("[#]", originX + 43 * cellW, originY + 12 * cellH, paint)
                }
                "glasses" -> {
                    paint.color = palette.accent
                    canvas.drawText("=========", originX + 9 * cellW, originY + 10 * cellH, paint)
                    canvas.drawText("---", originX + 20 * cellW, originY + 11 * cellH, paint)
                    canvas.drawText("=========", originX + 26 * cellW, originY + 10 * cellH, paint)
                }
                "beanie" -> {
                    paint.color = palette.accent
                    canvas.drawText("  .---.  ", originX + 17 * cellW, originY + 0 * cellH, paint)
                    canvas.drawText(" /~~~~~\\ ", originX + 17 * cellW, originY + 1 * cellH, paint)
                    canvas.drawText("[=======]", originX + 17 * cellW, originY + 2 * cellH, paint)
                }
                "crown" -> {
                    paint.color = palette.iris
                    canvas.drawText("  ^  ^  ^  ", originX + 16 * cellW, originY + 0 * cellH, paint)
                    canvas.drawText(" / \\/ \\/ \\ ", originX + 16 * cellW, originY + 1 * cellH, paint)
                    canvas.drawText(" [=======] ", originX + 16 * cellW, originY + 2 * cellH, paint)
                }
                "wizard" -> {
                    paint.color = palette.accent
                    canvas.drawText("    /\\    ", originX + 17 * cellW, originY - 1 * cellH, paint)
                    canvas.drawText("   / *\\   ", originX + 17 * cellW, originY + 0 * cellH, paint)
                    canvas.drawText("  /____\\  ", originX + 17 * cellW, originY + 1 * cellH, paint)
                    canvas.drawText(" ~~~~~~~~ ", originX + 17 * cellW, originY + 2 * cellH, paint)
                }
            }
        }

        private fun drawEye(
            canvas: Canvas,
            originX: Float,
            originY: Float,
            centerCol: Int,
            centerRow: Int,
            forceSleep: Boolean = false,
            drowsy: Boolean = false
        ) {
            if (forceSleep) {
                val y = originY + centerRow * cellH
                val x = originX + (centerCol - 3) * cellW
                paint.color = palette.fur
                canvas.drawText("  ___  ", x, y + cellH * 0.15f, paint)
                paint.color = palette.whisker
                canvas.drawText(" `---' ", x, y + cellH * 0.75f, paint)
                return
            }

            if (petTimer > 0f || yawnTimer > 0f) {
                val y = originY + centerRow * cellH
                val x = originX + (centerCol - 3) * cellW
                paint.color = palette.iris
                canvas.drawText(" .---. ", x, y - cellH * 0.2f, paint)
                paint.color = palette.eyeRing
                canvas.drawText("/     \\", x, y + cellH * 0.6f, paint)
                return
            }

            if (blinkProgress > 0.72f) {
                val y = originY + centerRow * cellH
                val x = originX + (centerCol - 3) * cellW
                paint.color = palette.fur
                canvas.drawText("═══════", x, y, paint)
                return
            }

            if (blinkProgress > 0.30f || drowsy) {
                val y = originY + centerRow * cellH
                val x = originX + (centerCol - 3) * cellW
                paint.color = palette.fur
                canvas.drawText("───────", x, y - cellH * 0.55f, paint)
            }

            paint.color = palette.iris
            paint.alpha = 110
            for (r in -1..1) {
                for (c in -3..3) {
                    if (abs(r) == 1 && abs(c) == 3) continue
                    canvas.drawText("░", originX + (centerCol + c) * cellW, originY + (centerRow + r) * cellH, paint)
                }
            }
            paint.alpha = 255

            val px = originX + (centerCol + lookX * 2.0f) * cellW
            val py = originY + (centerRow + lookY * 0.72f) * cellH

            if (dilation > 0.45f) {
                paint.color = palette.iris
                canvas.drawText("▓▓▓▓", px - cellW * 1.5f, py - cellH * 0.35f, paint)
                canvas.drawText("▓▓▓▓", px - cellW * 1.5f, py + cellH * 0.45f, paint)
                paint.color = palette.pupil
                canvas.drawText("██", px - cellW * 0.5f, py - cellH * 0.35f, paint)
                canvas.drawText("██", px - cellW * 0.5f, py + cellH * 0.45f, paint)
                paint.color = palette.glint
                canvas.drawText("°", px - cellW * 0.35f, py - cellH * 0.35f, paint)
            } else {
                paint.color = palette.iris
                canvas.drawText("▓▓▓", px - cellW * 1.0f, py - cellH * 0.35f, paint)
                canvas.drawText("▓▓▓", px - cellW * 1.0f, py + cellH * 0.45f, paint)
                paint.color = palette.pupil
                canvas.drawText("█", px, py - cellH * 0.35f, paint)
                canvas.drawText("█", px, py + cellH * 0.45f, paint)
                paint.color = palette.glint
                canvas.drawText("·", px - cellW * 0.15f, py - cellH * 0.35f, paint)
            }
        }

        private fun drawLockLoaf(canvas: Canvas, dt: Float, timeSec: Float, now: Long) {
            val rows = loafArt.size
            val cols = loafArt[0].length
            val loafW = cols * cellW
            val loafH = rows * cellH
            val breatheY = sin(timeSec * 1.0f) * (cellH * 0.24f)
            val originX = (width - loafW) * 0.5f
            val originY = height * lockYRatio - loafH * 0.5f + cellH * 0.6f + breatheY
            catBounds.set(originX, originY - cellH, originX + loafW, originY + loafH)

            val furAlpha = if (lockAmoledDim) 180 else 255
            for (r in 0 until rows) {
                val line = loafArt[r]
                for (c in line.indices) {
                    val ch = line[c]
                    if (ch == ' ') continue
                    paint.color = getCharColor(ch, r, c)
                    paint.alpha = furAlpha
                    canvas.drawText(ch.toString(), originX + c * cellW, originY + r * cellH, paint)
                }
            }
            paint.alpha = 255

            // Peek one sleepy amber eye open if tapped on lock screen!
            if (peekTimer > 0f) {
                paint.color = palette.iris
                canvas.drawText("▓█▓", originX + 12f * cellW, originY + 5.6f * cellH, paint)
                paint.color = palette.glint
                canvas.drawText("·", originX + 12.8f * cellW, originY + 5.6f * cellH, paint)
            } else if (now >= nextZAt) {
                nextZAt = now + 1150L
                val zGlyphs = arrayOf("z", "Z", "z", "·")
                zzz.add(
                    FloatingGlyph(
                        x = originX + 31f * cellW,
                        y = originY + 2f * cellH,
                        vx = 24f + Random.nextFloat() * 16f,
                        vy = -44f - Random.nextFloat() * 20f,
                        life = 1f,
                        glyph = zGlyphs[Random.nextInt(zGlyphs.size)]
                    )
                )
            }

            drawFloatingZzz(canvas, dt)

            if (showCaption) {
                val lowerName = catName.lowercase()
                val spacedName = lowerName.toCharArray().joinToString(" ")
                val caption = when {
                    peekTimer > 0f -> "$lowerName heard you..."
                    lockCustomNote.isNotEmpty() -> lockCustomNote
                    else -> "z  z  z  ·  $spacedName"
                }
                paint.color = palette.whisker
                paint.alpha = 125
                val capW = paint.measureText(caption)
                canvas.drawText(caption, originX + (loafW - capW) * 0.5f, originY + (rows + 1.4f) * cellH, paint)
                paint.alpha = 255
            }
        }

        private fun drawLockPeeker(canvas: Canvas, dt: Float, timeSec: Float) {
            val rows = peekerArt.size
            val cols = peekerArt[0].length
            val peekW = cols * cellW
            val peekH = rows * cellH
            val breatheY = sin(timeSec * 1.2f) * (cellH * 0.14f)
            val originX = (width - peekW) * 0.5f
            val originY = height - peekH + cellH * 1.4f + breatheY
            catBounds.set(originX, originY - cellH, originX + peekW, height.toFloat())

            val furAlpha = if (lockAmoledDim) 185 else 255
            for (r in 0 until rows) {
                val line = peekerArt[r]
                for (c in line.indices) {
                    val ch = line[c]
                    if (ch == ' ') continue
                    paint.color = getCharColor(ch, r, c)
                    paint.alpha = furAlpha
                    canvas.drawText(ch.toString(), originX + c * cellW, originY + r * cellH, paint)
                }
            }
            paint.alpha = 255

            // Glowing eyes peeking from bottom edge, following phone tilt!
            targetLookX = if (tiltEnabled) tiltX else sin(timeSec * 0.5f) * 0.6f
            targetLookY = if (tiltEnabled) tiltY else -0.25f
            lookX += (targetLookX - lookX) * min(1f, dt * 8f)
            lookY += (targetLookY - lookY) * min(1f, dt * 8f)
            drawEye(canvas, originX, originY, 13, 12, forceSleep = false, drowsy = false)
            drawEye(canvas, originX, originY, 30, 12, forceSleep = false, drowsy = false)

            if (showCaption && lockCustomNote.isNotEmpty()) {
                paint.color = palette.whisker
                paint.alpha = 125
                val capW = paint.measureText(lockCustomNote)
                canvas.drawText(lockCustomNote, originX + (peekW - capW) * 0.5f, originY - cellH * 0.8f, paint)
                paint.alpha = 255
            }
        }

        private fun drawFloatingZzz(canvas: Canvas, dt: Float) {
            val zIter = zzz.iterator()
            while (zIter.hasNext()) {
                val z = zIter.next()
                z.x += z.vx * dt
                z.y += z.vy * dt
                z.life -= dt * 0.42f
                if (z.life <= 0f) {
                    zIter.remove()
                    continue
                }
                paint.color = palette.accent
                paint.alpha = (z.life * 215).toInt().coerceIn(0, 255)
                canvas.drawText(z.glyph, z.x, z.y, paint)
            }
            paint.alpha = 255
        }

        private fun drawShiero(canvas: Canvas, dt: Float, timeSec: Float, now: Long, isLockedNow: Boolean) {
            val isSleeping = isLockedNow
            if (!isSleeping) peekTimer = 0f
            if (peekTimer > 0f) peekTimer = max(0f, peekTimer - dt)

            if (isSleeping && lockPose == "loaf") {
                drawLockLoaf(canvas, dt, timeSec, now)
                return
            }
            if (isSleeping && lockPose == "peeker") {
                drawLockPeeker(canvas, dt, timeSec)
                return
            }
            val isLowBattery = batteryMoodEnabled && !isCharging && batteryPct <= 15
            val isCozyCharging = batteryMoodEnabled && isCharging

            val targetRatio = if (isSleeping) lockYRatio else homeYRatio
            yOffsetRatio += (targetRatio - yOffsetRatio) * min(1f, dt * 6f)
            swipeOffsetX += (targetSwipeOffsetX - swipeOffsetX) * min(1f, dt * 7f)
            swipeGlanceX *= max(0f, 1f - dt * 2.5f)

            if (!isSleeping) peekTimer = 0f
            if (peekTimer > 0f) peekTimer = max(0f, peekTimer - dt)
            if (pawBatTimer > 0f) pawBatTimer = max(0f, pawBatTimer - dt)

            // Occasional idle yawn
            if (!isSleeping && yarnBall == null && now >= nextYawnAt) {
                yawnTimer = 1.4f
                nextYawnAt = now + (if (isLowBattery) 11000L else 24000L) + Random.nextLong(14000L)
            }
            if (yawnTimer > 0f) yawnTimer = max(0f, yawnTimer - dt)

            // Occasional ear flick
            if (now >= nextEarFlickAt) {
                earFlickTimer = 0.25f
                earFlickSide = if (Random.nextBoolean()) -1 else 1
                nextEarFlickAt = now + 5500L + Random.nextLong(7000L)
            }
            if (earFlickTimer > 0f) earFlickTimer = max(0f, earFlickTimer - dt)

            val catW = catCols * cellW
            val catH = catRows * cellH
            val breatheSpeed = if (isSleeping || isLowBattery) 1.05f else 1.7f
            val breatheAmp = if (isSleeping) 0.22f else 0.14f
            val breatheY = sin(timeSec * breatheSpeed) * (cellH * breatheAmp)
            val originX = (width - catW) * 0.5f + swipeOffsetX
            val originY = height * yOffsetRatio - catH * 0.5f + cellH * 0.8f + breatheY

            catBounds.set(originX, originY - cellH, originX + catW, originY + catH)

            val faceCenterX = originX + 23.5f * cellW
            val faceCenterY = originY + 12f * cellH
            val idleSec = (now - lastTouchMs) / 1000f

            val activeBall = yarnBall
            if (activeBall != null && !isSleeping) {
                val dx = activeBall.x - faceCenterX
                val dy = activeBall.y - faceCenterY
                val dist = hypot(dx, dy)
                val maxDist = min(width, height) * 0.42f
                val norm = min(1f, dist / max(80f, maxDist))
                val angle = atan2(dy, dx)
                targetLookX = cos(angle) * norm
                targetLookY = sin(angle) * norm
                dilation += (1f - dilation) * min(1f, dt * 8f)
            } else if (abs(swipeGlanceX) > 0.12f && !isSleeping) {
                targetLookX = swipeGlanceX
                targetLookY = 0f
                dilation += (0f - dilation) * min(1f, dt * 4f)
            } else if (touchActive && idleSec < 4.5f) {
                val dx = touchX - faceCenterX
                val dy = touchY - faceCenterY
                val dist = hypot(dx, dy)
                val maxDist = min(width, height) * 0.42f
                val norm = min(1f, dist / max(80f, maxDist))
                val angle = atan2(dy, dx)
                targetLookX = cos(angle) * norm
                targetLookY = sin(angle) * norm
                val targetDilation = if (dist < catW * 0.48f) 1f else 0f
                dilation += (targetDilation - dilation) * min(1f, dt * 6f)
            } else if (tiltEnabled) {
                targetLookX = tiltX
                targetLookY = tiltY
                dilation += (0f - dilation) * min(1f, dt * 4f)
            } else {
                targetLookX = sin(timeSec * 0.45f) * 0.65f
                targetLookY = sin(timeSec * 0.31f) * 0.35f - 0.1f
                dilation += (0f - dilation) * min(1f, dt * 4f)
            }

            val smooth = min(1f, dt * 11f)
            lookX += (targetLookX - lookX) * smooth
            lookY += (targetLookY - lookY) * smooth

            if (now >= nextBlinkAt && blinkDir == 0) blinkDir = 1
            if (blinkDir == 1) {
                blinkProgress += dt * 9.5f
                if (blinkProgress >= 1f) {
                    blinkProgress = 1f
                    blinkDir = -1
                }
            } else if (blinkDir == -1) {
                blinkProgress -= dt * 7.5f
                if (blinkProgress <= 0f) {
                    blinkProgress = 0f
                    blinkDir = 0
                    nextBlinkAt = now + 2400L + Random.nextLong(4200L)
                }
            }

            if (petTimer > 0f) petTimer = max(0f, petTimer - dt)

            val twitch = if (sin(timeSec * 2.8f) > 0.94f) sin(timeSec * 28f) * 2.5f else 0f

            for (r in 0 until catRows) {
                val line = catArt[r]
                val rowShiftY = if (r >= 20) sin(timeSec * 1.7f - 0.5f) * (cellH * 0.12f) else 0f
                for (c in line.indices) {
                    val ch = line[c]
                    if (ch == ' ') continue
                    // Hide mouth strokes during a big yawn
                    if (yawnTimer > 0f && r in 17..18 && c in 16..27) continue

                    val x = originX + c * cellW
                    var y = originY + r * cellH + rowShiftY

                    // Ear flick motion
                    if (earFlickTimer > 0f && r <= 4) {
                        if ((earFlickSide < 0 && c < 18) || (earFlickSide > 0 && c > 28)) {
                            y -= sin(earFlickTimer * 25f) * (cellH * 0.25f)
                        }
                    }
                    if (r in 16..18 && (c <= 4 || c >= 41) && ch == '-') {
                        y += twitch * when (r) {
                            16 -> -1f
                            18 -> 1f
                            else -> 0.4f
                        }
                    }
                    paint.color = getCharColor(ch, r, c)
                    canvas.drawText(ch.toString(), x, y, paint)
                }
            }

            // Cute open-mouth ASCII yawn
            if (yawnTimer > 0f) {
                paint.color = palette.nose
                canvas.drawText("( O )", originX + 19.5f * cellW, originY + 18 * cellH, paint)
            }

            // Swaying fluffy tail
            val sway = sin(timeSec * (if (isSleeping) 0.75f else 1.6f))
            for (i in tailSegments.indices) {
                val seg = tailSegments[i]
                val weight = (tailSegments.size - i).toFloat() / tailSegments.size
                val dx = sway * (if (isSleeping) 0.9f else 1.8f) * weight * cellW
                val tx = originX + seg.col * cellW + dx
                val ty = originY + seg.row * cellH
                for (k in seg.text.indices) {
                    val ch = seg.text[k]
                    if (ch == ' ') continue
                    paint.color = if (ch == '~') palette.stripe else getCharColor(ch, seg.row, seg.col)
                    canvas.drawText(ch.toString(), tx + k * cellW, ty, paint)
                }
            }

            // Eyes (Night Guard keeps glowing eyes awake on lock screen!)
            if (isSleeping && lockPose != "guard") {
                drawEye(canvas, originX, originY, 13, 12, forceSleep = peekTimer <= 0f)
                drawEye(canvas, originX, originY, 30, 12, forceSleep = true)
            } else {
                drawEye(canvas, originX, originY, 13, 12, forceSleep = false, drowsy = isLowBattery)
                drawEye(canvas, originX, originY, 30, 12, forceSleep = false, drowsy = isLowBattery)
            }

            // Accessories on top
            if (accessory != "none") {
                drawAccessory(canvas, originX, originY)
            }

            // Paw bat flash when batting yarn ball
            if (pawBatTimer > 0f) {
                paint.color = palette.fur
                paint.alpha = (min(1f, pawBatTimer * 2f) * 255).toInt().coerceIn(0, 255)
                canvas.drawText("(=)", pawBatX - cellW, pawBatY + cellH * 0.5f, paint)
                paint.alpha = 255
            }

            // Floating Zzz
            if ((isSleeping && peekTimer <= 0f || isLowBattery) && now >= nextZAt) {
                nextZAt = now + 1200L
                val zGlyphs = arrayOf("z", "Z", "z", "·")
                zzz.add(
                    FloatingGlyph(
                        x = originX + 35f * cellW,
                        y = originY + 5f * cellH,
                        vx = 24f + Random.nextFloat() * 16f,
                        vy = -44f - Random.nextFloat() * 20f,
                        life = 1f,
                        glyph = zGlyphs[Random.nextInt(zGlyphs.size)]
                    )
                )
            }

            // Charging sparks
            if (isCozyCharging && !isSleeping && now >= nextSparkAt) {
                nextSparkAt = now + 1500L
                val sparkGlyphs = arrayOf("⚡", "✦", "·")
                hearts.add(
                    FloatingGlyph(
                        x = originX + (8f + Random.nextFloat() * 32f) * cellW,
                        y = originY + 22f * cellH,
                        vx = (Random.nextFloat() - 0.5f) * 20f,
                        vy = -50f - Random.nextFloat() * 30f,
                        life = 1f,
                        glyph = sparkGlyphs[Random.nextInt(sparkGlyphs.size)]
                    )
                )
            }

            val zIter = zzz.iterator()
            while (zIter.hasNext()) {
                val z = zIter.next()
                z.x += z.vx * dt
                z.y += z.vy * dt
                z.life -= dt * 0.42f
                if (z.life <= 0f) {
                    zIter.remove()
                    continue
                }
                paint.color = palette.accent
                paint.alpha = (z.life * 215).toInt().coerceIn(0, 255)
                canvas.drawText(z.glyph, z.x, z.y, paint)
            }

            val iter = hearts.iterator()
            while (iter.hasNext()) {
                val h = iter.next()
                h.x += h.vx * dt
                h.y += h.vy * dt
                h.life -= dt * 0.72f
                if (h.life <= 0f) {
                    iter.remove()
                    continue
                }
                paint.color = if (h.glyph == "⚡") palette.iris else palette.heart
                paint.alpha = (h.life * 255).toInt().coerceIn(0, 255)
                canvas.drawText(h.glyph, h.x, h.y, paint)
            }
            paint.alpha = 255

            if (showCaption) {
                val lowerName = catName.lowercase()
                val spacedName = lowerName.toCharArray().joinToString(" ")
                paint.color = palette.whisker
                paint.alpha = 120
                val caption = when {
                    isSleeping && peekTimer > 0f -> "$lowerName heard you..."
                    isSleeping && lockCustomNote.isNotEmpty() -> lockCustomNote
                    isSleeping && lockPose == "guard" -> "$lowerName is watching..."
                    isSleeping -> "z  z  z  ·  $spacedName"
                    yawnTimer > 0f -> "~ big yawn ~"
                    petTimer > 0f -> "~ purr... $lowerName likes that ~"
                    activeBall != null -> "o_o  chasing yarn!"
                    isLowBattery -> "yawn... low battery (${batteryPct}%)"
                    isCozyCharging -> "⚡ recharging $lowerName (${batteryPct}%)"
                    else -> spacedName
                }
                val capW = paint.measureText(caption)
                canvas.drawText(caption, originX + (catW - capW) * 0.5f, originY + (catRows + 1.5f) * cellH, paint)
                paint.alpha = 255
            }
        }
    }
}
