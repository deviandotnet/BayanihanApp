package com.example.bayanihanapp.data.local

import android.content.SharedPreferences

class SessionManager(private val prefs: SharedPreferences) {

    companion object {
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_IS_GUEST = "is_guest"
    }

    /**
     * Saves a normal user session (Remember Me).
     */
    fun saveSession(email: String) {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putBoolean(KEY_IS_GUEST, false)
            .putString(KEY_USER_EMAIL, email)
            .apply()
    }

    /**
     * Saves a guest session.
     */
    fun saveGuestSession() {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, false)
            .putBoolean(KEY_IS_GUEST, true)
            .putString(KEY_USER_EMAIL, null)
            .apply()
    }

    /**
     * Clears all session data upon logout.
     */
    fun clearSession() {
        prefs.edit().clear().apply()
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    fun isGuest(): Boolean = prefs.getBoolean(KEY_IS_GUEST, false)

    fun getUserEmail(): String? = prefs.getString(KEY_USER_EMAIL, null)
}
