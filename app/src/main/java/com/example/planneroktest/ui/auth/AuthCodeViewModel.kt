package com.example.planneroktest.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planneroktest.data.repo.AuthRepository
import com.example.planneroktest.util.UiState
import com.example.planneroktest.util.toUserMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class AuthCodeViewModel @Inject constructor(
    private val repo: AuthRepository
) : ViewModel() {

    private val _code = MutableStateFlow("")
    val code: StateFlow<String> = _code

    private val _state = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val state: StateFlow<UiState<Unit>> = _state

    fun setCode(value: String) {
        _code.value = value.filter { it.isDigit() }.take(6)
    }

    fun verify(phone: String, onAuthorized: () -> Unit, onNeedRegister: () -> Unit) {
        val codeVal = _code.value
        val countOfDigits = 6

        if (codeVal.length != countOfDigits) {
            _state.value = UiState.Error("Введите 6 цифр кода.")
            return
        }
        viewModelScope.launch {
            _state.value = UiState.Loading
            runCatching { repo.checkAuthCode(phone, codeVal) }
                .onSuccess { res ->
                    _state.value = UiState.Success(Unit)
                    if (res.isUserExists) onAuthorized() else onNeedRegister()
                }
                .onFailure {
                    _state.value = UiState.Error(it.toUserMessage())
                }
        }
    }

    fun clearError() {
        if (_state.value is UiState.Error) _state.value = UiState.Idle
    }
}
