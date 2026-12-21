package me.magnum.melonds.ui.emulator.input

/**
 * Touch-only games that start with the gamepad stylus on: Link walks where the left stick
 * points from the first frame, without the R3 toggle (players don't know it exists).
 */
object StylusGames {
    // first three letters of the NDS game code, any region
    private val TOUCH_ONLY_PREFIXES = setOf(
        "AZE", // The Legend of Zelda: Phantom Hourglass
        "BKI", // The Legend of Zelda: Spirit Tracks
    )

    // ROMs patched for button controls carry this tag in their file name: the stylus would steal X and the left stick
    private const val BUTTON_PATCH_TAG = "(MANETTE)"

    // touch-only games play on the bottom screen: it gets the big slot, button-patched ROMs included
    fun bottomScreenIsMain(gameCode: String?): Boolean =
        gameCode != null && gameCode.length >= 3 && gameCode.substring(0, 3).uppercase() in TOUCH_ONLY_PREFIXES

    fun startsInStylusMode(gameCode: String?, fileName: String? = null): Boolean {
        if (fileName != null && fileName.contains(BUTTON_PATCH_TAG, ignoreCase = true)) {
            return false
        }
        return bottomScreenIsMain(gameCode)
    }
}
