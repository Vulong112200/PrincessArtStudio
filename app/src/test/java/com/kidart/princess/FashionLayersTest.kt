package com.kidart.princess

import com.kidart.princess.content.loadProps
import com.kidart.princess.fashion.FashionItem
import com.kidart.princess.fashion.Outfit
import com.kidart.princess.fashion.Slots
import com.kidart.princess.fashion.layered
import com.kidart.princess.svg.Svg
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

class FashionLayersTest {
    private val dir = File("src/main/assets/fashion")
    private val index = File(dir, "index.properties").inputStream().use { loadProps(it) }
    private val items = index.stringPropertyNames().associateWith { slot ->
        index.getProperty(slot).split(',').map { FashionItem(slot, it, File(dir, "$slot/$it.svg").inputStream().use(Svg::parse)) }
    }

    @Test fun everyItemParsesWithLabelsAndLayers() {
        assertEquals(setOf(Slots.BODY) + Slots.PICKABLE, items.keys)
        items.values.flatten().forEach { i ->
            assertTrue("${i.slot}/${i.id} label", i.vi != i.id || i.id == "aodai")
            assertTrue("${i.slot}/${i.id} shapes", i.doc.shapes.isNotEmpty())
            i.doc.shapes.forEach { s -> assertTrue("${i.id} layer", s.data["layer"]?.toIntOrNull() != null) }
            if (i.slot in Slots.TINTED) assertTrue("${i.id} default color", i.defaultColor != null)
        }
    }

    @Test fun layersSortStablyAndTintResolves() {
        val body = items.getValue(Slots.BODY).first()
        val braid = items.getValue(Slots.HAIR).first { it.id == "braid" }
        val crown = items.getValue(Slots.ACCESSORY).first { it.id == "crown" }
        val parts = layered(listOf(crown, braid, body), mapOf(Slots.HAIR to 0xFF123456.toInt()))
        assertEquals(parts.map { it.layer }.sorted(), parts.map { it.layer })
        // back hair (10) under the face (31), fringe (70) over it, crown (80) on top
        assertEquals(10, parts.first().layer)
        assertEquals(80, parts.last().layer)
        assertTrue(parts.filter { it.shape.cls == "tint" }.all { it.fill == 0xFF123456.toInt() })
    }

    @Test fun outfitRoundTripsThroughMeta() {
        val o = Outfit(mapOf(Slots.HAIR to listOf("curly"), Slots.ACCESSORY to listOf("crown", "wand"), Slots.DRESS to listOf("aodai"),
            Slots.SHOES to listOf("boots"), Slots.BACKGROUND to listOf("tet")), mapOf(Slots.HAIR to 0xFF9B6BE0.toInt()))
        val meta = o.toMeta()
        assertEquals("crown,wand", meta["slot.accessory"])
        assertEquals(o, Outfit.fromMeta { meta[it] })
        assertEquals(listOf("braid"), Outfit.fromMeta { null }.picks[Slots.HAIR])
    }

    @Test fun eightDigitHexIsAlpha() {
        assertEquals(0xDDD9C8FF.toInt(), Svg.color("#D9C8FFDD"))
        assertEquals(0xFFFF0000.toInt(), Svg.color("#f00"))
    }
}
