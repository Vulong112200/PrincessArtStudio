package com.kidart.princess.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.foundation.Image
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

/** Simple 24x24 line icons for toolbar functions (content pictures come from Noto images). */
object KidIcons {
    private fun icon(name: String, d: String, stroke: Boolean = true) = ImageVector.Builder(name, 24.dp, 24.dp, 24f, 24f)
        .apply {
            if (stroke) addPath(PathParser().parsePathString(d).toNodes(), stroke = SolidColor(Kid.Plum),
                strokeLineWidth = 2.6f, strokeLineCap = StrokeCap.Round, strokeLineJoin = androidx.compose.ui.graphics.StrokeJoin.Round)
            else addPath(PathParser().parsePathString(d).toNodes(), fill = SolidColor(Kid.Plum))
        }.build()

    val Back = icon("back", "M15,5 L8,12 L15,19")
    val Undo = icon("undo", "M9,6 L4,11 L9,16 M4,11 L14,11 C18,11 20,13.5 20,16.5 C20,19 18,20 16,20")
    val Redo = icon("redo", "M15,6 L20,11 L15,16 M20,11 L10,11 C6,11 4,13.5 4,16.5 C4,19 6,20 8,20")
    val Check = icon("check", "M5,12.5 L10,17.5 L19,7")
    val Close = icon("close", "M6,6 L18,18 M18,6 L6,18")
    val Trash = icon("trash", "M5,7 L19,7 M10,7 L10,4 L14,4 L14,7 M7,7 L8,20 L16,20 L17,7")
    val Next = icon("next", "M9,5 L16,12 L9,19")
    val Info = icon("info", "M12,11 L12,17 M12,7.2 L12,7.4 M12,2.5 A9.5,9.5 0 1,1 11.99,2.5")
    val Bulb = icon("bulb", "M9,18 L15,18 M10,21 L14,21 M12,3 C8,3 6,6 6,9 C6,11.5 7.5,13 9,14.5 L9,16 L15,16 L15,14.5 C16.5,13 18,11.5 18,9 C18,6 16,3 12,3")
    val Lock = icon("lock", "M6,11 L18,11 L18,20 L6,20 Z M8.5,11 L8.5,8 C8.5,5.5 10,4 12,4 C14,4 15.5,5.5 15.5,8 L15.5,11")
    val Speaker = icon("speaker", "M4,9 L8,9 L13,5 L13,19 L8,15 L4,15 Z M16,9 C17.5,10.5 17.5,13.5 16,15 M18.5,6.5 C21.5,9.5 21.5,14.5 18.5,17.5")
    val Share = icon("share", "M12,15 L12,4 M8,8 L12,4 L16,8 M6,12 L6,20 L18,20 L18,12")
}

/** Tap feedback in one place: haptic + sound. */
@Composable
fun rememberTap(sound: String = Sfx.TAP): () -> Unit {
    val haptic = LocalHapticFeedback.current
    val sfx = LocalServices.current.sfx
    return remember(sound) { { haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove); sfx.play(sound) } }
}

/** Squishy pressable: scales down while pressed, plays tap feedback on click. */
@Composable
fun Modifier.squish(onClick: () -> Unit, label: String? = null, sound: String = Sfx.TAP): Modifier {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    val s by animateFloatAsState(if (pressed) 0.9f else 1f, spring(Spring.DampingRatioMediumBouncy), label = "squish")
    val tap = rememberTap(sound)
    return this
        .scale(s)
        .then(if (label != null) Modifier.semantics { contentDescription = label } else Modifier)
        .clickable(source, indication = null) { tap(); onClick() }
}

/** Round toolbar button, 64dp by default (kid touch target). */
@Composable
fun RoundButton(
    icon: ImageVector? = null,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 64.dp,
    color: Color = Kid.White,
    selected: Boolean = false,
    enabled: Boolean = true,
    content: (@Composable () -> Unit)? = null,
) {
    Box(
        modifier
            .size(size)
            .shadow(if (selected) 8.dp else 3.dp, CircleShape)
            .clip(CircleShape)
            .background(color)
            .border(if (selected) 4.dp else 0.dp, if (selected) Kid.Pink else Color.Transparent, CircleShape)
            .then(if (enabled) Modifier.squish(onClick, label) else Modifier.semantics { contentDescription = label }),
        contentAlignment = Alignment.Center,
    ) {
        val alpha = if (enabled) 1f else 0.3f
        if (content != null) content()
        else if (icon != null) Image(rememberVectorPainter(icon), null, Modifier.size(size * 0.5f), alpha = alpha)
    }
}

