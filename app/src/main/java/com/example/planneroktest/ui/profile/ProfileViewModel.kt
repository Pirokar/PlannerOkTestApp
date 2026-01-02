package com.example.planneroktest.ui.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planneroktest.data.model.UserProfile
import com.example.planneroktest.data.repo.ProfileRepository
import com.example.planneroktest.util.UiState
import com.example.planneroktest.util.toUserMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val repo: ProfileRepository
) : ViewModel() {

    private val _profile = MutableStateFlow<UserProfile?>(null)
    val profile: StateFlow<UserProfile?> = _profile

    private val _state = MutableStateFlow<UiState<Unit>>(UiState.Loading)
    val state: StateFlow<UiState<Unit>> = _state

    init {
        viewModelScope.launch {
            _profile.value = repo.getCached()
            refresh(silent = _profile.value != null)
        }
    }

    fun refresh(silent: Boolean = false) {
        viewModelScope.launch {
            if (!silent) _state.value = UiState.Loading
            runCatching { repo.refresh() }
                .onSuccess {
                    _profile.value = it
                    _state.value = UiState.Success(Unit)
                }
                .onFailure {
                    _state.value = UiState.Error(it.toUserMessage())
                }
        }
    }

    fun logout(onDone: () -> Unit) {
        viewModelScope.launch {
            repo.logout()
            onDone()
        }
    }

    fun clearError() {
        if (_state.value is UiState.Error) _state.value = UiState.Success(Unit)
    }
}
