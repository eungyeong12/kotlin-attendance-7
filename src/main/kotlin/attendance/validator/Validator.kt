package attendance.validator

import attendance.exception.ErrorMessage

object Validator {

    fun validateNotBlank(input: String, errorMessage: String = ErrorMessage.BLANK_INPUT.errorMessage) {
        require(input.isNotBlank()) { errorMessage }
    }

    fun validateInput(input: String) {
        require(input == "1" || input == "2" || input == "3" || input == "4" || input == "Q") {
            ErrorMessage.WRONG_INPUT.errorMessage
        }
    }
}