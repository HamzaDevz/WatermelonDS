package me.magnum.melonds.ui.emulator.input

import me.magnum.melonds.domain.model.Input
import me.magnum.melonds.domain.model.Point
import kotlin.math.absoluteValue
import kotlin.math.sign

class StylusController(
    private val inputListener: IInputListener,
    private val releaseTouch: () -> Unit,
) {
    companion object {
        const val SCREEN_WIDTH = 256
        const val SCREEN_HEIGHT = 192
        const val DEFAULT_SPEED_PX_PER_SECOND = 300f
        const val DEFAULT_DEADZONE = 0.2f
    }

    var enabled: Boolean = false
        private set
    var tapActive: Boolean = false
        private set

    private var cursorX: Float = (SCREEN_WIDTH / 2).toFloat()
    private var cursorY: Float = (SCREEN_HEIGHT / 2).toFloat()
    private var stickX: Float = 0f
    private var stickY: Float = 0f

    val cursor: Point
        get() = Point(cursorX.toInt(), cursorY.toInt())

    var speedPxPerSecond: Float = DEFAULT_SPEED_PX_PER_SECOND
    var stickDeadzone: Float = DEFAULT_DEADZONE
    var onCursorMoved: ((Point) -> Unit)? = null
    var onEnabledChanged: ((Boolean) -> Unit)? = null

    fun toggle(): Boolean {
        enabled = !enabled
        if (!enabled) {
            tapReleased()
        }
        resetStick()
        onEnabledChanged?.invoke(enabled)
        return enabled
    }

    fun setStick(x: Float, y: Float) {
        stickX = x.coerceIn(-1f, 1f)
        stickY = y.coerceIn(-1f, 1f)
    }

    fun resetStick() {
        stickX = 0f
        stickY = 0f
    }

    fun tick(deltaMillis: Float) {
        if (!enabled || deltaMillis <= 0f) {
            return
        }
        val distance = speedPxPerSecond * deltaMillis / 1000f
        cursorX = (cursorX + applyDeadzone(stickX) * distance).coerceIn(0f, (SCREEN_WIDTH - 1).toFloat())
        cursorY = (cursorY + applyDeadzone(stickY) * distance).coerceIn(0f, (SCREEN_HEIGHT - 1).toFloat())
        onCursorMoved?.invoke(cursor)
        if (tapActive) {
            inputListener.onTouch(cursor)
        }
    }

    private fun applyDeadzone(value: Float): Float {
        val magnitude = value.absoluteValue
        if (magnitude <= stickDeadzone) {
            return 0f
        }
        return (magnitude - stickDeadzone) / (1f - stickDeadzone) * value.sign
    }

    fun tapPressed() {
        if (!enabled || tapActive) {
            return
        }
        tapActive = true
        inputListener.onKeyPress(Input.TOUCHSCREEN)
        inputListener.onTouch(cursor)
    }

    fun tapReleased() {
        if (!tapActive) {
            return
        }
        tapActive = false
        inputListener.onKeyReleased(Input.TOUCHSCREEN)
        releaseTouch()
    }

    fun releaseAll() {
        tapReleased()
        resetStick()
    }

    fun resetCursor() {
        cursorX = (SCREEN_WIDTH / 2).toFloat()
        cursorY = (SCREEN_HEIGHT / 2).toFloat()
        onCursorMoved?.invoke(cursor)
    }
}
