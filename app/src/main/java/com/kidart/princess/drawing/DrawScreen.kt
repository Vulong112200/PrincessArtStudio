package com.kidart.princess.drawing

import android.graphics.Bitmap
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.kidart.princess.Nav
import com.kidart.princess.R
import com.kidart.princess.Screen
import com.kidart.princess.content.Catalog
import com.kidart.princess.content.Sticker
import com.kidart.princess.storage.AppScope
import com.kidart.princess.storage.ArtworkStore
import com.kidart.princess.storage.decodeExact
import com.kidart.princess.storage.flatten
import com.kidart.princess.storage.pngWriter
import com.kidart.princess.ui.Celebration
import com.kidart.princess.ui.ConfirmDialog
import com.kidart.princess.ui.ImageCache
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
import com.kidart.princess.ui.squish
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class Tool { BRUSH, ERASER, STICKER }

val BrushSizes = floatArrayOf(12f, 28f, 56f)
val StickerSizes = floatArrayOf(140f, 220f, 320f)

/** Plain paper colors; "bg:<id>" papers are scene pictures from assets/backgrounds. */
val PaperColors = listOf("#FFFFFF", "#FFF7EC", "#FFE3EC", "#E8DEFF", "#DDF3FF", "#E2F8EE", "#FFF4C2", "#2F3A45")

class Paper(val id: String, val bitmap: Bitmap?) {
    val color: Color get() = if (id.startsWith("#")) Color(android.graphics.Color.parseColor(id)) else Color.White
    val image: ImageBitmap? = bitmap?.asImageBitmap()
}

suspend fun loadPaper(catalog: Catalog, id: String): Paper = withContext(Dispatchers.IO) {
    if (id.startsWith("bg:")) Paper(id, runCatching { catalog.open("backgrounds/${id.removePrefix("bg:")}.webp").use { decodeExact(it) } }.getOrNull())
    else Paper(id, null)
}

/** Saves an ink layer + flattened preview. Shared by free drawing and step-by-step lessons. */
fun saveDrawing(store: ArtworkStore, id: String?, surface: DrawSurface, paper: Paper, extra: Map<String, String>): String {
    val bg = if (paper.id.startsWith("#")) android.graphics.Color.parseColor(paper.id) else android.graphics.Color.WHITE
    val preview = flatten(surface.w, surface.h, bg, paper.bitmap, surface.ink)
    val newId = store.save(id, "drawing", extra + mapOf("paper" to paper.id),
        mapOf(ArtworkStore.LAYER to pngWriter(surface.ink), ArtworkStore.PREVIEW to pngWriter(preview)))
    preview.recycle()
    return newId
}

