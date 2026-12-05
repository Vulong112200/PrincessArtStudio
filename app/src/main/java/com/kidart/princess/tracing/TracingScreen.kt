package com.kidart.princess.tracing

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidart.princess.Nav
import com.kidart.princess.R
import com.kidart.princess.Screen
import com.kidart.princess.content.Catalog
import com.kidart.princess.drawing.DrawBoard
import com.kidart.princess.drawing.DrawSurface
import com.kidart.princess.storage.ArtworkStore
import com.kidart.princess.storage.decodeExact
import com.kidart.princess.ui.Celebration
import com.kidart.princess.ui.Kid
import com.kidart.princess.ui.KidColors
import com.kidart.princess.ui.KidIcons
import com.kidart.princess.ui.KidTopBar
import com.kidart.princess.ui.LearnLabel
import com.kidart.princess.ui.LocalServices
import com.kidart.princess.ui.PaletteColumn
import com.kidart.princess.ui.Pic
import com.kidart.princess.ui.RoundButton
import com.kidart.princess.ui.rememberImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

const val TRACE_SIZE = 1000
private const val MASK = 100

/** Fraction of the letter's mask cells that have ink. Pure, so it is unit-tested. */
fun coverage(mask: BooleanArray, inked: (Int, Int) -> Boolean): Float {
    var total = 0
    var hit = 0
    for (i in mask.indices) if (mask[i]) {
        total++
        if (inked(i % MASK, i / MASK)) hit++
    }
    return if (total == 0) 0f else hit.toFloat() / total
}

fun starsFor(c: Float) = when { c >= 0.82f -> 3; c >= 0.65f -> 2; c >= 0.45f -> 1; else -> 0 }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TracingScreen(nav: Nav, @Suppress("UNUSED_PARAMETER") store: ArtworkStore, catalog: Catalog, s: Screen.Tracing) {
    val services = LocalServices.current
    val cards = remember(s.set) { catalog.tracing.filter { it.set == s.set } }
    if (cards.isEmpty()) return
    var index by remember { mutableIntStateOf(s.index.coerceIn(0, cards.lastIndex)) }
    val card = cards[index]
    val surface = remember(card) { DrawSurface(TRACE_SIZE, TRACE_SIZE) }
    DisposableEffect(surface) { onDispose { surface.release() } }
    val guide = rememberImage(card.guide, TRACE_SIZE)
    val mask by produceState<BooleanArray?>(null, card) {
        value = withContext(Dispatchers.IO) {
            catalog.open(card.mask).use { decodeExact(it) }.let { b ->
                val px = IntArray(MASK * MASK); b.getPixels(px, 0, MASK, 0, 0, MASK, MASK); b.recycle()
                BooleanArray(px.size) { (px[it] shr 16 and 0xFF) > 127 }
            }
        }
    }
    var color by remember { mutableStateOf(KidColors[8]) }
    var stars by remember(card) { mutableIntStateOf(0) }
    var celebrate by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(card) { services.speaker.speak(card.wordVi, card.wordEn) }

    fun score() {
        val m = mask ?: return
        scope.launch(Dispatchers.Default) {
            val step = TRACE_SIZE / MASK
            val c = coverage(m) { x, y -> (surface.ink.getPixel(x * step + step / 2, y * step + step / 2) ushr 24) > 0 }
            val st = starsFor(c)
            if (st > stars) {
                stars = st
                if (st == 3) { celebrate++; services.settings.stars++; services.speaker.speak(card.wordVi, card.wordEn) }
            }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            KidTopBar({ nav.back() }, stringResource(R.string.back), center = {
                Text("${index + 1} / ${cards.size}", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Kid.Lavender)
            })
            Row(Modifier.fillMaxSize().padding(bottom = 8.dp)) {
                PaletteColumn(color.paint, { color = it }, Modifier.width(140.dp).fillMaxHeight())
                Box(Modifier.weight(1f).fillMaxHeight().padding(8.dp), contentAlignment = Alignment.Center) {
                    DrawBoard(
                        surface, Color.White, null,
                        Modifier.aspectRatio(1f),
                        guide = { guide?.let { drawImage(it, dstOffset = IntOffset.Zero, dstSize = IntSize(TRACE_SIZE, TRACE_SIZE)) } },
                        onDown = { o -> surface.begin(o.x, o.y, color.paint, false, 64f) },
                        onMove = { o -> surface.move(o.x, o.y) },
                        onUp = { surface.end(); score() },
                    )
                }
                Column(
                    Modifier.width(300.dp).fillMaxHeight().padding(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        Modifier.fillMaxWidth().aspectRatio(1.1f).shadow(6.dp, RoundedCornerShape(28.dp))
                            .clip(RoundedCornerShape(28.dp)).background(Kid.White).padding(12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        val pic = card.pictureKey
                        when {
                            pic == null && card.set == "shape" -> ShapeHint(card.id)
                            pic == null -> Text(card.glyph, fontSize = 90.sp, fontWeight = FontWeight.ExtraBold, color = Kid.Pink)
                            card.count > 0 -> FlowRow(horizontalArrangement = Arrangement.Center, verticalArrangement = Arrangement.Center) {
                                repeat(card.count) { Pic(pic, Modifier.size(if (card.count <= 4) 96.dp else 56.dp).padding(3.dp), maxPx = 256) }
                            }
                            else -> Pic(pic, Modifier.fillMaxSize(0.85f), maxPx = 256)
                        }
                    }
                    LearnLabel(card.wordVi, card.wordEn)
                    Text("⭐".repeat(stars) + "☆".repeat(3 - stars), fontSize = 40.sp, color = Kid.Sun)
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        RoundButton(KidIcons.Back, "Thẻ trước · Previous", { if (index > 0) index-- }, enabled = index > 0)
                        RoundButton(KidIcons.Trash, "Tô lại · Again", { surface.clearAll(); stars = 0 }, size = 56.dp)
                        RoundButton(KidIcons.Next, "Thẻ sau · Next", { if (index < cards.lastIndex) index++ }, enabled = index < cards.lastIndex, color = Kid.Mint)
                    }
                }
            }
        }
        Celebration(celebrate)
    }
}

/** Shapes have no picture: show the shape filled in a happy color. */
@Composable
private fun ShapeHint(kind: String) {
    val img = rememberImage("tracing/shape/$kind.webp", 512)
    androidx.compose.foundation.Canvas(Modifier.fillMaxSize(0.8f)) {
        img?.let { drawImage(it, dstSize = IntSize(size.width.toInt(), size.height.toInt()), colorFilter = androidx.compose.ui.graphics.ColorFilter.tint(Kid.Pink, androidx.compose.ui.graphics.BlendMode.SrcIn)) }
    }
}

