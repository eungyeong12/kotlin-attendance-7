package attendance.view

import attendance.domain.Attendance
import attendance.domain.AttendanceState
import attendance.util.Util.formatDateTime
import java.text.DecimalFormat
import java.time.LocalDate
import java.time.LocalTime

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

    fun printNicknamePrompt() {
        println()
        println("닉네임을 입력해 주세요.")
    }

    fun printAttendanceTimePrompt() {
        println("등교 시간을 입력해 주세요.")
    }

    fun printAttendanceTime(date: LocalDate, time: LocalTime, state: String = "출석") {
        println()
        println("${formatDateTime(date)} $time ($state)")
    }

    fun printModifyCrewNicknamePrompt() {
        println("출석을 수정하려는 크루의 닉네임을 입력해 주세요.")
    }

    fun printDayOfMonthPrompt() {
        println("수정하려는 날짜(일)를 입력해 주세요.")
    }

    fun printModifyTimePrompt() {
        println("언제로 변경하겠습니까?")
    }

    fun printModifyAttendanceTime(existDate: LocalDate, existTime: LocalTime, existState: String = "지각", newTime: LocalTime, newState: String = "출석") {
        println("${formatDateTime(existDate)} $existTime ($existState) -> $newTime ($newState) 수정 완료!")
    }

    fun pintCrewAttendances(nickname: String, attendances: List<Attendance>, counts: Map<AttendanceState, Int>, state: AttendanceState) {
        println()
        println("이번 달 ${nickname}의 출석 기록입니다.")
        println()
        println(
            attendances.joinToString("\n") {
                "${formatDateTime(it.date)} ${it.time} (${AttendanceState.fromDateAndTime(it.date, it.time).value})"
            }
        )
        println()
        println(listOf(
            AttendanceState.ATTENDANCE to "출석: %s회",
            AttendanceState.LATE to "지각: %s회",
            AttendanceState.ABSENT to "결석: %s회"
        ).joinToString("\n") { (state, sentence) ->
            sentence.format(counts[state] ?: 0)
        })
        if (state != AttendanceState.NONE) {
            println()
            println("$state 대상자입니다.")
        }
    }
}