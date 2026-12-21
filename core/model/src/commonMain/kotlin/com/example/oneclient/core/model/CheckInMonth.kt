package com.example.oneclient.core.model

/** 使用公历计算月份，周一为第一列；不依赖平台日期 API。 */
data class CheckInMonth(val year: Int, val month: Int) {
    init {
        require(year in minYear..maxYear && month in 1..monthsPerYear)
    }

    val daysInMonth: Int
        get() = when (month) {
            2 -> if (year % 400 == 0 || (year % 4 == 0 && year % 100 != 0)) 29 else 28
            4, 6, 9, 11 -> 30
            else -> 31
        }

    val firstWeekday: Int
        get() {
            val previousYear = year - 1
            val previousDays = previousYear * 365 + previousYear / 4 - previousYear / 100 + previousYear / 400
            // 公历 0001-01-01 是周一，使用从零开始的星期下标。
            return (previousDays + (1 until month).sumOf { CheckInMonth(year, it).daysInMonth }) % daysPerWeek
        }

    val previous: CheckInMonth?
        get() = when {
            month > 1 -> copy(month = month - 1)
            year > minYear -> CheckInMonth(year - 1, monthsPerYear)
            else -> null
        }

    val next: CheckInMonth?
        get() = when {
            month < monthsPerYear -> copy(month = month + 1)
            year < maxYear -> CheckInMonth(year + 1, 1)
            else -> null
        }

    fun dateForDay(day: Int): String {
        require(day in 1..daysInMonth)
        return "${year.toString().padStart(4, '0')}-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"
    }

    companion object {
        const val daysPerWeek = 7
        const val calendarRows = 6
        private const val monthsPerYear = 12
        private const val minYear = 1
        private const val maxYear = 9999

        fun fromDate(date: String): CheckInMonth {
            val parts = date.split('-')
            return CheckInMonth(parts[0].toInt(), parts[1].toInt())
        }
    }
}