@Composable
fun DrawScreen(nav: Nav, store: ArtworkStore, catalog: Catalog, s: Screen.Draw) {
    val services = LocalServices.current
    val context = LocalContext.current
    var artworkId by remember { mutableStateOf(s.artworkId) }
    val existing = remember { artworkId?.let(store::load) }
    var paperId by remember { mutableStateOf(existing?.get("paper") ?: s.background ?: "#FFFFFF") }
    val surface by produceState<DrawSurface?>(null) {
        value = withContext(Dispatchers.IO) {
            DrawSurface(base = existing?.file(ArtworkStore.LAYER)?.takeIf { it.exists() }?.inputStream()?.use { decodeExact(it) })
        }
    }
    val paper by produceState<Paper?>(null, paperId) { value = loadPaper(catalog, paperId) }

    var color by remember { mutableStateOf(KidColors[8]) }
    var tool by remember { mutableStateOf(Tool.BRUSH) }
    var sizeIdx by remember { mutableIntStateOf(1) }
    var sticker by remember { mutableStateOf<Sticker?>(null) }
    var drawer by remember { mutableStateOf(false) }
    var paperPicker by remember { mutableStateOf(false) }
    var confirmClear by remember { mutableStateOf(false) }
    var celebrate by remember { mutableIntStateOf(0) }
    var focus by remember { mutableStateOf("Vẽ tranh" to "Drawing") }

    fun save() {
        val sf = surface ?: return
        val pp = paper ?: return
        if (!sf.touched && artworkId == null) return
        artworkId = saveDrawing(store, artworkId, sf, pp, mapOf("title" to "Tranh của bé", "titleEn" to "My drawing"))
    }

    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(surface) {
        // Capture this effect's key: reading `surface` inside onDispose would return the NEW surface
        // when it switches null -> loaded, and release (recycle) the bitmap that is about to be drawn.
        val sf = surface
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_STOP) AppScope.launch { save() } }
        lifecycle.addObserver(obs)
        onDispose {
            lifecycle.removeObserver(obs)
            if (sf != null) AppScope.launch { save(); sf.release() }
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            KidTopBar({ nav.back() }, stringResource(R.string.back), center = { LearnLabel(focus.first, focus.second) })
            Row(Modifier.fillMaxSize().padding(bottom = 8.dp)) {
                PaletteColumn(color.paint, { color = it; if (tool != Tool.BRUSH) tool = Tool.BRUSH; focus = it.vi to it.en },
                    Modifier.width(140.dp).fillMaxHeight())
                Box(Modifier.weight(1f).fillMaxHeight().padding(8.dp), contentAlignment = Alignment.Center) {
                    val sf = surface
                    val pp = paper
                    if (sf == null || pp == null) CircularProgressIndicator(color = Kid.Pink)
                    else DrawBoard(
                        sf, pp.color, pp.image,
                        onDown = { o ->
                            when (tool) {
                                Tool.STICKER -> sticker?.let { st ->
                                    ImageCache.load(context, st.path, 256)?.let { b ->
                                        sf.stamp(b, o.x, o.y, StickerSizes[sizeIdx]); services.sfx.play(Sfx.STICKER)
                                    }
                                }
                                else -> sf.begin(o.x, o.y, color.paint, tool == Tool.ERASER, BrushSizes[sizeIdx] * if (tool == Tool.ERASER) 1.6f else 1f)
                            }
                        },
                        onMove = { o -> if (tool != Tool.STICKER) sf.move(o.x, o.y) },
                        onUp = { if (tool != Tool.STICKER) sf.end() },
                    )
                }
                Column(
                    Modifier.width(88.dp).fillMaxHeight().verticalScroll(rememberScrollState()).padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    RoundButton(label = "Bút vẽ · Brush", onClick = { tool = Tool.BRUSH; focus = "Bút vẽ" to "Brush" }, selected = tool == Tool.BRUSH) {
                        Pic("ui/brush.webp", Modifier.size(38.dp))
                    }
                    RoundButton(label = "Cục tẩy · Eraser", onClick = { tool = Tool.ERASER; focus = "Cục tẩy" to "Eraser" }, selected = tool == Tool.ERASER) {
                        Pic("ui/sponge.webp", Modifier.size(38.dp))
                    }
                    RoundButton(label = "Hình dán · Stickers", onClick = { drawer = true }, selected = tool == Tool.STICKER) {
                        val st = sticker
                        Pic(if (tool == Tool.STICKER && st != null) st.path else "ui/sticker.webp", Modifier.size(38.dp))
                    }
                    RoundButton(label = "Giấy vẽ · Paper", onClick = { paperPicker = true }) { Pic("ui/paper.webp", Modifier.size(38.dp)) }
                    RoundButton(label = "Cỡ bút · Size", onClick = { sizeIdx = (sizeIdx + 1) % 3 }) {
                        val dot = listOf(10.dp, 20.dp, 32.dp)[sizeIdx]
                        Box(Modifier.size(dot).clip(CircleShape).background(if (color.isSpecial) Kid.Pink else color.color).border(2.dp, Kid.Plum, CircleShape))
                    }
                    RoundButton(KidIcons.Undo, stringResource(R.string.undo), { surface?.undo() }, size = 56.dp)
                    RoundButton(KidIcons.Redo, stringResource(R.string.redo), { surface?.redo() }, size = 56.dp)
                    RoundButton(KidIcons.Trash, stringResource(R.string.clear), { confirmClear = true }, size = 52.dp)
                    RoundButton(KidIcons.Check, stringResource(R.string.save), {
                        celebrate++
                        if (surface?.touched == true) services.settings.stars++
                        AppScope.launch { save() }
                    }, size = 72.dp, color = Kid.Mint)
                }
            }
        }
        AnimatedVisibility(drawer, Modifier.align(Alignment.BottomCenter), enter = slideInVertically { it }, exit = slideOutVertically { it }) {
            StickerDrawer(catalog, onClose = { drawer = false }) { st ->
                sticker = st; tool = Tool.STICKER; drawer = false; focus = st.vi to st.en
            }
        }
        if (paperPicker) PaperPicker(catalog, { paperId = it; paperPicker = false }, { paperPicker = false })
        Celebration(celebrate)
        if (confirmClear) ConfirmDialog(stringResource(R.string.clear_confirm), stringResource(R.string.yes), stringResource(R.string.no),
            { surface?.clearAll() }, { confirmClear = false })
    }
}

