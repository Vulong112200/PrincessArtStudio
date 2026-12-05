package com.kidart.princess.fashion

import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import androidx.compose.ui.graphics.asAndroidPath
import com.kidart.princess.svg.Svg
import com.kidart.princess.svg.SvgDoc
import com.kidart.princess.svg.SvgShape
import com.kidart.princess.ui.KidColor

/** One dress-up SVG (docs/ASSET_GUIDELINES.md §6, ADR-005). */
class FashionItem(val slot: String, val id: String, val doc: SvgDoc) {
    val vi get() = doc.attrs["vi"] ?: id
    val en get() = doc.attrs["en"] ?: id
    val defaultColor: Int? get() = doc.attrs["color"]?.let(Svg::color)

    /** Union of all path bounds, for thumbnails. */
    val bounds: RectF by lazy {
        val r = RectF(); val tmp = RectF()
        doc.shapes.forEachIndexed { i, s -> s.path.asAndroidPath().computeBounds(tmp, true); if (i == 0) r.set(tmp) else r.union(tmp) }
        r
    }
}

object Slots {
    const val BODY = "body"
    const val HAIR = "hair"
    const val DRESS = "dress"
    const val SHOES = "shoes"
    const val ACCESSORY = "accessory"
    const val BACKGROUND = "background"
    val PICKABLE = listOf(HAIR, DRESS, SHOES, ACCESSORY, BACKGROUND)
    val TINTED = setOf(HAIR, DRESS, SHOES)
    const val MULTI = ACCESSORY
}

/** What she is wearing. [colors] holds only colors the child picked; otherwise the item's own color is used. */
data class Outfit(val picks: Map<String, List<String>>, val colors: Map<String, Int> = emptyMap()) {
    fun first(slot: String) = picks[slot]?.firstOrNull()

    fun toMeta(): Map<String, String> =
        picks.mapKeys { "slot.${it.key}" }.mapValues { it.value.joinToString(",") } +
            colors.mapKeys { "color.${it.key}" }.mapValues { "#%06X".format(it.value and 0xFFFFFF) }

    companion object {
        val DEFAULT = Outfit(mapOf(
            Slots.HAIR to listOf("braid"), Slots.DRESS to listOf("gown"), Slots.SHOES to listOf("flats"),
            Slots.ACCESSORY to listOf("crown"), Slots.BACKGROUND to listOf("castle"),
        ))

        fun fromMeta(get: (String) -> String?): Outfit {
            val picks = Slots.PICKABLE.associateWith { s -> get("slot.$s")?.split(',')?.filter { it.isNotBlank() } ?: DEFAULT.picks[s].orEmpty() }
            val colors = Slots.TINTED.mapNotNull { s -> get("color.$s")?.let(Svg::color)?.let { s to it } }.toMap()
            return Outfit(picks, colors)
        }
    }
}

class Part(val shape: SvgShape, val fill: Int?, val layer: Int)

fun shade(c: Int): Int {
    fun ch(s: Int) = ((c shr s and 0xFF) * 0.8f).toInt()
    return (c and 0xFF000000.toInt()) or (ch(16) shl 16) or (ch(8) shl 8) or ch(0)
}

/** Resolves tint colors and orders every path of [items] by layer (stable, so file order breaks ties). */
fun layered(items: List<FashionItem>, colors: Map<String, Int>): List<Part> =
    items.flatMap { item ->
        val tint = colors[item.slot] ?: item.defaultColor ?: 0xFFCCCCCC.toInt()
        item.doc.shapes.map { s ->
            val fill = when (s.cls) {
                "tint" -> tint
                "tint-shade" -> shade(tint)
                else -> s.fill
            }
            Part(s, fill, s.layer(0))
        }
    }.sortedBy { it.layer }

/** Draws parts in the 600×1000 character space (caller scales the canvas). */
fun drawParts(canvas: Canvas, parts: List<Part>, blink: Boolean, paint: Paint = Paint(Paint.ANTI_ALIAS_FLAG)) {
    for (p in parts) {
        when (p.shape.data["blink"]) {
            "open" -> if (blink) continue
            "closed" -> if (!blink) continue
        }
        val path = p.shape.path.asAndroidPath()
        p.fill?.let {
            paint.style = Paint.Style.FILL; paint.color = it
            canvas.drawPath(path, paint)
        }
        p.shape.stroke?.let {
            paint.style = Paint.Style.STROKE; paint.color = it; paint.strokeWidth = p.shape.strokeWidth
            paint.strokeCap = Paint.Cap.ROUND; paint.strokeJoin = Paint.Join.ROUND
            canvas.drawPath(path, paint)
        }
    }
}

val HairColors = listOf(
    KidColor("#7B4A2E", "Màu nâu", "Brown"),
    KidColor("#2E2A3A", "Màu đen", "Black"),
    KidColor("#F2C75C", "Màu vàng", "Blonde"),
    KidColor("#D8643A", "Màu cam", "Ginger"),
    KidColor("#FF8FC7", "Màu hồng", "Pink"),
    KidColor("#9B6BE0", "Màu tím", "Purple"),
    KidColor("#5FA8F0", "Màu xanh dương", "Blue"),
    KidColor("#5ED0B5", "Màu xanh bạc hà", "Mint"),
    KidColor("#D9DCE8", "Màu bạc", "Silver"),
    KidColor("#C7A7F2", "Màu tím oải hương", "Lavender"),
)
