package com.kinsa.challenge.todo

import android.os.Parcelable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.parcelize.Parcelize
import kotlin.collections.emptyList

@Parcelize
data class ToDoUIState(
    val toDoItems: List<ToDoItem> = emptyList(),
    val initialLoad: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
): Parcelable

class ToDoViewModel(private val todoDao: TodoDao, private val savedStateHandle: SavedStateHandle) : ViewModel() {
    companion object {
        private const val TODO_ITEMS_KEY = "todoItemsStateFlow" // Different key for clarity
    }


    private val _uiState = MutableStateFlow(
        savedStateHandle.get<ToDoUIState>(TODO_ITEMS_KEY) ?: ToDoUIState(isLoading = true)
    )

    val uiState: StateFlow<ToDoUIState> = _uiState.asStateFlow()


    init {
        // Persist state to SavedStateHandle whenever it changes
        viewModelScope.launch {
            _uiState.collect { currentState ->
                savedStateHandle[TODO_ITEMS_KEY] = currentState
            }
        }
    }

    fun loadTodoItems() {
        viewModelScope.launch {
            if (!_uiState.value.initialLoad) {
                todoDao.getAllTodos()
                    .catch { e ->
                        _uiState.update { currentState -> currentState.copy(error = e.message) }
                    }
                    .collect { todoItems ->
                        _uiState.update { currentState ->
                            currentState.copy(
                                toDoItems = todoItems,
                                isLoading = false,
                                initialLoad = true
                            )
                        }
                    }
            }
        }
    }

    fun addTodoItem(title: String) {
        if(title.isBlank()) return

        viewModelScope.launch {
            val newItem = ToDoItem(title = title)
            todoDao.insertTodo(newItem)
        }
    }

    fun toggleTodoItemCompletionStatus(index: Int, item: ToDoItem) {
        val todoList = _uiState.value.toDoItems.toMutableList()

        val updatedItem = item.copy(isComplete = !item.isComplete)
        todoList[index] = updatedItem

        if(index < todoList.count()) {
            _uiState.update { currentState ->
                currentState.copy(
                    toDoItems = todoList
                )
            }
        }

        //TODO: Throw? Log error in analytics
    }
}