package com.example.waldo_kids.auth

import android.content.Context

object UserPreferencesManager {
    private const val PREFS_NAME = "com.example.waldo_kids"
    private const val FIRST_RUN_KEY = "first_run"
    private const val AUTH_PREFS_NAME = "auth"
    private const val JWT_TOKEN_KEY = "jwt_token"

    fun isFirstRun(context: Context): Boolean {
        val sharedPreferences = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val isFirstRun = sharedPreferences.getBoolean(FIRST_RUN_KEY, true)
        if (isFirstRun) {
            sharedPreferences.edit().putBoolean(FIRST_RUN_KEY, false).apply()
        }
        return isFirstRun
    }

    fun saveToken(context: Context, token: String) {
        val sharedPreferences = context.getSharedPreferences(AUTH_PREFS_NAME, Context.MODE_PRIVATE)
        with(sharedPreferences.edit()) {
            putString(JWT_TOKEN_KEY, token)
            apply()
        }
    }
}
