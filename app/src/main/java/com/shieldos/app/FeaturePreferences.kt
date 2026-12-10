package com.shieldos.app

import android.content.Context

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/**
 * User-controlled options for the optional features.
 */
object FeaturePreferences {
    private const val PREFS = "shieldos_features"
    private const val CONTACT_SCORING = "contact_scoring_enabled"
    private const val WEEKLY_TIPS = "weekly_tips_enabled"
    private const val FULL_SCREEN_CALL_WARNING = "full_screen_call_warning_enabled"
    private const val THEME_MODE = "theme_mode"

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    fun isContactScoringEnabled(context: Context): Boolean =
        prefs(context).getBoolean(CONTACT_SCORING, false)

    fun setContactScoringEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(CONTACT_SCORING, enabled).apply()
    }

    fun areWeeklyTipsEnabled(context: Context): Boolean =
        prefs(context).getBoolean(WEEKLY_TIPS, false)

    fun setWeeklyTipsEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(WEEKLY_TIPS, enabled).apply()
        WeeklyTipScheduler.update(context, enabled)
    }

    fun isFullScreenCallWarningEnabled(context: Context): Boolean =
        prefs(context).getBoolean(FULL_SCREEN_CALL_WARNING, false)

    fun setFullScreenCallWarningEnabled(context: Context, enabled: Boolean) {
        prefs(context).edit().putBoolean(FULL_SCREEN_CALL_WARNING, enabled).apply()
    }

    fun getThemeMode(context: Context): ThemeMode {
        val raw = prefs(context).getString(THEME_MODE, ThemeMode.SYSTEM.name)
        return try {
            if (raw != null) ThemeMode.valueOf(raw) else ThemeMode.SYSTEM
        } catch (_: IllegalArgumentException) {
            ThemeMode.SYSTEM
        }
    }

    fun setThemeMode(context: Context, mode: ThemeMode) {
        prefs(context).edit().putString(THEME_MODE, mode.name).apply()
    }
}
