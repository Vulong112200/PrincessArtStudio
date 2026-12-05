package com.kidart.princess.drawing

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.PorterDuff
import android.graphics.PorterDuffXfermode
import android.graphics.RectF
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.kidart.princess.coloring.Paints
import kotlin.math.hypot
import kotlin.math.min
import kotlin.random.Random

/** One undoable drawing operation (ADR-004). */
sealed interface DrawOp {
    class Stroke(val paint: String, val eraser: Boolean, val width: Float, val seed: Int) : DrawOp {
        var pts = FloatArray(64); private set
        var n = 0; private set
        fun add(x: Float, y: Float) {
            if (n * 2 + 2 > pts.size) pts = pts.copyOf(pts.size * 2)
            pts[n * 2] = x; pts[n * 2 + 1] = y; n++
        }
    }
    class Stamp(val bitmap: Bitmap, val x: Float, val y: Float, val size: Float) : DrawOp
    data object Clear : DrawOp
}

/**
 * Ink layer + bounded history. The ink bitmap is drawn incrementally while the finger moves;
 * undo/redo rebuilds it from [base] + remaining operations.
 */
class DrawSurface(val w: Int = W, val h: Int = H, base: Bitmap? = null) {
    private val baseBmp: Bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888).also { b ->
        if (base != null) Canvas(b).drawBitmap(base, null, RectF(0f, 0f, w.toFloat(), h.toFloat()), null)
    }
    val ink: Bitmap = baseBmp.copy(Bitmap.Config.ARGB_8888, true)
    val inkImg: ImageBitmap = ink.asImageBitmap()
    private val canvas = Canvas(ink)
    val history = DrawHistory<DrawOp>(50) { op -> draw(Canvas(baseBmp), op) }
    private var current: DrawOp.Stroke? = null

    /** Bumped on every visible change so Compose redraws. */
    var version by mutableIntStateOf(0)
        private set
    var touched = false
        private set

    private val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND
    }
    private val fill = Paint(Paint.ANTI_ALIAS_FLAG)
    private val clear = PorterDuffXfermode(PorterDuff.Mode.CLEAR)
    private val path = android.graphics.Path()

    fun begin(x: Float, y: Float, paint: String, eraser: Boolean, width: Float) {
        current = DrawOp.Stroke(paint, eraser, width, Random.nextInt()).also { it.add(x, y) }
    }

    fun move(x: Float, y: Float) {
        val s = current ?: return
        val lx = s.pts[s.n * 2 - 2]; val ly = s.pts[s.n * 2 - 1]
        if (hypot(x - lx, y - ly) < 1.5f) return
        s.add(x, y)
        if (s.n >= 3) { segment(canvas, s, s.n - 2); version++ }
    }

    fun end() {
        val s = current ?: return
        current = null
        if (s.n < 3) dot(canvas, s) else tail(canvas, s)
        history.add(s)
        touched = true
        version++
    }

    fun stamp(bmp: Bitmap, x: Float, y: Float, size: Float) {
        val op = DrawOp.Stamp(bmp, x, y, size)
        draw(canvas, op)
        history.add(op)
        touched = true
        version++
    }

    fun clearAll() {
        history.add(DrawOp.Clear)
        ink.eraseColor(0)
        touched = true
        version++
    }

    fun undo() { if (history.undo()) rebuild() }
    fun redo() { if (history.redo()) rebuild() }

    private fun rebuild() {
        ink.eraseColor(0)
        canvas.drawBitmap(baseBmp, 0f, 0f, null)
        history.items.forEach { draw(canvas, it) }
        touched = true
        version++
    }

    private fun draw(c: Canvas, op: DrawOp) = when (op) {
        is DrawOp.Stroke -> if (op.n < 3) dot(c, op) else { for (i in 1 until op.n - 1) segment(c, op, i); tail(c, op) }
        is DrawOp.Stamp -> c.drawBitmap(op.bitmap, null, RectF(op.x - op.size / 2, op.y - op.size / 2, op.x + op.size / 2, op.y + op.size / 2), fill)
        DrawOp.Clear -> c.drawColor(0, PorterDuff.Mode.CLEAR)
    }

    private fun setup(s: DrawOp.Stroke, x: Float, y: Float, i: Int) {
        p.strokeWidth = s.width
        p.xfermode = if (s.eraser) clear else null
        p.color = when {
            s.eraser -> 0xFF000000.toInt()
            s.paint == Paints.RAINBOW -> Paints.hsv((i * 6f) % 360f, 0.6f, 1f)
            s.paint == Paints.GLITTER -> 0xFFF7A8D0.toInt()
            else -> Paints.color(s.paint, x.toInt(), y.toInt(), w, h)
        }
    }

    /** Quadratic segment i: from mid(p[i-1],p[i]) to mid(p[i],p[i+1]) with p[i] as control point. */
    private fun segment(c: Canvas, s: DrawOp.Stroke, i: Int) {
        val a = s.pts
        val x0 = (a[i * 2 - 2] + a[i * 2]) / 2; val y0 = (a[i * 2 - 1] + a[i * 2 + 1]) / 2
        val x1 = (a[i * 2] + a[i * 2 + 2]) / 2; val y1 = (a[i * 2 + 1] + a[i * 2 + 3]) / 2
        if (i == 1) { setup(s, a[0], a[1], 0); c.drawLine(a[0], a[1], x0, y0, p) }
        setup(s, a[i * 2], a[i * 2 + 1], i)
        path.rewind(); path.moveTo(x0, y0); path.quadTo(a[i * 2], a[i * 2 + 1], x1, y1)
        c.drawPath(path, p)
        if (s.paint == Paints.GLITTER && !s.eraser) sparkle(c, s, x1, y1, i)
    }

    private fun tail(c: Canvas, s: DrawOp.Stroke) {
        val a = s.pts; val k = s.n - 1
        setup(s, a[k * 2], a[k * 2 + 1], k)
        c.drawLine((a[k * 2 - 2] + a[k * 2]) / 2, (a[k * 2 - 1] + a[k * 2 + 1]) / 2, a[k * 2], a[k * 2 + 1], p)
    }

    private fun dot(c: Canvas, s: DrawOp.Stroke) {
        setup(s, s.pts[0], s.pts[1], 0)
        p.style = Paint.Style.FILL
        c.drawCircle(s.pts[0], s.pts[1], s.width / 2, p)
        p.style = Paint.Style.STROKE
    }

    private fun sparkle(c: Canvas, s: DrawOp.Stroke, x: Float, y: Float, i: Int) {
        val r = Random(s.seed * 31 + i)
        if (r.nextInt(3) != 0) return
        fill.color = if (r.nextBoolean()) 0xFFFFFFFF.toInt() else 0xFFFFE07A.toInt()
        c.drawCircle(x + (r.nextFloat() - 0.5f) * s.width, y + (r.nextFloat() - 0.5f) * s.width, s.width * (0.08f + r.nextFloat() * 0.12f), fill)
    }

    fun release() { ink.recycle(); baseBmp.recycle() }

    companion object { const val W = 1600; const val H = 1000 }
}

