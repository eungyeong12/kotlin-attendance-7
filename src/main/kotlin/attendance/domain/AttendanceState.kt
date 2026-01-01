package attendance.domain

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.abs

enum class AttendanceState(val value: String) {
    ATTENDANCE("출석"),
    LATE("지각"),
    ABSENT("결석"),
    WARNING("경고"),
    INTERVIEW("면담"),
    EXPELLED("제적"),
    NONE("없음");

    companion object {
        private val mondayStartTime = LocalTime.parse("13:00")
        private val otherDayStartTime = LocalTime.parse("10:00")

        fun fromDateAndTime(date: LocalDate, time: LocalTime): AttendanceState {
            when (date.dayOfWeek) {
                DayOfWeek.MONDAY-> {
                    if (time.isAfter(mondayStartTime.plusMinutes(30))) return ABSENT
                    if (time.isAfter(mondayStartTime.plusMinutes(5))) return LATE
                }
                else -> {
                    if (time.isAfter(otherDayStartTime.plusMinutes(30))) return ABSENT
                    if (time.isAfter(otherDayStartTime.plusMinutes(5))) return LATE
                }
            }
            return ATTENDANCE
        }

        fun fromCrewAttendanceState(counts: Map<AttendanceState, Int>): AttendanceState {
            if (counts[ABSENT] == null) return NONE
            if (counts[ABSENT]!! >= 5) return EXPELLED
            if (counts[ABSENT]!! >= 3) return INTERVIEW
            if (counts[ABSENT]!! >= 2) return WARNING
            return NONE
        }
    }
}