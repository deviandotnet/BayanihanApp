package com.example.bayanihanapp.presentation.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bayanihanapp.data.local.SessionManager
import com.example.bayanihanapp.domain.repository.AuthRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the Profile screen following the MVI pattern.
 */
class ProfileViewModel(
    private val authRepository: AuthRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow(ProfileState())
    val state: StateFlow<ProfileState> = _state.asStateFlow()

    private val _events = Channel<ProfileEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        onAction(ProfileAction.LoadProfile)
    }

    fun onAction(action: ProfileAction) {
        when (action) {
            is ProfileAction.LoadProfile -> loadProfileData()
            is ProfileAction.ToggleVendorMode -> {
                _state.update { it.copy(isVendorModeEnabled = action.isEnabled) }
            }
            is ProfileAction.Logout -> performLogout()
        }
    }

    private fun loadProfileData() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            
            if (sessionManager.isGuest()) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        isGuestMode = true
                    )
                }
                return@launch
            }

            val email = sessionManager.getUserEmail()
            if (email == null) {
                // Should not happen if logged in correctly, but fallback
                _state.update { it.copy(isLoading = false, isGuestMode = true) }
                return@launch
            }

            authRepository.getUserProfile(email)
                .onSuccess { profile ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isGuestMode = false,
                            userName = profile.fullName,
                            userEmail = email,
                            // Keeping hardcoded impact stats for now as requested
                            mealsSaved = 42,
                            foodWasteReducedKg = 15.5,
                            donationsMade = 12
                        )
                    }
                }
                .onFailure {
                    // Fallback to placeholder if network fails
                    _state.update {
                        it.copy(
                            isLoading = false,
                            isGuestMode = false,
                            userName = "User",
                            userEmail = email,
                            mealsSaved = 42,
                            foodWasteReducedKg = 15.5,
                            donationsMade = 12
                        )
                    }
                }
        }
    }

    private fun performLogout() {
        sessionManager.clearSession()
        viewModelScope.launch {
            _events.send(ProfileEvent.LogoutSuccess)
        }
    }
}
