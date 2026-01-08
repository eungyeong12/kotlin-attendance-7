package attendance.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

enum class AttendanceState(val state: String) {
    ATTENDANCE("출석"),
    TARDINESS("지각"),
    ABSENCE("결석");

    companion object {
        private val MONDAY_START_TIME = LocalTime.of(13, 0)
        private val OTHER_DAY_START_TIME = LocalTime.of(10, 0)

        fun from(date: LocalDate, time: LocalTime): AttendanceState {
            when (date.dayOfWeek) {
                DayOfWeek.MONDAY -> {
                    if (time.isAfter(MONDAY_START_TIME.plusMinutes(30))) return ABSENCE
                    if (time.isAfter(MONDAY_START_TIME.plusMinutes(5))) return TARDINESS
                    return ATTENDANCE
                }
                else -> {
                    if (time.isAfter(OTHER_DAY_START_TIME.plusMinutes(30))) return ABSENCE
                    if (time.isAfter(OTHER_DAY_START_TIME.plusMinutes(5))) return TARDINESS
                    return ATTENDANCE
                }
            }
        }
    }
}