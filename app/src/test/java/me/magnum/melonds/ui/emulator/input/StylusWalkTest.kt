package me.magnum.melonds.ui.emulator.input

import me.magnum.melonds.domain.model.Input
import me.magnum.melonds.domain.model.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.sqrt

class StylusWalkTest {
    private class FakeListener : IInputListener {
        val events = mutableListOf<String>()
        override fun onKeyPress(key: Input) { events.add("press:$key") }
        override fun onKeyReleased(key: Input) { events.add("release:$key") }
        override fun onTouch(point: Point) { events.add("touch:${point.x},${point.y}") }
    }

    private val listener = FakeListener()
    private var releases = 0
    private val controller = StylusController(listener) { releases++ }

    private val centerX = StylusController.SCREEN_WIDTH / 2
    private val centerY = StylusController.SCREEN_HEIGHT / 2
    private val frame = 16f
    private val gap = StylusController.WALK_PEN_UP_MS

    private fun deflectionFor(fraction: Float): Float {
        return fraction * (1f - StylusController.DEFAULT_DEADZONE) + StylusController.DEFAULT_DEADZONE
    }

    private fun touches(): List<Point> = listener.events.filter { it.startsWith("touch:") }.map {
        val (x, y) = it.removePrefix("touch:").split(",").map(String::toInt)
        Point(x, y)
    }

    private fun presses() = listener.events.count { it == "press:${Input.TOUCHSCREEN}" }
    private fun keyReleases() = listener.events.count { it == "release:${Input.TOUCHSCREEN}" }

    private fun assertTouchAt(expectedX: Float, expectedY: Float, point: Point) {
        assertEquals(expectedX, point.x.toFloat(), 1f)
        assertEquals(expectedY, point.y.toFloat(), 1f)
    }

    private fun startWalking(x: Float = 1f, y: Float = 0f) {
        controller.toggle()
        controller.setWalkStick(x, y)
        controller.tick(frame)
    }

    @Test
    fun `the walk stick does nothing while the stylus is disabled`() {
        controller.setWalkStick(1f, 0f)
        repeat(3) { controller.tick(frame) }
        assertTrue(listener.events.isEmpty())
        assertFalse(controller.walkActive)
    }

    @Test
    fun `setting the walk stick alone does not touch the screen before the next frame`() {
        controller.toggle()
        controller.setWalkStick(1f, 0f)
        assertTrue(listener.events.isEmpty())
    }

    @Test
    fun `a walk deflection inside the radial deadzone does not touch the screen`() {
        controller.toggle()
        val axis = StylusController.DEFAULT_DEADZONE * 0.7f
        controller.setWalkStick(axis, -axis)
        repeat(3) { controller.tick(frame) }
        assertTrue(listener.events.isEmpty())
        assertFalse(controller.walkActive)
    }

    @Test
    fun `a full walk deflection presses once at the max radius in the stick direction`() {
        startWalking(1f, 0f)
        assertEquals("press:${Input.TOUCHSCREEN}", listener.events.first())
        assertEquals(1, presses())
        assertTouchAt(centerX + StylusController.WALK_RADIUS_MAX, centerY.toFloat(), touches().single())
        assertTrue(controller.walkActive)
    }

    @Test
    fun `holding the walk stick keeps one continuous touch with no lift`() {
        startWalking(1f, 0f)
        repeat(30) { controller.tick(frame) }
        assertEquals(1, presses())
        assertEquals(0, keyReleases())
        assertEquals(0, releases)
        assertEquals(31, touches().size)
    }

    @Test
    fun `walking up touches above the center`() {
        startWalking(0f, -1f)
        assertTouchAt(centerX.toFloat(), centerY - StylusController.WALK_RADIUS_MAX, touches().single())
    }

    @Test
    fun `a diagonal follows the stick angle on a circle, not a square`() {
        startWalking(1f, 1f)
        val offset = StylusController.WALK_RADIUS_MAX / sqrt(2f)
        assertTouchAt(centerX + offset, centerY + offset, touches().single())
    }

    @Test
    fun `half deflection touches halfway between the min and max radius`() {
        startWalking(deflectionFor(0.5f), 0f)
        val radius = (StylusController.WALK_RADIUS_MIN + StylusController.WALK_RADIUS_MAX) / 2f
        assertTouchAt(centerX + radius, centerY.toFloat(), touches().single())
    }

    @Test
    fun `just past the deadzone touches at the min radius`() {
        startWalking(deflectionFor(0.001f), 0f)
        assertTouchAt(centerX + StylusController.WALK_RADIUS_MIN, centerY.toFloat(), touches().single())
    }

    @Test
    fun `the walk point stays inside the touch screen in every direction`() {
        controller.toggle()
        listOf(1f to 0f, -1f to 0f, 0f to 1f, 0f to -1f, 1f to 1f, -1f to -1f).forEach { (x, y) ->
            controller.setWalkStick(x, y)
            controller.tick(frame)
        }
        assertEquals(6, touches().size)
        touches().forEach {
            assertTrue(it.x in 0 until StylusController.SCREEN_WIDTH)
            assertTrue(it.y in 0 until StylusController.SCREEN_HEIGHT)
        }
    }

