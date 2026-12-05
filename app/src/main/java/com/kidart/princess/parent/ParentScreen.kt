package com.kidart.princess.parent

import android.content.Context
import android.content.Intent
import android.text.format.Formatter
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.core.content.FileProvider
import com.kidart.princess.Nav
import com.kidart.princess.R
import com.kidart.princess.storage.Artwork
import com.kidart.princess.storage.ArtworkStore
import com.kidart.princess.ui.ConfirmDialog
import com.kidart.princess.ui.ImageCache
import com.kidart.princess.ui.Kid
import com.kidart.princess.ui.KidTopBar
import com.kidart.princess.ui.LocalServices
import com.kidart.princess.ui.Pic
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

/** Copies the preview to cache/share/ and opens the system share sheet (only reachable behind the parent gate). */
private fun share(context: Context, a: Artwork) {
    val dir = File(context.cacheDir, "share").apply { mkdirs(); listFiles()?.forEach { it.delete() } }
    val out = File(dir, "princess-art-${a.id}.png")
    a.file(ArtworkStore.PREVIEW).copyTo(out, overwrite = true)
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.share", out)
    val send = Intent(Intent.ACTION_SEND).setType("image/png").putExtra(Intent.EXTRA_STREAM, uri).addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    context.startActivity(Intent.createChooser(send, null))
}

@Composable
fun ParentScreen(nav: Nav, store: ArtworkStore) {
    val context = LocalContext.current
    val settings = LocalServices.current.settings
    var sound by remember { mutableStateOf(settings.sound) }
    var voice by remember { mutableStateOf(settings.voice) }
    var version by remember { mutableIntStateOf(0) }
    val works by produceState(emptyList<Artwork>() to 0L, version) {
        value = withContext(Dispatchers.IO) { store.list() to store.totalBytes() }
    }
    var confirmDelete by remember { mutableStateOf<Artwork?>(null) }
    var confirmAll by remember { mutableStateOf(false) }
    var showText by remember { mutableStateOf<String?>(null) }
    val privacy = stringResource(R.string.parent_privacy)

    Column(Modifier.fillMaxSize()) {
        KidTopBar({ nav.back() }, stringResource(R.string.back), center = {
            Text(stringResource(R.string.parent_area), fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Kid.Plum)
        })
        Row(Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(
                Modifier.width(420.dp).fillMaxHeight().shadow(4.dp, RoundedCornerShape(24.dp)).clip(RoundedCornerShape(24.dp))
                    .background(Kid.White).verticalScroll(rememberScrollState()).padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Toggle(stringResource(R.string.parent_sound), sound) { sound = it; settings.sound = it }
                Toggle(stringResource(R.string.parent_voice), voice) { voice = it; settings.voice = it }
                Body(stringResource(R.string.parent_stars, settings.stars))
                Body(stringResource(R.string.parent_storage, works.first.size, Formatter.formatShortFileSize(context, works.second)))
                Title(stringResource(R.string.parent_tts_title))
                Body(stringResource(R.string.parent_tts_body))
                PlainButton(stringResource(R.string.parent_tts_open)) {
                    runCatching { context.startActivity(Intent("com.android.settings.TTS_SETTINGS").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)) }
                }
                PlainButton(stringResource(R.string.parent_about)) { showText = privacy }
                PlainButton(stringResource(R.string.parent_credits)) {
                    showText = runCatching { context.assets.open("LICENSES.md").bufferedReader().readText() }.getOrDefault("")
                }
                if (works.first.isNotEmpty()) PlainButton(stringResource(R.string.parent_delete_all), danger = true) { confirmAll = true }
            }
            Column(Modifier.weight(1f).fillMaxHeight()) {
                Title(stringResource(R.string.parent_works))
                if (works.first.isEmpty()) Body(stringResource(R.string.parent_empty))
                LazyVerticalGrid(
                    GridCells.Adaptive(200.dp), Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(works.first, key = { it.id }) { a ->
                        Column(Modifier.shadow(3.dp, RoundedCornerShape(18.dp)).clip(RoundedCornerShape(18.dp)).background(Kid.White).padding(8.dp)) {
                            Box(Modifier.fillMaxWidth().aspectRatio(1.3f).clip(RoundedCornerShape(12.dp)).background(Kid.Cream)) {
                                Pic("file:${a.file(ArtworkStore.PREVIEW).absolutePath}#${a.updatedAt}", Modifier.fillMaxSize(), a["title"], maxPx = 400)
                            }
                            Text(a["title"] ?: a.type, fontSize = 15.sp, color = Kid.Plum, maxLines = 1, modifier = Modifier.padding(top = 4.dp))
                            Row {
                                TextButton({ runCatching { share(context, a) } }, enabled = a.file(ArtworkStore.PREVIEW).isFile) {
                                    Text(stringResource(R.string.parent_share), color = Kid.Lavender, fontSize = 16.sp)
                                }
                                TextButton({ confirmDelete = a }) { Text(stringResource(R.string.parent_delete), color = Kid.Pink, fontSize = 16.sp) }
                            }
                        }
                    }
                }
            }
        }
    }

    val yes = stringResource(R.string.yes)
    val no = stringResource(R.string.no)
    confirmDelete?.let { a ->
        ConfirmDialog(stringResource(R.string.parent_delete_confirm), yes, no, {
            store.delete(a.id); ImageCache.evict("file:"); version++
        }, { confirmDelete = null })
    }
    if (confirmAll) ConfirmDialog(stringResource(R.string.parent_delete_all_confirm), yes, no, {
        store.deleteAll(); ImageCache.evict("file:"); version++
    }, { confirmAll = false })
    showText?.let { t ->
        Dialog({ showText = null }) {
            Column(
                Modifier.heightIn(max = 560.dp).clip(RoundedCornerShape(24.dp)).background(Kid.Cream)
                    .verticalScroll(rememberScrollState()).padding(24.dp),
            ) { Text(t, fontSize = 16.sp, color = Kid.Plum) }
        }
    }
}

@Composable private fun Title(t: String) = Text(t, fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Kid.Plum)
@Composable private fun Body(t: String) = Text(t, fontSize = 17.sp, color = Kid.Plum)

@Composable
private fun Toggle(label: String, value: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, fontSize = 18.sp, color = Kid.Plum, modifier = Modifier.weight(1f))
        Switch(value, onChange, colors = SwitchDefaults.colors(checkedTrackColor = Kid.Pink))
    }
}

@Composable
private fun PlainButton(label: String, danger: Boolean = false, onClick: () -> Unit) {
    Button(onClick, Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = if (danger) Kid.Pink else Kid.LavenderLight,
        contentColor = if (danger) Kid.White else Kid.Plum)) { Text(label, fontSize = 17.sp) }
}
