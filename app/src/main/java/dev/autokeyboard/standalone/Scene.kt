package dev.autokeyboard.standalone

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.PixelFormat
import android.graphics.Shader
import android.graphics.drawable.Drawable
import android.os.SystemClock
import kotlin.math.sin
import kotlin.random.Random

// A gradient sky with scenery on top. It only redraws while it is visible on screen.
class Scene(private val theme: Theme, private val animate: Boolean, private val density: Float) : Drawable() {
    private val sky = Paint()
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val path = Path()
    private val scenery = Looks.scenery(theme.name)
    private val glow = if (theme.border != 0) theme.specialBorder else theme.selection
    private val frame = Runnable { invalidateSelf() }

    // The same seed every time, so particles don't jump when the keyboard redraws.
    private val particles = Random(7).let { random -> List(46) { floatArrayOf(random.nextFloat(), random.nextFloat(), random.nextFloat()) } }

    // On pale skies, white scenery would vanish, so draw it in a deep blue instead.
    private val bright = if (Themes.textOn(theme.top) == Color.BLACK) Color.rgb(40, 60, 110) else Color.WHITE

    private fun tint(color: Int, alpha: Int) = Color.argb(alpha, Color.red(color), Color.green(color), Color.blue(color))

    override fun draw(canvas: Canvas) {
        val width = bounds.width().toFloat()
        val height = bounds.height().toFloat()
        if (width <= 0 || height <= 0) return
        sky.shader = LinearGradient(0f, 0f, 0f, height, theme.top, theme.bottom, Shader.TileMode.CLAMP)
        canvas.drawRect(0f, 0f, width, height, sky)
        val time = if (animate) SystemClock.uptimeMillis() / 1000f else 0f
        paint.style = Paint.Style.FILL
        paint.strokeWidth = density

        when (scenery) {
            Scenery.WATER -> water(canvas, width, height, time)
            Scenery.FIRE -> fire(canvas, width, height, time)
            Scenery.BLOCKWORLD -> blockWorld(canvas, width, height, time)
            Scenery.SPACE -> space(canvas, width, height, time)
            Scenery.WOODS -> woods(canvas, width, height, time)
            Scenery.MATRIX -> matrix(canvas, width, height, time)
            Scenery.GRID -> {
                paint.color = tint(glow, 90)
                for (i in -8..8) canvas.drawLine(width / 2 + i * width / 40, height * 0.3f, width / 2 + i * width / 6, height, paint)
                for (i in 0 until 9) {
                    val depth = ((i + time * 0.6f) % 9) / 9f
                    val y = height * 0.3f + height * 0.7f * depth * depth
                    canvas.drawLine(0f, y, width, y, paint)
                }
            }
            Scenery.SCANLINES -> {
                paint.color = tint(Color.BLACK, 40)
                var y = 0f
                while (y < height) {
                    canvas.drawRect(0f, y, width, y + density * 1.5f, paint)
                    y += density * 4
                }
                paint.color = tint(bright, 24)
                val beam = (time * 0.18f % 1f) * height
                canvas.drawRect(0f, beam, width, beam + density * 18, paint)
            }
            Scenery.WAVES -> for (band in 0..3) {
                path.reset()
                path.moveTo(0f, height)
                val base = height * (0.12f + band * 0.24f)
                var x = 0f
                while (x <= width + 24) {
                    path.lineTo(x, base + sin(x / (40 * density) + time * (1.2f + band * 0.3f) + band) * 7 * density)
                    x += 24
                }
                path.lineTo(width, height)
                path.close()
                paint.color = tint(bright, 22)
                canvas.drawPath(path, paint)
            }
            else -> particles.forEachIndexed { i, p -> particle(canvas, i, p, width, height, time) }
        }
        if (animate) scheduleSelf(frame, SystemClock.uptimeMillis() + 50)
    }

    private fun fill(color: Int) {
        paint.style = Paint.Style.FILL
        paint.color = color
    }

    private fun shape(canvas: Canvas, vararg points: Float) {
        path.reset()
        path.moveTo(points[0], points[1])
        for (i in 2 until points.size step 2) path.lineTo(points[i], points[i + 1])
        path.close()
        canvas.drawPath(path, paint)
    }

