package com.flowtechai.app.ui.theme

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

object ThemePreferences {
    private const val PREFS_NAME = "flowtechai_prefs"
    private const val KEY_IS_DARK_MODE = "is_dark_mode"

    @Volatile
    private var initialized = false

    private val _isDarkModeFlow = MutableStateFlow(true)
    val isDarkModeFlow: StateFlow<Boolean> = _isDarkModeFlow.asStateFlow()

    fun init(context: Context): Boolean {
        if (!initialized) {
            synchronized(this) {
                if (!initialized) {
                    val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                    _isDarkModeFlow.value = prefs.getBoolean(KEY_IS_DARK_MODE, true)
                    initialized = true
                }
            }
        }
        return _isDarkModeFlow.value
    }

    fun isDarkMode(context: Context): Boolean {
        return init(context)
    }

    fun setDarkMode(context: Context, isDark: Boolean) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().putBoolean(KEY_IS_DARK_MODE, isDark).apply()
        initialized = true
        _isDarkModeFlow.value = isDark
    }

    fun toggle(context: Context): Boolean {
        val next = !isDarkMode(context)
        setDarkMode(context, next)
        return next
    }
}
