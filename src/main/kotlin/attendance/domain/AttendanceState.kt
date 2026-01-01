package attendance.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

enum class AttendanceState(val value: String) {
    ATTENDANCE("출석"),
    LATE("지각"),
    ABSENT("결석"),
    WARNING("경고"),
    INTERVIEW("면담"),
    EXPELLED("제적"),
    NONE("상태없음");

    companion object {
        private val mondayStartTime = LocalTime.parse("13:00")
        private val otherDayStartTime = LocalTime.parse("10:00")
        private val endTime = LocalTime.parse("18:00")

        fun fromDateAndTime(date: LocalDate, time: LocalTime): AttendanceState {
            when (date.dayOfWeek) {
                DayOfWeek.MONDAY-> {
                    if (time.isAfter(mondayStartTime) && time.isBefore(endTime)) ATTENDANCE
                    if (mondayStartTime.plusMinutes(30).isAfter(time)) ABSENT
                    if (mondayStartTime.plusMinutes(5).isAfter(time)) LATE
                }
                else -> {
                    if (time.isAfter(otherDayStartTime) && time.isBefore(endTime)) ATTENDANCE
                    if (otherDayStartTime.plusMinutes(30).isAfter(time)) ABSENT
                    if (otherDayStartTime.plusMinutes(5).isAfter(time)) LATE
                }
            }
            return NONE
        }
    }
}