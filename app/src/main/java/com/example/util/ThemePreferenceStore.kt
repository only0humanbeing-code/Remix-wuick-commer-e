package com.example.util

import android.content.Context

/**
 * Persists user's Dark Mode preference cleanly so MainActivity applies the right
 * theme on frame 0 without white flash.
 */
object ThemePreferenceStore {
    private const val PREFS_NAME = "quickkart_appearance_prefs"
    private const val KEY_DARK_MODE = "dark_mode_enabled"

    fun isDarkModeEnabled(context: Context): Boolean {
        return context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_DARK_MODE, false)
    }

    fun setDarkModeEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_DARK_MODE, enabled)
            .apply()
    }
}
