package me.magnum.melonds.ui.emulator.input

import android.view.KeyEvent
import me.magnum.melonds.domain.model.ControllerConfiguration
import me.magnum.melonds.domain.model.Input
import me.magnum.melonds.domain.model.InputConfig

enum class StylusKey {
    TOGGLE,
    TAP,
}

class StylusBinding(
    private val controllerConfiguration: ControllerConfiguration,
    private val stylusAvailable: Boolean,
) {
    // A cleared stylus binding falls back to its default key (R3/X): "none" in the mapping screen
    // cannot mean "no stylus", the stylus itself is only toggled off by toggling it off.
    // An explicit stylus binding also wins over another input's combo using the same key: the
    // stylus intercept runs before chord processing, so such a combo stops working.
    companion object {
        const val DEFAULT_TOGGLE_KEY_CODE = KeyEvent.KEYCODE_BUTTON_THUMBR
        const val DEFAULT_TAP_KEY_CODE = KeyEvent.KEYCODE_BUTTON_X
        val DEFAULT_TAP_ALLOWED_TAKERS = setOf(Input.X, Input.Y)
    }

    private val toggleConfig = controllerConfiguration.inputMapper.firstOrNull { it.input == Input.TOGGLE_STYLUS }
    private val tapConfig = controllerConfiguration.inputMapper.firstOrNull { it.input == Input.STYLUS_TAP }

    val effectiveToggleKeyCodes: Set<Int> = if (stylusAvailable) {
        plainKeyCodes(toggleConfig) + defaultKeyCodes(toggleConfig, DEFAULT_TOGGLE_KEY_CODE, emptySet())
    } else {
        emptySet()
    }

    val effectiveTapKeyCodes: Set<Int> = if (stylusAvailable) {
        plainKeyCodes(tapConfig) + defaultKeyCodes(tapConfig, DEFAULT_TAP_KEY_CODE, DEFAULT_TAP_ALLOWED_TAKERS)
    } else {
        emptySet()
    }

    fun stylusKeyAction(keyCode: Int): StylusKey? {
        if (keyCode in effectiveToggleKeyCodes) {
            return StylusKey.TOGGLE
        }
        if (keyCode in effectiveTapKeyCodes) {
            return StylusKey.TAP
        }
        return null
    }

    private fun plainKeyCodes(config: InputConfig?): Set<Int> {
        if (config == null) {
            return emptySet()
        }
        return listOf(config.assignment, config.altAssignment)
            .filterIsInstance<InputConfig.Assignment.Key>()
            .filter { it.modifierKeyCode == null }
            .map { it.keyCode }
            .toSet()
    }

    private fun defaultKeyCodes(config: InputConfig?, keyCode: Int, allowedTakers: Set<Input>): Set<Int> {
        val isConfigured = config != null &&
                listOf(config.assignment, config.altAssignment).any { it != InputConfig.Assignment.None }
        if (isConfigured) {
            return emptySet()
        }
        val taker = controllerConfiguration.keyToInput(keyCode)
        if (taker != null && taker !in allowedTakers) {
            return emptySet()
        }
        val inSomeoneElsesChord = controllerConfiguration.inputMapper.any { other ->
            other.input != Input.TOGGLE_STYLUS && other.input != Input.STYLUS_TAP &&
                    listOf(other.assignment, other.altAssignment)
                        .filterIsInstance<InputConfig.Assignment.Key>()
                        .filter { it.modifierKeyCode != null }
                        .any { keyCode in it.keyCodes }
        }
        if (inSomeoneElsesChord) {
            return emptySet()
        }
        return setOf(keyCode)
    }
}
