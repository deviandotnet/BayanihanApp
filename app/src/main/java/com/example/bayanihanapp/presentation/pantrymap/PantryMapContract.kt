package com.example.bayanihanapp.presentation.pantrymap



sealed interface PantryMapState {
    val isLoading: Boolean
    val error: String?
    val entities: List<PantryMapEntity>

    data class Content(
        override val isLoading: Boolean = false,
        override val error: String? = null,
        override val entities: List<PantryMapEntity> = emptyList(),
        val selectedEntityId: java.util.UUID? = null
    ) : PantryMapState
}

sealed interface PantryMapAction {
    data class OnEntityClicked(val id: java.util.UUID) : PantryMapAction
    object OnDonateClicked : PantryMapAction
    object OnOrganizeClicked : PantryMapAction
    object OnFarmsClicked : PantryMapAction
}

sealed interface PantryMapEvent {
    data class ShowToast(val message: String) : PantryMapEvent
    object NavigateToDonate : PantryMapEvent
    object NavigateToOrganize : PantryMapEvent
    object NavigateToFarmsList : PantryMapEvent
    object NavigateToProfileForAuth : PantryMapEvent
}
