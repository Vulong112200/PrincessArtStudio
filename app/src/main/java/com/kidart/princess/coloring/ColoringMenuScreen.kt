package com.kidart.princess.coloring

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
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

/** Theme rail on the left, picture cards on the right. */
@Composable
fun ColoringMenuScreen(nav: Nav, catalog: Catalog, s: Screen.ColoringMenu) {
    val speaker = LocalServices.current.speaker
    val themes = remember { catalog.themes.filter { t -> catalog.pages.any { it.theme == t.id } } }
    var theme by remember { mutableStateOf(s.theme ?: themes.firstOrNull()?.id) }
    val current = themes.firstOrNull { it.id == theme }
    val pages = remember(theme) { catalog.pages.filter { it.theme == theme } }

    Column(Modifier.fillMaxSize()) {
        KidTopBar({ nav.back() }, stringResource(R.string.back), center = {
            if (current != null) LearnLabel(current.vi, current.en)
        })
        Row(Modifier.fillMaxSize()) {
            LazyColumn(
                Modifier.width(112.dp).fillMaxHeight(),
                contentPadding = PaddingValues(vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                items(themes, key = { it.id }) { t ->
                    val sel = t.id == theme
                    Box(
                        Modifier
                            .size(if (sel) 92.dp else 80.dp)
                            .shadow(if (sel) 10.dp else 3.dp, CircleShape)
                            .clip(CircleShape)
                            .background(if (sel) Kid.PinkLight else Kid.White)
                            .border(if (sel) 4.dp else 0.dp, if (sel) Kid.Pink else Color.Transparent, CircleShape)
                            .squish({ theme = t.id; speaker.speak(t.vi, t.en) }, "${t.vi}, ${t.en}")
                            .padding(14.dp),
                    ) { Pic(t.icon, Modifier.fillMaxSize(), maxPx = 192) }
                }
            }
            LazyVerticalGrid(
                GridCells.Adaptive(190.dp), Modifier.fillMaxSize(),
                contentPadding = PaddingValues(12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                items(pages, key = { it.id }) { p ->
                    Column(
                        Modifier
                            .shadow(6.dp, RoundedCornerShape(28.dp))
                            .clip(RoundedCornerShape(28.dp))
                            .background(Kid.White)
                            .squish({ nav.go(Screen.Coloring(p.id)) }, "${p.vi}, ${p.en}")
                            .padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box {
                            Pic(p.thumb, Modifier.fillMaxWidth().aspectRatio(1.2f), maxPx = 320)
                            Text("⭐".repeat(p.level), fontSize = 16.sp, modifier = Modifier.align(Alignment.TopEnd))
                        }
                        Text(p.vi, fontSize = 19.sp, fontWeight = FontWeight.ExtraBold, color = Kid.Plum, maxLines = 1,
                            overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                        Text(p.en, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Kid.Lavender, maxLines = 1,
                            overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
