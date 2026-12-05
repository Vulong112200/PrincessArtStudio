package com.kidart.princess.home

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidart.princess.Nav
import com.kidart.princess.R
import com.kidart.princess.Screen
import com.kidart.princess.ui.Kid
import com.kidart.princess.ui.LocalServices
import com.kidart.princess.ui.ParentGate
import com.kidart.princess.ui.Pic
import com.kidart.princess.ui.squish
import kotlin.math.sin

private class Door(val label: Int, val vi: String, val en: String, val pic: String, val top: Color, val bottom: Color, val go: Screen)

@Composable
fun HomeScreen(nav: Nav) {
    val services = LocalServices.current
    val speaker = services.speaker
    val doors = listOf(
        Door(R.string.draw, "Vẽ tranh", "Drawing", "ui/draw.webp", Kid.Sky, Color(0xFFB9E6FF), Screen.DrawMenu),
        Door(R.string.color, "Tô màu", "Coloring", "ui/color.webp", Kid.Pink, Kid.PinkLight, Screen.ColoringMenu()),
        Door(R.string.fashion, "Thời trang", "Fashion", "ui/fashion.webp", Kid.Lavender, Kid.LavenderLight, Screen.Fashion()),
        Door(R.string.gallery, "Bộ sưu tập", "My Gallery", "ui/gallery.webp", Kid.Mint, Color(0xFFD3F7EE), Screen.Gallery),
    )
    val bob = rememberInfiniteTransition(label = "bob")
    val phase = bob.animateFloat(0f, 6.2832f, infiniteRepeatable(tween(3200, easing = FastOutSlowInEasing), RepeatMode.Restart), label = "phase")

    Box(Modifier.fillMaxSize()) {
        Sparkles(Modifier.fillMaxSize())
        Column(Modifier.fillMaxSize().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Pic("ui/crown.webp", Modifier.height(56.dp).aspectRatio(1f))
                Text(
                    stringResource(R.string.app_name), fontSize = 44.sp, fontWeight = FontWeight.ExtraBold,
                    color = Kid.Plum, modifier = Modifier.padding(horizontal = 12.dp),
                )
                Pic("ui/sparkles.webp", Modifier.height(48.dp).aspectRatio(1f))
            }
            Spacer(Modifier.weight(0.3f))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(24.dp, Alignment.CenterHorizontally)) {
                doors.forEachIndexed { i, d ->
                    val dy = sin(phase.value + i * 1.3f) * 8f
                    Column(
                        Modifier
                            .weight(1f)
                            .graphicsLayer { translationY = dy * density }
                            .shadow(10.dp, RoundedCornerShape(36.dp))
                            .clip(RoundedCornerShape(36.dp))
                            .background(Brush.verticalGradient(listOf(d.bottom, d.top)))
                            .squish({ speaker.speak(d.vi, d.en); nav.go(d.go) }, stringResource(d.label))
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Pic(d.pic, Modifier.fillMaxWidth(0.85f).aspectRatio(1f), maxPx = 384)
                        Text(
                            stringResource(d.label), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Kid.White,
                            textAlign = TextAlign.Center, lineHeight = 26.sp,
                        )
                    }
                }
            }
            Spacer(Modifier.weight(1f))
        }
        val stars = remember { services.settings.stars }
        Row(
            Modifier.align(Alignment.TopStart).padding(16.dp).shadow(4.dp, RoundedCornerShape(30.dp)).clip(RoundedCornerShape(30.dp))
                .background(Kid.White).squish({ speaker.speak("Con có $stars ngôi sao", "You have $stars stars") }, "⭐ $stars")
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Pic("ui/trophy.webp", Modifier.height(40.dp).aspectRatio(1f))
            Text(" $stars", fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = Kid.Sun)
        }
        ParentGate(stringResource(R.string.parent_hold), { nav.go(Screen.Parent) }, Modifier.align(Alignment.TopEnd).padding(16.dp))
    }
}

/** Soft twinkling dots behind the home screen. Cheap: ~30 circles per frame. */
@Composable
private fun Sparkles(modifier: Modifier) {
    val t = rememberInfiniteTransition(label = "tw").animateFloat(0f, 1f, infiniteRepeatable(tween(4000), RepeatMode.Reverse), label = "t")
    val dots = androidx.compose.runtime.remember { List(30) { Triple(Math.random().toFloat(), Math.random().toFloat(), Math.random().toFloat()) } }
    Canvas(modifier) {
        dots.forEach { (x, y, p) ->
            val a = 0.25f + 0.5f * kotlin.math.abs(sin((t.value + p) * 3.14f))
            drawCircle(if (p > 0.5f) Kid.Pink.copy(alpha = a) else Kid.Lavender.copy(alpha = a), radius = (4 + p * 6) * density, center = Offset(x * size.width, y * size.height))
        }
    }
}
