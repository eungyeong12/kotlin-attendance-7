package attendance.controller

import attendance.parser.Parser.parseToNumber
import attendance.validator.Validator.validateNotBlank
import attendance.view.InputView
import attendance.view.OutputView
import camp.nextstep.edu.missionutils.DateTimes
import attendance.util.Util.formatDateTime
import attendance.validator.Validator.validateInput

class AttendanceController {

    fun run() {
        println("오늘은 ${formatDateTime(DateTimes.now().toLocalDate())}입니다. 기능을 선택해 주세요.")
        val input = getInput()
    }

    fun getInput(): String =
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