package attendance.validator

import attendance.domain.Attendance
import attendance.exception.ErrorMessage
import attendance.parser.Parser.parseToNumber
import attendance.parser.Parser.splitByDelimiter
import attendance.util.Util.formatDateTime
import camp.nextstep.edu.missionutils.DateTimes
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

object Validator {

    fun validateNotBlank(input: String, errorMessage: String = ErrorMessage.BLANK_INPUT.errorMessage) {
        require(input.isNotBlank()) { errorMessage }
    }

    fun validateInput(input: String) {
        require(input == "1" || input == "2" || input == "3" || input == "4" || input == "Q") {
            ErrorMessage.WRONG_INPUT.errorMessage
        }
    }

    fun validateNickname(nickname: String, attendances: List<Attendance>) {
        val isRegistered = attendances.any { it.nickname == nickname }
        require(isRegistered) { "[ERROR] 등록되지 않은 닉네임입니다." }
    }

    fun validateCanAttend(date: LocalDate): Boolean {
        require(!(date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY)) {
            "[ERROR] ${formatDateTime(date)}은 등교일이 아닙니다."
        }
        require(date.dayOfMonth != 25) {
            "[ERROR] ${formatDateTime(date)}은 등교일이 아닙니다."
        }
        return true
    }

    fun validateAttendanceTime(date: LocalDate, timeInput: String) {
        val tokens = splitByDelimiter(timeInput, ':')
        val hour = parseToNumber(tokens[0])
        val minute = parseToNumber(tokens[1])
        require(hour in 0..24) { ErrorMessage.INVALID_INPUT.errorMessage }
        require(minute in 0..60) { ErrorMessage.INVALID_INPUT.errorMessage }
        val time = LocalTime.parse(timeInput)
        validateCanAttend(date)
        when (date.dayOfWeek) {
            DayOfWeek.MONDAY -> {
                val start = LocalTime.parse("13:00")
                val end = LocalTime.parse("18:00")
                require(isRunTime(start, end, time)) {
                    "[ERROR] 캠퍼스 운영 시간에만 출석이 가능합니다."
                }
            }
            else -> {
                val start = LocalTime.parse("10:00")
                val end = LocalTime.parse("18:00")
                require(isRunTime(start, end, time)) {
                    "[ERROR] 캠퍼스 운영 시간에만 출석이 가능합니다."
                }
            }
        }
    }

    fun isRunTime(start: LocalTime, end: LocalTime, attendanceTime: LocalTime): Boolean {
        val startHour = start.hour
        val endHour = end.hour
        val attendanceHour = attendanceTime.hour
        val attendanceMinute = attendanceTime.minute
        if (attendanceHour in startHour..<endHour) return true
        if (attendanceHour == endHour && attendanceMinute == 0) return true
        return false
    }

    fun validateDayOfMonth(input: String) {
        val dayOfMonth = parseToNumber(input)
        require(dayOfMonth in 1..31) { "[ERROR] 날짜는 1~31 사이여야 합니다." }
        val now = DateTimes.now().toLocalDate()
        require(now.dayOfMonth >= dayOfMonth) { "[ERROR] 아직 수정할 수 없습니다." }
    }
}