    private fun wave(canvas: Canvas, width: Float, height: Float, level: Float, size: Float, speed: Float, color: Int) {
        path.reset()
        path.moveTo(0f, height)
        var x = 0f
        while (x <= width + 16) {
            path.lineTo(x, level + sin(x / (34 * density) + speed) * size)
            x += 16
        }
        path.lineTo(width, height)
        path.close()
        fill(color)
        canvas.drawPath(path, paint)
    }

    // An open sea. Raft gets its raft and shark, the others get fish.
    private fun water(canvas: Canvas, width: Float, height: Float, time: Float) {
        val d = density
        val surface = 30 * d
        fill(Color.rgb(255, 224, 120))
        canvas.drawCircle(width * 0.86f, 13 * d, 9 * d, paint)
        wave(canvas, width, height, surface, 4 * d, time * 1.4f, Color.argb(235, 30, 140, 190))
        if (theme.name == "Raft") {
            val x = width * 0.58f + sin(time * 0.4f) * 14 * d
            val y = surface + sin(time * 1.6f) * 2.5f * d
            fill(Color.rgb(120, 78, 42))
            for (i in 0..4) canvas.drawRect(x + i * 10 * d, y - 5 * d, x + i * 10 * d + 9 * d, y + 3 * d, paint)
            canvas.drawRect(x + 23 * d, y - 28 * d, x + 26 * d, y - 4 * d, paint)
            fill(Color.rgb(245, 235, 210))
            shape(canvas, x + 27 * d, y - 27 * d, x + 45 * d, y - 12 * d, x + 27 * d, y - 9 * d)
            val fin = ((time * 0.07f) % 1f) * (width + 40 * d) - 20 * d
            fill(Color.rgb(70, 82, 96))
            shape(canvas, fin, surface + 3 * d, fin + 14 * d, surface - 13 * d, fin + 17 * d, surface + 3 * d)
        }
        wave(canvas, width, height, surface + 9 * d, 5 * d, -time * 1.8f, Color.argb(170, 16, 105, 165))
        wave(canvas, width, height, height * 0.55f, 7 * d, time, Color.argb(120, 8, 70, 130))
        wave(canvas, width, height, height - 14 * d, 6 * d, -time * 2.2f, Color.argb(200, 6, 50, 100))
        particles.take(26).forEachIndexed { i, p ->
            // Bubbles rise, mostly near the edges where they can be seen.
            val y = height - ((p[1] + time * (0.05f + p[2] * 0.08f)) % 1f) * (height - surface)
            val edge = if (i % 2 == 0) p[0] * 18 * d else width - p[0] * 18 * d
            val x = (if (i < 18) edge else p[0] * width) + sin(time * 2 + i) * 3 * d
            paint.style = Paint.Style.STROKE
            paint.color = Color.argb(170, 210, 245, 255)
            canvas.drawCircle(x, y, (2 + p[2] * 4) * d, paint)
        }
        if (theme.name != "Raft") for (i in 0..3) {
            val p = particles[i]
            val x = ((p[0] + time * (0.03f + p[2] * 0.04f)) % 1f) * (width + 40 * d) - 20 * d
            val y = surface + 20 * d + p[1] * (height - surface - 40 * d)
            fill(Color.rgb(255, 160, 70))
            canvas.drawOval(x - 8 * d, y - 4 * d, x + 8 * d, y + 4 * d, paint)
            shape(canvas, x - 7 * d, y, x - 14 * d, y - 6 * d, x - 14 * d, y + 6 * d)
        }
    }

    private fun fire(canvas: Canvas, width: Float, height: Float, time: Float) {
        val layers = intArrayOf(Color.argb(150, 190, 30, 10), Color.argb(180, 255, 110, 10), Color.argb(210, 255, 205, 60))
        layers.forEachIndexed { layer, color ->
            fill(color)
            var x = -10 * density
            var i = 0
            while (x < width) {
                val flicker = 0.7f + 0.3f * sin(time * (5 + i % 4) + i * 1.7f + layer)
                // Taller at the sides, where the keys leave room.
                val side = if (x < 30 * density || x > width - 40 * density) 3f else 1f
                val tall = (44 - layer * 12) * density * flicker * side
                shape(canvas, x, height, x + 12 * density, height - tall, x + 24 * density, height)
                x += 17 * density
                i++
            }
        }
        particles.forEachIndexed { i, p ->
            val y = height - ((p[1] + time * (0.05f + p[2] * 0.1f)) % 1f) * height
            fill(Color.argb(200, 255, 150 + (p[2] * 90).toInt(), 40))
            canvas.drawCircle(p[0] * width + sin(time * 2 + i) * 6 * density, y, (1 + p[2] * 2) * density, paint)
        }
    }

