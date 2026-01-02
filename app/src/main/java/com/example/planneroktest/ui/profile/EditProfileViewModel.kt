package com.example.planneroktest.ui.profile

import android.content.ContentResolver
import android.content.Context
import android.net.Uri
import android.util.Base64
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
import java.io.File
import java.util.Locale

@HiltViewModel
class EditProfileViewModel @Inject constructor(
    private val repo: ProfileRepository
) : ViewModel() {

    private val _initial = MutableStateFlow<UserProfile?>(null)
    val initial: StateFlow<UserProfile?> = _initial

    private val _name = MutableStateFlow("")
    val name: StateFlow<String> = _name

    private val _city = MutableStateFlow("")
    val city: StateFlow<String> = _city

    private val _birthday = MutableStateFlow("")
    val birthday: StateFlow<String> = _birthday

    private val _about = MutableStateFlow("")
    val about: StateFlow<String> = _about

    private val _avatarUri = MutableStateFlow<String?>(null)
    val avatarUri: StateFlow<String?> = _avatarUri

    private var avatarFileName: String? = null
    private var avatarBase64: String? = null
    private var avatarLocalUri: String? = null

    private val _state = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val state: StateFlow<UiState<Unit>> = _state

    init {
        viewModelScope.launch {
            val cached = repo.getCached()
            _initial.value = cached
            _name.value = cached?.name.orEmpty()
            _city.value = cached?.city.orEmpty()
            _birthday.value = cached?.birthday.orEmpty()
            _about.value = cached?.about.orEmpty()
            _avatarUri.value = cached?.avatarUrl
        }
    }

    fun setName(v: String) {
        _name.value = v
    }

    fun setCity(v: String) {
        _city.value = v
    }

    fun setBirthday(v: String) {
        _birthday.value = v
    }

    fun setAbout(v: String) {
        _about.value = v
    }

    fun setAvatar(uri: Uri?, resolver: ContentResolver, context: Context) {
        if (uri == null) return
        viewModelScope.launch {
            runCatching {
                resolver.openInputStream(uri)?.use { it.readBytes() }
                    ?: error("Не удалось прочитать файл")
            }.onSuccess { bytes ->
                avatarBase64 = Base64.encodeToString(bytes, Base64.NO_WRAP)
                val ext = guessImageExtension(uri, resolver)
                val file = File(context.filesDir, "avatar_${System.currentTimeMillis()}.$ext")
                file.outputStream().use { it.write(bytes) }
                avatarLocalUri = Uri.fromFile(file).toString()

                _avatarUri.value = avatarLocalUri
                avatarFileName = file.name.takeLast(50)
            }.onFailure {
                avatarBase64 = null
                avatarFileName = null
                avatarLocalUri = null
                _avatarUri.value = uri.toString()
            }
        }
    }

    private fun guessImageExtension(uri: Uri, resolver: ContentResolver): String {
        val mime = resolver.getType(uri).orEmpty().lowercase(Locale.US)
        return when {
            mime.contains("png") -> "png"
            mime.contains("webp") -> "webp"
            mime.contains("gif") -> "gif"
            mime.contains("jpeg") || mime.contains("jpg") -> "jpg"
            else -> "jpg"
        }
    }

    fun save(onSaved: () -> Unit) {
        val n = _name.value.trim()
        if (n.isBlank()) {
            _state.value = UiState.Error("Имя не может быть пустым.")
            return
        }
        viewModelScope.launch {
            _state.value = UiState.Loading
            runCatching {
                repo.update(
                    name = n,
                    city = _city.value.trim().ifBlank { null },
                    birthday = _birthday.value.trim().ifBlank { null },
                    about = _about.value.trim().ifBlank { null },
                    avatarFileName = avatarFileName,
                    avatarBase64 = avatarBase64,
                    avatarLocalUri = avatarLocalUri
                )
            }.onSuccess {
                _state.value = UiState.Success(Unit)
                onSaved()
            }.onFailure {
                _state.value = UiState.Error(it.toUserMessage())
            }
        }
    }

    fun clearError() {
        if (_state.value is UiState.Error) _state.value = UiState.Idle
    }
}
