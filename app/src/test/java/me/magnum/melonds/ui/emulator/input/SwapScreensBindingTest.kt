package me.magnum.melonds.ui.emulator.input

import android.view.KeyEvent
import me.magnum.melonds.domain.model.ControllerConfiguration
import me.magnum.melonds.domain.model.Input
import me.magnum.melonds.domain.model.InputConfig
import me.magnum.melonds.impl.input.DefaultControllerConfigurationFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SwapScreensBindingTest {
    private fun profile(extra: List<InputConfig> = emptyList()) = ControllerConfiguration(extra)

    @Test
    fun `a profile predating the swap default gets L3 as the swap`() {
        assertEquals(Input.SWAP_SCREENS, SwapScreensBinding.fallbackInput(profile(), KeyEvent.KEYCODE_BUTTON_THUMBL))
    }

    @Test
    fun `only the L3 key falls back to the swap`() {
        assertNull(SwapScreensBinding.fallbackInput(profile(), KeyEvent.KEYCODE_BUTTON_THUMBR))
    }

    @Test
    fun `a game binding that already took L3 wins over the swap default`() {
        val configuration = profile(listOf(InputConfig(Input.FAST_FORWARD, InputConfig.Assignment.Key(null, KeyEvent.KEYCODE_BUTTON_THUMBL))))
        assertNull(SwapScreensBinding.fallbackInput(configuration, KeyEvent.KEYCODE_BUTTON_THUMBL))
    }

    @Test
    fun `an explicit swap binding elsewhere replaces the L3 default`() {
        val configuration = profile(listOf(InputConfig(Input.SWAP_SCREENS, InputConfig.Assignment.Key(null, KeyEvent.KEYCODE_BUTTON_SELECT))))
        assertNull(SwapScreensBinding.fallbackInput(configuration, KeyEvent.KEYCODE_BUTTON_THUMBL))
    }

    @Test
    fun `the factory defaults bind L3 to the swap`() {
        val configuration = DefaultControllerConfigurationFactory().buildDefaultControllerConfiguration()
        assertEquals(Input.SWAP_SCREENS, configuration.keyToInput(KeyEvent.KEYCODE_BUTTON_THUMBL))
    }
}
