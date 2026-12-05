package com.kidart.princess

import com.kidart.princess.tracing.coverage
import com.kidart.princess.tracing.starsFor
import org.junit.Assert.assertEquals
import org.junit.Test

class TracingTest {
    @Test fun coverageCountsOnlyMaskCells() {
        val mask = BooleanArray(100 * 100) { it % 100 < 10 }          // first 10 columns are the letter
        assertEquals(0f, coverage(mask) { _, _ -> false })
        assertEquals(0.5f, coverage(mask) { x, _ -> x < 5 })              // half the letter inked
        assertEquals(1f, coverage(mask) { _, _ -> true })                 // ink outside does not matter
        assertEquals(0f, coverage(BooleanArray(10)) { _, _ -> true })    // empty mask is safe
    }

    @Test fun starThresholds() {
        assertEquals(listOf(0, 1, 2, 3), listOf(0.2f, 0.5f, 0.7f, 0.9f).map(::starsFor))
    }
}
