package com.example.bayanihanapp.presentation.register

import android.util.Patterns
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bayanihanapp.data.model.RegisterRequestDto
import com.example.bayanihanapp.core.util.PasswordHasher
import com.example.bayanihanapp.domain.repository.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the Register screen following MVI pattern.
 * Handles field updates, validation, and Supabase insertion.
 */
class RegisterViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RegisterState())
    val state: StateFlow<RegisterState> = _state.asStateFlow()

    private val _events = Channel<RegisterEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    fun onAction(action: RegisterAction) {
        when (action) {
            is RegisterAction.UpdateFullName -> {
                _state.update { it.copy(fullName = action.value, fullNameError = null) }
            }
            is RegisterAction.UpdateEmail -> {
                _state.update { it.copy(email = action.value, emailError = null) }
            }
            is RegisterAction.UpdatePassword -> {
                _state.update { it.copy(password = action.value, passwordError = null) }
            }
            is RegisterAction.UpdateRepeatPassword -> {
                _state.update { it.copy(repeatPassword = action.value, repeatPasswordError = null) }
            }
            is RegisterAction.UpdatePhoneNumber -> {
                // Only allow digits
                val filtered = action.value.filter { it.isDigit() }
                _state.update { it.copy(phoneNumber = filtered, phoneNumberError = null) }
            }
            is RegisterAction.TogglePasswordVisibility -> {
                _state.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
            }
            is RegisterAction.ToggleRepeatPasswordVisibility -> {
                _state.update { it.copy(isRepeatPasswordVisible = !it.isRepeatPasswordVisible) }
            }
            is RegisterAction.UpdateRole -> {
                _state.update { it.copy(selectedRole = action.role) }
            }
            is RegisterAction.Submit -> submitRegistration()
        }
    }

    private fun submitRegistration() {
        val current = _state.value

        // --- Validation ---
        var hasError = false

        if (current.fullName.isBlank()) {
            _state.update { it.copy(fullNameError = "Full name is required") }
            hasError = true
        }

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
        } else if (current.password.length < 6) {
            _state.update { it.copy(passwordError = "Password must be at least 6 characters") }
            hasError = true
        }

        if (current.repeatPassword.isBlank()) {
            _state.update { it.copy(repeatPasswordError = "Please confirm your password") }
            hasError = true
        } else if (current.password != current.repeatPassword) {
            _state.update { it.copy(repeatPasswordError = "Passwords do not match") }
            hasError = true
        }

        if (current.phoneNumber.isBlank()) {
            _state.update { it.copy(phoneNumberError = "Phone number is required") }
            hasError = true
        } else if (current.phoneNumber.length < 10) {
            _state.update { it.copy(phoneNumberError = "Enter a valid phone number (at least 10 digits)") }
            hasError = true
        }

        if (hasError) return

        // --- Submit to Supabase ---
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }

            val dto = RegisterRequestDto(
                fullName = current.fullName.trim(),
                emailAddress = current.email.trim(),
                passwordHash = current.password.trim(), //PasswordHasher.hash(current.password),
                phoneNumber = current.phoneNumber.toLong(),
                isActive = true,
                createdBy = current.email.trim()
            )

            authRepository.registerUser(dto, current.selectedRole.id)
                .onSuccess {
                    _state.update { it.copy(isLoading = false) }
                    _events.send(RegisterEvent.RegistrationSuccess)


                    _state.update { RegisterState() }
                }
                .onFailure { error ->
                    _state.update { it.copy(isLoading = false) }
                    _events.send(
                        RegisterEvent.RegistrationError(
                            error.message ?: "Registration failed. Please try again."
                        )
                    )
                }
        }
    }
}
