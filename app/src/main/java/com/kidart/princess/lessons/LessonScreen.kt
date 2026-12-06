package com.kidart.princess.lessons

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.kidart.princess.Nav
import com.kidart.princess.R
import com.kidart.princess.Screen
import com.kidart.princess.content.Catalog
import com.kidart.princess.drawing.DrawBoard
import com.kidart.princess.drawing.DrawSurface
import com.kidart.princess.drawing.Paper
import com.kidart.princess.drawing.saveDrawing
import com.kidart.princess.storage.AppScope
import com.kidart.princess.storage.ArtworkStore
import com.kidart.princess.storage.decodeExact
import com.kidart.princess.svg.Svg
import com.kidart.princess.ui.Celebration
import com.kidart.princess.ui.Kid
import com.kidart.princess.ui.KidColors
import com.kidart.princess.ui.KidIcons
import com.kidart.princess.ui.KidTopBar
import com.kidart.princess.ui.LearnLabel
import com.kidart.princess.ui.LocalServices
import com.kidart.princess.ui.PaletteColumn
import com.kidart.princess.ui.RoundButton
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun LessonScreen(nav: Nav, store: ArtworkStore, catalog: Catalog, s: Screen.Lesson) {
    val services = LocalServices.current
    val info = remember { catalog.lessons.firstOrNull { it.id == s.id } } ?: return
    val doc by produceState<com.kidart.princess.svg.SvgDoc?>(null) { value = withContext(Dispatchers.IO) { catalog.open(info.path).use(Svg::parse) } }
    var artworkId by remember { mutableStateOf(s.artworkId) }
    val surface by produceState<DrawSurface?>(null) {
        value = withContext(Dispatchers.IO) {
            DrawSurface(base = artworkId?.let(store::load)?.file(ArtworkStore.LAYER)?.takeIf { it.exists() }?.inputStream()?.use { decodeExact(it) })
        }
    }
    val steps = doc?.shapes?.maxOfOrNull { it.data["step"]?.toIntOrNull() ?: 1 } ?: 1
    var step by remember { mutableIntStateOf(if (s.artworkId != null) Int.MAX_VALUE else 1) }
    var color by remember { mutableStateOf(KidColors[6]) }
    var celebrate by remember { mutableIntStateOf(0) }
    var awarded by remember { mutableStateOf(false) }
    val paper = remember { Paper("#FFFFFF", null) }
    val phase by rememberInfiniteTransition(label = "dash").animateFloat(0f, 60f, infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart), label = "p")

    fun save() {
        val sf = surface ?: return
        if (!sf.touched) return
        artworkId = saveDrawing(store, artworkId, sf, paper, mapOf("title" to info.vi, "titleEn" to info.en, "lesson" to info.id))
    }
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    DisposableEffect(surface) {
        val sf = surface // capture this effect's key (see DrawScreen)
        val obs = LifecycleEventObserver { _, e -> if (e == Lifecycle.Event.ON_STOP) AppScope.launch { save() } }
        lifecycle.addObserver(obs)
        onDispose {
            lifecycle.removeObserver(obs)
            if (sf != null) AppScope.launch { save(); sf.release() }
        }
    }

    val coloringPhase = step > steps
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            KidTopBar({ nav.back() }, stringResource(R.string.back), center = { LearnLabel(info.vi, info.en) })
            Row(Modifier.fillMaxSize().padding(bottom = 8.dp)) {
                PaletteColumn(color.paint, { color = it }, Modifier.width(140.dp).fillMaxHeight())
                Box(Modifier.weight(1f).fillMaxHeight().padding(8.dp), contentAlignment = Alignment.Center) {
                    val sf = surface
                    val d = doc
                    if (sf == null || d == null) CircularProgressIndicator(color = Kid.Pink)
                    else DrawBoard(
                        sf, Color.White, null,
                        guide = {
                            if (!coloringPhase) d.shapes.forEach { sh ->
                                val st = sh.data["step"]?.toIntOrNull() ?: 1
                                when {
                                    st < step -> drawPath(sh.path, Color(0xFFE6DCF5), style = Stroke(14f, cap = StrokeCap.Round, join = StrokeJoin.Round))
                                    st == step -> drawPath(sh.path, Kid.Pink, style = Stroke(18f, cap = StrokeCap.Round, join = StrokeJoin.Round,
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(30f, 30f), phase)))
                                }
                            }
                        },
                        onDown = { o -> sf.begin(o.x, o.y, color.paint, false, if (coloringPhase) 40f else 18f) },
                        onMove = { o -> sf.move(o.x, o.y) },
                        onUp = { sf.end() },
                    )
                }
                Column(
                    Modifier.width(100.dp).fillMaxHeight().padding(vertical = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    // step dots
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(if (coloringPhase) "🎨" else "$step / $steps", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Kid.Lavender)
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            for (i in 1..steps) Box(Modifier.size(12.dp).clip(CircleShape).background(if (i < step) Kid.Pink else Kid.PinkLight))
                        }
                    }
                    RoundButton(KidIcons.Next, "Bước tiếp · Next step", {
                        if (!coloringPhase) {
                            step++
                            if (step > steps) { celebrate++; services.speaker.speak("Giờ tô màu thật đẹp nhé", "Now color it in") }
                        }
                    }, size = 80.dp, color = Kid.Mint, enabled = !coloringPhase)
                    RoundButton(KidIcons.Back, "Bước trước · Previous step", { if (step > 1) step = minOf(step, steps + 1) - 1 }, enabled = step > 1, size = 56.dp)
                    RoundButton(KidIcons.Undo, stringResource(R.string.undo), { surface?.undo() }, size = 56.dp)
                    RoundButton(KidIcons.Check, stringResource(R.string.save), {
                        celebrate++
                        if (surface?.touched == true && !awarded) { awarded = true; services.settings.stars++ }
                        AppScope.launch { save() }
                    }, size = 72.dp, color = Kid.Mint)
                }
            }
        }
        Celebration(celebrate)
    }
}
