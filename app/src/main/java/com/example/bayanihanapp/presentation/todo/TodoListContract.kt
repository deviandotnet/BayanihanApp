package com.example.bayanihanapp.presentation.todo

import com.example.bayanihanapp.domain.model.TodoItem

/**
 * MVI State for the Todo list screen.
 */
data class TodoListState(
    val isLoading: Boolean = true,
    val items: List<TodoItem> = emptyList(),
    val errorMessage: String? = null
)

/**
 * MVI Actions (user intents) for the Todo list screen.
 */
sealed interface TodoListAction {
    data object LoadTodos : TodoListAction
    data object Retry : TodoListAction
}

/**
 * MVI one-shot Events emitted from the ViewModel to the UI.
 */
sealed interface TodoListEvent {
    data class ShowError(val message: String) : TodoListEvent
}
