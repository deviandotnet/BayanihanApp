package com.example.bayanihanapp.presentation.register

import com.example.bayanihanapp.domain.model.UserRole

/**
 * MVI State for the Register screen.
 */
data class RegisterState(
    val fullName: String = "",
    val email: String = "",
    val password: String = "",
    val repeatPassword: String = "",
    val phoneNumber: String = "",
    val isPasswordVisible: Boolean = false,
    val isRepeatPasswordVisible: Boolean = false,
    val selectedRole: UserRole = UserRole.CONSUMER, // Default role
    val isLoading: Boolean = false,

    // Validation error messages (null = no error)
    val fullNameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    val repeatPasswordError: String? = null,
    val phoneNumberError: String? = null
)

/**
 * MVI Actions (user intents) for the Register screen.
 */
sealed interface RegisterAction {
    data class UpdateFullName(val value: String) : RegisterAction
    data class UpdateEmail(val value: String) : RegisterAction
    data class UpdatePassword(val value: String) : RegisterAction
    data class UpdateRepeatPassword(val value: String) : RegisterAction
    data class UpdatePhoneNumber(val value: String) : RegisterAction
    data class UpdateRole(val role: UserRole) : RegisterAction
    data object TogglePasswordVisibility : RegisterAction
    data object ToggleRepeatPasswordVisibility : RegisterAction
    data object Submit : RegisterAction
}

/**
 * MVI one-shot Events emitted from the ViewModel to the UI.
 */
sealed interface RegisterEvent {
    data object RegistrationSuccess : RegisterEvent
    data class RegistrationError(val message: String) : RegisterEvent
}
