package com.kidart.princess

import com.kidart.princess.coloring.ColoringEngine
import com.kidart.princess.coloring.Paints
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ColoringEngineTest {
    // 6x4 map: region 1 on the left, outline column, region 2 on the right
    private val map = byteArrayOf(
        1, 1, 0, 2, 2, 2,
        1, 1, 0, 2, 2, 2,
        1, 1, 0, 2, 2, 2,
        1, 1, 0, 0, 0, 0,
    )

    @Test fun fillStaysInsideRegion() {
        val e = ColoringEngine(6, 4, map)
        assertEquals(2, e.regionCount)
        assertTrue(e.begin(2, "#FF0000"))
        e.paint(2, 4, 1, Float.MAX_VALUE)
        val red = Paints.parse("#FF0000")
        assertEquals(9, e.pixels.count { it == red })
        assertEquals(0, e.pixels[0])      // region 1 untouched
        assertEquals(0, e.pixels[2])      // outline untouched
        assertEquals(0, e.pixels[3 * 6 + 4])
    }

    @Test fun rippleThenUndoRestoresPrevious() {
        val e = ColoringEngine(6, 4, map)
        e.begin(1, "#00FF00"); e.paint(1, 0, 0, Float.MAX_VALUE)
        e.begin(1, "#0000FF"); e.paint(1, 0, 0, 1f)       // partial ripple step
        assertEquals(Paints.parse("#0000FF"), e.pixels[0])
        assertEquals(Paints.parse("#00FF00"), e.pixels[3 * 6 + 1])
        e.paint(1, 0, 0, Float.MAX_VALUE)
        assertEquals(1, e.undo())
        assertEquals("#00FF00", e.fills[1])
        assertTrue(e.pixels.filterIndexed { i, _ -> map[i].toInt() == 1 }.all { it == Paints.parse("#00FF00") })
        assertEquals(1, e.undo())
        assertEquals(0, e.pixels[0])
        assertFalse(e.canUndo)
    }

    @Test fun samePaintTwiceIsNoOp_andSaveRestoreRoundTrips() {
        val e = ColoringEngine(6, 4, map)
        e.begin(2, Paints.RAINBOW); e.paint(2, 3, 0, Float.MAX_VALUE)
        assertFalse(e.begin(2, Paints.RAINBOW))
        val saved = e.saved()
        val f = ColoringEngine(6, 4, map).apply { restore(saved) }
        assertTrue(e.pixels contentEquals f.pixels)
        assertEquals(mapOf(2 to Paints.RAINBOW), f.saved())
    }

    @Test fun tapOnOutlineFindsNeighbour() {
        val e = ColoringEngine(6, 4, map)
        assertEquals(0, e.labelAt(2, 1))
        assertTrue(e.labelNear(2, 1, 2) != 0)
    }
}