    @Test
    fun `turning the walk stick moves the held touch without lifting it`() {
        startWalking(1f, 0f)
        controller.setWalkStick(0f, 1f)
        controller.tick(frame)
        assertEquals(1, presses())
        assertEquals(0, releases)
        assertTouchAt(centerX.toFloat(), centerY + StylusController.WALK_RADIUS_MAX, touches().last())
    }

    @Test
    fun `centering the walk stick lifts the touch once`() {
        startWalking(1f, 0f)
        controller.setWalkStick(0f, 0f)
        controller.tick(frame)
        assertFalse(controller.walkActive)
        assertEquals("release:${Input.TOUCHSCREEN}", listener.events.last())
        assertEquals(1, releases)
        listener.events.clear()
        repeat(3) { controller.tick(frame) }
        assertTrue(listener.events.isEmpty())
        assertEquals(1, releases)
    }

    @Test
    fun `walking again right after a lift waits for the pen up gap`() {
        startWalking(1f, 0f)
        controller.setWalkStick(0f, 0f)
        controller.tick(frame)
        listener.events.clear()
        controller.setWalkStick(1f, 0f)
        controller.tick(gap / 2f)
        assertTrue(listener.events.isEmpty())
        controller.tick(gap / 2f)
        assertEquals("press:${Input.TOUCHSCREEN}", listener.events.first())
    }

    @Test
    fun `pressing the pen while walking lifts the walk then taps at the cursor after the gap`() {
        startWalking(1f, 0f)
        listener.events.clear()
        controller.tapPressed()
        assertEquals(listOf("release:${Input.TOUCHSCREEN}"), listener.events)
        assertEquals(1, releases)
        assertFalse(controller.walkActive)
        assertFalse(controller.tapActive)
        controller.tick(gap)
        assertEquals(
            listOf(
                "release:${Input.TOUCHSCREEN}",
                "press:${Input.TOUCHSCREEN}",
                "touch:$centerX,$centerY",
            ),
            listener.events.take(3),
        )
        assertTrue(controller.tapActive)
    }

    @Test
    fun `the walk stick never touches while the pen is held`() {
        controller.toggle()
        controller.tapPressed()
        controller.setWalkStick(1f, 0f)
        listener.events.clear()
        repeat(5) { controller.tick(frame) }
        assertFalse(controller.walkActive)
        assertEquals(0, presses())
        assertTrue(touches().all { it.x == centerX && it.y == centerY })
    }

    @Test
    fun `releasing the pen with the walk stick held resumes walking after the gap`() {
        controller.toggle()
        controller.tapPressed()
        controller.setWalkStick(1f, 0f)
        controller.tick(frame)
        controller.tapReleased()
        listener.events.clear()
        controller.tick(gap / 2f)
        assertTrue(listener.events.isEmpty())
        controller.tick(gap / 2f)
        assertEquals("press:${Input.TOUCHSCREEN}", listener.events.first())
        assertTouchAt(centerX + StylusController.WALK_RADIUS_MAX, centerY.toFloat(), touches().last())
        assertTrue(controller.walkActive)
    }

    @Test
    fun `a pen tap shorter than the gap while walking is still delivered and held long enough`() {
        startWalking(1f, 0f)
        controller.tapPressed()
        controller.tapReleased()
        listener.events.clear()
        controller.tick(gap)
        assertEquals("press:${Input.TOUCHSCREEN}", listener.events[0])
        assertEquals("touch:$centerX,$centerY", listener.events[1])
        controller.tick(gap / 2f)
        assertEquals(0, keyReleases())
        controller.tick(gap / 2f)
        assertEquals(1, keyReleases())
        assertFalse(controller.tapActive)
        assertEquals(2, releases)
    }

    @Test
    fun `pressing the pen right after the walk stops still waits for the pen up gap`() {
        startWalking(1f, 0f)
        controller.setWalkStick(0f, 0f)
        controller.tick(frame)
        listener.events.clear()
        controller.tapPressed()
        assertTrue(listener.events.isEmpty())
        controller.tick(gap / 2f)
        assertEquals(0, presses())
        controller.tick(gap / 2f)
        assertEquals("press:${Input.TOUCHSCREEN}", listener.events.first())
        assertEquals("touch:$centerX,$centerY", listener.events[1])
    }

    @Test
    fun `disabling the stylus lifts the walk and forgets the walk stick`() {
        startWalking(1f, 0f)
        controller.toggle()
        assertFalse(controller.walkActive)
        assertEquals(1, releases)
        controller.toggle()
        listener.events.clear()
        repeat(3) { controller.tick(gap) }
        assertTrue(listener.events.isEmpty())
    }

    @Test
    fun `releaseAll lifts the walk and forgets the walk stick`() {
        startWalking(1f, 0f)
        controller.releaseAll()
        assertFalse(controller.walkActive)
        assertEquals(1, releases)
        listener.events.clear()
        repeat(3) { controller.tick(gap) }
        assertTrue(listener.events.isEmpty())
    }

    @Test
    fun `walking does not move the stylus cursor`() {
        startWalking(1f, 0f)
        repeat(10) { controller.tick(frame) }
        assertEquals(centerX, controller.cursor.x)
        assertEquals(centerY, controller.cursor.y)
    }

    @Test
    fun `centering the cursor stick does not stop the walk`() {
        startWalking(1f, 0f)
        controller.setStick(0f, 0f)
        controller.tick(frame)
        assertTrue(controller.walkActive)
        assertEquals(0, releases)
    }
}
