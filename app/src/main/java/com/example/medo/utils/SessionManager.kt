package com.example.medo.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        const val PREF_NAME    = "medo_session"
        const val KEY_ID       = "pacient_id"
        const val KEY_NUME     = "nume"
        const val KEY_EMAIL    = "email"
        const val KEY_LOGGED_IN = "is_logged_in"
    }

    fun saveSession(id: Int, nume: String, email: String) {
        prefs.edit()
            .putInt(KEY_ID, id)
            .putString(KEY_NUME, nume)
            .putString(KEY_EMAIL, email)
            .putBoolean(KEY_LOGGED_IN, true)
            .apply()
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    fun isLoggedIn(): Boolean  = prefs.getBoolean(KEY_LOGGED_IN, false)
    fun getPacientId(): Int    = prefs.getInt(KEY_ID, -1)
    fun getNume(): String      = prefs.getString(KEY_NUME, "") ?: ""
    fun getEmail(): String     = prefs.getString(KEY_EMAIL, "") ?: ""
}
