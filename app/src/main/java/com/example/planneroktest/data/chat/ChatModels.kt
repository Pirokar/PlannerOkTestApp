package com.example.planneroktest.data.chat

enum class MessageStatus { SENDING, SENT, FAILED }

data class ChatMessage(
    val id: String,
    val chatId: String,
    val fromMe: Boolean,
    val text: String,
    val timestampMillis: Long,
    val status: MessageStatus = MessageStatus.SENT
)

data class ChatInfo(
    val id: String,
    val title: String,
    val subtitle: String? = null
)
