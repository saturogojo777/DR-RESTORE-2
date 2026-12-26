package com.drrestore.app.data

import android.content.Context

/** Small app-level flags kept in SharedPreferences. */
object AppFlags {

    private const val PREFS = "dr_restore_flags"
    private const val KEY_ONBOARDED = "onboarded"

    /** True after the user has finished or skipped onboarding once. */
    fun onboarded(context: Context): Boolean =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean(KEY_ONBOARDED, false)

    fun markOnboarded(context: Context) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_ONBOARDED, true)
            .apply()
    }
}
