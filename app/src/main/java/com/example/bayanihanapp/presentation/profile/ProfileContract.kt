package com.example.bayanihanapp.presentation.profile

/**
 * State holding the data for the Profile Screen.
 */
data class ProfileState(
    val userName: String = "John Doe",
    val userEmail: String = "johndoe@example.com",
    val mealsSaved: Int = 0,
    val foodWasteReducedKg: Double = 0.0,
    val donationsMade: Int = 0,
    val isVendorModeEnabled: Boolean = false,
    val isGuestMode: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

/**
 * Intents/Actions triggered by the UI.
 */
sealed class ProfileAction {
    data object LoadProfile : ProfileAction()
    data class ToggleVendorMode(val isEnabled: Boolean) : ProfileAction()
    data object Logout : ProfileAction()
}

/**
 * One-shot events emitted by the ViewModel to the UI.
 */
sealed class ProfileEvent {
    data class ShowError(val message: String) : ProfileEvent()
    data object LogoutSuccess : ProfileEvent()
}
