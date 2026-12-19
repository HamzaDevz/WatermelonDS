package me.magnum.melonds.ui.emulator.input

import me.magnum.melonds.domain.model.Input
import me.magnum.melonds.domain.model.Point
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StylusControllerTest {
    private class FakeListener : IInputListener {
        val events = mutableListOf<String>()
        override fun onKeyPress(key: Input) { events.add("press:$key") }
        override fun onKeyReleased(key: Input) { events.add("release:$key") }
        override fun onTouch(point: Point) { events.add("touch:${point.x},${point.y}") }
    }

    private val listener = FakeListener()
    private var releases = 0
    private val controller = StylusController(listener) { releases++ }

    private fun deflectionFor(fraction: Float): Float {
        return fraction * (1f - StylusController.DEFAULT_DEADZONE) + StylusController.DEFAULT_DEADZONE
    }

    @Test
    fun `starts disabled with the cursor at the center of the touch screen`() {
        assertFalse(controller.enabled)
        assertEquals(StylusController.SCREEN_WIDTH / 2, controller.cursor.x)
        assertEquals(StylusController.SCREEN_HEIGHT / 2, controller.cursor.y)
        assertTrue(listener.events.isEmpty())
    }

    @Test
    fun `toggle enables then disables the stylus and notifies`() {
        val seen = mutableListOf<Boolean>()
        controller.onEnabledChanged = { seen.add(it) }
        assertTrue(controller.toggle())
        assertTrue(controller.enabled)
        assertFalse(controller.toggle())
        assertFalse(controller.enabled)
        assertEquals(listOf(true, false), seen)
    }

    @Test
    fun `the held stick advances the cursor on every frame while enabled`() {
        controller.toggle()
        controller.setStick(1f, 0f)
        val startX = controller.cursor.x
        repeat(3) { controller.tick(100f) }
        assertEquals(
            startX + 3 * (StylusController.DEFAULT_SPEED_PX_PER_SECOND * 0.1f),
            controller.cursor.x.toFloat(),
            1f,
        )
    }

    @Test
    fun `the held stick does not move the cursor while disabled`() {
        controller.setStick(1f, 0f)
        repeat(3) { controller.tick(100f) }
        assertEquals(StylusController.SCREEN_WIDTH / 2, controller.cursor.x)
    }

    @Test
    fun `setting the stick alone does not move the cursor`() {
        controller.toggle()
        controller.setStick(1f, 1f)
        assertEquals(StylusController.SCREEN_WIDTH / 2, controller.cursor.x)
        assertEquals(StylusController.SCREEN_HEIGHT / 2, controller.cursor.y)
    }

    @Test
    fun `the stick does not tap while disabled`() {
        controller.tapPressed()
        assertTrue(listener.events.isEmpty())
    }

    @Test
    fun `the full stick deflection moves at the configured pixels per second`() {
        controller.toggle()
        controller.setStick(1f, -1f)
        val startX = controller.cursor.x
        val startY = controller.cursor.y
        controller.tick(200f)
        assertEquals(startX + StylusController.DEFAULT_SPEED_PX_PER_SECOND * 0.2f, controller.cursor.x.toFloat(), 1f)
        assertEquals(startY - StylusController.DEFAULT_SPEED_PX_PER_SECOND * 0.2f, controller.cursor.y.toFloat(), 1f)
    }

    @Test
    fun `half deflection moves at half speed`() {
        controller.toggle()
        controller.setStick(deflectionFor(0.5f), 0f)
        val startX = controller.cursor.x
        controller.tick(200f)
        assertEquals(startX + StylusController.DEFAULT_SPEED_PX_PER_SECOND * 0.2f * 0.5f, controller.cursor.x.toFloat(), 1f)
    }

    @Test
    fun `a deflection inside the deadzone does not move the cursor`() {
        controller.toggle()
        controller.setStick(StylusController.DEFAULT_DEADZONE, -StylusController.DEFAULT_DEADZONE)
        val startX = controller.cursor.x
        val startY = controller.cursor.y
        controller.tick(1000f)
        assertEquals(startX.toFloat(), controller.cursor.x.toFloat(), 0.5f)
        assertEquals(startY.toFloat(), controller.cursor.y.toFloat(), 0.5f)
    }

    @Test
    fun `just past the deadzone moves just`() {
        controller.toggle()
        controller.setStick(StylusController.DEFAULT_DEADZONE + 0.08f, 0f)
        val startX = controller.cursor.x
        controller.tick(1000f)
        assertEquals(startX + StylusController.DEFAULT_SPEED_PX_PER_SECOND * 0.1f, controller.cursor.x.toFloat(), 1f)
    }

    @Test
    fun `the full deflection still moves at full speed with the deadzone remap`() {
        controller.toggle()
        controller.setStick(1f, 1f)
        val startX = controller.cursor.x
        controller.tick(200f)
        assertEquals(startX + StylusController.DEFAULT_SPEED_PX_PER_SECOND * 0.2f, controller.cursor.x.toFloat(), 1f)
    }

    @Test
    fun `the cursor stays inside the touch screen`() {
        controller.toggle()
        controller.setStick(1f, 1f)
        repeat(20) { controller.tick(1000f) }
        assertEquals(StylusController.SCREEN_WIDTH - 1, controller.cursor.x)
        assertEquals(StylusController.SCREEN_HEIGHT - 1, controller.cursor.y)
        controller.setStick(-1f, -1f)
        repeat(20) { controller.tick(1000f) }
        assertEquals(0, controller.cursor.x)
        assertEquals(0, controller.cursor.y)
    }

    @Test
    fun `disabling the stylus releases the held stick`() {
        controller.toggle()
        controller.setStick(1f, 0f)
        controller.toggle()
        controller.toggle()
        val startX = controller.cursor.x
        controller.tick(1000f)
        assertEquals(startX.toFloat(), controller.cursor.x.toFloat(), 0.5f)
    }

    @Test
    fun `the cursor is notified on every advance and on reset`() {
        val seen = mutableListOf<Point>()
        controller.onCursorMoved = { seen.add(it) }
        controller.toggle()
        controller.setStick(1f, 0f)
        controller.tick(100f)
        controller.tick(100f)
        assertEquals(2, seen.size)
        controller.resetCursor()
        assertEquals(3, seen.size)
        assertEquals(StylusController.SCREEN_WIDTH / 2, seen.last().x)
    }

    @Test
    fun `moving the stick alone never touches the screen`() {
        controller.toggle()
        controller.setStick(1f, 0f)
        repeat(3) { controller.tick(100f) }
        assertTrue(listener.events.isEmpty())
    }

    @Test
    fun `tap presses the touchscreen at the cursor and releases it`() {
        controller.toggle()
        controller.tapPressed()
        assertEquals(
            listOf(
                "press:${Input.TOUCHSCREEN}",
                "touch:${controller.cursor.x},${controller.cursor.y}",
            ),
            listener.events,
        )
        assertEquals(0, releases)
        controller.tapReleased()
        assertEquals("release:${Input.TOUCHSCREEN}", listener.events.last())
        assertEquals(1, releases)
    }

    @Test
    fun `a repeated tap press while held does not press the touchscreen twice`() {
        controller.toggle()
        controller.tapPressed()
        controller.tapPressed()
        assertEquals(1, listener.events.count { it.startsWith("press:") })
    }

    @Test
    fun `dragging while held keeps touching at every frame`() {
        controller.toggle()
        controller.tapPressed()
        controller.setStick(1f, 0f)
        listener.events.clear()
        controller.tick(100f)
        val afterFirst = "touch:${controller.cursor.x},${controller.cursor.y}"
        controller.tick(100f)
        val afterSecond = "touch:${controller.cursor.x},${controller.cursor.y}"
        assertEquals(listOf(afterFirst, afterSecond), listener.events)
    }

    @Test
    fun `a held tap keeps touching on frames without any new stick value`() {
        controller.toggle()
        controller.tapPressed()
        controller.setStick(1f, 0f)
        controller.tick(100f)
        listener.events.clear()
        controller.tick(100f)
        assertEquals(1, listener.events.size)
        assertEquals("touch:${controller.cursor.x},${controller.cursor.y}", listener.events.single())
    }

    @Test
    fun `disabling the stylus releases a held tap`() {
        controller.toggle()
        controller.tapPressed()
        controller.toggle()
        assertFalse(controller.enabled)
        assertFalse(controller.tapActive)
        assertEquals(1, releases)
    }

    @Test
    fun `releaseAll releases a held tap and a released tap does nothing`() {
        controller.toggle()
        controller.tapPressed()
        controller.releaseAll()
        assertEquals(1, releases)
        releases = 0
        controller.tapReleased()
        assertEquals(0, releases)
    }
}
