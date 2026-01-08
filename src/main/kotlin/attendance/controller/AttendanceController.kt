package attendance.controller

import attendance.domain.Attendance
import attendance.domain.AttendanceState
import attendance.parser.Parser.parseToNumber
import attendance.parser.Parser.splitByDelimiter
import attendance.util.FileReader.readFile
import attendance.validator.Validator.validateNotBlank
import attendance.view.InputView
import attendance.view.OutputView
import camp.nextstep.edu.missionutils.DateTimes
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.abs

class AttendanceController {

    fun run() {
        val attendances = getAttendances()
        start(attendances)
    }

    private fun start(attendances: MutableList<Pair<String, Attendance>>) {
        while (true) {
            val now = DateTimes.now().toLocalDate()
            println("""
                오늘은 ${formatDate(now)}입니다. 기능을 선택해 주세요.
                1. 출석 확인
                2. 출석 수정
                3. 크루별 출석 기록 확인
                4. 제적 위험자 확인
                Q. 종료
            """.trimIndent())
            val function = choiceFunction()
            when (function) {
                "1" -> checkAttendance(attendances)
                "2" -> updateAttendance(attendances)
                "3" -> checkCrewAttendance(attendances)
                "4" -> checkRiskOfExpulsion(attendances)
                "Q" -> return
            }
        }
    }

    private fun checkAttendance(attendances: MutableList<Pair<String, Attendance>>) {
        val now = DateTimes.now().toLocalDate()
        require(!isHoliday(now)) { "[ERROR] ${formatDate(now)}은 등교일이 아닙니다." }
        println("닉네임을 입력해 주세요.")
        val nickname = getNicknameInput(attendances)
        println("등교 시간을 입력해 주세요.")
        val time = getTimeInput()
        val existAttendance = attendances.firstOrNull { it.first == nickname && it.second.date.compareTo(now) == 0 }
        require(existAttendance == null) {
            "[ERROR] 이미 출석을 확인하였습니다. 필요한 경우 수정 기능을 이용해 주세요."
        }
        val attendance = nickname to Attendance(now, time, AttendanceState.from(now, time))
        attendances.add(attendance)
        attendances.sortBy { it.second.date }
        println()
        println(formatAttendance(attendances.last().second))
    }

    private fun updateAttendance(attendances: MutableList<Pair<String, Attendance>>) {
        println("출석을 수정하려는 크루의 닉네임을 입력해 주세요.")
        val nickname = getNicknameInput(attendances)
        println("수정하려는 날짜(일)를 입력해 주세요.")
        val dayOfMonth = getDayOfMonth()
        val date = LocalDate.of(2024, 12, dayOfMonth)
        val time = getTimeInput()
        val existAttendance = attendances.firstOrNull { it.first == nickname && it.second.date.compareTo(date) == 0 }
        requireNotNull(existAttendance) { "[ERROR] 출석 기록이 존재하지 않아 수정할 수 없습니다." }
        val index = attendances.indexOf(existAttendance)
        attendances.remove(existAttendance)
        val newAttendance = nickname to Attendance(date, time, AttendanceState.from(date, time))
        attendances.add(index, newAttendance)
        println()
        println("${formatAttendance(existAttendance.second)} -> $time (${newAttendance.second.attendanceState.state}) 수정 완료!")
    }

    private fun checkCrewAttendance(attendances: MutableList<Pair<String, Attendance>>) {
        println("닉네임을 입력해 주세요.")
        val nickname = getNicknameInput(attendances)
        val crewAttendances = attendances.filter { it.first == nickname }.map { it.second }
        val attendanceCount = crewAttendances.count { it.attendanceState == AttendanceState.ATTENDANCE }
        val tardinessCount = crewAttendances.count { it.attendanceState == AttendanceState.TARDINESS }
        val absentCount = crewAttendances.count { it.attendanceState == AttendanceState.ABSENCE }
        val riskOfExpulsion = getRiskOfExpulsion(tardinessCount, absentCount)
        println()
        println("이번 달 ${nickname}의 출석 기록입니다.")
        println()
        println(crewAttendances.joinToString("\n") {
            formatAttendance(it)
        })
        println()
        println("출석: ${attendanceCount}회")
        println("지각: ${tardinessCount}회")
        println("결석: ${absentCount}회")
        if (riskOfExpulsion.isNotEmpty()) {
            println()
            println("$riskOfExpulsion 대상자입니다.")
        }
    }

