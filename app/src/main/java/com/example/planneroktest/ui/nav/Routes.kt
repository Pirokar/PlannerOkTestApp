package com.example.planneroktest.ui.nav

import android.net.Uri

sealed class Routes(val route: String) {
    data object Splash : Routes("splash")
    data object AuthPhone : Routes("auth/phone")
    data object AuthCode : Routes("auth/code/{phone}") {
        fun create(phone: String) = "auth/code/${encode(phone)}"
    }

    data object Register : Routes("auth/register/{phone}") {
        fun create(phone: String) = "auth/register/${encode(phone)}"
    }

    data object Chats : Routes("chats")
    data object Chat : Routes("chat/{chatId}") {
        fun create(chatId: String) = "chat/${encode(chatId)}"
    }

    data object Profile : Routes("profile")
    data object EditProfile : Routes("profile/edit")

    companion object {
        fun encode(value: String): String = Uri.encode(value)
        fun decode(value: String): String = Uri.decode(value)
    }
}
