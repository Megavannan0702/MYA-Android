package com.mya.attendance.data.local

import android.content.Context
import android.content.SharedPreferences
import com.mya.attendance.data.model.UserInfo

class SessionStore(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("mya_prefs_v1", Context.MODE_PRIVATE)

    var serverUrl: String
        get() = prefs.getString(KEY_SERVER_URL, "") ?: ""
        set(value) {
            prefs.edit().putString(KEY_SERVER_URL, value.trim().trimEnd('/')).apply()
        }

    var demoMode: Boolean
        get() = prefs.getBoolean(KEY_DEMO_MODE, true)
        set(value) {
            prefs.edit().putBoolean(KEY_DEMO_MODE, value).apply()
        }

    var token: String
        get() = prefs.getString(KEY_TOKEN, "") ?: ""
        set(value) {
            prefs.edit().putString(KEY_TOKEN, value).apply()
        }

    var currentUser: UserInfo?
        get() {
            val u = prefs.getString(KEY_USER_ID, null) ?: return null
            return UserInfo(
                username = u,
                name = prefs.getString(KEY_USER_NAME, u) ?: u,
                role = prefs.getString(KEY_USER_ROLE, "student") ?: "student",
                isRep = prefs.getBoolean(KEY_USER_REP, false)
            )
        }
        set(value) {
            val ed = prefs.edit()
            if (value == null) {
                ed.remove(KEY_USER_ID)
                    .remove(KEY_USER_NAME)
                    .remove(KEY_USER_ROLE)
                    .remove(KEY_USER_REP)
                    .remove(KEY_TOKEN)
            } else {
                ed.putString(KEY_USER_ID, value.username)
                    .putString(KEY_USER_NAME, value.name)
                    .putString(KEY_USER_ROLE, value.role)
                    .putBoolean(KEY_USER_REP, value.isRep)
            }
            ed.apply()
        }

    fun clearSession() {
        currentUser = null
    }

    companion object {
        private const val KEY_SERVER_URL = "server_url"
        private const val KEY_DEMO_MODE = "demo_mode"
        private const val KEY_TOKEN = "auth_token"
        private const val KEY_USER_ID = "user_id"
        private const val KEY_USER_NAME = "user_name"
        private const val KEY_USER_ROLE = "user_role"
        private const val KEY_USER_REP = "user_rep"
    }
}
