package com.example.planneroktest.ui.chat

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planneroktest.data.chat.ChatInfo
import com.example.planneroktest.data.chat.ChatMessage
import com.example.planneroktest.data.chat.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@HiltViewModel
class ChatViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val repo: ChatRepository
) : ViewModel() {

    private val chatId: StateFlow<String> =
        savedStateHandle.getStateFlow("chatId", "")

    val chatInfo: StateFlow<ChatInfo?> =
        chatId
            .map { id -> repo.chatInfo(id) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val messages: StateFlow<List<ChatMessage>> =
        chatId
            .flatMapLatest { id -> repo.messages(id) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _input = MutableStateFlow("")
    val input: StateFlow<String> = _input

    fun setInput(value: String) {
        _input.value = value
    }

    fun send() {
        val id = chatId.value
        val text = _input.value.trim()
        if (id.isBlank() || text.isBlank()) return
        _input.value = ""
        viewModelScope.launch {
            repo.send(id, text)
        }
    }

    fun retry(messageId: String) {
        val id = chatId.value
        if (id.isBlank()) return
        viewModelScope.launch {
            repo.retry(id, messageId)
        }
    }
}
