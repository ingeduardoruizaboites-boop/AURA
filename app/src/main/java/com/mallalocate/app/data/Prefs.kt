package com.mallalocate.app.data

import android.content.Context

object Prefs {
    private const val PREFS_NAME = "malla_locate_prefs"
    private const val KEY_ROLE = "user_role"

    fun saveRole(context: Context, role: String) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putString(KEY_ROLE, role).apply()
    }

    fun getRole(context: Context): String? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_ROLE, null)
    }

    fun clearRole(context: Context) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_ROLE).apply()
    }
}
