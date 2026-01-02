package com.example.planneroktest.ui.profile

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.planneroktest.ui.components.LoadingBlock
import com.example.planneroktest.util.UiState
import com.example.planneroktest.util.zodiacForBirthday

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onBack: () -> Unit,
    onEdit: () -> Unit,
    onLoggedOut: () -> Unit,
    vm: ProfileViewModel = hiltViewModel()
) {
    val profile by vm.profile.collectAsState()
    val state by vm.state.collectAsState()
    val snackBar = remember { SnackbarHostState() }

    LaunchedEffect(state) {
        if (state is UiState.Error) {
            snackBar.showSnackbar((state as UiState.Error).message)
            vm.clearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Профиль") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Редактировать")
                    }
                    IconButton(onClick = { vm.logout(onLoggedOut) }) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Выйти")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackBar) }
    ) { padding ->
        val userProfile = profile
        if (userProfile == null && state is UiState.Loading) {
            LoadingBlock(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
            )
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (!userProfile?.avatarUrl.isNullOrBlank()) {
                AsyncImage(
                    model = userProfile.avatarUrl,
                    contentDescription = "Аватар",
                    modifier = Modifier
                        .size(96.dp)
                        .align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            LabelValue("Телефон", userProfile?.phone.orEmpty())
            LabelValue("Username", userProfile?.username.orEmpty())
            LabelValue("Имя", userProfile?.name.orEmpty())
            LabelValue("Город", userProfile?.city ?: "—")
            LabelValue("Дата рождения", userProfile?.birthday ?: "—")
            LabelValue("Знак зодиака", zodiacForBirthday(userProfile?.birthday) ?: "—")
            LabelValue("О себе", userProfile?.about ?: "—")

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun LabelValue(label: String, value: String) {
    Text(text = "$label: $value")
    Spacer(modifier = Modifier.height(8.dp))
}
