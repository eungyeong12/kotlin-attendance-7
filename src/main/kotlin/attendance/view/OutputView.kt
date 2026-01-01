package attendance.view

import java.text.DecimalFormat

object OutputView {
    private val decimalFormat = DecimalFormat("#,###")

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
}