package com.kidart.princess.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.kidart.princess.coloring.Paints

/** A talking color: tapping it says its name in Vietnamese then English. */
data class KidColor(val paint: String, val vi: String, val en: String) {
    val isSpecial get() = !paint.startsWith("#")
    val color get() = if (isSpecial) Color(Paints.color(paint, 0, 0, 1, 1)) else Color(Paints.parse(paint))
}

val KidColors = listOf(
    KidColor("#FF5A5F", "Màu đỏ", "Red"),
    KidColor("#FF9F43", "Màu cam", "Orange"),
    KidColor("#FFD93D", "Màu vàng", "Yellow"),
    KidColor("#6BCB77", "Màu xanh lá", "Green"),
    KidColor("#8FD3FF", "Màu xanh da trời", "Sky blue"),
    KidColor("#4D96FF", "Màu xanh dương", "Blue"),
    KidColor("#9B5DE5", "Màu tím", "Purple"),
    KidColor("#C8B6FF", "Màu tím oải hương", "Lavender"),
    KidColor("#FF8FB8", "Màu hồng", "Pink"),
    KidColor("#FFD6E7", "Màu hồng phấn", "Light pink"),
    KidColor("#98F5E1", "Màu xanh bạc hà", "Mint"),
    KidColor("#FFD1B3", "Màu da", "Peach"),
    KidColor("#A0522D", "Màu nâu", "Brown"),
    KidColor("#B0B0B0", "Màu xám", "Gray"),
    KidColor("#3A3A3A", "Màu đen", "Black"),
    KidColor("#FFFFFF", "Màu trắng", "White"),
    KidColor(Paints.RAINBOW, "Cầu vồng", "Rainbow"),
    KidColor(Paints.GLITTER, "Lấp lánh", "Glitter"),
    KidColor(Paints.GOLD, "Vàng kim", "Gold"),
)

/** The nearest plain palette color to [argb] (used by "color by dots" to suggest a real crayon). */
fun nearestKidColor(argb: Int): KidColor {
    val r = (argb shr 16) and 0xFF; val g = (argb shr 8) and 0xFF; val b = argb and 0xFF
    return KidColors.filter { !it.isSpecial }.minBy {
        val c = Paints.parse(it.paint)
        val dr = ((c shr 16) and 0xFF) - r; val dg = ((c shr 8) and 0xFF) - g; val db = (c and 0xFF) - b
        2 * dr * dr + 4 * dg * dg + 3 * db * db
    }
}

private fun swatchBrush(c: KidColor): Brush = when (c.paint) {
    Paints.RAINBOW -> Brush.sweepGradient(listOf(Color(0xFFFF8A8A), Color(0xFFFFD36E), Color(0xFF8FE3A0), Color(0xFF8FD3FF), Color(0xFFC8A2FF), Color(0xFFFF8A8A)))
    Paints.GLITTER -> Brush.radialGradient(listOf(Color.White, Color(0xFFF7A8D0), Color(0xFFE77FB5)))
    Paints.GOLD -> Brush.linearGradient(listOf(Color(0xFFFFF0A0), Color(0xFFE6AF2E), Color(0xFFFFE27A)))
    else -> Brush.linearGradient(listOf(c.color, c.color))
}

/** Two-column column of big round swatches. */
@Composable
fun PaletteColumn(selected: String, onPick: (KidColor) -> Unit, modifier: Modifier = Modifier, colors: List<KidColor> = KidColors) {
    val speaker = LocalServices.current.speaker
    LazyVerticalGrid(
        GridCells.Fixed(2), modifier,
        contentPadding = PaddingValues(6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(colors, key = { it.paint }) { c ->
            val isSel = c.paint == selected
            val s by animateDpAsState(if (isSel) 58.dp else 48.dp, label = "sw")
            Box(Modifier.size(60.dp), contentAlignment = Alignment.Center) {
                Box(
                    Modifier
                        .size(s)
                        .shadow(if (isSel) 8.dp else 2.dp, CircleShape)
                        .clip(CircleShape)
                        .background(swatchBrush(c))
                        .border(if (isSel) 4.dp else 2.dp, if (isSel) Kid.Plum else Color(0x22000000), CircleShape)
                        .squish({ speaker.speak(c.vi, c.en); onPick(c) }, "${c.vi}, ${c.en}"),
                )
            }
        }
    }
}
