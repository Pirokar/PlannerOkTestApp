package com.example.planneroktest.data.chat

import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun chats(): List<ChatInfo>
    fun chatInfo(chatId: String): ChatInfo?
    fun messages(chatId: String): Flow<List<ChatMessage>>
    suspend fun send(chatId: String, text: String)
    suspend fun retry(chatId: String, messageId: String)
}
