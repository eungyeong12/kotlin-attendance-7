package attendance.domain

import attendance.parser.Parser.splitByDelimiter
import attendance.util.Util.translateDayOfWeek
import java.time.LocalDate
import java.time.LocalTime

class Attendance private constructor(
    val nickname: String,
    val date: LocalDate,
    private var _time: LocalTime,
    val dayOfWeek: String,
) {
    val time: LocalTime get() = _time

    fun changeTime(newTime: LocalTime) {
        _time = newTime
    }

    companion object {
        fun from(nickname: String, dateTime: String): Attendance {
            val (day, time) = splitByDelimiter(dateTime, ' ')
            val date = LocalDate.parse(day)
            return Attendance(
                nickname,
                date,
                LocalTime.parse(time),
                translateDayOfWeek(date.dayOfWeek)
            )
        }
    }
}