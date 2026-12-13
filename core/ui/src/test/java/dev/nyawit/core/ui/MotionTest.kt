package dev.nyawit.core.ui

import dev.nyawit.core.ui.designsystem.Motion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MotionTest {

    @Test
    fun `focus spring is underdamped for a lively settle`() {
        assertTrue(Motion.focusSpring.dampingRatio < 1f)
        assertTrue(Motion.focusSpring.stiffness > 0f)
    }

    @Test
    fun `press spring is critically damped without bounce`() {
        assertEquals(1f, Motion.pressSpring.dampingRatio, 0.001f)
        assertTrue(Motion.pressSpring.stiffness > Motion.focusSpring.stiffness)
    }

    @Test
    fun `pressed scale squashes slightly`() {
        assertTrue(Motion.pressedScale in 0.9f..1f)
    }
}
