package com.memorykeeper.journal.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.memorykeeper.journal.data.repository.JournalRepository

/**
 * Factory class for creating JournalListViewModel instances.
 * This factory provides the necessary dependencies (repository) to the ViewModel
 * and follows the ViewModelProvider.Factory pattern for proper dependency injection.
 *
 * @property repository The repository instance to be injected into the ViewModel
 */
class JournalListViewModelFactory(
    private val repository: JournalRepository
) : ViewModelProvider.Factory {
    
    /**
     * Creates a new instance of JournalListViewModel.
     * 
     * @param modelClass The class of the ViewModel to create
     * @return A new instance of JournalListViewModel
     * @throws IllegalArgumentException if the model class is not JournalListViewModel
     */
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(JournalListViewModel::class.java)) {
            return JournalListViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
