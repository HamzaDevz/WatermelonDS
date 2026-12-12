package me.magnum.melonds.impl

import android.content.SharedPreferences
import androidx.core.content.edit

/**
 * odin3: the fork's own defaults, set once over a player's existing preferences too (a new android:defaultValue only
 * reaches a key never written, and the settings screen writes every key it shows). Dynamic internal resolution on: a
 * Vulkan game at 16x (4K) lowers its internal resolution in its heaviest scenes instead of its frame rate (Dragon Quest
 * IX's prologue sky on the Odin 3: 41 fps without, 60 with). v2: a game left with Select+Start (or the menu) saves a state
 * that its next launch loads, as every emulator of the console does.
 */
object Odin3Defaults {
    private const val APPLIED = "odin3_defaults_v1"
    private const val APPLIED_V2 = "odin3_defaults_v2"

    fun apply(preferences: SharedPreferences): SharedPreferences {
        if (!preferences.getBoolean(APPLIED, false)) {
            preferences.edit {
                putBoolean("video_vulkan_drs", true)
                putBoolean(APPLIED, true)
            }
        }
        if (!preferences.getBoolean(APPLIED_V2, false)) {
            preferences.edit {
                putBoolean("auto_save_state_on_exit", true)
                putBoolean("auto_load_state_on_launch", true)
                putBoolean(APPLIED_V2, true)
            }
        }
        return preferences
    }
}