/** Bottom sheet with theme tabs and talking stickers. */
@Composable
fun StickerDrawer(catalog: Catalog, onClose: () -> Unit, onPick: (Sticker) -> Unit) {
    val speaker = LocalServices.current.speaker
    val themes = remember { catalog.themes.filter { t -> catalog.stickers.any { it.theme == t.id } } }
    var theme by remember { mutableStateOf(themes.firstOrNull()?.id) }
    Column(
        Modifier.fillMaxWidth().height(380.dp).shadow(16.dp, RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp))
            .clip(RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)).background(Kid.Cream).padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            LazyRow(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(themes, key = { it.id }) { t ->
                    val sel = t.id == theme
                    Box(
                        Modifier.size(if (sel) 64.dp else 56.dp).clip(CircleShape).background(if (sel) Kid.PinkLight else Kid.White)
                            .border(if (sel) 3.dp else 0.dp, Kid.Pink, CircleShape)
                            .squish({ theme = t.id; speaker.speak(t.vi, t.en) }, t.vi).padding(10.dp),
                    ) { Pic(t.icon, Modifier.fillMaxSize(), maxPx = 192) }
                }
            }
            RoundButton(KidIcons.Close, "Đóng · Close", onClose, size = 56.dp)
        }
        LazyVerticalGrid(GridCells.Adaptive(84.dp), Modifier.fillMaxSize().padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(catalog.stickers.filter { it.theme == theme }, key = { it.key }) { st ->
                Box(
                    Modifier.aspectRatio(1f).clip(RoundedCornerShape(20.dp)).background(Kid.White)
                        .squish({ speaker.speak(st.vi, st.en); onPick(st) }, "${st.vi}, ${st.en}").padding(10.dp),
                ) { Pic(st.path, Modifier.fillMaxSize(), maxPx = 256) }
            }
        }
    }
}

@Composable
private fun PaperPicker(catalog: Catalog, onPick: (String) -> Unit, onDismiss: () -> Unit) {
    val speaker = LocalServices.current.speaker
    androidx.compose.ui.window.Dialog(onDismiss) {
        Column(Modifier.clip(RoundedCornerShape(32.dp)).background(Kid.Cream).padding(16.dp)) {
            LazyVerticalGrid(GridCells.Fixed(5), Modifier.height(420.dp).width(620.dp),
                contentPadding = PaddingValues(4.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(PaperColors) { c ->
                    Box(Modifier.aspectRatio(1.6f).shadow(3.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp))
                        .background(Color(android.graphics.Color.parseColor(c))).squish({ onPick(c) }, c))
                }
                items(catalog.backgrounds, key = { it.id }) { b ->
                    Box(Modifier.aspectRatio(1.6f).shadow(3.dp, RoundedCornerShape(16.dp)).clip(RoundedCornerShape(16.dp))
                        .background(Kid.White).squish({ speaker.speak(b.vi, b.en); onPick("bg:${b.id}") }, "${b.vi}, ${b.en}")) {
                        Pic(b.path, Modifier.fillMaxSize(), maxPx = 320)
                    }
                }
            }
        }
    }
}

