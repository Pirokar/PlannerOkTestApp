package com.example.planneroktest.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planneroktest.data.repo.AuthRepository
import com.example.planneroktest.util.UiState
import com.example.planneroktest.util.toUserMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AuthPhoneViewModel @Inject constructor(
    private val repo: AuthRepository
) : ViewModel() {
    private val _phone = MutableStateFlow("7")
    val phone: StateFlow<String> = _phone

    private val _state = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val state: StateFlow<UiState<Unit>> = _state

    fun setPhone(value: String) {
        _phone.value = value
    }

    fun sendCode(onSuccess: (normalizedPhone: String) -> Unit) {
        val rawPhone = _phone.value

        if (rawPhone.length < 10) {
            _state.value = UiState.Error("Введите корректный номер телефона.")
            return
        }
        val phoneToSend = "+$rawPhone"

        viewModelScope.launch {
            _state.value = UiState.Loading
            runCatching { repo.sendAuthCode(phoneToSend) }
                .onSuccess {
                    _state.value = UiState.Success(Unit)
                    onSuccess(phoneToSend)
                }
                .onFailure { _state.value = UiState.Error(it.toUserMessage()) }
        }
    }

    fun clearError() {
        if (_state.value is UiState.Error) _state.value = UiState.Idle
    }
}