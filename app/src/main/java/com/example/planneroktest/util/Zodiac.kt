package com.example.planneroktest.util

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.OffsetDateTime
import java.time.format.DateTimeFormatter

fun zodiacForBirthday(birthday: String?): String? {
    val date = birthday?.toLocalDateOrNull() ?: return null
    return zodiacSign(date.dayOfMonth, date.monthValue)
}

fun zodiacSign(day: Int, month: Int): String = when (month) {
    1 -> if (day >= 20) "Водолей" else "Козерог"
    2 -> if (day >= 19) "Рыбы" else "Водолей"
    3 -> if (day >= 21) "Овен" else "Рыбы"
    4 -> if (day >= 20) "Телец" else "Овен"
    5 -> if (day >= 21) "Близнецы" else "Телец"
    6 -> if (day >= 21) "Рак" else "Близнецы"
    7 -> if (day >= 23) "Лев" else "Рак"
    8 -> if (day >= 23) "Дева" else "Лев"
    9 -> if (day >= 23) "Весы" else "Дева"
    10 -> if (day >= 23) "Скорпион" else "Весы"
    11 -> if (day >= 22) "Стрелец" else "Скорпион"
    else -> if (day >= 22) "Козерог" else "Стрелец"
}

private fun String.toLocalDateOrNull(): LocalDate? {
    val trimmed = this.trim()
    val candidates = listOf(
        { LocalDate.parse(trimmed, DateTimeFormatter.ISO_LOCAL_DATE) },
        { OffsetDateTime.parse(trimmed, DateTimeFormatter.ISO_OFFSET_DATE_TIME).toLocalDate() },
        { LocalDateTime.parse(trimmed, DateTimeFormatter.ISO_LOCAL_DATE_TIME).toLocalDate() },
    )
    for (c in candidates) {
        try {
            return c()
        } catch (_: Exception) {
        }
    }
    return null
}
