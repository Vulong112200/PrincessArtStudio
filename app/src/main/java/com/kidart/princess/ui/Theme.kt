package com.kidart.princess.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.kidart.princess.R

object Kid {
    val Cream = Color(0xFFFFF7EC)
    val Pink = Color(0xFFFF8FB8)
    val PinkLight = Color(0xFFFFD6E7)
    val Lavender = Color(0xFFB79CFF)
    val LavenderLight = Color(0xFFE8DEFF)
    val Mint = Color(0xFF8FE3CF)
    val Sky = Color(0xFF8FD3FF)
    val Sun = Color(0xFFFFD36E)
    val Peach = Color(0xFFFFB38A)
    val Plum = Color(0xFF4A3B5C)
    val White = Color.White
}

@OptIn(androidx.compose.ui.text.ExperimentalTextApi::class)
private fun baloo(weight: Int) = Font(
    R.font.baloo2, FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

val Baloo = FontFamily(baloo(400), baloo(600), baloo(800))

private val typography = Typography().run {
    fun TextStyle.b() = copy(fontFamily = Baloo, color = Kid.Plum)
    Typography(
        displayLarge = displayLarge.b().copy(fontWeight = FontWeight.ExtraBold),
        headlineLarge = headlineLarge.b().copy(fontWeight = FontWeight.ExtraBold),
        headlineMedium = headlineMedium.b().copy(fontWeight = FontWeight.ExtraBold),
        titleLarge = titleLarge.b().copy(fontWeight = FontWeight.Bold, fontSize = 26.sp),
        titleMedium = titleMedium.b().copy(fontWeight = FontWeight.Bold),
        bodyLarge = bodyLarge.b(),
        bodyMedium = bodyMedium.b(),
        labelLarge = labelLarge.b().copy(fontWeight = FontWeight.Bold),
    )
}

@Composable
fun PrincessTheme(content: @Composable () -> Unit) = MaterialTheme(
    colorScheme = lightColorScheme(
        primary = Kid.Pink, secondary = Kid.Lavender, background = Kid.Cream,
        surface = Kid.White, onPrimary = Kid.White, onSurface = Kid.Plum, onBackground = Kid.Plum,
    ),
    typography = typography,
    content = content,
)
