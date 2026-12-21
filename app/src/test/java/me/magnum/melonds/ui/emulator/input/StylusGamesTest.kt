package me.magnum.melonds.ui.emulator.input

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StylusGamesTest {
    @Test
    fun zeldaGamesStartInStylusModeInEveryRegion() {
        listOf("AZEP", "AZEE", "AZEJ", "BKIP", "BKIE", "BKIJ").forEach {
            assertTrue(it, StylusGames.startsInStylusMode(it))
        }
    }

    @Test
    fun otherGamesKeepTheirButtons() {
        listOf("ADME", "AMCP", "", "AZ").forEach {
            assertFalse(it, StylusGames.startsInStylusMode(it))
        }
        assertFalse(StylusGames.startsInStylusMode(null))
    }

    @Test
    fun bottomScreenIsMainForTouchZeldasOnly() {
        listOf("AZEP", "AZEE", "BKIE", "bkij").forEach {
            assertTrue(it, StylusGames.bottomScreenIsMain(it))
        }
        listOf("ADME", "", "AZ").forEach {
            assertFalse(it, StylusGames.bottomScreenIsMain(it))
        }
        assertFalse(StylusGames.bottomScreenIsMain(null))
    }

    @Test
    fun buttonPatchedRomsKeepTheirButtons() {
        assertFalse(StylusGames.startsInStylusMode("AZEE", "THE LEGEND OF ZELDA - PHANTOM HOURGLASS (MANETTE).nds"))
        assertFalse(StylusGames.startsInStylusMode("BKIE", "the legend of zelda - spirit tracks (manette).nds"))
        assertTrue(StylusGames.startsInStylusMode("AZEE", "THE LEGEND OF ZELDA - PHANTOM HOURGLASS.nds"))
    }
}
