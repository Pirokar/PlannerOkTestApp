package com.example.planneroktest.util

import java.io.IOException
import retrofit2.HttpException

fun Throwable.toUserMessage(): String = when (this) {
    is IOException -> "Нет соединения с интернетом."
    is HttpException -> {
        when (val code = code()) {
            400 -> "Ошибка запроса (400). Проверьте данные."
            401 -> "Сессия истекла (401). Попробуйте ещё раз."
            403 -> "Доступ запрещен (403)."
            404 -> "Не найдено (404)."
            else -> "Ошибка сервера ($code)."
        }
    }

    else -> message ?: "Неизвестная ошибка"
}
