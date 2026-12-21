package com.example.oneclient.core.model

data class CheckInMonthTotal(val month: CheckInMonth, val days: Int)

/** 统计按日期去重，记录列表由 UI 保留全部原始记录。 */
class CheckInStatistics(dates: List<String>, today: String) {
    private val currentDay = requireNotNull(parseDay(today))
    private val checkedDays = dates.mapNotNull(::parseDay).distinctBy { it.ordinal }
    private val ordinals = checkedDays.map { it.ordinal }.toSet()

    val totalDays: Int = checkedDays.size
    val currentMonthDays: Int = checkedDays.count { it.month == currentDay.month }
    val currentWeekday: Int = currentDay.weekday
    val weekChecked: List<Boolean> = List(CheckInMonth.daysPerWeek) { weekday ->
        currentDay.ordinal - currentDay.weekday + weekday in ordinals
    }
    val currentStreak: Int = run {
        // 今天尚未打卡时，保留截至昨天的连续天数。
        var day = if (currentDay.ordinal in ordinals) currentDay.ordinal else currentDay.ordinal - 1
        var count = 0
        while (day in ordinals) {
            count += 1
            day -= 1
        }
        count
    }
    val longestStreak: Int = run {
        var longest = 0
        var count = 0
        var previous: Int? = null
        ordinals.sorted().forEach { day ->
            count = if (previous == day - 1) count + 1 else 1
            longest = maxOf(longest, count)
            previous = day
        }
        longest
    }
    val monthlyTrend: List<CheckInMonthTotal> = generateSequence(currentDay.month) { it.previous }
        .take(trendMonths).toList().asReversed()
        .map { month -> CheckInMonthTotal(month, checkedDays.count { it.month == month }) }

    companion object {
        const val trendMonths = 6

        fun weekdayOf(date: String): Int? = parseDay(date)?.weekday

        private fun parseDay(date: String): Day? = runCatching {
            val month = CheckInMonth.fromDate(date)
            val day = date.substringAfterLast('-').toInt()
            require(month.dateForDay(day) == date)
            val previousYear = month.year - 1
            val previousYears = previousYear * 365 + previousYear / 4 - previousYear / 100 + previousYear / 400
            val previousMonths = (1 until month.month).sumOf { CheckInMonth(month.year, it).daysInMonth }
            Day(month, previousYears + previousMonths + day - 1)
        }.getOrNull()
    }

    private data class Day(val month: CheckInMonth, val ordinal: Int) {
        val weekday: Int get() = ordinal % CheckInMonth.daysPerWeek
    }
}
