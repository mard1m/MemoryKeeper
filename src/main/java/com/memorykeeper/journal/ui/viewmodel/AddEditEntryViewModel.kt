package com.memorykeeper.journal.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memorykeeper.journal.data.JournalEntry
import com.memorykeeper.journal.data.repository.JournalRepository
import kotlinx.coroutines.launch
import java.util.Date

/**
 * ViewModel for adding and editing journal entries.
 * This class manages the UI state and business logic for creating new entries
 * and modifying existing ones. It handles form validation and database operations.
 *
 * @property repository The repository for data operations
 */
class AddEditEntryViewModel(private val repository: JournalRepository) : ViewModel() {
    
    /**
     * LiveData for the current entry being edited.
     */
    private val _entry = MutableLiveData<JournalEntry?>()
    val entry: LiveData<JournalEntry?> = _entry
    
    /**
     * LiveData indicating if the entry is being saved.
     */
    private val _isSaving = MutableLiveData<Boolean>()
    val isSaving: LiveData<Boolean> = _isSaving
    
    /**
     * LiveData indicating if the save operation was successful.
     */
    private val _saveResult = MutableLiveData<SaveResult>()
    val saveResult: LiveData<SaveResult> = _saveResult
    
    /**
     * LiveData for form validation errors.
     */
    private val _validationErrors = MutableLiveData<List<ValidationError>>()
    val validationErrors: LiveData<List<ValidationError>> = _validationErrors
    
    /**
     * Current form data.
     */
    private var currentTitle = ""
    private var currentContent = ""
    private var currentImagePath: String? = null
    private var currentMood = 3
    private var currentCategory = "General"
    
    /**
     * Load an existing entry for editing.
     * 
     * @param entryId The ID of the entry to load
     */
    fun loadEntry(entryId: Long) {
        viewModelScope.launch {
            repository.getEntryById(entryId).observeForever { entry ->
                _entry.value = entry
                entry?.let {
                    currentTitle = it.title
                    currentContent = it.content
                    currentImagePath = it.imagePath
                    currentMood = it.mood
                    currentCategory = it.category
                }
            }
        }
    }
    
    /**
     * Update the title field.
     * 
     * @param title The new title
     */
    fun updateTitle(title: String) {
        currentTitle = title
    }
    
    /**
     * Update the content field.
     * 
     * @param content The new content
     */
    fun updateContent(content: String) {
        currentContent = content
    }
    
    /**
     * Update the image path.
     * 
     * @param imagePath The new image path
     */
    fun updateImagePath(imagePath: String?) {
        currentImagePath = imagePath
    }
    
    /**
     * Update the mood.
     * 
     * @param mood The new mood value (1-5)
     */
    fun updateMood(mood: Int) {
        currentMood = mood
    }
    
    /**
     * Update the category.
     * 
     * @param category The new category
     */
    fun updateCategory(category: String) {
        currentCategory = category
    }
    
    /**
     * Save the current entry (create new or update existing).
     */
    fun saveEntry() {
        if (!validateForm()) {
            return
        }
        
        _isSaving.value = true
        
        viewModelScope.launch {
            try {
                val entry = _entry.value
                val currentDate = Date()
                
                val entryToSave = if (entry != null) {
                    // Update existing entry
                    entry.copy(
                        title = currentTitle,
                        content = currentContent,
                        imagePath = currentImagePath,
                        mood = currentMood,
                        category = currentCategory,
                        updatedAt = currentDate
                    )
                } else {
                    // Create new entry
                    JournalEntry(
                        title = currentTitle,
                        content = currentContent,
                        imagePath = currentImagePath,
                        mood = currentMood,
                        category = currentCategory,
                        createdAt = currentDate,
                        updatedAt = currentDate
                    )
                }
                
                if (entry != null) {
                    repository.updateEntry(entryToSave)
                } else {
                    repository.insertEntry(entryToSave)
                }
                
                _saveResult.value = SaveResult.Success
            } catch (e: Exception) {
                _saveResult.value = SaveResult.Error(e.message ?: "Unknown error occurred")
            } finally {
                _isSaving.value = false
            }
        }
    }
    
    /**
     * Validate the form data.
     * 
     * @return true if validation passes, false otherwise
     */
    private fun validateForm(): Boolean {
        val errors = mutableListOf<ValidationError>()
        
        if (currentTitle.trim().isEmpty()) {
            errors.add(ValidationError.TITLE_EMPTY)
        }
        
        if (currentContent.trim().isEmpty()) {
            errors.add(ValidationError.CONTENT_EMPTY)
        }
        
        if (currentTitle.length > 100) {
            errors.add(ValidationError.TITLE_TOO_LONG)
        }
        
        if (currentContent.length > 10000) {
            errors.add(ValidationError.CONTENT_TOO_LONG)
        }
        
        _validationErrors.value = errors
        return errors.isEmpty()
    }
    
    /**
     * Clear validation errors.
     */
    fun clearValidationErrors() {
        _validationErrors.value = emptyList()
    }
    
    /**
     * Get the current form data.
     * 
     * @return Current form data as a data class
     */
    fun getCurrentFormData(): FormData {
        return FormData(
            title = currentTitle,
            content = currentContent,
            imagePath = currentImagePath,
            mood = currentMood,
            category = currentCategory
        )
    }
    
    /**
     * Check if the form has unsaved changes.
     * 
     * @return true if there are unsaved changes
     */
    fun hasUnsavedChanges(): Boolean {
        val entry = _entry.value
        return if (entry != null) {
            currentTitle != entry.title ||
            currentContent != entry.content ||
            currentImagePath != entry.imagePath ||
            currentMood != entry.mood ||
            currentCategory != entry.category
        } else {
            currentTitle.isNotEmpty() || currentContent.isNotEmpty()
        }
    }
    
    /**
     * Data class representing the current form state.
     */
    data class FormData(
        val title: String,
        val content: String,
        val imagePath: String?,
        val mood: Int,
        val category: String
    )
    
    /**
     * Sealed class representing validation errors.
     */
    sealed class ValidationError {
        object TITLE_EMPTY : ValidationError()
        object CONTENT_EMPTY : ValidationError()
        object TITLE_TOO_LONG : ValidationError()
        object CONTENT_TOO_LONG : ValidationError()
    }
    
    /**
     * Sealed class representing save operation results.
     */
    sealed class SaveResult {
        object Success : SaveResult()
        data class Error(val message: String) : SaveResult()
    }
}
