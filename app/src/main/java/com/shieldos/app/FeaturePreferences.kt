package com.shieldos.app

import android.content.Context

/** User-controlled options for the optional protection features. */
object FeaturePreferences {

    private const val PREFS = "shieldos_feature_settings"
    private const val CONTACT_SCORING = "contact_scoring_enabled"
    private const val WEEKLY_TIPS = "weekly_tips_enabled"
    private const val FULL_SCREEN_CALL_WARNING = "full_screen_call_warning_enabled"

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
}
