package com.example.bayanihanapp.presentation.pantrymap

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.bayanihanapp.data.local.SessionManager
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

class PantryMapViewModel(
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _state = MutableStateFlow(PantryMapState.Content())
    val state: StateFlow<PantryMapState.Content> = _state.asStateFlow()

    private val _events = MutableSharedFlow<PantryMapEvent>()
    val events = _events.asSharedFlow()

    init {
        loadHardcodedData()
    }

    private fun loadHardcodedData() {
        _state.update { it.copy(isLoading = true) }
        
        val dummyData = listOf(
            PantryMapEntity.Pantry(
                id = UUID.randomUUID(),
                name = "St. Jude Comm. Pantry",
                organizerName = "Maria Santos",
                latitude = 14.5808,
                longitude = 120.9796,
                distanceKm = 0.2,
                inventoryStatus = "High Demand",
                isVerified = true
            ),
            PantryMapEntity.Farm(
                id = UUID.randomUUID(),
                name = "Green Valley Farm",
                organizerName = "Juan Dela Cruz",
                latitude = 14.5820,
                longitude = 120.9850,
                distanceKm = 1.5,
                isVerified = true
            ),
            PantryMapEntity.Pantry(
                id = UUID.randomUUID(),
                name = "Barangay 143 Pantry",
                organizerName = "Kagawad Reyes",
                latitude = 14.5750,
                longitude = 120.9780,
                distanceKm = 0.8,
                inventoryStatus = "Accepting Donations",
                isVerified = false
            )
        )

        _state.update { 
            it.copy(
                isLoading = false,
                entities = dummyData
            ) 
        }
    }

    fun onAction(action: PantryMapAction) {
        when (action) {
            is PantryMapAction.OnEntityClicked -> {
                _state.update { it.copy(selectedEntityId = action.id) }
            }
            PantryMapAction.OnDonateClicked -> {
                viewModelScope.launch {
                    if (sessionManager.isGuest()) {
                        _events.emit(PantryMapEvent.NavigateToProfileForAuth)
                    } else {
                        _events.emit(PantryMapEvent.NavigateToDonate)
                    }
                }
            }
            PantryMapAction.OnFarmsClicked -> {
                viewModelScope.launch {
                    if (sessionManager.isGuest()) {
                        _events.emit(PantryMapEvent.NavigateToProfileForAuth)
                    } else {
                        _events.emit(PantryMapEvent.NavigateToFarmsList)
                    }
                }
            }
            PantryMapAction.OnOrganizeClicked -> {
                viewModelScope.launch {
                    if (sessionManager.isGuest()) {
                        _events.emit(PantryMapEvent.NavigateToProfileForAuth)
                    } else {
                        _events.emit(PantryMapEvent.NavigateToOrganize)
                    }
                }
            }
        }
    }
}
