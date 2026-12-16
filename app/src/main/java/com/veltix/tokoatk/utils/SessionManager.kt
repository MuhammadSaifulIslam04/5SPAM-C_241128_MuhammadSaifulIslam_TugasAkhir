package com.veltix.tokoatk.utils

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {

    private val pref: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    private val editor: SharedPreferences.Editor = pref.edit()

    companion object {
        private const val PREF_NAME = "TokoATKSession"
        private const val IS_LOGGED_IN = "IsLoggedIn"
        private const val KEY_USER_ID = "UserId"
        private const val KEY_USERNAME = "Username"
        private const val KEY_NAMA = "Nama"
    }

    fun createLoginSession(userId: Int, username: String, nama: String) {
        editor.putBoolean(IS_LOGGED_IN, true)
        editor.putInt(KEY_USER_ID, userId)
        editor.putString(KEY_USERNAME, username)
        editor.putString(KEY_NAMA, nama)
        editor.apply()
    }

    fun isLoggedIn(): Boolean {
        return pref.getBoolean(IS_LOGGED_IN, false)
    }

    fun getUserId(): Int {
        return pref.getInt(KEY_USER_ID, -1)
    }

    fun getUsername(): String {
        return pref.getString(KEY_USERNAME, "") ?: ""
    }

    fun getNama(): String {
        return pref.getString(KEY_NAMA, "") ?: ""
    }

    fun logoutUser() {
        editor.clear()
        editor.apply()
    }
}
