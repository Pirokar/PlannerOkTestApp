package com.example.planneroktest.ui.auth

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.example.planneroktest.util.UiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthCodeScreen(
    phone: String,
    onAuthorized: () -> Unit,
    onNeedRegister: () -> Unit,
    vm: AuthCodeViewModel = hiltViewModel()
) {
    val code by vm.code.collectAsState()
    val state by vm.state.collectAsState()
    val snackBar = remember { SnackbarHostState() }

    LaunchedEffect(state) {
        if (state is UiState.Error) {
            snackBar.showSnackbar((state as UiState.Error).message)
            vm.clearError()
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Код из СМС") }) },
        snackbarHost = { SnackbarHost(snackBar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text("Номер: $phone")
            Spacer(modifier = Modifier.height(8.dp))
            Text("Для теста используйте код: 133337")
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = code,
                onValueChange = vm::setCode,
                label = { Text("Код (6 цифр)") },
                placeholder = { Text("Код из смс") },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = { vm.verify(phone, onAuthorized, onNeedRegister) },
                enabled = state !is UiState.Loading
            ) {
                Text(if (state is UiState.Loading) "Проверяем..." else "Продолжить")
            }
        }
    }
}
