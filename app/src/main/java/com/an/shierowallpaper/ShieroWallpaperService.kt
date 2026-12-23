package com.an.shierowallpaper

import android.app.KeyguardManager
import android.content.Context
import android.content.SharedPreferences
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.service.wallpaper.WallpaperService
import android.view.MotionEvent
import android.view.SurfaceHolder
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

    private data class Heart(
        var x: Float,
        var y: Float,
        var vx: Float,
        var vy: Float,
        var life: Float,
        var glyph: String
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
        private var fxMode = "stars"
        private var fpsCap = 30
        private var tiltEnabled = true
        private var lockSleepEnabled = true
        private var yOffsetRatio = 0.50f
        private var peekTimer = 0f
        private var nextZAt = 0L
        private val zzz = mutableListOf<Heart>()

        private var touchX = 0f
        private var touchY = 0f
        private var touchActive = false
        private var lastTouchMs = 0L

        private var tiltX = 0f
        private var tiltY = 0f

        private var lookX = 0f
        private var lookY = 0f
        private var targetLookX = 0f
        private var targetLookY = 0f
        private var dilation = 0f

        private var blinkProgress = 0f
        private var blinkDir = 0
        private var nextBlinkAt = SystemClock.uptimeMillis() + 2600L
        private var petTimer = 0f

        private val catBounds = RectF()
        private val particles = mutableListOf<Particle>()
        private val hearts = mutableListOf<Heart>()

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
            val newFx = ShieroPrefs.getFxMode(this@ShieroWallpaperService)
            fpsCap = ShieroPrefs.getFpsCap(this@ShieroWallpaperService)
            tiltEnabled = ShieroPrefs.isTiltEnabled(this@ShieroWallpaperService)
            lockSleepEnabled = ShieroPrefs.isLockSleepEnabled(this@ShieroWallpaperService)
            if (newFx != fxMode || particles.isEmpty()) {
                fxMode = newFx
                if (width > 0 && height > 0) initParticles()
            }
        }

        override fun onSurfaceChanged(holder: SurfaceHolder?, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            this.width = width
            this.height = height

            // Fit Shiero nicely on portrait or landscape screens
            val maxFontByW = (width * 0.90f) / (catCols * 0.62f)
            val maxFontByH = (height * 0.56f) / (catRows * 1.18f)
            fontSize = min(maxFontByW, maxFontByH).coerceIn(14f, 44f)
            paint.textSize = fontSize
            cellW = paint.measureText("M")
            cellH = fontSize * 1.18f
            initParticles()
        }

        override fun onVisibilityChanged(visible: Boolean) {
            this.visible = visible
            handler.removeCallbacks(drawRunnable)
            if (visible) {
                lastFrameMs = SystemClock.uptimeMillis()
                if (tiltEnabled) registerSensors()
                handler.post(drawRunnable)
            } else {
                // Zero idle battery drain when another app is open or screen is off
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
            // Map phone tilt (ax: left/right, ay: up/down around natural ~45 deg hold)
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
                    touchX = event.x
                    touchY = event.y
                    touchActive = true
                    lastTouchMs = SystemClock.uptimeMillis()
                    val isSleeping = lockSleepEnabled && (keyguardManager?.isKeyguardLocked == true)
                    if (isSleeping) {
                        peekTimer = 2.4f
                    } else if (catBounds.contains(event.x, event.y)) {
                        triggerPet(event.x, event.y)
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
            val glyphs = arrayOf("♥", "✦", "~", "·", "♡")
            for (i in 0 until 7) {
                hearts.add(
                    Heart(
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

        private fun initParticles() {
            particles.clear()
            if (fxMode == "minimal" || width <= 0 || height <= 0) return
            val count = when (fxMode) {
                "rain" -> 55
                "fireflies" -> 22
                else -> 48
            }
            val starGlyphs = arrayOf(".", "·", "*", "+", "✦", "°")
            for (i in 0 until count) {
                particles.add(
                    Particle(
                        x = Random.nextFloat() * width,
                        y = Random.nextFloat() * height,
                        speed = if (fxMode == "rain") 220f + Random.nextFloat() * 200f else 18f + Random.nextFloat() * 26f,
                        phase = Random.nextFloat() * (Math.PI.toFloat() * 2f),
                        glyph = when (fxMode) {
                            "rain" -> if (Random.nextFloat() > 0.35f) "/" else "|"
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

                    drawBackground(canvas, dt)
                    drawShiero(canvas, dt, timeSec, now)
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

        private fun drawBackground(canvas: Canvas, dt: Float) {
            bgPaint.color = palette.bg
            canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

            // Subtle dot grid
            paint.color = palette.bgDot
            paint.alpha = 255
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

            if (fxMode == "minimal") return

            for (i in particles.indices) {
                val pt = particles[i]
                when (fxMode) {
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
            if (ch == '~') return palette.stripe
            if (row in 4..7 && (ch == '\\' || ch == '|' || ch == '/') && col in 16..30) {
                return palette.stripe
            }
            if (row in 16..18 && (col <= 5 || col >= 41) && ch == '-') {
                return palette.whisker
            }
            if (row == 14 && (col == 21 || col == 22)) return palette.nose
            if (row == 15 && (col == 20 || col == 23)) return palette.nose
            if (row == 16 && (col == 21 || col == 22)) return palette.nose
            return palette.fur
        }

        private fun drawEye(canvas: Canvas, originX: Float, originY: Float, centerCol: Int, centerRow: Int, forceSleep: Boolean = false) {
            if (forceSleep) {
                val y = originY + centerRow * cellH
                val x = originX + (centerCol - 3) * cellW
                paint.color = palette.fur
                canvas.drawText("  ___  ", x, y + cellH * 0.15f, paint)
                paint.color = palette.whisker
                canvas.drawText(" `---' ", x, y + cellH * 0.75f, paint)
                return
            }
            if (petTimer > 0f) {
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

            if (blinkProgress > 0.30f) {
                val y = originY + centerRow * cellH
                val x = originX + (centerCol - 3) * cellW
                paint.color = palette.fur
                canvas.drawText("───────", x, y - cellH * 0.55f, paint)
            }

            // Warm glowing amber iris fill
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

        private fun drawShiero(canvas: Canvas, dt: Float, timeSec: Float, now: Long) {
            val isSleeping = lockSleepEnabled && (keyguardManager?.isKeyguardLocked == true)
            val targetRatio = if (isSleeping) 0.63f else 0.50f
            yOffsetRatio += (targetRatio - yOffsetRatio) * min(1f, dt * 6f)
            if (!isSleeping) peekTimer = 0f
            if (peekTimer > 0f) peekTimer = max(0f, peekTimer - dt)

            val catW = catCols * cellW
            val catH = catRows * cellH
            val breatheSpeed = if (isSleeping) 1.05f else 1.7f
            val breatheAmp = if (isSleeping) 0.22f else 0.14f
            val breatheY = sin(timeSec * breatheSpeed) * (cellH * breatheAmp)
            val originX = (width - catW) * 0.5f
            val originY = height * yOffsetRatio - catH * 0.5f + cellH * 0.8f + breatheY

            catBounds.set(originX, originY - cellH, originX + catW, originY + catH)

            val faceCenterX = originX + 23.5f * cellW
            val faceCenterY = originY + 12f * cellH
            val idleSec = (now - lastTouchMs) / 1000f

            if (touchActive && idleSec < 4.5f) {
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
                    val x = originX + c * cellW
                    var y = originY + r * cellH + rowShiftY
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

            // Swaying fluffy tabby tail
            val sway = sin(timeSec * 1.6f)
            for (i in tailSegments.indices) {
                val seg = tailSegments[i]
                val weight = (tailSegments.size - i).toFloat() / tailSegments.size
                val dx = sway * 1.8f * weight * cellW
                val tx = originX + seg.col * cellW + dx
                val ty = originY + seg.row * cellH
                for (k in seg.text.indices) {
                    val ch = seg.text[k]
                    if (ch == ' ') continue
                    paint.color = if (ch == '~') palette.stripe else palette.fur
                    canvas.drawText(ch.toString(), tx + k * cellW, ty, paint)
                }
            }

            // Eyes: sleeping on lock screen (with 1-eye peek on tap), tracking on home screen
            if (isSleeping) {
                drawEye(canvas, originX, originY, 13, 12, forceSleep = peekTimer <= 0f)
                drawEye(canvas, originX, originY, 30, 12, forceSleep = true)
            } else {
                drawEye(canvas, originX, originY, 13, 12, forceSleep = false)
                drawEye(canvas, originX, originY, 30, 12, forceSleep = false)
            }

            // Floating Zzz when sleeping on lock screen
            if (isSleeping && peekTimer <= 0f && now >= nextZAt) {
                nextZAt = now + 1100L
                val zGlyphs = arrayOf("z", "Z", "z", "·")
                zzz.add(
                    Heart(
                        x = originX + 35f * cellW,
                        y = originY + 5f * cellH,
                        vx = 24f + Random.nextFloat() * 16f,
                        vy = -44f - Random.nextFloat() * 20f,
                        life = 1f,
                        glyph = zGlyphs[Random.nextInt(zGlyphs.size)]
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
            paint.alpha = 255

            // Purr hearts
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
                paint.color = palette.heart
                paint.alpha = (h.life * 255).toInt().coerceIn(0, 255)
                canvas.drawText(h.glyph, h.x, h.y, paint)
            }
            paint.alpha = 255

            // Subtle signature
            paint.color = palette.whisker
            paint.alpha = 115
            val caption = when {
                isSleeping && peekTimer > 0f -> "shiero heard you..."
                isSleeping -> "z  z  z  ·  s h i e r o"
                petTimer > 0f -> "~ purr... shiero likes that ~"
                else -> "s h i e r o"
            }
            val capW = paint.measureText(caption)
            canvas.drawText(caption, originX + (catW - capW) * 0.5f, originY + (catRows + 1.5f) * cellH, paint)
            paint.alpha = 255
        }
    }
}
