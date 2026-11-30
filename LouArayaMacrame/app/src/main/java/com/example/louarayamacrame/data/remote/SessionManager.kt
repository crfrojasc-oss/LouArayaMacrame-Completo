package com.example.louarayamacrame.data.remote

import android.content.Context
import android.content.SharedPreferences
import com.example.louarayamacrame.model.UserProfile
import com.example.louarayamacrame.model.UserRole

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun saveSession(token: String, user: UserProfile) {
        prefs.edit()
            .putString(KEY_TOKEN, token)
            .putString(KEY_USER_ID, user.id)
            .putString(KEY_NAME, user.name)
            .putString(KEY_ALIAS, user.alias)
            .putString(KEY_EMAIL, user.email)
            .putString(KEY_PHONE, user.phone)
            .putString(KEY_ROLE, user.role.name)
            .putString(KEY_AVATAR_ID, user.avatarId)
            .putLong(KEY_AVATAR_COLOR, user.avatarColorHex)
            .apply()
    }

    fun getSavedToken(): String? = prefs.getString(KEY_TOKEN, null)

    fun getSavedUser(): UserProfile? {
        val id = prefs.getString(KEY_USER_ID, null) ?: return null
        val name = prefs.getString(KEY_NAME, "") ?: ""
        val alias = prefs.getString(KEY_ALIAS, "") ?: ""
        val email = prefs.getString(KEY_EMAIL, "") ?: ""
        val phone = prefs.getString(KEY_PHONE, "") ?: ""
        val roleStr = prefs.getString(KEY_ROLE, UserRole.CLIENTE.name) ?: UserRole.CLIENTE.name
        val avatarId = prefs.getString(KEY_AVATAR_ID, "avatar_1") ?: "avatar_1"
        val avatarColor = prefs.getLong(KEY_AVATAR_COLOR, 0xFF7B2CBF)

        val role = try {
            UserRole.valueOf(roleStr)
        } catch (_: Exception) {
            UserRole.CLIENTE
        }

        return UserProfile(
            id = id,
            name = name,
            alias = alias,
            email = email,
            passwordHash = "",
            phone = phone,
            role = role,
            avatarId = avatarId,
            avatarColorHex = avatarColor
        )
    }

    fun clearSession() {
        prefs.edit().clear().apply()
    }

    companion object {
        private const val PREFS_NAME = "louaraya_user_session"
        private const val KEY_TOKEN = "access_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_NAME = "user_name"
        private const val KEY_ALIAS = "user_alias"
        private const val KEY_EMAIL = "user_email"
        private const val KEY_PHONE = "user_phone"
        private const val KEY_ROLE = "user_role"
        private const val KEY_AVATAR_ID = "user_avatar_id"
        private const val KEY_AVATAR_COLOR = "user_avatar_color"
    }
}
