---
name: android-state-management
description: >
  State management and Flow coroutines patterns for Android/KMP — StateFlow, SharedFlow, 
  MVI state updates, loading/error/empty states, coroutine scoping, and robust async data
  fetching. Use this skill whenever managing screen state, collecting flows, handling 
  loading/error UI states, launching coroutines from ViewModels, or deciding how to 
  expose and transform reactive data streams. Trigger on phrases like "StateFlow", 
  "SharedFlow", "loading state", "error state", "coroutine", "viewModelScope", 
  "flow", "collect", "state management", "MutableStateFlow", or "async fetch".
---

# Android State Management & Flow Coroutines

This skill defines the state management and Flow coroutine patterns used across the 
Bayanihan Pantry project. Follow these rules whenever writing or reviewing ViewModels, 
state classes, or async data fetching logic.

---

## 1. State Exposure Pattern

Always use `StateFlow` for UI state and `SharedFlow` for one-shot events.

```kotlin
class ExampleViewModel : ViewModel() {
    private val _state = MutableStateFlow(ExampleState())
    val state: StateFlow<ExampleState> = _state.asStateFlow()

    private val _events = MutableSharedFlow<ExampleEvent>()
    val events = _events.asSharedFlow()
}
```

**Rules:**
- Private mutable backing fields (`_state`, `_events`), public read-only exposed fields.
- Use `.asStateFlow()` and `.asSharedFlow()` to prevent external mutation.
- Never expose `MutableStateFlow` or `MutableSharedFlow` publicly.

---

## 2. State Updates

Use `.update {}` on `MutableStateFlow` for thread-safe atomic updates:

```kotlin
_state.update { it.copy(isLoading = true, errorMessage = null) }
```

**Rules:**
- Always use `.update {}` — never use `.value = ...` for state mutations.
- Always clear error state when starting a new operation.
- Always set loading to `false` in both success and failure branches.

---

## 3. Loading / Error / Empty States

Every data-fetching section of state must have dedicated loading and error fields.
Use granular per-section state instead of a single global `isLoading`:

```kotlin
data class HomeState(
    // Global profile loading
    val isLoading: Boolean = true,
    val errorMessage: String? = null,
    
    // Categories section
    val categories: List<CategoryInfo> = emptyList(),
    val isCategoriesLoading: Boolean = false,
    val categoriesError: String? = null,
    
    // Deals section
    val nearbyDeals: List<FoodDeal> = emptyList(),
    val isDealsLoading: Boolean = false,
    val dealsError: String? = null
)
```

**UI pattern for each section:**
```kotlin
when {
    state.isCategoriesLoading -> { /* Show CircularProgressIndicator */ }
    state.categoriesError != null -> { /* Show error message */ }
    state.categories.isEmpty() -> { /* Show "No data available" */ }
    else -> { /* Show the actual content */ }
}
```

**Rules:**
- Loading state defaults to `false` for optional sections, `true` for critical sections.
- Error state is always nullable `String?`, defaulting to `null`.
- Always handle all four UI states: loading, error, empty, and content.
- Use `CircularProgressIndicator` with the brand color for loading spinners.

---

## 4. Coroutine Scoping

All async work in ViewModels must use `viewModelScope.launch`:

```kotlin
private fun fetchData() {
    viewModelScope.launch {
        _state.update { it.copy(isLoading = true, errorMessage = null) }
        
        repository.getData()
            .onSuccess { data ->
                _state.update { it.copy(isLoading = false, items = data) }
            }
            .onFailure { error ->
                _state.update { 
                    it.copy(isLoading = false, errorMessage = "Failed: ${error.message}")
                }
            }
    }
}
```

**Rules:**
- Always use `viewModelScope` — never create raw `CoroutineScope` instances.
- Repository calls should use `withContext(Dispatchers.IO)` internally.
- ViewModel coroutines stay on `Dispatchers.Main` (the default for `viewModelScope`).
- Never call `runBlocking` from a ViewModel.

---

## 5. Result Pattern for Repository Calls

Use Kotlin's `Result<T>` wrapper for all repository return types:

```kotlin
// Domain repository interface
interface CategoryRepository {
    suspend fun getActiveCategories(): Result<List<CategoryResponseDto>>
}

// Implementation
override suspend fun getActiveCategories(): Result<List<CategoryResponseDto>> {
    return withContext(Dispatchers.IO) {
        try {
            val data = supabaseClient.from("table").select { ... }.decodeList<Dto>()
            Result.success(data)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
```

**Rules:**
- Always wrap the entire repository call in `try/catch` and return `Result`.
- Use `.onSuccess {}` and `.onFailure {}` in the ViewModel for clean branching.
- Never let exceptions propagate uncaught from repositories.

---

## 6. Flow Collection in Composables

Use `collectAsState()` for `StateFlow` and `LaunchedEffect` for `SharedFlow` events:

```kotlin
@Composable
fun ExampleScreen(viewModel: ExampleViewModel) {
    val state by viewModel.state.collectAsState()
    
    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is ExampleEvent.ShowSnackbar -> { /* handle */ }
            }
        }
    }
}
```

**Rules:**
- `StateFlow` → `collectAsState()` — recomposes on every state change.
- `SharedFlow` → `LaunchedEffect(Unit)` with `.collect {}` — for one-shot events only.
- Never collect flows inside `onClick` or other callback lambdas.

---

## 7. When to Use Flow vs. Simple Suspend

| Scenario | Use |
|---|---|
| One-time data fetch (e.g., load profile) | `suspend fun` returning `Result<T>` |
| Continuous data stream (e.g., real-time updates) | `Flow<T>` |
| UI state | `StateFlow<State>` |
| One-shot navigation/snackbar events | `SharedFlow<Event>` |

**Rules:**
- Do NOT use `Flow` for simple one-time data fetches — a `suspend fun` suffices.
- Use `Flow` only when the data source emits multiple values over time.
- Use `StateFlow` exclusively for screen state (not `LiveData`, not `mutableStateOf` in ViewModel).
