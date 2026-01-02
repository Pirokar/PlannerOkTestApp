package com.example.planneroktest.ui.profile

import android.app.DatePickerDialog
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import com.example.planneroktest.util.UiState
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    onBack: () -> Unit,
    onSaved: () -> Unit,
    vm: EditProfileViewModel = hiltViewModel()
) {
    val ctx = LocalContext.current
    val initial by vm.initial.collectAsState()
    val name by vm.name.collectAsState()
    val city by vm.city.collectAsState()
    val birthday by vm.birthday.collectAsState()
    val about by vm.about.collectAsState()
    val avatarUri by vm.avatarUri.collectAsState()
    val state by vm.state.collectAsState()

    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state) {
        if (state is UiState.Error) {
            snackbar.showSnackbar((state as UiState.Error).message)
            vm.clearError()
        }
    }

    val imagePicker =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            vm.setAvatar(uri, ctx.contentResolver, ctx)
        }

    fun openDatePicker() {
        val today = runCatching { LocalDate.parse(birthday) }.getOrNull() ?: LocalDate.now()
        DatePickerDialog(
            ctx,
            { _, y, m, d ->
                val month = (m + 1).toString().padStart(2, '0')
                val day = d.toString().padStart(2, '0')
                vm.setBirthday("$y-$month-$day")
            },
            today.year,
            today.monthValue - 1,
            today.dayOfMonth
        ).show()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Редактировать профиль") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { vm.save(onSaved) },
                        enabled = state !is UiState.Loading
                    ) {
                        Icon(Icons.Default.Check, contentDescription = "Сохранить")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbar) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (!avatarUri.isNullOrBlank()) {
                AsyncImage(
                    model = avatarUri,
                    contentDescription = "Аватар",
                    modifier = Modifier
                        .size(96.dp)
                        .align(Alignment.CenterHorizontally)
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Button(onClick = { imagePicker.launch("image/*") }) {
                Icon(Icons.Default.Image, contentDescription = null)
                Spacer(modifier = Modifier.size(8.dp))
                Text("Выбрать аватар")
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text("Телефон: ${initial?.phone ?: "—"}")
            Text("Username: ${initial?.username ?: "—"}")
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = name,
                onValueChange = vm::setName,
                label = { Text("Имя") },
                singleLine = true
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = city,
                onValueChange = vm::setCity,
                label = { Text("Город") },
                singleLine = true
            )
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = birthday,
                onValueChange = vm::setBirthday,
                label = { Text("Дата рождения (YYYY-MM-DD)") },
                trailingIcon = {
                    IconButton(onClick = { openDatePicker() }) {
                        Icon(
                            Icons.Default.DateRange,
                            contentDescription = "Выбрать дату"
                        )
                    }
                },
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = about,
                onValueChange = vm::setAbout,
                label = { Text("О себе") },
                minLines = 3
            )

            if (state is UiState.Loading) {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Сохраняем...")
            }
        }
    }
}
