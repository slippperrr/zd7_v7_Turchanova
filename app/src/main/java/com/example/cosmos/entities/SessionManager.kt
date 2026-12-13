package com.example.cosmos.entities

import android.content.Context
import java.security.MessageDigest

object SessionManager {
    private const val PREF = "college_session"
    private const val KEY_LOGIN = "login"
    private const val KEY_ROLE = "role"
    private const val KEY_PROFILE_ID = "profile_id"
    private const val KEY_AUTHENTICATED = "authenticated_v2"
    private const val ACCOUNT_PREFIX = "account_"

    private fun prefs(context: Context) =
        context.getSharedPreferences(PREF, Context.MODE_PRIVATE)

    private fun hash(value: String): String =
        MessageDigest.getInstance("SHA-256")
            .digest(value.toByteArray())
            .joinToString("") { "%02x".format(it) }

    fun registerAccount(
        context: Context, login: String, password: String, role: String, profileId: Long?
    ): String? {
        val p = prefs(context)
        val normalized = login.trim().lowercase()
        if (normalized.length < 3) return "Логин должен содержать минимум 3 символа"
        if (normalized == "admin") return "Логин admin зарезервирован для приёмной комиссии"
        if (password.length < 6) return "Пароль должен содержать минимум 6 символов"
        if (p.contains(ACCOUNT_PREFIX + normalized)) return "Этот логин уже занят"
        val id = profileId ?: -1L
        p.edit().putString(ACCOUNT_PREFIX + normalized, "$role|$id|${hash(password)}").apply()
        return null
    }

    fun hasAccount(context: Context, login: String): Boolean =
        prefs(context).contains(ACCOUNT_PREFIX + login.trim().lowercase())

    fun authenticate(
        context: Context, login: String, password: String, role: String, profileId: Long?
    ): Boolean {
        val p = prefs(context)
        val normalized = login.trim().lowercase()
        val record = p.getString(ACCOUNT_PREFIX + normalized, null)
        if (record != null) {
            val parts = record.split("|")
            val expectedId = profileId
            return parts.size == 3 && parts[0] == role &&
                (expectedId == null || parts[1].toLongOrNull() == expectedId) && parts[2] == hash(password)
        }
        // Первый вход комиссии: после входа можно создать собственную учётную запись.
        return role == "Приёмная комиссия" &&
            normalized == "admin" && password == "cosmos123"
    }

    fun accountProfileId(context: Context, login: String): Long? {
        val record = prefs(context).getString(ACCOUNT_PREFIX + login.trim().lowercase(), null) ?: return null
        return record.split("|").getOrNull(1)?.toLongOrNull()?.takeIf { it > 0 }
    }

    fun saveSession(context: Context, login: String, role: String, profileId: Long? = null) {
        prefs(context).edit()
            .putString(KEY_LOGIN, login)
            .putString(KEY_ROLE, role)
            .putLong(KEY_PROFILE_ID, profileId ?: -1L)
            .putBoolean(KEY_AUTHENTICATED, true)
            .apply()
    }

    fun getRole(context: Context): String? =
        if (prefs(context).getBoolean(KEY_AUTHENTICATED, false)) prefs(context).getString(KEY_ROLE, null) else null

    fun getProfileId(context: Context): Long? {
        val id = prefs(context).getLong(KEY_PROFILE_ID, -1L)
        return if (id > 0) id else null
    }

    fun clear(context: Context) {
        prefs(context).edit()
            .remove(KEY_LOGIN).remove(KEY_ROLE).remove(KEY_PROFILE_ID).remove(KEY_AUTHENTICATED).apply()
    }
}
