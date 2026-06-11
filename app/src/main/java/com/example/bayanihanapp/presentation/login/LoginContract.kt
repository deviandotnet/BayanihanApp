package com.example.bayanihanapp.presentation.login

/**
 * MVI State for the Login screen.
 */
data class LoginState(
    val email: String = "",
    val password: String = "",
    val isPasswordVisible: Boolean = false,
    val rememberMe: Boolean = false,
    val isLoading: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null
)

/**
 * MVI Actions (user intents) for the Login screen.
 */
sealed interface LoginAction {
    data class UpdateEmail(val value: String) : LoginAction
    data class UpdatePassword(val value: String) : LoginAction
    data object TogglePasswordVisibility : LoginAction
    data class ToggleRememberMe(val value: Boolean) : LoginAction
    data object Submit : LoginAction
    data object ContinueAsGuest : LoginAction
}

/**
 * MVI one-shot Events emitted from the ViewModel to the UI.
 */
sealed interface LoginEvent {
    data object LoginSuccess : LoginEvent
    data class LoginError(val message: String) : LoginEvent
    data object GuestLoginSuccess : LoginEvent
}
