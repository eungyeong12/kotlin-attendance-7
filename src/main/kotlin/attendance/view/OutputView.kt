package attendance.view

import attendance.util.Util.formatDateTime
import java.time.LocalDate
import java.time.LocalTime

object OutputView {

    fun printErrorMessage(errorMessage: String) {
        println()
        println(errorMessage)
    }

    fun printMenu() {
        println("1. 출석 확인")
        println("2. 출석 수정")
        println("3. 크루별 출석 기록 확인")
        println("4. 제적 위험자 확인")
        println("Q. 종료")
    }

    fun printNicknamePrompt() {
        println()
        println("닉네임을 입력해 주세요.")
    }

    fun printAttendanceTimePrompt() {
        println("등교 시간을 입력해 주세요.")
    }

    fun printAttendanceTime(date: LocalDate, time: LocalTime) {
        println()
        println("${formatDateTime(date)} $time (출석)")
    }
}