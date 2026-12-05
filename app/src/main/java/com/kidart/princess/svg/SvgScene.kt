package com.kidart.princess.svg

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.PathParser
import org.w3c.dom.Element
import java.io.InputStream
import javax.xml.parsers.DocumentBuilderFactory

/**
 * The SVG subset of docs/ASSET_GUIDELINES.md §6: <path>, <circle>, <ellipse>, <rect> with solid colors.
 * Parsing is pure (JVM-testable); Path objects are built lazily on first draw.
 */
class SvgShape(
    val d: String,
    val fill: Int?,          // ARGB, null = none
    val stroke: Int?,
    val strokeWidth: Float,
    val cls: String,
    val data: Map<String, String>,
) {
    val path: Path by lazy { PathParser().parsePathString(d).toPath() }
    val fillColor get() = fill?.let { Color(it) }
    fun layer(default: Int) = data["layer"]?.toIntOrNull() ?: default
}

class SvgDoc(val width: Float, val height: Float, val attrs: Map<String, String>, val shapes: List<SvgShape>)

object Svg {
    fun parse(input: InputStream): SvgDoc {
        val doc = DocumentBuilderFactory.newInstance().apply { isNamespaceAware = false }.newDocumentBuilder().parse(input)
        val root = doc.documentElement
        val vb = root.getAttribute("viewBox").split(Regex("[ ,]+")).mapNotNull { it.toFloatOrNull() }
        val shapes = mutableListOf<SvgShape>()
        val nodes = root.getElementsByTagName("*")
        for (i in 0 until nodes.length) {
            val e = nodes.item(i) as Element
            val d = when (e.tagName) {
                "path" -> e.getAttribute("d")
                "circle" -> ellipse(e.f("cx"), e.f("cy"), e.f("r"), e.f("r"))
                "ellipse" -> ellipse(e.f("cx"), e.f("cy"), e.f("rx"), e.f("ry"))
                "rect" -> "M${e.f("x")},${e.f("y")} h${e.f("width")} v${e.f("height")} h${-e.f("width")} Z"
                else -> continue
            }
            shapes += SvgShape(
                d = d,
                fill = color(e.getAttribute("fill").ifEmpty { if (e.hasAttribute("stroke")) "none" else "#000000" }),
                stroke = color(e.getAttribute("stroke")),
                strokeWidth = e.getAttribute("stroke-width").toFloatOrNull() ?: 0f,
                cls = e.getAttribute("class"),
                data = e.dataAttrs(),
            )
        }
        return SvgDoc(vb.getOrElse(2) { 100f }, vb.getOrElse(3) { 100f }, root.dataAttrs(), shapes)
    }

    private fun Element.f(name: String) = getAttribute(name).toFloatOrNull() ?: 0f

    private fun Element.dataAttrs(): Map<String, String> = (0 until attributes.length).map { attributes.item(it) }
        .filter { it.nodeName.startsWith("data-") }.associate { it.nodeName.removePrefix("data-") to it.nodeValue }

    fun ellipse(cx: Float, cy: Float, rx: Float, ry: Float) =
        "M${cx - rx},$cy A$rx,$ry 0 1,1 ${cx + rx},$cy A$rx,$ry 0 1,1 ${cx - rx},$cy Z"

    fun color(v: String): Int? {
        val s = v.trim()
        if (s.isEmpty() || s == "none") return null
        val hex = s.removePrefix("#")
        val full = if (hex.length == 3) hex.map { "$it$it" }.joinToString("") else hex
        if (full.length == 8) return (full.substring(6).toLong(16) shl 24 or full.substring(0, 6).toLong(16)).toInt() // #RRGGBBAA
        return (0xFF000000 or full.toLong(16)).toInt()
    }
}
