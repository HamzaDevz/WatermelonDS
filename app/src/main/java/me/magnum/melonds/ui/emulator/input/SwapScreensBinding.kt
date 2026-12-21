package me.magnum.melonds.ui.emulator.input

import android.view.KeyEvent
import me.magnum.melonds.domain.model.ControllerConfiguration
import me.magnum.melonds.domain.model.Input
import me.magnum.melonds.domain.model.InputConfig

/** Profiles saved before the L3 default still swap the screens with L3, unless they gave L3 or the swap to something else. */
object SwapScreensBinding {
    const val DEFAULT_KEY_CODE = KeyEvent.KEYCODE_BUTTON_THUMBL

    fun fallbackInput(configuration: ControllerConfiguration, keyCode: Int): Input? {
        if (keyCode != DEFAULT_KEY_CODE) return null
        val swapConfig = configuration.inputMapper.firstOrNull { it.input == Input.SWAP_SCREENS }
        val isConfigured = swapConfig != null && listOf(swapConfig.assignment, swapConfig.altAssignment).any { it != InputConfig.Assignment.None }
        if (isConfigured) return null
        if (configuration.keyToInput(keyCode) != null) return null
        return Input.SWAP_SCREENS
    }
}
