package com.kinsa.challenge.home

import TODOItem
import android.os.Parcelable
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.kinsa.challenge.todo.TODOITemFetcher
import com.kinsa.challenge.todo.TODOItemFetcherImpl
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.parcelize.Parcelize
import kotlin.collections.emptyList

@Parcelize
data class ToDoUIState(
    val todoItems: List<TODOItem> = emptyList(),
    val initialLoad: Boolean = false,
    val isLoading: Boolean = false,
    val error: String? = null
): Parcelable

class HomeViewModel(private val savedStateHandle: SavedStateHandle) : ViewModel() {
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

        // This is where you would typically fetch data from a repository, database, or network
        // For now, let's use some sample data
        if(!_uiState.value.initialLoad) {
            val sampleItems = listOf(
                TODOItem("Buy groceries"),
                TODOItem("Finish Compose tutorial", isComplete = true),
                TODOItem("Walk the dog")
            )
            _uiState.update { currentState ->
                currentState.copy(
                    todoItems = sampleItems,
                    isLoading = false,
                    initialLoad = true
                )
            }
        }
    }

    // Example function to add a new
//    fun addTodoItem(title: String) {
//        val currentList = _uiState.value
//        val newItem = TODOItem(title)
//        _uiState.value.todoItems
//    }

    fun updateTodoItemCompletionStatus(index: Int, item: TODOItem) {
        val currentList = _uiState.value.todoItems

        val tempList = currentList.toMutableList()

        val itemToUpdate: TODOItem = tempList[index]
        val updatedItem = itemToUpdate.copy(isComplete = !itemToUpdate.isComplete)
        tempList[index] = updatedItem

        if(index < currentList.count()) {
            _uiState.update { currentState ->
                currentState.copy(
                    todoItems = tempList
                )
            }
        }

        //TODO: Throw? Log error in analytics
    }
}