package com.example.planneroktest.ui.root

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.planneroktest.data.storage.TokenStore
import com.example.planneroktest.ui.nav.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

@HiltViewModel
class RootViewModel @Inject constructor(
    private val tokenStore: TokenStore
) : ViewModel() {

    private val _startRoute = MutableStateFlow<String?>(null)
    val startRoute: StateFlow<String?> = _startRoute

    init {
        viewModelScope.launch {
            val tokens = tokenStore.getTokens()
            _startRoute.value = if (tokens?.refreshToken?.isNotBlank() == true) {
                Routes.Chats.route
            } else {
                Routes.AuthPhone.route
            }
        }
    }
}
