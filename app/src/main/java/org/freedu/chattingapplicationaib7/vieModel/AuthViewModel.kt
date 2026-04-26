package org.freedu.chattingapplicationaib7.vieModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseUser

import kotlinx.coroutines.launch
import org.freedu.chattingapplicationaib7.repo.AuthRepository

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    data class Success(val user: FirebaseUser) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    private val _authState = MutableLiveData<AuthState>(AuthState.Idle)
    val authState: LiveData<AuthState> = _authState

    fun isLoggedIn() = repository.isLoggedIn()

    // ── Login ─────────────────────────────────────────────────
    fun login(email: String, password: String) {
        if (!validateLoginInput(email, password)) return

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = repository.login(email, password)
            _authState.value = if (result.isSuccess) {
                AuthState.Success(result.getOrThrow())
            } else {
                AuthState.Error(result.exceptionOrNull()?.message ?: "Login failed")
            }
        }
    }

    // ── Register ──────────────────────────────────────────────
    fun register(name: String, bio: String, email: String, password: String, confirmPassword: String) {
        if (!validateRegisterInput(name, email, password, confirmPassword)) return

        _authState.value = AuthState.Loading
        viewModelScope.launch {
            val result = repository.register(name, bio, email, password)
            _authState.value = if (result.isSuccess) {
                AuthState.Success(result.getOrThrow())
            } else {
                AuthState.Error(result.exceptionOrNull()?.message ?: "Registration failed")
            }
        }
    }

    // ── Logout ────────────────────────────────────────────────
    fun logout() {
        viewModelScope.launch { repository.logout() }
    }

    // ── Validation ────────────────────────────────────────────
    private fun validateLoginInput(email: String, password: String): Boolean {
        return when {
            email.isBlank() -> {
                _authState.value = AuthState.Error("Email cannot be empty")
                false
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                _authState.value = AuthState.Error("Enter a valid email address")
                false
            }
            password.isBlank() -> {
                _authState.value = AuthState.Error("Password cannot be empty")
                false
            }
            password.length < 6 -> {
                _authState.value = AuthState.Error("Password must be at least 6 characters")
                false
            }
            else -> true
        }
    }

    private fun validateRegisterInput(
        name: String,
        email: String,
        password: String,
        confirmPassword: String
    ): Boolean {
        return when {
            name.isBlank() -> {
                _authState.value = AuthState.Error("Name cannot be empty")
                false
            }
            email.isBlank() -> {
                _authState.value = AuthState.Error("Email cannot be empty")
                false
            }
            !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                _authState.value = AuthState.Error("Enter a valid email address")
                false
            }
            password.length < 6 -> {
                _authState.value = AuthState.Error("Password must be at least 6 characters")
                false
            }
            password != confirmPassword -> {
                _authState.value = AuthState.Error("Passwords do not match")
                false
            }
            else -> true
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}