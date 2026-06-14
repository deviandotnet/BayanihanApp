package com.example.bayanihanapp.data.local

import android.content.SharedPreferences
import com.example.bayanihanapp.domain.model.UserRole

class SessionManager(private val prefs: SharedPreferences) {

    companion object {
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_IS_GUEST = "is_guest"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_ACCOUNT_ID = "account_id"
        private const val KEY_ROLE_USER_ACCOUNT_ID = "role_user_account_id"
    }

    // In-memory state for non-remembered sessions
    private var tempEmail: String? = null
    private var tempIsLoggedIn: Boolean = false
    private var tempRoleId: Int? = null
    private var tempAccountId: String? = null
    private var tempRoleUserAccountId: String? = null

    /**
     * Saves a user session. If rememberMe is false, it clears persistent
     * state and holds the session in memory.
     */
    fun saveSession(email: String, rememberMe: Boolean, roleId: Int?, accountId: String?, roleUserAccountId: String?) {
        if (rememberMe) {
            val editor = prefs.edit()
                .putBoolean(KEY_IS_LOGGED_IN, true)
                .putBoolean(KEY_IS_GUEST, false)
                .putString(KEY_USER_EMAIL, email)
                
            if (roleId != null) {
                editor.putInt(KEY_USER_ROLE, roleId)
            }
            if (accountId != null) {
                editor.putString(KEY_ACCOUNT_ID, accountId)
            }
            if (roleUserAccountId != null) {
                editor.putString(KEY_ROLE_USER_ACCOUNT_ID, roleUserAccountId)
            }
            editor.apply()
            
            tempIsLoggedIn = false
            tempEmail = null
            tempRoleId = null
            tempAccountId = null
            tempRoleUserAccountId = null
        } else {
            // Clear any previous persistent state (e.g., guest mode)
            prefs.edit()
                .putBoolean(KEY_IS_LOGGED_IN, false)
                .putBoolean(KEY_IS_GUEST, false)
                .putString(KEY_USER_EMAIL, null)
                .remove(KEY_USER_ROLE)
                .remove(KEY_ACCOUNT_ID)
                .remove(KEY_ROLE_USER_ACCOUNT_ID)
                .apply()
            
            tempIsLoggedIn = true
            tempEmail = email
            tempRoleId = roleId
            tempAccountId = accountId
            tempRoleUserAccountId = roleUserAccountId
        }
    }

    /**
     * Saves a guest session.
     */
    fun saveGuestSession() {
        prefs.edit()
            .putBoolean(KEY_IS_LOGGED_IN, false)
            .putBoolean(KEY_IS_GUEST, true)
            .putString(KEY_USER_EMAIL, null)
            .putInt(KEY_USER_ROLE, UserRole.GUEST.id)
            .remove(KEY_ACCOUNT_ID)
            .remove(KEY_ROLE_USER_ACCOUNT_ID)
            .apply()
            
        tempIsLoggedIn = false
        tempEmail = null
        tempRoleId = null
        tempAccountId = null
        tempRoleUserAccountId = null
    }

    /**
     * Clears all session data upon logout.
     */
    fun clearSession() {
        prefs.edit().clear().apply()
        tempIsLoggedIn = false
        tempEmail = null
        tempRoleId = null
        tempAccountId = null
        tempRoleUserAccountId = null
    }

    fun isLoggedIn(): Boolean = tempIsLoggedIn || prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    fun isGuest(): Boolean = !tempIsLoggedIn && prefs.getBoolean(KEY_IS_GUEST, false)

    fun getUserEmail(): String? = tempEmail ?: prefs.getString(KEY_USER_EMAIL, null)

    fun getAccountId(): String? = tempAccountId ?: prefs.getString(KEY_ACCOUNT_ID, null)
    
    fun getRoleUserAccountId(): String? = tempRoleUserAccountId ?: prefs.getString(KEY_ROLE_USER_ACCOUNT_ID, null)

    fun getUserRole(): UserRole? {
        val roleId = if (tempIsLoggedIn) {
            tempRoleId
        } else if (prefs.contains(KEY_USER_ROLE)) {
            prefs.getInt(KEY_USER_ROLE, -1)
        } else {
            null
        }
        
        return if (roleId != null && roleId != -1) {
            UserRole.entries.find { it.id == roleId }
        } else {
            null
        }
    }
}
