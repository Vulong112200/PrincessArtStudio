package com.kidart.princess

import com.kidart.princess.drawing.DrawHistory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DrawHistoryTest {
    @Test fun capBakesOldestAndUndoRedoWork() {
        val baked = mutableListOf<Int>()
        val h = DrawHistory<Int>(3) { baked += it }
        (1..5).forEach(h::add)
        assertEquals(listOf(1, 2), baked)
        assertEquals(listOf(3, 4, 5), h.items)

        assertTrue(h.undo()); assertTrue(h.undo())
        assertEquals(listOf(3), h.items)
        assertTrue(h.redo())
        assertEquals(listOf(3, 4), h.items)

        h.add(9) // new op clears redo
        assertFalse(h.canRedo)
        assertEquals(listOf(3, 4, 9), h.items)

        assertTrue(h.undo()); assertTrue(h.undo()); assertTrue(h.undo())
        assertFalse(h.undo()) // baked ops cannot be undone
        assertEquals(listOf(1, 2), baked)
    }
}
