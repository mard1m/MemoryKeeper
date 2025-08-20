package com.memorykeeper.journal.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.memorykeeper.journal.data.repository.JournalRepository

/**
 * Factory class for creating AddEditEntryViewModel instances.
 * This factory provides the necessary dependencies (repository) to the ViewModel
 * and follows the ViewModelProvider.Factory pattern for proper dependency injection.
 *
 * @property repository The repository instance to be injected into the ViewModel
 */
class AddEditEntryViewModelFactory(
    private val repository: JournalRepository
) : ViewModelProvider.Factory {
    
    /**
     * Creates a new instance of AddEditEntryViewModel.
     * 
     * @param modelClass The class of the ViewModel to create
     * @return A new instance of AddEditEntryViewModel
     * @throws IllegalArgumentException if the model class is not AddEditEntryViewModel
     */
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(AddEditEntryViewModel::class.java)) {
            return AddEditEntryViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
