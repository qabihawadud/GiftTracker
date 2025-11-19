package com.gifttracker.apps.znwuk.data.preferences

import android.content.Context
import android.content.SharedPreferences

class PreferencesManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "gift_tracker_prefs",
        Context.MODE_PRIVATE
    )
    
    companion object {
        private const val KEY_TOKEN = "token"
        private const val KEY_LINK = "link"
        private const val KEY_THEME = "theme"
        private const val KEY_CONTENT_LOADED = "content_loaded_once"
    }
    
    fun saveToken(token: String) {
        prefs.edit().putString(KEY_TOKEN, token).apply()
    }
    
    fun getToken(): String? {
        return prefs.getString(KEY_TOKEN, null)
    }
    
    fun saveLink(link: String) {
        prefs.edit().putString(KEY_LINK, link).apply()
    }
    
    fun getLink(): String? {
        return prefs.getString(KEY_LINK, null)
    }
    
    fun clearTokenAndLink() {
        prefs.edit().remove(KEY_TOKEN).remove(KEY_LINK).apply()
    }
    
    fun saveTheme(theme: String) {
        prefs.edit().putString(KEY_THEME, theme).apply()
    }
    
    fun getTheme(): String {
        return prefs.getString(KEY_THEME, "SYSTEM") ?: "SYSTEM"
    }

    fun hasContentLoadedOnce(): Boolean {
        return prefs.getBoolean(KEY_CONTENT_LOADED, false)
    }
    
    fun setContentLoadedOnce() {
        prefs.edit().putBoolean(KEY_CONTENT_LOADED, true).apply()
    }
}

