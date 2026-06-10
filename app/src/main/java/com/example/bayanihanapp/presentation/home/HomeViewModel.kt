package com.example.bayanihanapp.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bayanihanapp.R
import com.example.bayanihanapp.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.Calendar

class HomeViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<HomeEvent>()
    val events = _events.asSharedFlow()

    init {
        _state.update { it.copy(greeting = getDynamicGreeting()) }
        loadHardcodedData()
    }

    fun onAction(action: HomeAction) {
        when (action) {
            is HomeAction.FetchProfile -> fetchUserProfile(action.email)
        }
    }

    private fun fetchUserProfile(email: String) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            
            authRepository.getUserProfile(email)
                .onSuccess { profile ->
                    _state.update { 
                        it.copy(
                            isLoading = false,
                            userName = profile.fullName,
                            avatarUrl = profile.avatarUrl
                        ) 
                    }
                }
                .onFailure { error ->
                    _state.update { 
                        it.copy(
                            isLoading = false,
                            errorMessage = "Failed to load profile: ${error.message}",
                            userName = "User" // Fallback
                        ) 
                    }
                }
        }
    }

    private fun getDynamicGreeting(): String {
        val calendar = Calendar.getInstance()
        val hourOfDay = calendar.get(Calendar.HOUR_OF_DAY)

        return when (hourOfDay) {
            in 0..11 -> "Good morning"
            in 12..17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    private fun loadHardcodedData() {
        val dummyCategories = listOf(
            CategoryInfo(1, "Meals", R.drawable.ic_launcher_foreground), // Replace icons when setting up UI
            CategoryInfo(2, "Breads", R.drawable.ic_launcher_foreground),
            CategoryInfo(3, "Produce", R.drawable.ic_launcher_foreground),
            CategoryInfo(4, "Groceries", R.drawable.ic_launcher_foreground)
        )

        val dummyDeals = listOf(
            FoodDeal("1", "Surplus Rice Meals", "Aling Nena's Eatery", 100.0, 50.0, 2, false, "https://via.placeholder.com/150"),
            FoodDeal("2", "Assorted Breads", "Panaderia Corner", 80.0, 40.0, 5, false, "https://via.placeholder.com/150"),
            FoodDeal("3", "Fresh Veggie Pack", "Farmers Market", 150.0, 75.0, 8, false, "https://via.placeholder.com/150")
        )

        val dummyExpiring = listOf(
            FoodDeal("4", "Chicken Adobo Pack", "Tapsi Ni Juan", 120.0, 50.0, 1, true, "https://via.placeholder.com/150"),
            FoodDeal("5", "Fruit Salad", "Dessert Hub", 90.0, 45.0, 2, true, "https://via.placeholder.com/150")
        )

        _state.update {
            it.copy(
                categories = dummyCategories,
                nearbyDeals = dummyDeals,
                expiringSoon = dummyExpiring
            )
        }
    }
}