    // Square sun, drifting clouds and a grass-and-dirt floor.
    private fun blockWorld(canvas: Canvas, width: Float, height: Float, time: Float) {
        val d = density
        fill(Color.rgb(255, 232, 90))
        canvas.drawRect(width * 0.84f, 6 * d, width * 0.84f + 18 * d, 24 * d, paint)
        fill(Color.argb(215, 255, 255, 255))
        for (i in 0..3) {
            val x = ((particles[i][0] + time * 0.015f) % 1f) * (width + 60 * d) - 60 * d
            val y = (4 + particles[i][1] * 22) * d
            canvas.drawRect(x, y, x + 36 * d, y + 9 * d, paint)
            canvas.drawRect(x + 9 * d, y - 6 * d, x + 27 * d, y, paint)
        }
        val side = 10 * d
        var column = 0
        while (column * side < width) {
            val x = column * side
            for (row in 0..1) {
                fill(if ((column + row) % 3 == 0) Color.rgb(120, 82, 50) else Color.rgb(143, 100, 62))
                canvas.drawRect(x, height - (2 - row) * side, x + side, height - (1 - row) * side, paint)
            }
            fill(if (column % 2 == 0) Color.rgb(92, 160, 56) else Color.rgb(112, 184, 68))
            canvas.drawRect(x, height - 26 * d, x + side, height - 20 * d, paint)
            column++
        }
    }

