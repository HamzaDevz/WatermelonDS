package me.magnum.melonds.ui.emulator.input

import android.view.KeyEvent
import me.magnum.melonds.domain.model.ControllerConfiguration
import me.magnum.melonds.domain.model.Input
import me.magnum.melonds.domain.model.InputConfig
import me.magnum.melonds.impl.input.DefaultControllerConfigurationFactory
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class StylusBindingTest {
    private fun oldProfile(extra: List<InputConfig> = emptyList()) = ControllerConfiguration(extra)

    @Test
    fun `a profile predating the stylus gets the L3 and X defaults`() {
        val binding = StylusBinding(oldProfile(), stylusAvailable = true)
        assertEquals(setOf(KeyEvent.KEYCODE_BUTTON_THUMBR), binding.effectiveToggleKeyCodes)
        assertEquals(setOf(KeyEvent.KEYCODE_BUTTON_X), binding.effectiveTapKeyCodes)
        assertEquals(StylusKey.TOGGLE, binding.stylusKeyAction(KeyEvent.KEYCODE_BUTTON_THUMBR))
        assertEquals(StylusKey.TAP, binding.stylusKeyAction(KeyEvent.KEYCODE_BUTTON_X))
    }

    @Test
    fun `the factory defaults keep L3 free for the toggle and X as the pen`() {
        val configuration = DefaultControllerConfigurationFactory().buildDefaultControllerConfiguration()
        val binding = StylusBinding(configuration, stylusAvailable = true)
        assertEquals(setOf(KeyEvent.KEYCODE_BUTTON_THUMBR), binding.effectiveToggleKeyCodes)
        assertEquals(setOf(KeyEvent.KEYCODE_BUTTON_X), binding.effectiveTapKeyCodes)
    }

    @Test
    fun `a game binding that already took L3 wins over the toggle default`() {
        val binding = StylusBinding(
            oldProfile(listOf(InputConfig(Input.FAST_FORWARD, InputConfig.Assignment.Key(null, KeyEvent.KEYCODE_BUTTON_THUMBR)))),
            stylusAvailable = true,
        )
        assertEquals(emptySet<Int>(), binding.effectiveToggleKeyCodes)
        assertNull(binding.stylusKeyAction(KeyEvent.KEYCODE_BUTTON_THUMBR))
    }

    @Test
    fun `a combo using L3 on another input wins over the toggle default`() {
        val binding = StylusBinding(
            oldProfile(listOf(
                InputConfig(
                    Input.PAUSE,
                    InputConfig.Assignment.Key(null, KeyEvent.KEYCODE_BUTTON_THUMBR, KeyEvent.KEYCODE_BUTTON_SELECT),
                ),
            )),
            stylusAvailable = true,
        )
        assertEquals(emptySet<Int>(), binding.effectiveToggleKeyCodes)
    }

    @Test
    fun `an explicit tap binding replaces the X default and frees X for the game`() {
        val binding = StylusBinding(
            oldProfile(listOf(InputConfig(Input.STYLUS_TAP, InputConfig.Assignment.Key(null, KeyEvent.KEYCODE_BUTTON_Y)))),
            stylusAvailable = true,
        )
        assertEquals(setOf(KeyEvent.KEYCODE_BUTTON_Y), binding.effectiveTapKeyCodes)
        assertNull(binding.stylusKeyAction(KeyEvent.KEYCODE_BUTTON_X))
    }

    @Test
    fun `the X default dies when X is bound to something outside the face button swap`() {
        val binding = StylusBinding(
            oldProfile(listOf(InputConfig(Input.MICROPHONE, InputConfig.Assignment.Key(null, KeyEvent.KEYCODE_BUTTON_X)))),
            stylusAvailable = true,
        )
        assertEquals(emptySet<Int>(), binding.effectiveTapKeyCodes)
    }

    @Test
    fun `an explicit toggle binding replaces the L3 default and frees L3 for the game`() {
        val binding = StylusBinding(
            oldProfile(listOf(InputConfig(Input.TOGGLE_STYLUS, InputConfig.Assignment.Key(null, KeyEvent.KEYCODE_BUTTON_MODE)))),
            stylusAvailable = true,
        )
        assertEquals(setOf(KeyEvent.KEYCODE_BUTTON_MODE), binding.effectiveToggleKeyCodes)
        assertNull(binding.stylusKeyAction(KeyEvent.KEYCODE_BUTTON_THUMBR))
    }

    @Test
    fun `a real legacy profile where face button Y sits on the X key still gets X as the pen`() {
        val binding = StylusBinding(
            oldProfile(listOf(InputConfig(Input.Y, InputConfig.Assignment.Key(null, KeyEvent.KEYCODE_BUTTON_X)))),
            stylusAvailable = true,
        )
        assertEquals(setOf(KeyEvent.KEYCODE_BUTTON_X), binding.effectiveTapKeyCodes)
    }

    @Test
    fun `a cleared stylus binding falls back to its default key`() {
        val binding = StylusBinding(
            oldProfile(listOf(InputConfig(Input.STYLUS_TAP, InputConfig.Assignment.None))),
            stylusAvailable = true,
        )
        assertEquals(setOf(KeyEvent.KEYCODE_BUTTON_X), binding.effectiveTapKeyCodes)
    }

    @Test
    fun `without a stylus controller no key is claimed`() {
        val binding = StylusBinding(oldProfile(), stylusAvailable = false)
        assertEquals(emptySet<Int>(), binding.effectiveToggleKeyCodes)
        assertEquals(emptySet<Int>(), binding.effectiveTapKeyCodes)
    }
}