/** Bilingual learning label: Vietnamese big, English small; tap to hear both. */
@Composable
fun LearnLabel(vi: String, en: String, modifier: Modifier = Modifier, big: Boolean = true) {
    val speaker = LocalServices.current.speaker
    Row(
        modifier
            .shadow(4.dp, RoundedCornerShape(50))
            .clip(RoundedCornerShape(50))
            .background(Kid.White)
            .border(3.dp, Kid.PinkLight, RoundedCornerShape(50))
            .squish({ speaker.speak(vi, en) }, "$vi, $en")
            .padding(horizontal = 18.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(rememberVectorPainter(KidIcons.Speaker), null, Modifier.size(if (big) 26.dp else 18.dp))
        Spacer(Modifier.width(8.dp))
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(vi, fontSize = if (big) 26.sp else 17.sp, fontWeight = FontWeight.ExtraBold, color = Kid.Plum, lineHeight = if (big) 28.sp else 19.sp)
            if (en.isNotBlank() && en != vi)
                Text(en, fontSize = if (big) 17.sp else 13.sp, fontWeight = FontWeight.SemiBold, color = Kid.Lavender, lineHeight = if (big) 18.sp else 14.sp)
        }
    }
}

/** Top bar used by every activity screen: back on the left, optional label, actions on the right. */
@Composable
fun KidTopBar(onBack: () -> Unit, backLabel: String, modifier: Modifier = Modifier, center: @Composable () -> Unit = {}, actions: @Composable () -> Unit = {}) {
    Row(modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        RoundButton(KidIcons.Back, backLabel, onBack, size = 56.dp)
        Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { center() }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) { actions() }
    }
}

/** Hold-for-3-seconds gate for grown-up areas. Not real security (documented in PRODUCT_SPECIFICATION). */
@Composable
fun ParentGate(label: String, onOpen: () -> Unit, modifier: Modifier = Modifier) {
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    Box(
        modifier
            .size(52.dp)
            .semantics { contentDescription = label }
            .pointerInput(Unit) {
                awaitEachGesture {
                    awaitFirstDown()
                    val job = scope.launch {
                        progress.animateTo(1f, tween(3000, easing = LinearEasing))
                        onOpen()
                    }
                    waitForUpOrCancellation()
                    job.cancel()
                    scope.launch { progress.snapTo(0f) }
                }
            },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(Kid.White.copy(alpha = 0.7f))
            drawArc(Kid.Pink, -90f, 360f * progress.value, false, style = Stroke(5.dp.toPx(), cap = StrokeCap.Round))
        }
        Image(rememberVectorPainter(KidIcons.Lock), null, Modifier.size(24.dp), alpha = 0.6f)
    }
}

/** Big yes/no dialog with icons (kids cannot read; grown-ups can). */
@Composable
fun ConfirmDialog(text: String, yes: String, no: String, onYes: () -> Unit, onDismiss: () -> Unit) {
    Dialog(onDismiss) {
        Column(
            Modifier.clip(RoundedCornerShape(32.dp)).background(Kid.Cream).padding(28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(text, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Kid.Plum, textAlign = TextAlign.Center)
            Spacer(Modifier.size(20.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(32.dp)) {
                RoundButton(KidIcons.Close, no, onDismiss, size = 80.dp, color = Kid.White)
                RoundButton(KidIcons.Check, yes, { onYes(); onDismiss() }, size = 80.dp, color = Kid.Mint)
            }
        }
    }
}

private class Confetto(val x: Float, val speed: Float, val drift: Float, val spin: Float, val color: Color, val size: Float, val delay: Float)

/** Confetti burst overlay; call with a changing [trigger] to replay. Plays the "tada" sound. */
@Composable
fun Celebration(trigger: Int, modifier: Modifier = Modifier) {
    if (trigger == 0) return
    val t = remember(trigger) { Animatable(0f) }
    val sfx = LocalServices.current.sfx
    val pieces = remember(trigger) {
        val colors = listOf(Kid.Pink, Kid.Lavender, Kid.Sun, Kid.Mint, Kid.Sky, Kid.Peach)
        List(90) { Confetto(Random.nextFloat(), 0.6f + Random.nextFloat() * 0.8f, Random.nextFloat() - 0.5f,
            Random.nextFloat() * 720f, colors.random(), 8f + Random.nextFloat() * 10f, Random.nextFloat() * 0.3f) }
    }
    var visible by remember(trigger) { mutableStateOf(true) }
    LaunchedEffect(trigger) {
        sfx.play(Sfx.TADA)
        t.animateTo(1f, tween(2200, easing = LinearEasing))
        delay(50); visible = false
    }
    if (!visible) return
    Canvas(modifier.fillMaxSize()) {
        pieces.forEach { p ->
            val k = ((t.value - p.delay) / (1f - p.delay)).coerceIn(0f, 1f)
            if (k <= 0f) return@forEach
            val x = (p.x + p.drift * k * 0.3f) * size.width
            val y = -20f + k * p.speed * size.height * 1.2f
            rotate(p.spin * k, Offset(x, y)) {
                drawRect(p.color, Offset(x - p.size / 2, y - p.size / 4), androidx.compose.ui.geometry.Size(p.size * 1.dp.toPx(), p.size * 0.5f * 1.dp.toPx()))
            }
        }
    }
}

/** Honest placeholder for a screen that is not built yet. */
@Composable
fun ComingSoon(onBack: () -> Unit, backLabel: String, text: String) {
    Column(Modifier.fillMaxSize()) {
        KidTopBar(onBack, backLabel)
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text(text, fontSize = 32.sp, color = Kid.Plum) }
    }
}
