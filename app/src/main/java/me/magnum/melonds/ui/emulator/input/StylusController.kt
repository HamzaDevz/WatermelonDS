package me.magnum.melonds.ui.emulator.input

import me.magnum.melonds.domain.model.Input
import me.magnum.melonds.domain.model.Point
import kotlin.math.absoluteValue
import kotlin.math.hypot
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
        const val WALK_RADIUS_MIN = 24f
        const val WALK_RADIUS_MAX = 88f
        const val WALK_PEN_UP_MS = 34f
    }

    private enum class TapState { NONE, PENDING, ACTIVE }

    var enabled: Boolean = false
        private set
    var tapActive: Boolean = false
        private set
    var walkActive: Boolean = false
        private set

    private var cursorX: Float = (SCREEN_WIDTH / 2).toFloat()
    private var cursorY: Float = (SCREEN_HEIGHT / 2).toFloat()
    private var stickX: Float = 0f
    private var stickY: Float = 0f
    private var walkX: Float = 0f
    private var walkY: Float = 0f
    private var tapState: TapState = TapState.NONE
    private var tapEndRequested = false
    private var tapMinHoldRemaining = 0f
    private var elapsedSinceRelease = Float.POSITIVE_INFINITY

    val cursor: Point
        get() = Point(cursorX.toInt(), cursorY.toInt())

    var speedPxPerSecond: Float = DEFAULT_SPEED_PX_PER_SECOND
    var stickDeadzone: Float = DEFAULT_DEADZONE
    var onCursorMoved: ((Point) -> Unit)? = null
    var onEnabledChanged: ((Boolean) -> Unit)? = null

    fun toggle(): Boolean {
        enabled = !enabled
        if (!enabled) {
            cancelTap()
            finishWalk()
        }
        resetStick()
        resetWalkStick()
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

    fun setWalkStick(x: Float, y: Float) {
        walkX = x.coerceIn(-1f, 1f)
        walkY = y.coerceIn(-1f, 1f)
    }

    private fun resetWalkStick() {
        walkX = 0f
        walkY = 0f
    }

    fun tick(deltaMillis: Float) {
        if (!enabled || deltaMillis <= 0f) {
            return
        }
        if (elapsedSinceRelease.isFinite()) {
            elapsedSinceRelease += deltaMillis
        }
        val distance = speedPxPerSecond * deltaMillis / 1000f
        cursorX = (cursorX + applyDeadzone(stickX) * distance).coerceIn(0f, (SCREEN_WIDTH - 1).toFloat())
        cursorY = (cursorY + applyDeadzone(stickY) * distance).coerceIn(0f, (SCREEN_HEIGHT - 1).toFloat())
        onCursorMoved?.invoke(cursor)

        if (tapState == TapState.ACTIVE) {
            inputListener.onTouch(cursor)
            if (tapMinHoldRemaining > 0f) {
                tapMinHoldRemaining -= deltaMillis
                if (tapMinHoldRemaining <= 0f && tapEndRequested) {
                    finishTap()
                }
            }
            return
        }
        if (tapState == TapState.PENDING) {
            if (elapsedSinceRelease >= WALK_PEN_UP_MS) {
                startTap(minHoldMillis = WALK_PEN_UP_MS)
            }
            return
        }

        val magnitude = hypot(walkX, walkY)
        if (magnitude <= stickDeadzone) {
            if (walkActive) {
                finishWalk()
            }
            return
        }
        if (!walkActive) {
            if (elapsedSinceRelease < WALK_PEN_UP_MS) {
                return
            }
            walkActive = true
            inputListener.onKeyPress(Input.TOUCHSCREEN)
        }
        val deflection = ((magnitude - stickDeadzone) / (1f - stickDeadzone)).coerceAtMost(1f)
        val radius = WALK_RADIUS_MIN + (WALK_RADIUS_MAX - WALK_RADIUS_MIN) * deflection
        val touchX = (SCREEN_WIDTH / 2f + walkX / magnitude * radius)
            .toInt().coerceIn(0, SCREEN_WIDTH - 1)
        val touchY = (SCREEN_HEIGHT / 2f + walkY / magnitude * radius)
            .toInt().coerceIn(0, SCREEN_HEIGHT - 1)
        inputListener.onTouch(Point(touchX, touchY))
    }

    private fun applyDeadzone(value: Float): Float {
        val magnitude = value.absoluteValue
        if (magnitude <= stickDeadzone) {
            return 0f
        }
        return (magnitude - stickDeadzone) / (1f - stickDeadzone) * value.sign
    }

    fun tapPressed() {
        if (!enabled || tapState != TapState.NONE) {
            return
        }
        if (walkActive || elapsedSinceRelease < WALK_PEN_UP_MS) {
            tapEndRequested = false
            tapState = TapState.PENDING
            if (walkActive) {
                finishWalk()
            }
            return
        }
        startTap(minHoldMillis = 0f)
    }

    private fun startTap(minHoldMillis: Float) {
        tapState = TapState.ACTIVE
        tapActive = true
        tapMinHoldRemaining = minHoldMillis
        inputListener.onKeyPress(Input.TOUCHSCREEN)
        inputListener.onTouch(cursor)
    }

    fun tapReleased() {
        when (tapState) {
            TapState.NONE -> {}
            TapState.PENDING -> tapEndRequested = true
            TapState.ACTIVE -> {
                if (tapMinHoldRemaining > 0f) {
                    tapEndRequested = true
                } else {
                    finishTap()
                }
            }
        }
    }

    private fun finishTap() {
        if (tapState == TapState.NONE) {
            return
        }
        val wasActive = tapState == TapState.ACTIVE
        tapState = TapState.NONE
        tapActive = false
        tapEndRequested = false
        tapMinHoldRemaining = 0f
        if (wasActive) {
            inputListener.onKeyReleased(Input.TOUCHSCREEN)
            releaseTouch()
            elapsedSinceRelease = 0f
        }
    }

    private fun cancelTap() {
        finishTap()
    }

    private fun finishWalk() {
        if (!walkActive) {
            return
        }
        walkActive = false
        inputListener.onKeyReleased(Input.TOUCHSCREEN)
        releaseTouch()
        elapsedSinceRelease = 0f
    }

    fun releaseAll() {
        cancelTap()
        finishWalk()
        resetStick()
        resetWalkStick()
    }

    fun resetCursor() {
        cursorX = (SCREEN_WIDTH / 2).toFloat()
        cursorY = (SCREEN_HEIGHT / 2).toFloat()
        onCursorMoved?.invoke(cursor)
    }
}
