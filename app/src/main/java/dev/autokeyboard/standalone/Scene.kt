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
            Scenery.STORM -> storm(canvas, width, height, time)
            Scenery.LAVA -> lava(canvas, width, height, time)
            Scenery.CAVE -> cave(canvas, width, height, time)
            Scenery.PORTAL -> portals(canvas, width, height, time)
            Scenery.ALERT -> alert(canvas, width, height, time)
            Scenery.AURORA -> aurora(canvas, width, height, time)
            Scenery.SWIRL -> swirl(canvas, width, height, time)
            Scenery.HALO -> halo(canvas, width, height, time)
            Scenery.CITY -> city(canvas, width, height, time)
            Scenery.SUNSET -> sunset(canvas, width, height, time)
            Scenery.FIREFLIES -> fireflies(canvas, width, height, time)
            Scenery.ABYSS -> abyss(canvas, width, height, time)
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
        if (theme.name.startsWith("Raft")) {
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
        if (!theme.name.startsWith("Raft")) for (i in 0..3) {
            val p = particles[i]
            val x = ((p[0] + time * (0.03f + p[2] * 0.04f)) % 1f) * (width + 40 * d) - 20 * d
            val y = surface + 20 * d + p[1] * (height - surface - 40 * d)
            fill(Color.rgb(255, 160, 70))
            canvas.drawOval(x - 8 * d, y - 4 * d, x + 8 * d, y + 4 * d, paint)
            shape(canvas, x - 7 * d, y, x - 14 * d, y - 6 * d, x - 14 * d, y + 6 * d)
        }
    }

    private fun dot(canvas: Canvas, x: Float, y: Float, radius: Float, color: Int) {
        fill(color)
        canvas.drawCircle(x, y, radius, paint)
    }

    private fun line(canvas: Canvas, x1: Float, y1: Float, x2: Float, y2: Float, thick: Float, color: Int) {
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = thick
        paint.color = color
        canvas.drawLine(x1, y1, x2, y2, paint)
    }

    // The raft in rough seas, with rain and a soft flash of lightning now and then.
    private fun storm(canvas: Canvas, width: Float, height: Float, time: Float) {
        water(canvas, width, height, time * 1.7f)
        val d = density
        particles.forEach { p ->
            val y = ((p[1] + time * (0.7f + p[2])) % 1f) * height
            val x = p[0] * width
            line(canvas, x, y, x - 4 * d, y + 11 * d, d, Color.argb(120, 200, 220, 255))
        }
        val cycle = time % 7f
        if (animate && cycle < 0.35f) {
            fill(Color.argb((70 * (1 - cycle / 0.35f)).toInt(), 220, 230, 255))
            canvas.drawRect(0f, 0f, width, height, paint)
            val x = width * particles[(time / 7f).toInt() % particles.size][0]
            line(canvas, x, 0f, x - 9 * d, 16 * d, 2 * d, Color.WHITE)
            line(canvas, x - 9 * d, 16 * d, x + 3 * d, 22 * d, 2 * d, Color.WHITE)
            line(canvas, x + 3 * d, 22 * d, x - 7 * d, 40 * d, 2 * d, Color.WHITE)
        }
    }

    private fun lava(canvas: Canvas, width: Float, height: Float, time: Float) {
        val d = density
        // Molten drips from the ceiling.
        for (i in 0..5) {
            val x = particles[i][0] * width
            val drop = ((particles[i][1] + time * 0.25f) % 1f)
            line(canvas, x, 0f, x, 8 * d, 3 * d, Color.rgb(255, 120, 20))
            dot(canvas, x, 8 * d + drop * drop * height, 2.5f * d, Color.rgb(255, 160, 40))
        }
        wave(canvas, width, height, height - 24 * d, 4 * d, time * 1.2f, Color.rgb(200, 50, 8))
        wave(canvas, width, height, height - 16 * d, 4 * d, -time * 1.6f, Color.rgb(255, 120, 12))
        wave(canvas, width, height, height - 7 * d, 3 * d, time * 2f, Color.rgb(255, 200, 50))
        particles.forEachIndexed { i, p ->
            val pop = (p[1] + time * (0.2f + p[2] * 0.3f)) % 1f
            dot(canvas, p[0] * width + sin(time + i) * 4 * d, height - 14 * d - pop * height * 0.6f,
                (1 - pop) * 3 * d, Color.argb(((1 - pop) * 230).toInt(), 255, 170, 40))
        }
    }

    // Jagged rock, twinkling ore and two flickering torches.
    private fun cave(canvas: Canvas, width: Float, height: Float, time: Float) {
        val d = density
        var x = 0f
        var i = 0
        while (x < width) {
            val p = particles[i % particles.size]
            fill(Color.argb(200, 0, 0, 0))
            shape(canvas, x, 0f, x + 11 * d, (10 + p[2] * 24) * d, x + 22 * d, 0f)
            shape(canvas, x, height, x + 11 * d, height - (8 + p[0] * 18) * d, x + 22 * d, height)
            x += 20 * d
            i++
        }
        val ores = intArrayOf(glow, Color.rgb(90, 230, 255), Color.rgb(255, 210, 70), Color.rgb(200, 120, 255))
        particles.forEachIndexed { n, p ->
            val shine = (0.5f + 0.5f * sin(time * (1 + p[2] * 2) + n)).coerceIn(0f, 1f)
            val px = if (n % 2 == 0) p[0] * 20 * d else width - p[0] * 20 * d
            val ox = if (n < 26) px else p[0] * width
            val oy = p[1] * height
            val size = (2 + p[2] * 3) * d
            fill(tint(ores[n % ores.size], (90 + 165 * shine).toInt()))
            shape(canvas, ox, oy - size, ox + size * 0.7f, oy, ox, oy + size, ox - size * 0.7f, oy)
        }
        for (tx in floatArrayOf(8 * d, width - 8 * d)) {
            val flicker = 1 + 0.15f * sin(time * 11 + tx)
            val ty = height * 0.3f
            dot(canvas, tx, ty, 22 * d * flicker, Color.argb(45, 255, 170, 60))
            fill(Color.rgb(120, 80, 40))
            canvas.drawRect(tx - 2 * d, ty, tx + 2 * d, ty + 16 * d, paint)
            dot(canvas, tx, ty - 2 * d, 4 * d * flicker, Color.rgb(255, 190, 50))
        }
    }

    private fun portals(canvas: Canvas, width: Float, height: Float, time: Float) {
        val d = density
        val ends = arrayOf(9 * d to Color.rgb(0, 162, 255), width - 9 * d to Color.rgb(255, 140, 0))
        ends.forEach { (x, color) ->
            val y = height * 0.52f
            for (ring in 4 downTo 0) {
                val pulse = 1 + 0.06f * sin(time * 4 - ring)
                fill(tint(color, 40 + (4 - ring) * 45))
                canvas.drawOval(x - (6 + ring * 3) * d * pulse, y - (30 + ring * 8) * d * pulse,
                    x + (6 + ring * 3) * d * pulse, y + (30 + ring * 8) * d * pulse, paint)
            }
        }
        // Sparks cross from the blue side to the orange side.
        particles.forEachIndexed { i, p ->
            val across = (p[0] + time * (0.08f + p[2] * 0.12f)) % 1f
            dot(canvas, across * width, p[1] * height, (1 + p[2] * 2) * d, if (across < 0.5f) ends[0].second else ends[1].second)
        }
    }

    // A slow red pulse, kept gentle on purpose.
    private fun alert(canvas: Canvas, width: Float, height: Float, time: Float) {
        val pulse = 0.5f + 0.5f * sin(time * 2.2f)
        fill(Color.argb((20 + 55 * pulse).toInt(), 255, 30, 30))
        canvas.drawRect(0f, 0f, width, height, paint)
        val d = density
        var x = -20 * d + (time * 18 * d) % (24 * d)
        while (x < width + 20 * d) {
            fill(Color.rgb(230, 190, 20))
            shape(canvas, x, height, x + 10 * d, height - 9 * d, x + 20 * d, height - 9 * d, x + 10 * d, height)
            x += 24 * d
        }
        for (lamp in floatArrayOf(14 * d, width - 14 * d)) {
            dot(canvas, lamp, 14 * d, 20 * d * (0.6f + 0.4f * pulse), Color.argb(70, 255, 40, 40))
            dot(canvas, lamp, 14 * d, 6 * d, Color.rgb(255, 60, 50))
        }
    }

    private fun aurora(canvas: Canvas, width: Float, height: Float, time: Float) {
        val colors = intArrayOf(Color.rgb(60, 255, 160), Color.rgb(80, 200, 255), Color.rgb(170, 110, 255))
        colors.forEachIndexed { band, color ->
            var x = 0f
            while (x < width) {
                val top = height * 0.04f * band + sin(x / (60 * density) + time * 0.7f + band * 2) * 14 * density + 10 * density
                val long = height * (0.25f + 0.12f * sin(x / (31 * density) - time + band))
                line(canvas, x, top, x, top + long, 7 * density, tint(color, 38))
                x += 7 * density
            }
        }
        particles.forEachIndexed { i, p ->
            dot(canvas, p[0] * width, p[1] * height, (0.5f + p[2]) * density,
                Color.argb((130 + 100 * sin(time * 2 + i)).toInt().coerceIn(30, 230), 255, 255, 255))
        }
    }

    private fun swirl(canvas: Canvas, width: Float, height: Float, time: Float) {
        val cx = width / 2
        val cy = height / 2
        for (arm in 0..5) {
            for (step in 1..22) {
                val angle = arm * 1.047f + step * 0.22f + time * 0.35f
                val reach = step / 22f * width * 0.65f
                dot(canvas, cx + reach * kotlin.math.cos(angle), cy + reach * sin(angle) * height / width * 1.3f,
                    (3 + step * 0.7f) * density, tint(if (arm % 2 == 0) theme.special else theme.selection, 55))
            }
        }
    }

    // A great golden ring with drifting golden motes.
    private fun halo(canvas: Canvas, width: Float, height: Float, time: Float) {
        val d = density
        paint.style = Paint.Style.STROKE
        val glimmer = 0.5f + 0.5f * sin(time * 1.3f)
        for ((thick, alpha) in listOf(16f to 35, 7f to 80, 2f to 220)) {
            paint.strokeWidth = thick * d
            paint.color = Color.argb((alpha * (0.7f + 0.3f * glimmer)).toInt(), 255, 214, 90)
            canvas.drawCircle(width / 2, height * 0.55f, height * 0.5f, paint)
            canvas.drawCircle(width / 2, height * 0.22f, height * 0.2f, paint)
        }
        particles.forEachIndexed { i, p ->
            val y = ((p[1] + time * (0.03f + p[2] * 0.05f)) % 1f) * height
            dot(canvas, p[0] * width + sin(time + i) * 10 * d, y, (1 + p[2] * 2) * d, Color.argb(190, 255, 220, 100))
        }
    }

    private fun city(canvas: Canvas, width: Float, height: Float, time: Float) {
        val d = density
        var x = 0f
        var i = 0
        while (x < width) {
            val p = particles[i % particles.size]
            val edge = if (x < 30 * d || x > width - 50 * d) 0.45f else 0.16f
            val top = height * (1 - edge - p[2] * 0.3f)
            fill(Color.rgb(14, 8, 32))
            canvas.drawRect(x, top, x + 24 * d, height, paint)
            var y = top + 5 * d
            var row = 0
            while (y < height - 5 * d) {
                for (col in 0..2) if ((i * 5 + row * 3 + col + (time * 0.5f).toInt()) % 4 == 0) {
                    fill(if ((row + col) % 2 == 0) Color.rgb(255, 60, 200) else Color.rgb(0, 240, 255))
                    canvas.drawRect(x + (4 + col * 7) * d, y, x + (7 + col * 7) * d, y + 3 * d, paint)
                }
                y += 7 * d
                row++
            }
            x += 27 * d
            i++
        }
        // Flying traffic.
        for (car in 0..3) {
            val cx = ((particles[car][0] + time * (0.1f + car * 0.03f)) % 1f) * (width + 60 * d) - 30 * d
            val cy = (8 + car * 9) * d
            line(canvas, cx - 18 * d, cy, cx, cy, 2 * d, if (car % 2 == 0) Color.rgb(252, 238, 10) else Color.rgb(255, 60, 90))
        }
    }

    private fun sunset(canvas: Canvas, width: Float, height: Float, time: Float) {
        val d = density
        val horizon = height * 0.62f
        dot(canvas, width / 2, horizon, height * 0.42f, Color.argb(90, 255, 220, 120))
        dot(canvas, width / 2, horizon, height * 0.32f, Color.rgb(255, 190, 80))
        fill(Color.rgb(36, 12, 48))
        canvas.drawRect(0f, horizon, width, height, paint)
        for (i in -6..6) line(canvas, width / 2 + i * 10 * d, horizon, width / 2 + i * width / 7, height, d, Color.argb(110, 255, 90, 160))
        line(canvas, 0f, horizon, width, horizon, 2 * d, Color.rgb(255, 120, 150))
        // Palm trees at both edges, swaying.
        for (side in floatArrayOf(12 * d, width - 12 * d)) {
            val sway = sin(time * 1.2f + side) * 3 * d
            val top = height * 0.26f
            line(canvas, side, height, side + sway, top, 5 * d, Color.rgb(20, 6, 26))
            for (leaf in listOf(-24f to 8f, -18f to -10f, 0f to -16f, 18f to -10f, 24f to 8f)) {
                line(canvas, side + sway, top, side + sway + leaf.first * d, top + leaf.second * d, 4 * d, Color.rgb(20, 6, 26))
            }
        }
    }

    private fun fireflies(canvas: Canvas, width: Float, height: Float, time: Float) {
        val d = density
        dot(canvas, width * 0.85f, 15 * d, 9 * d, Color.rgb(235, 240, 215))
        particles.forEachIndexed { i, p ->
            val x = p[0] * width + sin(time * (0.4f + p[2]) + i) * 14 * d
            val y = p[1] * height + kotlin.math.cos(time * (0.3f + p[2]) + i * 2) * 12 * d
            val shine = (0.5f + 0.5f * sin(time * 2.4f + i * 1.9f)).coerceIn(0f, 1f)
            dot(canvas, x, y, 6 * d * shine, tint(glow, (55 * shine).toInt()))
            dot(canvas, x, y, 1.7f * d, tint(glow, (80 + 175 * shine).toInt()))
        }
    }

    // Deep water lit only by drifting jellyfish.
    private fun abyss(canvas: Canvas, width: Float, height: Float, time: Float) {
        val d = density
        for (i in 0..6) {
            val p = particles[i]
            val x = if (i < 4) (if (i % 2 == 0) 12 * d else width - 12 * d) else p[0] * width
            val y = height - ((p[1] + time * (0.025f + p[2] * 0.02f)) % 1f) * (height + 60 * d) + 30 * d
            val beat = 1 + 0.15f * sin(time * 3 + i)
            val color = if (i % 2 == 0) Color.rgb(90, 240, 255) else Color.rgb(220, 130, 255)
            dot(canvas, x, y, 18 * d, tint(color, 35))
            fill(tint(color, 200))
            canvas.drawArc(x - 9 * d * beat, y - 9 * d, x + 9 * d * beat, y + 9 * d, 180f, 180f, true, paint)
            for (leg in -2..2) line(canvas, x + leg * 3 * d, y, x + leg * 3 * d + sin(time * 4 + leg) * 3 * d, y + 15 * d, d, tint(color, 150))
        }
        particles.forEach { p ->
            dot(canvas, p[0] * width, ((p[1] - time * 0.02f) % 1f + 1f) % 1f * height, p[2] * 2 * d, Color.argb(90, 170, 230, 255))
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
