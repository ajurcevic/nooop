package com.noop.ui

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The dashed 100 bpm reference rule on the Today heart rate chart.
 *
 * The rule is drawn by the shared [LineChart] through `baselineValue`, so it is placed by the same scale
 * as the curve and hides when 100 bpm is outside the day's plotted range.
 */
class HrReferenceLineTest {

    private val height = 200f
    private val pad = 6.5f

    @Test fun referenceIsOneHundredBpm() {
        assertEquals(100.0, HR_REFERENCE_BPM, 0.0)
    }

    @Test fun aDayThatCrossesOneHundredGetsTheRule() {
        val bpm = listOf(55.0, 72.0, 130.0, 88.0)
        val y = yForValue(HR_REFERENCE_BPM, bpm, height, pad, pad)
        assertNotNull(y)
        // 100 sits 45/75 of the way up a 55..130 range.
        val usable = height - 2 * pad
        assertEquals(pad + (1f - 45f / 75f) * usable, y!!, 0.01f)
    }

    @Test fun aCalmDayBelowOneHundredDrawsNoRule() {
        val bpm = listOf(52.0, 64.0, 91.0, 70.0)
        assertNull(yForValue(HR_REFERENCE_BPM, bpm, height, pad, pad))
    }

    /** Source tripwire: the Today chart must actually hand the reference to the shared chart. */
    @Test fun todayChartPassesTheReference() {
        val userDir = File(System.getProperty("user.dir") ?: ".")
        val root = listOf(userDir, File(userDir, ".."), File(userDir, "../.."))
            .firstOrNull { File(it, "android/app/src/main/java").isDirectory }
            ?: error("could not locate the repo root from ${userDir.absolutePath}")
        val src = File(root, "android/app/src/main/java/com/noop/ui/TodayHeartRate.kt").readText()
        assertTrue(src.contains("baselineValue = HR_REFERENCE_BPM,"))
    }
}
