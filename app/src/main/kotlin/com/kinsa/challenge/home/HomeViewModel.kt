package com.kinsa.challenge.home

import TODOItem
import androidx.compose.animation.core.copy
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.map

class HomeViewModel(private val todoItemFetcher: TODOITemFetcher = TODOItemFetcherImpl()) : ViewModel() {

    // Private MutableLiveData that can be modified within the ViewModel
    private val _todoItems = MutableLiveData<List<TODOItem>>()

    // Public LiveData that is exposed to the UI and cannot be modified externally
    val todoItems: LiveData<List<TODOItem>> = _todoItems

    init {
        loadTodoItems()
    }

    private fun loadTodoItems() {
        // This is where you would typically fetch data from a repository, database, or network
        // For now, let's use some sample data
        val sampleItems = listOf(
            TODOItem("Buy groceries"),
            TODOItem("Finish Compose tutorial", isComplete = true),
            TODOItem("Walk the dog")
        )
        _todoItems.value = sampleItems
    }

    // Example function to add a new TODO item (you can expand on this)
    fun addTodoItem(title: String) {
        val currentList = _todoItems.value ?: emptyList()
        val newItem = TODOItem(title)
        _todoItems.value = currentList + newItem
    }

    fun toggleTodoItemCompletion(index: Int) {
        val currentList = _todoItems.value ?: emptyList()

        if(index < currentList.count()) {
            val tempList = currentList.toMutableList()

            val itemToUpdate: TODOItem = tempList[index]
            val newItem = TODOItem(itemToUpdate.title, !itemToUpdate.isComplete)
            tempList[index] = newItem

            _todoItems.value = tempList
        }

        //TODO: Throw? Log error in analytics
    }
}