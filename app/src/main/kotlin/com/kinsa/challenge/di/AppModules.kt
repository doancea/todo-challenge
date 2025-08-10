package com.kinsa.challenge.di

// In AppModules.kt (e.g., in a 'di' package)

import androidx.lifecycle.SavedStateHandle
import com.kinsa.challenge.data.AppDatabase
import com.kinsa.challenge.todo.ToDoViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val databaseModule = module {
    single { AppDatabase.getDatabase(androidContext()) }

    single { get<AppDatabase>().todoDao() }

}

val viewModelModule = module {
    viewModel { (handle: SavedStateHandle) -> // Koin can inject SavedStateHandle
        ToDoViewModel(
            todoDao = get(), // Koin injects TodoDao from databaseModule
            savedStateHandle = handle
        )
    }
}


val appModules = listOf(databaseModule, viewModelModule)