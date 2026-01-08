package attendance.controller

import attendance.domain.Attendance
import attendance.domain.AttendanceState
import attendance.parser.Parser.splitByDelimiter
import attendance.util.FileReader.readFile
import attendance.validator.Validator.validateNotBlank
import attendance.view.InputView
import attendance.view.OutputView
import camp.nextstep.edu.missionutils.DateTimes
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime

class AttendanceController {

    fun run() {
        val attendances = getAttendances()
        start(attendances)
    }

    private fun start(attendance: MutableList<Pair<String, Attendance>>) =
        executeWithRetry({
            val now = DateTimes.now().toLocalDate()
            println("""
                오늘은 ${now.month.value}월 ${now.dayOfMonth}일 ${translateDayOfWeek(now.dayOfWeek)}입니다. 기능을 선택해 주세요.
                1. 출석 확인
                2. 출석 수정
                3. 크루별 출석 기록 확인
                4. 제적 위험자 확인
                Q. 종료
            """.trimIndent()) },
        ) {
            while (true) {
                val function = choiceFunction()
            }
        }

    private fun choiceFunction(): String {
        val input = readNotBlankInput()
        require(input in listOf("1", "2", "3", "4", "Q")) { "[ERROR] 잘못된 형식을 입력하였습니다." }
        return input
    }

    private fun translateDayOfWeek(dayOfWeek: DayOfWeek): String {
        return when (dayOfWeek) {
            DayOfWeek.MONDAY -> "월요일"
            DayOfWeek.TUESDAY -> "화요일"
            DayOfWeek.WEDNESDAY -> "수요일"
            DayOfWeek.THURSDAY -> "목요일"
            DayOfWeek.FRIDAY -> "금요일"
            DayOfWeek.SATURDAY -> "토요일"
            DayOfWeek.SUNDAY -> "일요일"
        }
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