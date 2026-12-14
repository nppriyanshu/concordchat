package com.example.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.entity.UserEntity
import com.example.data.repository.ConcordRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AuthUiState(
    val isRegisterMode: Boolean = false,
    val displayName: String = "",
    val username: String = "",
    val email: String = "",
    val identifier: String = "",
    val password: String = "",
    val selectedAvatarColor: Long = 0xFF5865F2,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

class AuthViewModel(
    private val repository: ConcordRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    val seededAccounts: StateFlow<List<UserEntity>> = repository.observeAllUsers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000L), emptyList())

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun setRegisterMode(register: Boolean) {
        _uiState.update { it.copy(isRegisterMode = register, errorMessage = null) }
    }

    fun onIdentifierChanged(value: String) {
        _uiState.update { it.copy(identifier = value, errorMessage = null) }
    }

    fun onDisplayNameChanged(value: String) {
        _uiState.update { it.copy(displayName = value, errorMessage = null) }
    }

    fun onUsernameChanged(value: String) {
        _uiState.update { it.copy(username = value, errorMessage = null) }
    }

    fun onEmailChanged(value: String) {
        _uiState.update { it.copy(email = value, errorMessage = null) }
    }

    fun onPasswordChanged(value: String) {
        _uiState.update { it.copy(password = value, errorMessage = null) }
    }

    fun onAvatarColorSelected(colorHex: Long) {
        _uiState.update { it.copy(selectedAvatarColor = colorHex) }
    }

    fun submit() {
        val state = _uiState.value
        if (state.isLoading) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (state.isRegisterMode) {
                repository.register(
                    displayName = state.displayName,
                    username = state.username,
                    email = state.email,
                    password = state.password,
                    avatarColorHex = state.selectedAvatarColor
                )
            } else {
                repository.signIn(
                    identifier = state.identifier,
                    password = state.password
                )
            }
            result.fold(
                onSuccess = {
                    _uiState.update { it.copy(isLoading = false, errorMessage = null) }
                },
                onFailure = { err ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = err.message ?: "Authentication failed."
                        )
                    }
                }
            )
        }
    }

    fun quickSignIn(userId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = repository.quickSignInAs(userId)
            result.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
            }.onSuccess {
                _uiState.update { it.copy(isLoading = false) }
            }
        }
    }
}
