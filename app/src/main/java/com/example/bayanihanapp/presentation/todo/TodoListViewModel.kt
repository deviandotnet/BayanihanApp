package com.example.bayanihanapp.presentation.todo

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bayanihanapp.domain.repository.TodoRepository
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * ViewModel for the Todo list screen following MVI pattern.
 * - Exposes [state] as an immutable StateFlow for the UI to observe.
 * - Receives user intents via [onAction].
 * - Emits one-shot events via [events].
 */
class TodoListViewModel(
    private val repository: TodoRepository
) : ViewModel() {

    private val _state = MutableStateFlow(TodoListState())
    val state: StateFlow<TodoListState> = _state.asStateFlow()

    private val _events = Channel<TodoListEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    init {
        onAction(TodoListAction.LoadTodos)
    }

    fun onAction(action: TodoListAction) {
        when (action) {
            is TodoListAction.LoadTodos -> loadTodos()
            is TodoListAction.Retry -> loadTodos()
        }
    }

    private fun loadTodos() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }

            repository.getTodos()
                .onSuccess { items ->
                    _state.update {
                        it.copy(isLoading = false, items = items)
                    }
                }
                .onFailure { error ->
                    _state.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = error.message ?: "Unknown error"
                        )
                    }
                    _events.send(
                        TodoListEvent.ShowError(error.message ?: "Failed to load todos")
                    )
                }
        }
    }
}