    private fun space(canvas: Canvas, width: Float, height: Float, time: Float) {
        particles.forEachIndexed { i, p ->
            val x = ((p[0] - time * 0.01f * (1 + p[2] * 3)) % 1f + 1f) % 1f * width
            fill(Color.argb((140 + 100 * sin(time * 2 + i)).toInt().coerceIn(40, 240), 255, 255, 255))
            canvas.drawCircle(x, p[1] * height, (0.6f + p[2]) * density, paint)
        }
        fill(Color.rgb(150, 90, 200))
        canvas.drawCircle(width * 0.82f, 18 * density, 13 * density, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 2 * density
        paint.color = Color.rgb(230, 200, 140)
        canvas.drawOval(width * 0.82f - 24 * density, 13 * density, width * 0.82f + 24 * density, 23 * density, paint)
        val ship = ((time * 0.05f) % 1f) * (width + 80 * density) - 40 * density
        val y = height - 9 * density + sin(time * 2) * 2 * density
        fill(glow)
        shape(canvas, ship, y - 4 * density, ship + 18 * density, y, ship, y + 4 * density)
    }

    // A moonlit pine forest, with this theme's weather.
    private fun woods(canvas: Canvas, width: Float, height: Float, time: Float) {
        val d = density
        fill(Color.rgb(230, 236, 210))
        canvas.drawCircle(width * 0.85f, 15 * d, 10 * d, paint)
        var x = -10 * d
        var i = 0
        while (x < width + 20 * d) {
            val edge = if (x < 24 * d || x > width - 34 * d) 3f else 1f
            val tall = (22 + particles[i % particles.size][2] * 22) * d * edge
            fill(Color.rgb(8, 30 + i % 3 * 7, 22))
            shape(canvas, x, height, x + 12 * d, height - tall, x + 24 * d, height)
            x += 16 * d
            i++
        }
        particles.forEachIndexed { n, p ->
            val y = ((p[1] + time * (0.06f + p[2] * 0.08f) * if (theme.name == "Sons of the Forest") 5 else 1) % 1f) * height
            val px = p[0] * width + sin(time + n) * 5 * d
            when (theme.name) {
                "Valheim" -> { fill(Color.argb(190, 255, 255, 255)); canvas.drawCircle(px, y, (1 + p[2] * 2) * d, paint) }
                "Sons of the Forest" -> { fill(Color.argb(120, 180, 210, 255)); canvas.drawRect(p[0] * width, y, p[0] * width + d, y + 9 * d, paint) }
                else -> { fill(Color.argb(190, 150, 205, 90)); canvas.drawOval(px - 4 * d, y - 2 * d, px + 4 * d, y + 2 * d, paint) }
            }
        }
    }

    private fun matrix(canvas: Canvas, width: Float, height: Float, time: Float) {
        paint.style = Paint.Style.FILL
        paint.textSize = 11 * density
        val step = 13 * density
        var column = 0
        while (column * step < width) {
            val p = particles[column % particles.size]
            val head = ((p[1] + column * 0.13f + time * (0.15f + p[2] * 0.3f)) % 1f) * (height + 8 * step)
            for (tail in 0..7) {
                paint.color = tint(glow, 230 - tail * 28)
                val digit = if ((column * 7 + tail * 3 + (time * 4).toInt()) % 2 == 0) "0" else "1"
                canvas.drawText(digit, column * step + 2, head - tail * step, paint)
            }
            column++
        }
    }

    private fun particle(canvas: Canvas, i: Int, p: FloatArray, width: Float, height: Float, time: Float) {
        val size = (1.5f + p[2] * 3f) * density
        val speed = 0.03f + p[2] * 0.07f
        // Positive travel falls, negative travel rises.
        val travel = when (scenery) {
            Scenery.STARS, Scenery.BLOCKS -> 0f
            Scenery.EMBERS, Scenery.BUBBLES -> -speed
            Scenery.RAIN -> speed * 6
            else -> speed
        }
        val y = (((p[1] + travel * time) % 1f) + 1f) % 1f * height
        val x = p[0] * width + if (travel != 0f && scenery != Scenery.RAIN) sin(time + i) * 8 * density else 0f
        when (scenery) {
            Scenery.STARS -> {
                paint.color = tint(bright, (110 + 100 * sin(time * (1 + p[2] * 2) + i)).toInt().coerceIn(20, 220))
                canvas.drawCircle(x, y, size * 0.55f, paint)
            }
            Scenery.SNOW -> {
                paint.color = tint(bright, 150)
                canvas.drawCircle(x, y, size * 0.7f, paint)
            }
            Scenery.EMBERS -> {
                paint.color = tint(glow, 50)
                canvas.drawCircle(x, y, size * 1.8f, paint)
                paint.color = tint(glow, 190)
                canvas.drawCircle(x, y, size * 0.6f, paint)
            }
            Scenery.RAIN -> {
                paint.color = tint(glow, 110)
                canvas.drawLine(x, y, x, y + size * 5, paint)
            }
            Scenery.BUBBLES -> {
                paint.style = Paint.Style.STROKE
                paint.color = tint(bright, 110)
                canvas.drawCircle(x, y, size * 2, paint)
                paint.style = Paint.Style.FILL
            }
            Scenery.BLOCKS -> {
                paint.color = tint(if (i % 2 == 0) theme.key else theme.special, 120)
                val side = size * 4
                canvas.drawRect(x, y, x + side, y + side, paint)
            }
            Scenery.CONFETTI, Scenery.LEAVES -> {
                val colors = if (scenery == Scenery.CONFETTI) intArrayOf(theme.key, theme.special, theme.selection, bright)
                    else intArrayOf(Color.rgb(140, 200, 90), Color.rgb(230, 170, 60), Color.rgb(90, 160, 90))
                paint.color = tint(colors[i % colors.size], 170)
                canvas.save()
                canvas.rotate(time * 60 * (p[2] + 0.3f) + i * 37, x, y)
                canvas.drawOval(x - size * 1.4f, y - size * 0.6f, x + size * 1.4f, y + size * 0.6f, paint)
                canvas.restore()
            }
            else -> {}
        }
    }

    override fun setAlpha(alpha: Int) { paint.alpha = alpha }
    override fun setColorFilter(filter: ColorFilter?) { paint.colorFilter = filter }
    @Deprecated("Deprecated in Java")
    override fun getOpacity() = PixelFormat.OPAQUE
}
