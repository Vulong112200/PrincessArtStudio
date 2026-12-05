package com.kidart.princess.content

import android.content.res.AssetManager
import java.io.InputStream
import java.util.Properties

data class Theme(val id: String, val vi: String, val en: String) {
    val icon get() = "themes/$id.webp"
}

/** A coloring page; [id] is "<theme>/<name>", its files live in assets/coloring/<id>/. */
data class PageInfo(val id: String, val theme: String, val vi: String, val en: String, val level: Int) {
    val dir get() = "coloring/$id"
    val thumb get() = "$dir/thumb.webp"
}

data class Sticker(val key: String, val theme: String, val vi: String, val en: String) {
    val path get() = "stickers/$key.webp"
}

data class Background(val id: String, val vi: String, val en: String) {
    val path get() = "backgrounds/$id.webp"
}

/** One tracing card: big glyph mask + picture word. */
data class TraceCard(val set: String, val id: String, val glyph: String, val wordVi: String, val wordEn: String, val picture: String, val count: Int) {
    val mask get() = "tracing/$set/$id.png"
    val guide get() = "tracing/$set/$id.webp"
    val pictureKey get() = if (picture.isBlank()) null else "stickers/$picture.webp"
}

data class LessonInfo(val id: String, val vi: String, val en: String) {
    val path get() = "lessons/$id.svg"
}

fun loadProps(input: InputStream): Properties = Properties().apply { input.reader(Charsets.UTF_8).use { load(it) } }

/** Read-only index of bundled content (see docs/ASSET_GUIDELINES.md). Parsed lazily, once. */
class Catalog(private val assets: AssetManager) {

    private fun props(path: String): Properties =
        runCatching { assets.open(path).use { loadProps(it) } }.getOrDefault(Properties())

    val themes: List<Theme> by lazy { parseThemes(props("content/themes.properties")) }
    val pages: List<PageInfo> by lazy { parsePages(props("coloring/index.properties"), themes) }
    val stickers: List<Sticker> by lazy { parseStickers(props("stickers/stickers.properties"), themes) }
    val backgrounds: List<Background> by lazy { parseBackgrounds(props("backgrounds/backgrounds.properties")) }
    val tracing: List<TraceCard> by lazy { parseTracing(props("tracing/tracing.properties")) }
    val lessons: List<LessonInfo> by lazy { parseLessons(props("lessons/lessons.properties")) }

    fun page(id: String) = pages.firstOrNull { it.id == id }
    fun pageProps(id: String): Properties = props("coloring/$id/page.properties")
    fun open(path: String): InputStream = assets.open(path)
    fun list(dir: String): List<String> = (assets.list(dir) ?: emptyArray()).sorted()

    companion object {
        fun parseThemes(p: Properties) = p.getProperty("order", "").split(',').filter { it.isNotBlank() }
            .map { Theme(it, p.getProperty("$it.vi", it), p.getProperty("$it.en", it)) }

        private fun themeOrder(themes: List<Theme>) = themes.withIndex().associate { it.value.id to it.index }

        /** index.properties: "<theme>/<name>.vi|en|level". Sorted by theme order, then level, then name. */
        fun parsePages(p: Properties, themes: List<Theme>): List<PageInfo> {
            val order = themeOrder(themes)
            return p.stringPropertyNames().filter { it.endsWith(".vi") }.map { k ->
                val id = k.removeSuffix(".vi")
                PageInfo(id, id.substringBefore('/'), p.getProperty(k), p.getProperty("$id.en", ""),
                    p.getProperty("$id.level", "1").toIntOrNull() ?: 1)
            }.sortedWith(compareBy({ order[it.theme] ?: 99 }, { it.level }, { it.id }))
        }

        fun parseStickers(p: Properties, themes: List<Theme>): List<Sticker> {
            val order = themeOrder(themes)
            return p.stringPropertyNames().filter { it.endsWith(".vi") }.map { k ->
                val key = k.removeSuffix(".vi")
                Sticker(key, key.substringBefore('/'), p.getProperty(k), p.getProperty("$key.en", ""))
            }.sortedWith(compareBy({ order[it.theme] ?: 99 }, { it.key }))
        }

        fun parseBackgrounds(p: Properties) = p.getProperty("order", "").split(',').filter { it.isNotBlank() }
            .map { Background(it, p.getProperty("$it.vi", it), p.getProperty("$it.en", it)) }

        /** tracing.properties: "<set>.order=a,b,c" and "<set>/<id>.glyph|vi|en|pic". */
        fun parseTracing(p: Properties) = listOf("vi", "en", "num", "shape").flatMap { set ->
            p.getProperty("$set.order", "").split(',').filter { it.isNotBlank() }.map { id ->
                val k = "$set/$id"
                TraceCard(set, id, p.getProperty("$k.glyph", id), p.getProperty("$k.vi", ""), p.getProperty("$k.en", ""),
                    p.getProperty("$k.pic", ""), p.getProperty("$k.count", "0").toInt())
            }
        }

        fun parseLessons(p: Properties) = p.getProperty("order", "").split(',').filter { it.isNotBlank() }
            .map { LessonInfo(it, p.getProperty("$it.vi", it), p.getProperty("$it.en", it)) }
    }
}
