package attendance.controller

import attendance.domain.Attendance
import attendance.domain.AttendanceState
import attendance.parser.Parser.splitByDelimiter
import attendance.util.FileReader.readFile
import attendance.validator.Validator.validateNotBlank
import attendance.view.InputView
import attendance.view.OutputView
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

class AttendanceController {

    fun run() {
        val attendances = getAttendances()
    }

    private fun getAttendances(): MutableList<Pair<String, Attendance>> {
        val attendancesContent = readFile("attendances.csv")
            .split("\n").filterIndexed { index, _ -> index != 0 }
            .filter { it.isNotBlank() }
            .map {
                val (nickname, dateTime) = splitByDelimiter(it, ',')
                val (date, time) = splitByDelimiter(dateTime, ' ')
                val localDate = LocalDate.parse(date)
                val localTime = LocalTime.parse(time)
                nickname to Attendance(localDate, localTime, AttendanceState.from(localDate, localTime))
            }
        val nicknames = attendancesContent.map { it.first }.distinct()
        val attendances = mutableListOf<Pair<String, Attendance>>()
        for(dayOfMonth in 1..31) {
            if (dayOfMonth == 25) continue
            val localDate = LocalDate.of(2024, 12, dayOfMonth)
            if (localDate.dayOfWeek in listOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)) continue
            nicknames.forEach { nickname ->
                val attendance = attendancesContent.firstOrNull { it.first == nickname && it.second.date.compareTo(localDate) == 0 }
                if (attendance == null) {
                    attendances.add(nickname to Attendance(localDate, LocalTime.of(0, 0), AttendanceState.ABSENCE))
                }
                if (attendance != null) {
                    attendances.add(nickname to Attendance(localDate, attendance.second.time, attendance.second.attendanceState))
                }
            }
        }
        return attendances
    }

    private fun <T> executeWithRetry(prompt: () -> Unit, block: () -> T): T {
        while (true) {
            try {
                prompt()
                return block()
            } catch (e: IllegalArgumentException) {
                OutputView.printErrorMessage(e.message.toString())
            }
        }
    }

    private fun readNotBlankInput(): String {
        val input = InputView.readInput()
        validateNotBlank(input)
        return input
    }
}