package com.flowtechai.app.util

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * ساعت مرکزی تاریخ روز برای همگام‌سازی خودکار تمام صفحه‌ها هنگام عبور از نیمه‌شب
 */
object DateClock {
    private val _todayEpochDay = MutableStateFlow(JalaliCalendar.todayEpochDay())
    val todayEpochDay: StateFlow<Long> = _todayEpochDay.asStateFlow()

    fun refresh() {
        val current = JalaliCalendar.todayEpochDay()
        if (_todayEpochDay.value != current) {
            _todayEpochDay.value = current
        }
    }
}
