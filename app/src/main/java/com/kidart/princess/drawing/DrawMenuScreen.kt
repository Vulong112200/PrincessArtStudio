package com.kidart.princess.drawing

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidart.princess.Nav
import com.kidart.princess.R
import com.kidart.princess.Screen
import com.kidart.princess.content.Catalog
import com.kidart.princess.ui.Kid
import com.kidart.princess.ui.KidTopBar
import com.kidart.princess.ui.LearnLabel
import com.kidart.princess.ui.LocalServices
import com.kidart.princess.ui.Pic
import com.kidart.princess.ui.squish

private class Choice(val vi: String, val en: String, val pic: String, val top: Color, val onTap: () -> Unit)

/** Drawing hub: free drawing, tracing sets, step-by-step lessons. */
@Composable
fun DrawMenuScreen(nav: Nav, catalog: Catalog) {
    val speaker = LocalServices.current.speaker
    var mode by remember { mutableStateOf("root") }
    val title = when (mode) { "trace" -> "Tập tô" to "Tracing"; "lessons" -> "Học vẽ" to "Drawing lessons"; else -> "Vẽ tranh" to "Drawing" }
    val choices: List<Choice> = when (mode) {
        "trace" -> listOf(
            Choice("Chữ cái tiếng Việt", "Vietnamese letters", "ui/vietnam.webp", Kid.Pink) { nav.go(Screen.Tracing("vi")) },
            Choice("Chữ cái ABC", "English ABC", "ui/abc.webp", Kid.Sky) { nav.go(Screen.Tracing("en")) },
            Choice("Số đếm", "Numbers", "ui/numbers.webp", Kid.Sun) { nav.go(Screen.Tracing("num")) },
            Choice("Hình khối", "Shapes", "ui/shapes.webp", Kid.Mint) { nav.go(Screen.Tracing("shape")) },
        )
        "lessons" -> catalog.lessons.map { l ->
            Choice(l.vi, l.en, "lessons/${l.id}.webp", Kid.Lavender) { nav.go(Screen.Lesson(l.id)) }
        }
        else -> listOf(
            Choice("Vẽ tự do", "Free drawing", "ui/brush.webp", Kid.Sky) { nav.go(Screen.Draw()) },
            Choice("Tập tô chữ và số", "Trace letters & numbers", "ui/pencil.webp", Kid.Pink) { mode = "trace" },
            Choice("Học vẽ từng bước", "Step-by-step drawing", "ui/lessons.webp", Kid.Lavender) { mode = "lessons" },
        )
    }
    Column(Modifier.fillMaxSize()) {
        KidTopBar({ if (mode == "root") nav.back() else mode = "root" }, stringResource(R.string.back), center = { LearnLabel(title.first, title.second) })
        LazyVerticalGrid(
            GridCells.Adaptive(if (mode == "lessons") 180.dp else 260.dp),
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
            horizontalArrangement = Arrangement.spacedBy(20.dp, Alignment.CenterHorizontally),
        ) {
            items(choices, key = { it.vi + it.pic }) { c ->
                Column(
                    Modifier.shadow(8.dp, RoundedCornerShape(32.dp)).clip(RoundedCornerShape(32.dp))
                        .background(Brush.verticalGradient(listOf(Color.White, c.top.copy(alpha = 0.55f))))
                        .squish({ speaker.speak(c.vi, c.en); c.onTap() }, "${c.vi}, ${c.en}")
                        .padding(14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(Modifier.fillMaxWidth().aspectRatio(1.3f), contentAlignment = Alignment.Center) {
                        Pic(c.pic, Modifier.fillMaxSize(0.8f), maxPx = 320)
                    }
                    Text(c.vi, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold, color = Kid.Plum, textAlign = TextAlign.Center, lineHeight = 23.sp)
                    Text(c.en, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = Kid.Lavender, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

