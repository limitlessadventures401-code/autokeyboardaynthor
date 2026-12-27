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
