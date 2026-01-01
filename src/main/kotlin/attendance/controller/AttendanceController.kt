package attendance.controller

import attendance.domain.Attendance
import attendance.parser.Parser.splitByDelimiter
import attendance.util.Util.formatDateTime
import attendance.util.Util.readFile
import attendance.validator.Validator.validateAttendanceTime
import attendance.validator.Validator.validateCanAttend
import attendance.validator.Validator.validateInput
import attendance.validator.Validator.validateNickname
import attendance.validator.Validator.validateNotBlank
import attendance.view.InputView
import attendance.view.OutputView
import camp.nextstep.edu.missionutils.DateTimes
import java.time.LocalDate
import java.time.LocalTime

class AttendanceController {

    fun run() {
        val attendances = getAttendances()
        println("오늘은 ${formatDateTime(DateTimes.now().toLocalDate())}입니다. 기능을 선택해 주세요.")
        val input = getInput()
        when (input) {
            "1" -> checkAttendance(attendances)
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
        val nickname = getNickname()
        validateNickname(nickname, attendances)
        val time = getAttendanceTime()
        validateAttendanceTime(now, time)
        val exist = attendances.firstOrNull { it.date.toString() == now.toString() }
        requireNotNull(exist) { "[ERROR] 이미 출석을 확인하였습니다. 필요한 경우 수정 기능을 이용해주세요." }
        attendances.add(Attendance.from(nickname, "$now $time"))
        OutputView.printAttendanceTime(now, LocalTime.parse(time))
    }


    private fun getInput(): String =
        executeWithRetry(
            { OutputView.printMenu() },
        ) {
            val input = readInput()
            validateInput(input)
            input
        }

    private fun getNickname(): String =
        executeWithRetry(
            { OutputView.printNicknamePrompt() },
        ) {
            val input = readInput()
            input
        }

    private fun getAttendanceTime(): String =
        executeWithRetry(
            { OutputView.printAttendanceTimePrompt() },
        ) {
            val input = readInput()
            input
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