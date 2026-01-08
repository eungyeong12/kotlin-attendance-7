package attendance.domain

import java.time.LocalDate
import java.time.LocalTime

data class Attendance(
    val date: LocalDate,
    val time: LocalTime,
    val attendanceState: AttendanceState
)