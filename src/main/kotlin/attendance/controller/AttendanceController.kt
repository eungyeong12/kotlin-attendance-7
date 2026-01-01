package attendance.controller

import attendance.domain.Attendance
import attendance.parser.Parser.splitByDelimiter
import attendance.util.Util.formatDateTime
import attendance.util.Util.readFile
import attendance.validator.Validator.validateInput
import attendance.validator.Validator.validateNotBlank
import attendance.view.InputView
import attendance.view.OutputView
import camp.nextstep.edu.missionutils.DateTimes
import java.time.DayOfWeek

class AttendanceController {

    fun run() {
        val attendances = getAttendances()
        println("오늘은 ${formatDateTime(DateTimes.now().toLocalDate())}입니다. 기능을 선택해 주세요.")
        val input = getInput()
    }

    private fun getAttendances(): List<Attendance> {
        return readFile("attendances.csv")
            .split("\n")
            .filterIndexed { index, _ -> index != 0 }
            .filter { it.isNotBlank() }
            .map {
                val (nickname, datetime) = splitByDelimiter(it, ',')
                Attendance.from(nickname, datetime)
            }
    }

    private fun isRegistered(nickname: String, attendances: List<Attendance>): Boolean {
        val isRegistered = attendances.any { it.nickname == nickname }
        require(isRegistered) { "[ERROR] 등록되지 않은 닉네임입니다." }
        return true
    }

    private fun getInput(): String =
        executeWithRetry(
            { OutputView.printMenu() },
        ) {
            val input = readInput()
            validateInput(input)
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