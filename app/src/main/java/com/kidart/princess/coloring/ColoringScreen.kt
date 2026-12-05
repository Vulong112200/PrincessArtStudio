package com.kidart.princess.coloring

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.kidart.princess.Nav
import com.kidart.princess.R
import com.kidart.princess.Screen
import com.kidart.princess.content.Catalog
import com.kidart.princess.content.PageInfo
import com.kidart.princess.storage.AppScope
import com.kidart.princess.storage.ArtworkStore
import com.kidart.princess.storage.decodeExact
import com.kidart.princess.storage.flatten
import com.kidart.princess.storage.pngWriter
import com.kidart.princess.ui.Celebration
import com.kidart.princess.ui.ConfirmDialog
import com.kidart.princess.ui.Kid
import com.kidart.princess.ui.KidColors
import com.kidart.princess.ui.KidIcons
import com.kidart.princess.ui.KidTopBar
import com.kidart.princess.ui.LearnLabel
import com.kidart.princess.ui.LocalServices
import com.kidart.princess.ui.PaletteColumn
import com.kidart.princess.ui.Pic
import com.kidart.princess.ui.RoundButton
import com.kidart.princess.ui.Sfx
import com.kidart.princess.ui.nearestKidColor
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Properties
import kotlin.math.min

/** Everything a coloring page needs at runtime. Bitmaps are released when the screen leaves. */
class LoadedPage(
    val info: PageInfo,
    val props: Properties,
    val engine: ColoringEngine,
    val line: Bitmap,
    val color: Bitmap,
) {
    val lineImg: ImageBitmap = line.asImageBitmap()
    val colorImg: ImageBitmap = color.asImageBitmap()
    fun hint(r: Int): Int? = props.getProperty("region.$r.hint")?.let { Paints.parse(it) }
    fun center(r: Int): Triple<Int, Int, Int>? = props.getProperty("region.$r.center")?.split(',')
        ?.let { Triple(it[0].toInt(), it[1].toInt(), it[2].toInt()) }
    fun objectName(r: Int): Pair<String, String>? = props.getProperty("region.$r.obj")?.let { o ->
        props.getProperty("obj.$o.vi")?.let { it to props.getProperty("obj.$o.en", "") }
    }
    val factVi: String get() = props.getProperty("fact.vi", "")
    val factEn: String get() = props.getProperty("fact.en", "")

    /** Copies the engine's pixels inside region [r]'s box into the visible bitmap. */
    fun push(r: Int) {
        val b = engine.boxes[r]
        if (b[2] < b[0]) return
        color.setPixels(engine.pixels, b[1] * engine.width + b[0], engine.width, b[0], b[1], b[2] - b[0] + 1, b[3] - b[1] + 1)
    }

    fun pushAll() = color.setPixels(engine.pixels, 0, engine.width, 0, 0, engine.width, engine.height)

    fun release() { line.recycle(); color.recycle() }
}

private suspend fun loadPage(catalog: Catalog, info: PageInfo, saved: Map<Int, String>): LoadedPage = withContext(Dispatchers.IO) {
    val props = catalog.pageProps(info.id)
    val labelsBmp = catalog.open("${info.dir}/labels.png").use { decodeExact(it) }
    val w = labelsBmp.width
    val h = labelsBmp.height
    val px = IntArray(w * h)
    labelsBmp.getPixels(px, 0, w, 0, 0, w, h)
    labelsBmp.recycle()
    val labels = ByteArray(w * h) { ((px[it] shr 16) and 0xFF).toByte() }
    val engine = ColoringEngine(w, h, labels).apply { restore(saved) }
    val line = catalog.open("${info.dir}/line.webp").use { decodeExact(it) }
    val color = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    LoadedPage(info, props, engine, line, color).apply { pushAll() }
}

private fun savedFills(a: com.kidart.princess.storage.Artwork?): Map<Int, String> =
    a?.meta?.stringPropertyNames()?.filter { it.startsWith("fill.") }
        ?.associate { it.removePrefix("fill.").toInt() to a.meta.getProperty(it) } ?: emptyMap()

