package attendance.exception

enum class ErrorMessage(val message: String) {
    BLANK_INPUT("입력이 비어 있습니다."),
    NOT_NUMBER("숫자가 아닙니다."),
    UNABLE_TO_READ_FILE("파일을 읽을 수 없습니다.");

    val errorMessage: String get() = "[ERROR] $message"
}