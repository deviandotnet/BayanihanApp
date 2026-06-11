package com.example.bayanihanapp.presentation.login

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bayanihanapp.core.util.PasswordHasher
import com.example.bayanihanapp.data.local.SessionManager
import com.example.bayanihanapp.domain.repository.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the Login screen following MVI pattern.
 * Hashes the input password and compares it with the stored hash from Supabase.
 */
class LoginViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    private val _events = Channel<LoginEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onAction(action: LoginAction) {
        when (action) {
            is LoginAction.UpdateEmail -> {
                _state.update { it.copy(email = action.value, emailError = null) }
            }
            is LoginAction.UpdatePassword -> {
                _state.update { it.copy(password = action.value, passwordError = null) }
            }
            is LoginAction.TogglePasswordVisibility -> {
                _state.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            }
            is LoginAction.ToggleRememberMe -> {
                _state.update { it.copy(rememberMe = action.value) }
            }
            is LoginAction.Submit -> submitLogin()
            is LoginAction.ContinueAsGuest -> continueAsGuest()
        }
    }

    private fun continueAsGuest() {
        sessionManager.saveGuestSession()
        viewModelScope.launch {
            _events.send(LoginEvent.GuestLoginSuccess)
        }
    }

    private fun submitLogin() {
        val current = _state.value

        // --- Validation ---
        var hasError = false

        if (current.email.isBlank()) {
            _state.update { it.copy(emailError = "Email is required") }
            hasError = true
        } else if (!Patterns.EMAIL_ADDRESS.matcher(current.email).matches()) {
            _state.update { it.copy(emailError = "Enter a valid email address") }
            hasError = true
        }

        if (current.password.isBlank()) {
            _state.update { it.copy(passwordError = "Password is required") }
            hasError = true
        }

        if (hasError) return

        // --- Authenticate ---
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            authRepository.getStoredPasswordHash(current.email.trim())
                .onSuccess { storedHash ->
                    val isValid = PasswordHasher.verify(current.password, storedHash)

                    if (isValid) {
                        if (current.rememberMe) {
                            sessionManager.saveSession(current.email.trim())
                        }
                        _state.update { it.copy(isLoading = false) }
                        _events.send(LoginEvent.LoginSuccess)
                    } else {
                        _state.update {
                            it.copy(
                                isLoading = false,
                                passwordError = "Incorrect password"
                            )
                        }
                        _events.send(LoginEvent.LoginError("Incorrect password"))
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            emailError = "Account not found or network error"
                        )
                    }
                    _events.send(
                        LoginEvent.LoginError(
                            error.message ?: "Login failed. Please try again."
                        )
                    )
                }
        }
    }
}
