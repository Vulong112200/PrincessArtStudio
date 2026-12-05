package com.kidart.princess.coloring

import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max

/**
 * Region fill on a precomputed label map (ADR-003). Pure Kotlin: no Android types, unit-tested on the JVM.
 * [labels] holds one byte per pixel: 0 = outline/outside, 1..255 = region id.
 * [pixels] is the ARGB color layer drawn under the outline (0 = untouched, shows white paper).
 */
class ColoringEngine(val width: Int, val height: Int, private val labels: ByteArray) {
    val pixels = IntArray(width * height)
    val regionCount: Int = labels.maxOf { it.toInt() and 0xFF }

    /** Current paint per region ("#RRGGBB" or a special paint name), null = not colored. */
    val fills = arrayOfNulls<String>(regionCount + 1)

    /** Bounding box per region: [minX, minY, maxX, maxY]. */
    val boxes: Array<IntArray> = Array(regionCount + 1) { intArrayOf(width, height, -1, -1) }

    private val history = ArrayDeque<Pair<Int, String?>>()

    init {
        for (y in 0 until height) for (x in 0 until width) {
            val r = labels[y * width + x].toInt() and 0xFF
            if (r == 0) continue
            val b = boxes[r]
            if (x < b[0]) b[0] = x
            if (y < b[1]) b[1] = y
            if (x > b[2]) b[2] = x
            if (y > b[3]) b[3] = y
        }
    }

    fun labelAt(x: Int, y: Int): Int =
        if (x in 0 until width && y in 0 until height) labels[y * width + x].toInt() and 0xFF else 0

    /** Finds a region near (x,y) so a tap that lands on the outline still colors something. */
    fun labelNear(x: Int, y: Int, radius: Int): Int {
        labelAt(x, y).let { if (it != 0) return it }
        for (r in 2..radius step 2) for (dy in -r..r step r) for (dx in -r..r step max(1, r / 2)) {
            val l = labelAt(x + dx, y + dy)
            if (l != 0) return l
        }
        return 0
    }

    /** Distance from (cx,cy) to the farthest corner of the region's box: the ripple's full radius. */
    fun maxRadius(label: Int, cx: Int, cy: Int): Float {
        val b = boxes[label]
        return hypot(max(abs(cx - b[0]), abs(cx - b[2])).toFloat(), max(abs(cy - b[1]), abs(cy - b[3])).toFloat())
    }

    /** Records the change for undo; call once per tap before painting steps. */
    fun begin(label: Int, paint: String): Boolean {
        if (label !in 1..regionCount || fills[label] == paint) return false
        history.addLast(label to fills[label])
        if (history.size > MAX_UNDO) history.removeFirst()
        fills[label] = paint
        return true
    }

    /** Paints the region's pixels within [radius] of (cx,cy). Radius = Float.MAX_VALUE paints all. */
    fun paint(label: Int, cx: Int, cy: Int, radius: Float) {
        val paint = fills[label]
        val b = boxes[label]
        val r2 = if (radius == Float.MAX_VALUE) Float.MAX_VALUE else radius * radius
        val lab = label.toByte()
        for (y in b[1]..b[3]) {
            val row = y * width
            val dy = (y - cy).toFloat()
            for (x in b[0]..b[2]) {
                val i = row + x
                if (labels[i] != lab) continue
                val dx = (x - cx).toFloat()
                if (dx * dx + dy * dy <= r2) pixels[i] = if (paint == null) 0 else Paints.color(paint, x, y, width, height)
            }
        }
    }

    /** Undo the last fill; returns the region to repaint, or 0 if nothing to undo. */
    fun undo(): Int {
        val (label, prev) = history.removeLastOrNull() ?: return 0
        fills[label] = prev
        paint(label, 0, 0, Float.MAX_VALUE)
        return label
    }

    val canUndo get() = history.isNotEmpty()

    /** Restores saved fills (label -> paint) without touching the undo history. */
    fun restore(saved: Map<Int, String>) {
        saved.forEach { (l, p) -> if (l in 1..regionCount) { fills[l] = p; paint(l, 0, 0, Float.MAX_VALUE) } }
    }

    fun clearAll() {
        for (l in 1..regionCount) if (fills[l] != null) { history.addLast(l to fills[l]); fills[l] = null }
        while (history.size > MAX_UNDO) history.removeFirst()
        pixels.fill(0)
    }

    fun saved(): Map<Int, String> = (1..regionCount).mapNotNull { l -> fills[l]?.let { l to it } }.toMap()

    companion object { const val MAX_UNDO = 60 }
}

/** Paint colors, including the magic ones (computed per pixel). Pure functions for testability. */
object Paints {
    const val RAINBOW = "rainbow"
    const val GLITTER = "glitter"
    const val GOLD = "gold"

    fun parse(hex: String): Int = (0xFF000000 or hex.removePrefix("#").toLong(16)).toInt()

    fun color(paint: String, x: Int, y: Int, w: Int, h: Int): Int = when (paint) {
        RAINBOW -> hsv(((x + y).toFloat() / (w + h)) * 360f * 1.5f % 360f, 0.45f, 1f)
        GOLD -> {
            val t = ((x * 0.7f + y).toFloat() / (w * 0.7f + h))
            val k = 0.5f + 0.5f * kotlin.math.sin(t * 18f)
            argb(255, (230 + 25 * k).toInt(), (175 + 50 * k).toInt(), (40 + 60 * k).toInt())
        }
        GLITTER -> {
            val hsh = (x * 73856093) xor (y * 19349663)
            if ((hsh and 0x3F) == 0) 0xFFFFFFFF.toInt() else if ((hsh and 0x3F) < 4) 0xFFFFE3F1.toInt() else 0xFFF7A8D0.toInt()
        }
        else -> parse(paint)
    }

    fun argb(a: Int, r: Int, g: Int, b: Int) = (a shl 24) or (r.coerceIn(0, 255) shl 16) or (g.coerceIn(0, 255) shl 8) or b.coerceIn(0, 255)

    fun hsv(hDeg: Float, s: Float, v: Float): Int {
        val c = v * s
        val hp = hDeg / 60f
        val x = c * (1 - abs(hp % 2 - 1))
        val (r, g, b) = when (hp.toInt()) {
            0 -> Triple(c, x, 0f); 1 -> Triple(x, c, 0f); 2 -> Triple(0f, c, x)
            3 -> Triple(0f, x, c); 4 -> Triple(x, 0f, c); else -> Triple(c, 0f, x)
        }
        val m = v - c
        return argb(255, ((r + m) * 255).toInt(), ((g + m) * 255).toInt(), ((b + m) * 255).toInt())
    }
}
