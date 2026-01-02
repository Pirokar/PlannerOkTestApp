package com.example.planneroktest.ui.register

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
class RegisterViewModel @Inject constructor(
    private val repo: AuthRepository
) : ViewModel() {

    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name

    private val _username = MutableStateFlow("")
    val username: StateFlow<String> = _username

    private val _state = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val state: StateFlow<UiState<Unit>> = _state

    fun setName(v: String) {
        _name.value = v
    }

    fun setUsername(v: String) {
        _username.value = v
    }

    fun register(phone: String, onRegistered: () -> Unit) {
        val n = _name.value.trim()
        val u = _username.value.trim()

        if (n.isBlank()) {
            _state.value = UiState.Error("Введите имя.")
            return
        }
        val re = Regex("^[A-Za-z0-9_-]+\$")
        if (!re.matches(u)) {
            _state.value = UiState.Error("Username может содержать только A-Z a-z 0-9 и символы -_")
            return
        }

        viewModelScope.launch {
            _state.value = UiState.Loading
            runCatching { repo.register(phone, n, u) }
                .onSuccess {
                    _state.value = UiState.Success(Unit)
                    onRegistered()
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