@Composable
fun ColoringScreen(nav: Nav, store: ArtworkStore, catalog: Catalog, s: Screen.Coloring) {
    val services = LocalServices.current
    val info = catalog.page(s.pageId) ?: return run { nav.back() }
    // resume the most recent coloring of this page unless a specific artwork was opened from the gallery
    var artworkId by remember { mutableStateOf(s.artworkId ?: store.list("coloring").firstOrNull { it["page"] == info.id }?.id) }
    val page by produceState<LoadedPage?>(null, info.id) { value = loadPage(catalog, info, savedFills(artworkId?.let(store::load))) }

    var paint by remember { mutableStateOf(KidColors[8]) }
    var version by remember { mutableIntStateOf(0) }
    var dots by remember { mutableStateOf(false) }
    var showHint by remember { mutableStateOf(false) }
    var focus by remember { mutableStateOf(info.vi to info.en) }
    var fact by remember { mutableStateOf(false) }
    var celebrate by remember { mutableIntStateOf(0) }
    var confirmClear by remember { mutableStateOf(false) }
    var dirty by remember { mutableStateOf(false) }
    var starGiven by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val worker = remember { Dispatchers.Default.limitedParallelism(1) }

    fun save(p: LoadedPage) {
        if (!dirty) return
        dirty = false
        val fills = p.engine.saved()
        val bmp = flatten(p.engine.width, p.engine.height, android.graphics.Color.WHITE, p.color, p.line)
        val data = mutableMapOf("page" to info.id, "title" to info.vi, "titleEn" to info.en)
        fills.forEach { (k, v) -> data["fill.$k"] = v }
        artworkId = store.save(artworkId, "coloring", data, mapOf(ArtworkStore.PREVIEW to pngWriter(bmp)))
        bmp.recycle()
    }

    // Save when the app goes to the background and when leaving the screen.
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(page) {
        val p = page
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_STOP && p != null) AppScope.launch(worker) { save(p) } }
        lifecycle.addObserver(obs)
        onDispose {
            lifecycle.removeObserver(obs)
            if (p != null) AppScope.launch(worker) { save(p); p.release() }
        }
    }
    LaunchedEffect(focus) { if (focus.first != info.vi) { delay(3500); focus = info.vi to info.en } }

    fun tap(p: LoadedPage, x: Int, y: Int) {
        val label = p.engine.labelNear(x, y, 12)
        if (label == 0) return
        p.objectName(label)?.let { if (it != focus) { focus = it; services.speaker.speak(it.first, it.second) } }
        scope.launch(worker) {
            if (!p.engine.begin(label, paint.paint)) return@launch
            dirty = true
            services.sfx.play(Sfx.FILL)
            val full = p.engine.maxRadius(label, x, y)
            for (k in 1..5) {
                p.engine.paint(label, x, y, full * k / 5f)
                p.push(label); version++
                delay(18)
            }
            p.engine.paint(label, x, y, Float.MAX_VALUE)
            p.push(label); version++
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            KidTopBar({ nav.back() }, stringResource(R.string.back), center = { LearnLabel(focus.first, focus.second) })
            Row(Modifier.fillMaxSize().padding(bottom = 8.dp)) {
                PaletteColumn(paint.paint, { paint = it }, Modifier.width(140.dp).fillMaxHeight())
                Box(Modifier.weight(1f).fillMaxHeight().padding(8.dp), contentAlignment = Alignment.Center) {
                    val p = page
                    if (p == null) CircularProgressIndicator(color = Kid.Pink)
                    else PageCanvas(p, version, dots) { x, y -> tap(p, x, y) }
                }
                Column(
                    Modifier.width(88.dp).fillMaxHeight().padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    RoundButton(KidIcons.Undo, stringResource(R.string.undo), {
                        page?.let { p -> scope.launch(worker) { val r = p.engine.undo(); if (r != 0) { p.push(r); version++; dirty = true } } }
                    })
                    RoundButton(KidIcons.Bulb, "Xem tranh mẫu · Example", { showHint = !showHint }, selected = showHint)
                    RoundButton(label = "Tô theo chấm màu · Color by dots", onClick = { dots = !dots }, selected = dots) {
                        DotsIcon()
                    }
                    RoundButton(KidIcons.Info, "Bé có biết? · Did you know?", {
                        fact = true; page?.let { services.speaker.speak(it.factVi, it.factEn) }
                    })
                    RoundButton(KidIcons.Trash, stringResource(R.string.clear), { confirmClear = true }, size = 52.dp)
                    RoundButton(KidIcons.Check, stringResource(R.string.save), {
                        page?.let { p ->
                            celebrate++
                            val done = p.engine.saved().size
                            if (!starGiven && done >= (p.engine.regionCount * 0.6f)) { starGiven = true; services.settings.stars++ }
                            AppScope.launch(worker) { dirty = true; save(p) }
                        }
                    }, size = 76.dp, color = Kid.Mint)
                }
            }
        }
        AnimatedVisibility(showHint, Modifier.align(Alignment.TopEnd).padding(top = 80.dp, end = 104.dp), enter = scaleIn() + fadeIn(), exit = fadeOut()) {
            Pic(info.thumb, Modifier.size(220.dp).shadow(8.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp))
                .background(Kid.White).border(4.dp, Kid.Sun, RoundedCornerShape(24.dp)).padding(10.dp))
        }
        if (fact) {
            val p = page
            LaunchedEffect(Unit) { delay(6000); fact = false }
            if (p != null && p.factVi.isNotBlank()) FactBubble(p.factVi, p.factEn, Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp))
        }
        Celebration(celebrate)
        if (confirmClear) ConfirmDialog(stringResource(R.string.clear_confirm), stringResource(R.string.yes), stringResource(R.string.no), {
            page?.let { p -> scope.launch(worker) { p.engine.clearAll(); p.pushAll(); version++; dirty = true } }
        }, { confirmClear = false })
    }
}

