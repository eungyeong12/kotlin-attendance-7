package attendance.controller

import attendance.domain.Attendance
import attendance.domain.AttendanceState
import attendance.parser.Parser.parseToNumber
import attendance.parser.Parser.splitByDelimiter
import attendance.util.Util.formatDateTime
import attendance.util.Util.readFile
import attendance.validator.Validator.validateAttendanceTime
import attendance.validator.Validator.validateCanAttend
import attendance.validator.Validator.validateDayOfMonth
import attendance.validator.Validator.validateInput
import attendance.validator.Validator.validateNickname
import attendance.validator.Validator.validateNotBlank
import attendance.view.InputView
import attendance.view.OutputView
import camp.nextstep.edu.missionutils.DateTimes
import java.time.LocalTime

class AttendanceController {

    fun run() {
        val attendances = getAttendances()
        start(attendances)
    }

    private fun start(attendances: MutableList<Attendance>) =
        executeWithRetry(
            { println("오늘은 ${formatDateTime(DateTimes.now().toLocalDate())}입니다. 기능을 선택해 주세요.") },
        ) {
            val input = getInput()
            when (input) {
                "1" -> checkAttendance(attendances)
                "2" -> modifyAttendance(attendances)
                "3" -> checkCrewAttendacne(attendances)
            }
        }

    private fun getAttendances(): MutableList<Attendance> {
        val attendances = mutableListOf<Attendance>()
        readFile("attendances.csv")
            .split("\n")
            .filterIndexed { index, _ -> index != 0 }
            .filter { it.isNotBlank() }
            .forEach {
                val (nickname, dateTime) = splitByDelimiter(it, ',')
                attendances.add(Attendance.from(nickname, dateTime))
            }
        return attendances
    }

    private fun checkAttendance(attendances: MutableList<Attendance>) {
        val now = DateTimes.now().toLocalDate()
        validateCanAttend(now)
        val nickname = getNickname(attendances)
        val time = getAttendanceTime()
        val exist = attendances.firstOrNull { it.date.toString() == now.toString() }
        requireNotNull(exist) { "[ERROR] 이미 출석을 확인하였습니다. 필요한 경우 수정 기능을 이용해주세요." }
        attendances.add(Attendance.from(nickname, "$now $time"))
        OutputView.printAttendanceTime(now, time, AttendanceState.fromDateAndTime(now, time).value)
    }

    private fun modifyAttendance(attendances: MutableList<Attendance>) {
        val nickname = getModifyCrewNickname(attendances)
        val dayOfMonth = getDayOfMonth()
        val attendance = attendances.firstOrNull { it.nickname == nickname && it.date.dayOfMonth == dayOfMonth }
        requireNotNull(attendance) { "[ERROR] 출석 기록이 존재하지 않아 수정할 수 없습니다." }
        val time = getModifyTime()
        val existTime = attendance.time
        attendance.changeTime(time)
        OutputView.printModifyAttendanceTime(
            attendance.date,
            existTime,
            AttendanceState.fromDateAndTime(attendance.date, existTime).value,
            time,
            AttendanceState.fromDateAndTime(attendance.date, time).value
        )
    }

    private fun checkCrewAttendacne(attendances: MutableList<Attendance>) {
        val nickname = getNickname(attendances)
        val crewAttendances = attendances.filter { it.nickname == nickname }
            .sortedBy { it.date }
        val counts = crewAttendances.map {
            AttendanceState.fromDateAndTime(it.date, it.time)
        }.groupingBy { it }.eachCount()
        OutputView.pintCrewAttendances(nickname, crewAttendances, counts)
    }

    private fun getInput(): String {
        OutputView.printMenu()
        val input = readInput()
        validateInput(input)
        return input
    }

    private fun getNickname(attendances: MutableList<Attendance>): String {
        OutputView.printNicknamePrompt()
        val input = readInput()
        validateNickname(input, attendances)
        return input
    }

    private fun getAttendanceTime(): LocalTime {
        OutputView.printAttendanceTimePrompt()
        val input = readInput()
        validateAttendanceTime(DateTimes.now().toLocalDate(), input)
        return LocalTime.parse(input)
    }

    private fun getModifyCrewNickname(attendances: MutableList<Attendance>): String {
        OutputView.printModifyCrewNicknamePrompt()
        val input = readInput()
        validateNickname(input, attendances)
        return input
    }

    private fun getDayOfMonth(): Int {
        OutputView.printDayOfMonthPrompt()
        val input = readInput()
        validateDayOfMonth(input)
        return parseToNumber(input)
    }

    private fun getModifyTime(): LocalTime {
        OutputView.printModifyTimePrompt()
        val input = readInput()
        validateAttendanceTime(DateTimes.now().toLocalDate(), input)
        return LocalTime.parse(input)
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

    private fun readInput(): String {
        val input = InputView.readInput()
        validateNotBlank(input)
        return input
    }
}