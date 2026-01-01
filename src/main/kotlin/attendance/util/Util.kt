package attendance.util

import attendance.exception.ErrorMessage
import camp.nextstep.edu.missionutils.DateTimes
import java.time.DayOfWeek
import java.time.LocalDate
import java.io.BufferedReader
import java.io.InputStreamReader

object Util {

    fun formatDateTime(date: LocalDate): String {
        return "${date.monthValue}월 ${date.dayOfMonth}일 ${translateDayOfWeek(date.dayOfWeek)}"
    }

    fun translateDayOfWeek(dayOfWeek: DayOfWeek): String {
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

    fun readFile(fileName: String): String {
        val inputStream = Thread.currentThread().contextClassLoader.getResourceAsStream(fileName)
        requireNotNull(inputStream) { ErrorMessage.UNABLE_TO_READ_FILE.errorMessage }
        return BufferedReader(InputStreamReader(inputStream)).use { reader ->
            reader.readText()
        }
    }
}