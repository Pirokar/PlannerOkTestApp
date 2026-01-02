package com.example.planneroktest.data.chat

import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Singleton
class InMemoryChatRepository @Inject constructor() : ChatRepository {

    private val chatList = listOf(
        ChatInfo(id = "1", title = "Поддержка", subtitle = "онлайн"),
        ChatInfo(id = "2", title = "Доставка", subtitle = "обычно отвечает быстро"),
        ChatInfo(id = "3", title = "Друзья", subtitle = "3 участника")
    )

    private val store = MutableStateFlow(
        mapOf(
            "1" to listOf(
                msg(chatId = "1", fromMe = false, text = "Здравствуйте! Чем помочь?"),
                msg(chatId = "1", fromMe = true, text = "Привет"),
                msg(
                    chatId = "1",
                    fromMe = false,
                    text = "Напишите сообщение — оно появится в ленте, как в обычном чате."
                )
            ),
            "2" to listOf(
                msg(chatId = "2", fromMe = false, text = "Ваш заказ уже в пути"),
                msg(chatId = "2", fromMe = true, text = "Ок, спасибо!")
            ),
            "3" to listOf(
                msg(chatId = "3", fromMe = false, text = "Увидимся вечером?"),
                msg(chatId = "3", fromMe = true, text = "Да, давай в 19:00")
            )
        )
    )

    override fun chats(): List<ChatInfo> = chatList

    override fun chatInfo(chatId: String): ChatInfo? = chatList.firstOrNull { it.id == chatId }

    override fun messages(chatId: String): Flow<List<ChatMessage>> =
        store.map { it[chatId].orEmpty() }.distinctUntilChanged()

    override suspend fun send(chatId: String, text: String) {
        val trimmed = text.trim()
        if (trimmed.isBlank()) return

        val id = UUID.randomUUID().toString()
        val now = System.currentTimeMillis()

        append(
            chatId,
            ChatMessage(
                id = id,
                chatId = chatId,
                fromMe = true,
                text = trimmed,
                timestampMillis = now,
                status = MessageStatus.SENDING
            )
        )

        // Имитация отправки "в сеть"
        delay(350)

        if (trimmed.startsWith("/fail")) {
            updateStatus(chatId, id, MessageStatus.FAILED)
            return
        }

        updateStatus(chatId, id, MessageStatus.SENT)

        // Имитация ответа собеседника
        delay(700)
        val reply = autoReply(trimmed)
        append(
            chatId,
            ChatMessage(
                id = UUID.randomUUID().toString(),
                chatId = chatId,
                fromMe = false,
                text = reply,
                timestampMillis = System.currentTimeMillis(),
                status = MessageStatus.SENT
            )
        )
    }

    override suspend fun retry(chatId: String, messageId: String) {
        val list = store.value[chatId].orEmpty()
        val msg = list.firstOrNull { it.id == messageId } ?: return
        if (msg.status != MessageStatus.FAILED) return

        updateStatus(chatId, messageId, MessageStatus.SENDING)
        delay(300)
        updateStatus(chatId, messageId, MessageStatus.SENT)

        delay(600)
        append(
            chatId,
            ChatMessage(
                id = UUID.randomUUID().toString(),
                chatId = chatId,
                fromMe = false,
                text = "Ок, получил",
                timestampMillis = System.currentTimeMillis(),
                status = MessageStatus.SENT
            )
        )
    }

    private fun append(chatId: String, message: ChatMessage) {
        val current = store.value.toMutableMap()
        val list = current[chatId].orEmpty().toMutableList()
        list.add(message)
        current[chatId] = list
        store.value = current
    }

    private fun updateStatus(chatId: String, messageId: String, status: MessageStatus) {
        val current = store.value.toMutableMap()
        val list = current[chatId].orEmpty().toMutableList()
        val idx = list.indexOfFirst { it.id == messageId }
        if (idx >= 0) {
            list[idx] = list[idx].copy(status = status)
            current[chatId] = list
            store.value = current
        }
    }

    private fun autoReply(last: String): String = when {
        last.contains("привет", ignoreCase = true) -> "Привет!"
        last.contains("спасибо", ignoreCase = true) -> "Пожалуйста!"
        last.contains("заказ", ignoreCase = true) -> "Проверяю статус. Секунду…"
        else -> "Ок. Напишите подробнее."
    }

    private fun msg(chatId: String, fromMe: Boolean, text: String): ChatMessage =
        ChatMessage(
            id = UUID.randomUUID().toString(),
            chatId = chatId,
            fromMe = fromMe,
            text = text,
            timestampMillis = System.currentTimeMillis() - (60_000L * (5..60).random())
        )
}
