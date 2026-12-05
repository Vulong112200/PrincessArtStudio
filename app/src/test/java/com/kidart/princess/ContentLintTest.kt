package com.kidart.princess

import com.kidart.princess.content.Catalog
import com.kidart.princess.content.loadProps
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.io.DataInputStream
import java.util.zip.InflaterInputStream

/** Checks every bundled content file the app will read (docs/ASSET_GUIDELINES.md §3–5). */
class ContentLintTest {
    private val assets = File("src/main/assets")
    private fun props(path: String) = File(assets, path).inputStream().use { loadProps(it) }

    private val themes = Catalog.parseThemes(props("content/themes.properties"))

    @Test fun themesHaveIconsAndNames() {
        assertTrue(themes.size >= 10)
        themes.forEach { t ->
            assertTrue("icon ${t.id}", File(assets, t.icon).length() > 0)
            assertTrue(t.vi.isNotBlank() && t.en.isNotBlank())
        }
    }

    @Test fun everyColoringPageIsComplete() {
        val pages = Catalog.parsePages(props("coloring/index.properties"), themes)
        assertTrue("pages: ${pages.size}", pages.size >= 50)
        val problems = mutableListOf<String>()
        for (p in pages) {
            val dir = File(assets, p.dir)
            val meta = props("${p.dir}/page.properties")
            if (meta.getProperty("vi").isNullOrBlank() || meta.getProperty("en").isNullOrBlank()) problems += "${p.id}: missing label"
            if (meta.getProperty("level")?.toIntOrNull() !in 1..3) problems += "${p.id}: bad level"
            if (File(dir, "line.webp").length() == 0L || File(dir, "thumb.webp").length() == 0L) problems += "${p.id}: missing image"
            val labels = runCatching { readGrayPng(File(dir, "labels.png")) }.getOrNull()
            if (labels == null) { problems += "${p.id}: unreadable labels"; continue }
            val (lw, lh, px) = labels
            if (lw.toString() != meta.getProperty("width") || lh.toString() != meta.getProperty("height"))
                problems += "${p.id}: labels size mismatch"
            val regions = meta.getProperty("regions").toInt()
            val counts = IntArray(256)
            px.forEach { counts[it.toInt() and 0xFF]++ }
            val max = counts.indices.last { counts[it] > 0 }
            if (max != regions) problems += "${p.id}: max label $max != regions $regions"
            for (r in 1..regions) {
                if (meta.getProperty("region.$r.hint") == null || meta.getProperty("region.$r.center") == null) problems += "${p.id}: region $r meta"
                if (counts[r] < 40) problems += "${p.id}: region $r too small (${counts[r]} px)"
            }
        }
        assertEquals(problems.joinToString("\n"), 0, problems.size)
    }

    @Test fun everyStickerHasFileAndLabels() {
        val stickers = Catalog.parseStickers(props("stickers/stickers.properties"), themes)
        assertTrue(stickers.size >= 100)
        stickers.forEach {
            assertTrue("sticker ${it.key}", File(assets, it.path).length() > 0)
            assertTrue("label ${it.key}", it.vi.isNotBlank() && it.en.isNotBlank())
        }
    }

    /** Minimal decoder for 8-bit grayscale, non-interlaced PNG (what the pipeline writes). */
    private fun readGrayPng(f: File): Triple<Int, Int, ByteArray> {
        val inp = DataInputStream(f.inputStream().buffered())
        inp.skipBytes(8)
        var w = 0; var h = 0
        val idat = java.io.ByteArrayOutputStream()
        while (true) {
            val len = inp.readInt()
            val type = String(ByteArray(4).also { inp.readFully(it) })
            val data = ByteArray(len).also { inp.readFully(it) }
            inp.readInt()
            when (type) {
                "IHDR" -> {
                    w = java.nio.ByteBuffer.wrap(data, 0, 4).int; h = java.nio.ByteBuffer.wrap(data, 4, 4).int
                    require(data[8].toInt() == 8 && data[9].toInt() == 0 && data[12].toInt() == 0) { "not 8-bit gray" }
                }
                "IDAT" -> idat.write(data)
                "IEND" -> break
            }
        }
        val raw = InflaterInputStream(idat.toByteArray().inputStream()).readBytes()
        val out = ByteArray(w * h)
        val prev = IntArray(w); val cur = IntArray(w)
        for (y in 0 until h) {
            val ft = raw[y * (w + 1)].toInt()
            for (x in 0 until w) {
                val v = raw[y * (w + 1) + 1 + x].toInt() and 0xFF
                val a = if (x > 0) cur[x - 1] else 0; val b = prev[x]; val c = if (x > 0) prev[x - 1] else 0
                cur[x] = (v + when (ft) {
                    0 -> 0; 1 -> a; 2 -> b; 3 -> (a + b) / 2
                    else -> { val pp = a + b - c; val pa = kotlin.math.abs(pp - a); val pb = kotlin.math.abs(pp - b); val pc = kotlin.math.abs(pp - c)
                        if (pa <= pb && pa <= pc) a else if (pb <= pc) b else c }
                }) and 0xFF
            }
            for (x in 0 until w) { out[y * w + x] = cur[x].toByte(); prev[x] = cur[x] }
        }
        return Triple(w, h, out)
    }
}
