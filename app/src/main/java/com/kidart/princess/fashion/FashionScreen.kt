package com.kidart.princess.fashion

import android.graphics.Bitmap
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.kidart.princess.Nav
import com.kidart.princess.R
import com.kidart.princess.Screen
import com.kidart.princess.content.Catalog
import com.kidart.princess.storage.AppScope
import com.kidart.princess.storage.ArtworkStore
import com.kidart.princess.storage.pngWriter
import com.kidart.princess.svg.Svg
import com.kidart.princess.ui.Celebration
import com.kidart.princess.ui.Kid
import com.kidart.princess.ui.KidColor
import com.kidart.princess.ui.KidColors
import com.kidart.princess.ui.KidIcons
import com.kidart.princess.ui.KidTopBar
import com.kidart.princess.ui.LearnLabel
import com.kidart.princess.ui.LocalServices
import com.kidart.princess.ui.Pic
import com.kidart.princess.ui.RoundButton
import com.kidart.princess.ui.Sfx
import com.kidart.princess.ui.squish
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.random.Random

/** slot -> items, parsed once per process (~35 small SVGs). */
@Volatile private var cache: Map<String, List<FashionItem>>? = null

fun loadFashion(catalog: Catalog): Map<String, List<FashionItem>> = cache ?: run {
    val index = catalog.open("fashion/index.properties").use { com.kidart.princess.content.loadProps(it) }
    index.stringPropertyNames().associateWith { slot ->
        index.getProperty(slot).split(',').filter { it.isNotBlank() }.mapNotNull { id ->
            runCatching { FashionItem(slot, id, catalog.open("fashion/$slot/$id.svg").use(Svg::parse)) }.getOrNull()
        }
    }.also { cache = it }
}

private val DressColors = KidColors.filter { !it.isSpecial && it.paint != "#3A3A3A" && it.paint != "#B0B0B0" }

private fun itemsOf(all: Map<String, List<FashionItem>>, outfit: Outfit): List<FashionItem> =
    listOfNotNull(all[Slots.BODY]?.firstOrNull()) + Slots.PICKABLE.flatMap { s ->
        outfit.picks[s].orEmpty().mapNotNull { id -> all[s]?.firstOrNull { it.id == id } }
    }

/** Scales the 600×1000 character space into [box] (centered) and draws. */
private fun DrawScope.drawCharacter(parts: List<Part>, blink: Boolean) {
    val k = minOf(size.width / 600f, size.height / 1000f)
    withTransform({ translate((size.width - 600f * k) / 2, (size.height - 1000f * k) / 2); scale(k, k, androidx.compose.ui.geometry.Offset.Zero) }) {
        drawIntoCanvas { drawParts(it.nativeCanvas, parts, blink) }
    }
}

@Composable
private fun ItemThumb(item: FashionItem, color: Int?, modifier: Modifier = Modifier) {
    val parts = remember(item, color) { layered(listOf(item), color?.let { mapOf(item.slot to it) } ?: emptyMap()) }
    Canvas(modifier) {
        val b = item.bounds
        if (b.width() <= 0f || b.height() <= 0f) return@Canvas
        val k = minOf(size.width / b.width(), size.height / b.height()) * 0.9f
        withTransform({
            translate(size.width / 2 - b.centerX() * k, size.height / 2 - b.centerY() * k)
            scale(k, k, androidx.compose.ui.geometry.Offset.Zero)
        }) { drawIntoCanvas { drawParts(it.nativeCanvas, parts, false) } }
    }
}

private fun renderPreview(parts: List<Part>): Bitmap {
    val bmp = Bitmap.createBitmap(360, 600, Bitmap.Config.ARGB_8888)
    val c = android.graphics.Canvas(bmp)
    c.drawColor(android.graphics.Color.WHITE)
    c.scale(0.6f, 0.6f)
    drawParts(c, parts, false)
    return bmp
}

