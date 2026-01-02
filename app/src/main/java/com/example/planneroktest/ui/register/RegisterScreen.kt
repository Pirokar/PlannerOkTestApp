package com.example.planneroktest.ui.register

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
fun RegisterScreen(
  phone: String,
  onRegistered: () -> Unit,
  vm: RegisterViewModel = hiltViewModel()
) {
  val name by vm.name.collectAsState()
  val username by vm.username.collectAsState()
  val state by vm.state.collectAsState()
  val snackBar = remember { SnackbarHostState() }

  LaunchedEffect(state) {
    if (state is UiState.Error) {
      snackBar.showSnackbar((state as UiState.Error).message)
      vm.clearError()
    }
  }

  Scaffold(
    topBar = { TopAppBar(title = { Text("Регистрация") }) },
    snackbarHost = { SnackbarHost(snackBar) }
  ) { padding ->
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(padding)
        .padding(16.dp)
    ) {
      Text("Телефон: $phone")
      Spacer(modifier = Modifier.height(16.dp))

      OutlinedTextField(
        value = name,
        onValueChange = vm::setName,
        label = { Text("Имя") },
        singleLine = true
      )

      Spacer(modifier = Modifier.height(12.dp))

      OutlinedTextField(
        value = username,
        onValueChange = vm::setUsername,
        label = { Text("Username") },
        placeholder = { Text("john_doe-1") },
        supportingText = { Text("Допустимые символы: A-Z a-z 0-9 -_") },
        singleLine = true
      )

      Spacer(modifier = Modifier.height(16.dp))

      Button(
        onClick = { vm.register(phone, onRegistered) },
        enabled = state !is UiState.Loading
      ) {
        Text(if (state is UiState.Loading) "Регистрируем..." else "Зарегистрироваться")
      }
    }
  }
}
