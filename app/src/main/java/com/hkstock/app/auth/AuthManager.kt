package com.hkstock.app.auth

import android.content.Context
import android.content.SharedPreferences
import com.hkstock.app.data.model.User

class AuthManager(context: Context) {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("hkstock_auth", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_USER_ID = "user_id"
        private const val KEY_EMAIL = "email"
        private const val KEY_DISPLAY_NAME = "display_name"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_LAST_LOGIN = "last_login"
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    fun getCurrentUserId(): Long = prefs.getLong(KEY_USER_ID, -1)

    fun getCurrentUserEmail(): String? = prefs.getString(KEY_EMAIL, null)

    fun getCurrentUserName(): String? = prefs.getString(KEY_DISPLAY_NAME, null)

    fun saveUserSession(user: User) {
        prefs.edit()
            .putLong(KEY_USER_ID, user.id)
            .putString(KEY_EMAIL, user.email)
            .putString(KEY_DISPLAY_NAME, user.displayName)
            .putBoolean(KEY_IS_LOGGED_IN, true)
            .putLong(KEY_LAST_LOGIN, System.currentTimeMillis())
            .apply()
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    fun getSessionAge(): Long {
        val lastLogin = prefs.getLong(KEY_LAST_LOGIN, 0)
        return System.currentTimeMillis() - lastLogin
    }
}