@Composable
fun FashionScreen(nav: Nav, store: ArtworkStore, catalog: Catalog, s: Screen.Fashion) {
    val services = LocalServices.current
    val all by produceState<Map<String, List<FashionItem>>?>(null) { value = withContext(Dispatchers.IO) { loadFashion(catalog) } }
    var artworkId by remember { mutableStateOf(s.artworkId) }
    var outfit by remember { mutableStateOf(s.artworkId?.let(store::load)?.let { a -> Outfit.fromMeta { a[it] } } ?: Outfit.DEFAULT) }
    var dirty by remember { mutableStateOf(false) }
    var slot by remember { mutableStateOf(Slots.DRESS) }
    var blink by remember { mutableStateOf(false) }
    var celebrate by remember { mutableIntStateOf(0) }
    var awarded by remember { mutableStateOf(false) }
    val bounce = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        while (true) { delay(Random.nextLong(2500, 5000)); blink = true; delay(160); blink = false }
    }

    val parts = remember(all, outfit) { all?.let { layered(itemsOf(it, outfit), outfit.colors) } ?: emptyList() }

    fun update(o: Outfit) { outfit = o; dirty = true }
    fun hop() = scope.launch {
        bounce.snapTo(0.92f)
        bounce.animateTo(1f, spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessMedium))
    }

    val latestParts by rememberUpdatedState(parts)
    val latestOutfit by rememberUpdatedState(outfit)
    fun save() {
        if (!dirty) return
        val p = latestParts
        if (p.isEmpty()) return
        val preview = renderPreview(p)
        artworkId = store.save(artworkId, "fashion", latestOutfit.toMeta(), mapOf(ArtworkStore.PREVIEW to pngWriter(preview)))
        preview.recycle()
        dirty = false
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(Unit) {
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_STOP) AppScope.launch { save() } }
        lifecycle.addObserver(obs)
        onDispose { lifecycle.removeObserver(obs); AppScope.launch { save() } }
    }

    fun pick(item: FashionItem) {
        services.speaker.speak(item.vi, item.en)
        val cur = outfit.picks[item.slot].orEmpty()
        val next = when {
            item.slot == Slots.MULTI -> if (item.id in cur) cur - item.id else cur + item.id
            else -> listOf(item.id)
        }
        update(outfit.copy(picks = outfit.picks + (item.slot to next), colors = if (item.slot == Slots.MULTI) outfit.colors else outfit.colors - item.slot))
        hop()
    }

    fun magic() {
        val a = all ?: return
        services.sfx.play(Sfx.MAGIC)
        fun one(slot: String) = listOfNotNull(a[slot]?.randomOrNull()?.id)
        val acc = a[Slots.ACCESSORY].orEmpty().shuffled().take(Random.nextInt(1, 4)).map { it.id }
        val colors = if (Random.nextBoolean()) mapOf(Slots.HAIR to Svg.color(HairColors.random().paint)!!) else emptyMap()
        update(Outfit(mapOf(Slots.HAIR to one(Slots.HAIR), Slots.DRESS to one(Slots.DRESS), Slots.SHOES to one(Slots.SHOES),
            Slots.ACCESSORY to acc, Slots.BACKGROUND to one(Slots.BACKGROUND)), colors))
        celebrate++
        hop()
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            KidTopBar({ nav.back() }, stringResource(R.string.back),
                center = { LearnLabel("Thời trang", "Fashion") },
                actions = {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        RoundButton(null, "Phép thuật · Magic", ::magic, size = 64.dp, color = Kid.LavenderLight) {
                            Pic("ui/wand.webp", Modifier.size(44.dp))
                        }
                        RoundButton(KidIcons.Check, stringResource(R.string.save), {
                            dirty = true
                            if (!awarded) { awarded = true; services.settings.stars++ }
                            celebrate++
                            AppScope.launch { save() }
                        }, size = 64.dp, color = Kid.Mint)
                    }
                })
            val items = all
            if (items == null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Kid.Pink) }
                return@Column
            }
            Row(Modifier.fillMaxSize().padding(bottom = 8.dp)) {
                // slot tabs: each shows what she is wearing now
                Column(
                    Modifier.width(100.dp).fillMaxHeight().padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterVertically),
                ) {
                    for (sl in Slots.PICKABLE) {
                        val shown = items[sl]?.let { list -> list.firstOrNull { it.id == outfit.first(sl) } ?: list.firstOrNull() }
                        RoundButton(null, SLOT_NAMES[sl]?.let { "${it.first} · ${it.second}" } ?: sl, {
                            slot = sl
                            SLOT_NAMES[sl]?.let { services.speaker.speak(it.first, it.second) }
                        }, size = 76.dp, selected = slot == sl, color = if (slot == sl) Kid.PinkLight else Kid.White) {
                            shown?.let { ItemThumb(it, outfit.colors[sl], Modifier.size(56.dp)) }
                        }
                    }
                }
                // the princess
                Box(
                    Modifier.weight(1f).fillMaxHeight().padding(8.dp)
                        .shadow(6.dp, RoundedCornerShape(32.dp)).clip(RoundedCornerShape(32.dp)).background(Kid.White),
                    contentAlignment = Alignment.Center,
                ) {
                    Canvas(
                        Modifier.fillMaxHeight().aspectRatio(0.6f)
                            .graphicsLayer { scaleX = bounce.value; scaleY = 2f - bounce.value; transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f) }
                            .squish({ hop(); services.speaker.speak("Đẹp quá!", "So pretty!") }, "Công chúa · Princess"),
                    ) { drawCharacter(parts, blink) }
                }
                // items for the current slot + colors
                Column(Modifier.width(380.dp).fillMaxHeight().padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SLOT_NAMES[slot]?.let { LearnLabel(it.first, it.second, Modifier.align(Alignment.CenterHorizontally), big = false) }
                    val chosen = outfit.picks[slot].orEmpty()
                    LazyVerticalGrid(
                        GridCells.Fixed(3), Modifier.weight(1f).fillMaxWidth(),
                        contentPadding = PaddingValues(4.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        items(items[slot].orEmpty(), key = { it.id }) { item ->
                            val sel = item.id in chosen
                            Box(
                                Modifier.aspectRatio(if (slot == Slots.BACKGROUND) 0.6f else 0.85f)
                                    .shadow(if (sel) 8.dp else 3.dp, RoundedCornerShape(20.dp)).clip(RoundedCornerShape(20.dp))
                                    .background(if (sel) Kid.PinkLight else Kid.White)
                                    .border(if (sel) 4.dp else 0.dp, if (sel) Kid.Pink else Color.Transparent, RoundedCornerShape(20.dp))
                                    .squish({ pick(item) }, "${item.vi} · ${item.en}", Sfx.POP)
                                    .padding(6.dp),
                            ) { ItemThumb(item, if (sel) outfit.colors[slot] else null, Modifier.fillMaxSize()) }
                        }
                    }
                    if (slot in Slots.TINTED) {
                        ColorRow(if (slot == Slots.HAIR) HairColors else DressColors, outfit.colors[slot]) { c ->
                            services.speaker.speak(c.vi, c.en)
                            update(outfit.copy(colors = outfit.colors + (slot to Svg.color(c.paint)!!)))
                        }
                    }
                }
            }
        }
        Celebration(celebrate)
    }
}

private val SLOT_NAMES = mapOf(
    Slots.HAIR to ("Kiểu tóc" to "Hairstyle"),
    Slots.DRESS to ("Váy áo" to "Dresses"),
    Slots.SHOES to ("Giày" to "Shoes"),
    Slots.ACCESSORY to ("Phụ kiện" to "Accessories"),
    Slots.BACKGROUND to ("Khung cảnh" to "Places"),
)

@Composable
private fun ColorRow(colors: List<KidColor>, selected: Int?, onPick: (KidColor) -> Unit) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(4.dp)) {
        items(colors, key = { it.paint }) { c ->
            val sel = selected != null && Svg.color(c.paint) == selected
            Box(
                Modifier.size(if (sel) 56.dp else 48.dp).shadow(3.dp, CircleShape).clip(CircleShape).background(c.color)
                    .border(if (sel) 4.dp else 2.dp, if (sel) Kid.Pink else Color.White, CircleShape)
                    .squish({ onPick(c) }, "${c.vi} · ${c.en}"),
            )
        }
    }
}