    private fun checkRiskOfExpulsion(attendances: MutableList<Pair<String, Attendance>>) {
        val riskOfExpulsionCrews = mutableListOf<Pair<String, Pair<Int, Int>>>()
        getNicknames(attendances).forEach { nickname ->
            val crewAttendances = attendances.filter { it.first == nickname }.map { it.second }
            val tardinessCount = crewAttendances.count { it.attendanceState == AttendanceState.TARDINESS }
            val absentCount = crewAttendances.count { it.attendanceState == AttendanceState.ABSENCE }
            val riskOfExpulsion = getRiskOfExpulsion(tardinessCount, absentCount)
            if (riskOfExpulsion.isNotEmpty()) {
                riskOfExpulsionCrews.add(nickname to (tardinessCount to absentCount))
            }
        }
        val sortedRiskOfExpulsionCrews = riskOfExpulsionCrews.sortedByDescending {
            val (_, absentCount) = getTardinessAndAbsentCount(it.second.first, it.second.second)
            absentCount
        }.sortedByDescending {
            val (tardinessCount, _) = getTardinessAndAbsentCount(it.second.first, it.second.second)
            tardinessCount
        }.sortedBy {
            it.first
        }
        println()
        println("제적 위험자 조회 결과")
        println(sortedRiskOfExpulsionCrews.joinToString("\n") {
            val nickname = it.first
            val (tardinessCount, absentCount) = it.second
            "- ${nickname}: 결석 ${absentCount}회, 지각 ${tardinessCount}회 (${getRiskOfExpulsion(tardinessCount, absentCount)})"
        })
    }

    private fun getRiskOfExpulsion(tardinessCount: Int, absentCount: Int): String {
        val (_, absent) = getTardinessAndAbsentCount(tardinessCount, absentCount)
        return when {
            absent > 5 -> "제적"
            absent >= 3 -> "면담"
            absent >= 2 -> "경고"
            else -> ""
        }
    }

    private fun getTardinessAndAbsentCount(tardinessCount: Int, absentCount: Int): Pair<Int, Int> {
        val absent = absentCount + tardinessCount / 3
        val tardiness = tardinessCount % 3
        return tardiness to absent
    }

    private fun getDayOfMonth(): Int {
        val input = readNotBlankInput()
        val number = parseToNumber(input)
        require(number in 1..31) {
            "[ERROR] 잘못된 형식을 입력하였습니다."
        }
        val date = LocalDate.of(2024, 12, number)
        val now = DateTimes.now().toLocalDate()
        require(!isHoliday(date)) { "[ERROR] ${formatDate(date)}은 등교일이 아닙니다." }
        require(date.dayOfMonth <= now.dayOfMonth) {
            "[ERROR] 아직 수정할 수 없습니다."
        }
        return number
    }

    private fun getNicknameInput(attendances: MutableList<Pair<String, Attendance>>): String {
        val input = readNotBlankInput()
        require(input in getNicknames(attendances)) {
            "[ERROR] 등록되지 않은 닉네임입니다."
        }
        return input
    }

    private fun getTimeInput(): LocalTime {
        val input = readNotBlankInput()
        val tokens = splitByDelimiter(input, ':')
        require(tokens.size == 2) {
            "[ERROR] 잘못된 형식을 입력하였습니다."
        }
        val hour = parseToNumber(tokens[0])
        val minute = parseToNumber(tokens[1])
        require(hour in 0..23) { "[ERROR] 잘못된 형식을 입력하였습니다." }
        require(minute in 0..59) { "[ERROR] 잘못된 형식을 입력하였습니다." }
        val time = LocalTime.of(hour, minute)
        require(!(time.isBefore(LocalTime.of(8, 0)) || time.isAfter(LocalTime.of(23, 0)))) {
            "[ERROR] 캠퍼스 운영 시간에만 출석이 가능합니다."
        }
        return time
    }

    private fun formatDate(date: LocalDate): String {
        return "${date.month.value}월 ${"%02d".format(date.dayOfMonth)}일 ${translateDayOfWeek(date.dayOfWeek)}"
    }

    private fun formatAttendance(attendance: Attendance): String {
        val time = when {
            LocalTime.of(23, 59).compareTo(attendance.time) == 0 -> "--:--"
            else -> attendance.time
        }
        return "${formatDate(attendance.date)} $time (${attendance.attendanceState.state})"
    }

    private fun isHoliday(date: LocalDate): Boolean {
        if (date.dayOfWeek in listOf(DayOfWeek.SATURDAY, DayOfWeek.SUNDAY)) return true
        if (date.dayOfMonth == 25) return true
        return false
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
        val now = DateTimes.now().toLocalDate()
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
        for(dayOfMonth in 1 until now.dayOfMonth) {
            val localDate = LocalDate.of(2024, 12, dayOfMonth)
            if (isHoliday(localDate)) continue
            nicknames.forEach { nickname ->
                val attendance = attendancesContent.firstOrNull { it.first == nickname && it.second.date.compareTo(localDate) == 0 }
                if (attendance == null) {
                    attendances.add(nickname to Attendance(localDate, LocalTime.of(23, 59), AttendanceState.ABSENCE))
                }
                if (attendance != null) {
                    attendances.add(nickname to Attendance(localDate, attendance.second.time, attendance.second.attendanceState))
                }
            }
        }
        return attendances
    }

    private fun getNicknames(attendances: List<Pair<String, Attendance>>): List<String> {
        return attendances.map { it.first }.distinct()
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