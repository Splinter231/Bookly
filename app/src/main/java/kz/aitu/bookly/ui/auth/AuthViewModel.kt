package kz.aitu.bookly.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kz.aitu.bookly.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeout
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val authRepository: AuthRepository
) : ViewModel() {

    val currentUser = authRepository.currentUser
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState

    fun signIn(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _authState.value = AuthState.Error("Please fill all fields")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                // Добавляем таймаут 15 секунд
                withTimeout(15000) {
                    authRepository.signIn(email, pass).fold(
                        onSuccess = { _authState.value = AuthState.Success },
                        onFailure = { _authState.value = AuthState.Error(it.message ?: "Login failed") }
                    )
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Timeout: Check your internet or Firebase SHA-1 config")
            }
        }
    }

    fun signUp(email: String, pass: String) {
        if (email.isBlank() || pass.length < 6) {
            _authState.value = AuthState.Error("Password must be at least 6 characters")
            return
        }
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            try {
                withTimeout(15000) {
                    authRepository.signUp(email, pass).fold(
                        onSuccess = { _authState.value = AuthState.Success },
                        onFailure = { _authState.value = AuthState.Error(it.message ?: "Registration failed") }
                    )
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error("Timeout: Check your SHA-1 fingerprint in Firebase")
            }
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}