/** Fit transform between the view and the logical canvas. */
class Fit(viewW: Float, viewH: Float, w: Int, h: Int) {
    val scale = min(viewW / w, viewH / h)
    val ox = (viewW - w * scale) / 2
    val oy = (viewH - h * scale) / 2
    fun toCanvas(o: Offset) = Offset((o.x - ox) / scale, (o.y - oy) / scale)
}

/**
 * Letterboxed drawing board: paper (color or picture), optional guide drawn under the ink, the ink,
 * and an optional overlay. [onDown]/[onMove]/[onUp] receive logical canvas coordinates.
 */
@Composable
fun DrawBoard(
    surface: DrawSurface,
    paperColor: Color,
    paper: ImageBitmap?,
    modifier: Modifier = Modifier,
    guide: (DrawScope.() -> Unit)? = null,
    overlay: (DrawScope.() -> Unit)? = null,
    onDown: (Offset) -> Unit,
    onMove: (Offset) -> Unit,
    onUp: () -> Unit,
) {
    val w = surface.w
    val h = surface.h
    Canvas(
        modifier.fillMaxSize().pointerInput(surface) {
            awaitEachGesture {
                val down = awaitFirstDown()
                val fit = Fit(size.width.toFloat(), size.height.toFloat(), w, h)
                onDown(fit.toCanvas(down.position))
                while (true) {
                    val e = awaitPointerEvent()
                    val ch = e.changes.firstOrNull { it.id == down.id } ?: break
                    if (!ch.pressed) break
                    ch.historical.forEach { onMove(fit.toCanvas(it.position)) }
                    onMove(fit.toCanvas(ch.position))
                    if (ch.positionChange() != Offset.Zero) ch.consume()
                }
                onUp()
            }
        }
    ) {
        @Suppress("UNUSED_EXPRESSION") surface.version
        val fit = Fit(size.width, size.height, w, h)
        val dw = (w * fit.scale).toInt(); val dh = (h * fit.scale).toInt()
        val ox = fit.ox.toInt(); val oy = fit.oy.toInt()
        drawRoundRect(paperColor, Offset(ox.toFloat(), oy.toFloat()), Size(dw.toFloat(), dh.toFloat()), CornerRadius(20f))
        if (paper != null) drawImage(paper, dstOffset = IntOffset(ox, oy), dstSize = IntSize(dw, dh), filterQuality = FilterQuality.Medium)
        clipRect(fit.ox, fit.oy, fit.ox + dw, fit.oy + dh) {
            if (guide != null) withTransform({ translate(fit.ox, fit.oy); scale(fit.scale, fit.scale, Offset.Zero) }) { guide() }
            drawImage(surface.inkImg, dstOffset = IntOffset(ox, oy), dstSize = IntSize(dw, dh), filterQuality = FilterQuality.Medium)
            if (overlay != null) withTransform({ translate(fit.ox, fit.oy); scale(fit.scale, fit.scale, Offset.Zero) }) { overlay() }
        }
    }
}