@Composable
private fun DotsIcon() = Canvas(Modifier.size(30.dp)) {
    val c = listOf(Color(0xFFFF5A5F), Color(0xFFFFD93D), Color(0xFF4D96FF), Color(0xFF6BCB77))
    c.forEachIndexed { i, col -> drawCircle(col, size.minDimension / 5, Offset(size.width * (0.3f + 0.4f * (i % 2)), size.height * (0.3f + 0.4f * (i / 2)))) }
}

@Composable
fun FactBubble(vi: String, en: String, modifier: Modifier = Modifier) {
    Column(
        modifier.widthIn(max = 640.dp).shadow(8.dp, RoundedCornerShape(28.dp)).clip(RoundedCornerShape(28.dp))
            .background(Kid.White).border(4.dp, Kid.Sun, RoundedCornerShape(28.dp)).padding(horizontal = 24.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text("💡 $vi", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Kid.Plum)
        Text(en, fontSize = 18.sp, color = Kid.Lavender, fontWeight = FontWeight.SemiBold)
    }
}

/** Draws paper + colors + outline (+ optional color dots) letterboxed; reports taps in page pixels. */
@Composable
private fun PageCanvas(p: LoadedPage, version: Int, dots: Boolean, onTap: (Int, Int) -> Unit) {
    val w = p.engine.width
    val h = p.engine.height
    Canvas(
        Modifier.fillMaxSize().pointerInput(p) {
            detectTapGestures { o ->
                val sc = min(size.width / w.toFloat(), size.height / h.toFloat())
                val ox = (size.width - w * sc) / 2
                val oy = (size.height - h * sc) / 2
                onTap(((o.x - ox) / sc).toInt(), ((o.y - oy) / sc).toInt())
            }
        }
    ) {
        @Suppress("UNUSED_EXPRESSION") version // re-draw when pixels change
        val sc = min(size.width / w, size.height / h)
        val dw = (w * sc).toInt()
        val dh = (h * sc).toInt()
        val ox = ((size.width - dw) / 2).toInt()
        val oy = ((size.height - dh) / 2).toInt()
        drawRoundRect(Color.White, Offset(ox - 6f, oy - 6f), Size(dw + 12f, dh + 12f), androidx.compose.ui.geometry.CornerRadius(24f))
        drawImage(p.colorImg, dstOffset = IntOffset(ox, oy), dstSize = IntSize(dw, dh), filterQuality = FilterQuality.Low)
        drawImage(p.lineImg, dstOffset = IntOffset(ox, oy), dstSize = IntSize(dw, dh), filterQuality = FilterQuality.Medium)
        if (dots) for (r in 1..p.engine.regionCount) {
            if (p.engine.fills[r] != null) continue
            val c = p.center(r) ?: continue
            val hint = p.hint(r) ?: continue
            val col = Color(Paints.parse(nearestKidColor(hint).paint))
            val rad = (min(c.third * 0.6f, 16f) * sc).coerceAtLeast(5f)
            val at = Offset(ox + c.first * sc, oy + c.second * sc)
            drawCircle(col, rad, at)
            drawCircle(Kid.Plum.copy(alpha = 0.5f), rad, at, style = Stroke(2f))
        }
    }
}

