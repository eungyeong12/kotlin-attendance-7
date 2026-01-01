package attendance.util

import java.time.DayOfWeek
import java.time.LocalDate

object Util {

    fun formatDateTime(date: LocalDate): String {
        return "${date.month}월 ${date.dayOfMonth}일 ${getDayOfWeek(date.dayOfWeek)}"
    }

    fun getDayOfWeek(dayOfWeek: DayOfWeek): String {
        return when (dayOfWeek) {
            DayOfWeek.MONDAY-> "월요일"
            DayOfWeek.TUESDAY -> "화요일"
            DayOfWeek.WEDNESDAY -> "수요일"
            DayOfWeek.THURSDAY -> "목요일"
            DayOfWeek.FRIDAY -> "금요일"
            DayOfWeek.SATURDAY -> "토요일"
            DayOfWeek.SUNDAY -> "일요일"
        }
    }
}