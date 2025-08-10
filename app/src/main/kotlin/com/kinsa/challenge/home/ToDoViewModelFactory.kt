//package com.kinsa.challenge.home
//
//import androidx.lifecycle.ViewModel
//import androidx.lifecycle.ViewModelProvider
//import androidx.lifecycle.createSavedStateHandle
//import androidx.lifecycle.viewmodel.CreationExtras
//import com.kinsa.challenge.todo.TodoDao
//
//class ToDoViewModelFactory(private val todoDao: TodoDao) : ViewModelProvider.Factory {
//    override fun <T : ViewModel> create(modelClass: Class<T>, extras: CreationExtras): T {
//        if (modelClass.isAssignableFrom(ToDoViewModel::class.java)) {
//            @Suppress("UNCHECKED_CAST")
//            return ToDoViewModel(todoDao, extras.createSavedStateHandle()) as T
//        }
//        throw IllegalArgumentException("Unknown ViewModel class")
//    }
//}