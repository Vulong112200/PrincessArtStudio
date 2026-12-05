package com.kidart.princess.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kidart.princess.Nav
import com.kidart.princess.R
import com.kidart.princess.Screen
import com.kidart.princess.content.Catalog
import com.kidart.princess.storage.Artwork
import com.kidart.princess.storage.ArtworkStore
import com.kidart.princess.ui.Kid
import com.kidart.princess.ui.KidTopBar
import com.kidart.princess.ui.LearnLabel
import com.kidart.princess.ui.LocalServices
import com.kidart.princess.ui.Pic
import com.kidart.princess.ui.squish
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private class Tab(val type: String, val icon: String, val vi: String, val en: String)

private val Tabs = listOf(
    Tab("drawing", "ui/draw.webp", "Tranh vẽ", "Drawings"),
    Tab("coloring", "ui/color.webp", "Tranh tô màu", "Coloring"),
    Tab("fashion", "ui/fashion.webp", "Thời trang", "Fashion"),
)

/** Where tapping a saved artwork takes her; null if its content is gone (skip it, never crash). */
fun openTarget(a: Artwork, catalog: Catalog): Screen? = when (a.type) {
    "coloring" -> a["page"]?.takeIf { catalog.page(it) != null }?.let { Screen.Coloring(it, a.id) }
    "drawing" -> when (val lesson = a["lesson"]) {
        null -> Screen.Draw(a.id)
        else -> if (catalog.lessons.any { it.id == lesson }) Screen.Lesson(lesson, a.id) else null
    }
    "fashion" -> Screen.Fashion(a.id)
    else -> null
}

@Composable
fun GalleryScreen(nav: Nav, store: ArtworkStore, catalog: Catalog) {
    val speaker = LocalServices.current.speaker
    var tab by rememberSaveable { mutableStateOf(0) }
    val works by produceState<List<Artwork>?>(null, tab) {
        value = withContext(Dispatchers.IO) {
            store.list(Tabs[tab].type).filter { it.file(ArtworkStore.PREVIEW).isFile && openTarget(it, catalog) != null }
        }
    }

    Column(Modifier.fillMaxSize()) {
        KidTopBar({ nav.back() }, stringResource(R.string.back), center = { LearnLabel("Bộ sưu tập", "My gallery") })
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterHorizontally)) {
            Tabs.forEachIndexed { i, t ->
                val sel = i == tab
                Row(
                    Modifier.shadow(if (sel) 8.dp else 3.dp, RoundedCornerShape(40.dp)).clip(RoundedCornerShape(40.dp))
                        .background(if (sel) Kid.PinkLight else Kid.White)
                        .border(if (sel) 4.dp else 0.dp, if (sel) Kid.Pink else Color.Transparent, RoundedCornerShape(40.dp))
                        .squish({ tab = i; speaker.speak(t.vi, t.en) }, "${t.vi} · ${t.en}")
                        .padding(horizontal = 20.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Pic(t.icon, Modifier.size(52.dp))
                    Text(t.vi, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Kid.Plum)
                }
            }
        }
        val list = works
        when {
            list == null -> Unit
            list.isEmpty() -> Column(Modifier.fillMaxSize(), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Pic("ui/frame.webp", Modifier.size(160.dp))
                LearnLabel("Chưa có tranh nào", "No pictures yet")
            }
            else -> LazyVerticalGrid(
                GridCells.Adaptive(220.dp), Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(18.dp),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
            ) {
                items(list, key = { it.id }) { a ->
                    val title = a["title"] ?: Tabs[tab].vi
                    Column(
                        Modifier.shadow(5.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp)).background(Kid.White)
                            .squish({ openTarget(a, catalog)?.let(nav::go) }, title).padding(10.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            Modifier.fillMaxWidth().aspectRatio(if (a.type == "fashion") 0.75f else 1.4f)
                                .clip(RoundedCornerShape(16.dp)).background(Kid.Cream),
                            contentAlignment = Alignment.Center,
                        ) {
                            Pic("file:${a.file(ArtworkStore.PREVIEW).absolutePath}#${a.updatedAt}", Modifier.fillMaxSize(), title, maxPx = 512)
                        }
                        Text(title, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Kid.Plum, maxLines = 1,
                            overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 6.dp))
                    }
                }
            }
        }
    }
}
