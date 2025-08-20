package com.memorykeeper.journal.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memorykeeper.journal.data.JournalEntry
import com.memorykeeper.journal.data.repository.JournalRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for displaying journal entry details.
 * This class manages the UI state and business logic for viewing a single
 * journal entry in detail. It handles loading entry data and deletion operations.
 *
 * @property repository The repository for data operations
 */
class EntryDetailViewModel(private val repository: JournalRepository) : ViewModel() {
    
    /**
     * LiveData for the current entry being displayed.
     */
    private val _entry = MutableLiveData<JournalEntry?>()
    val entry: LiveData<JournalEntry?> = _entry
    
    /**
     * LiveData indicating if the entry is being loaded.
     */
    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading
    
    /**
     * LiveData indicating if the entry was not found.
     */
    private val _entryNotFound = MutableLiveData<Boolean>()
    val entryNotFound: LiveData<Boolean> = _entryNotFound
    
    /**
     * LiveData indicating if the delete operation was successful.
     */
    private val _deleteResult = MutableLiveData<DeleteResult>()
    val deleteResult: LiveData<DeleteResult> = _deleteResult
    
    /**
     * Load a journal entry by ID.
     * 
     * @param entryId The ID of the entry to load
     */
    fun loadEntry(entryId: Long) {
        _isLoading.value = true
        _entryNotFound.value = false
        
        viewModelScope.launch {
            try {
                repository.getEntryById(entryId).observeForever { entry ->
                    _entry.value = entry
                    _isLoading.value = false
                    
                    if (entry == null) {
                        _entryNotFound.value = true
                    }
                }
            } catch (e: Exception) {
                _isLoading.value = false
                _entryNotFound.value = true
            }
        }
    }
    
    /**
     * Delete the current entry.
     */
    fun deleteEntry() {
        val currentEntry = _entry.value ?: return
        
        viewModelScope.launch {
            try {
                repository.deleteEntry(currentEntry)
                _deleteResult.value = DeleteResult.Success
            } catch (e: Exception) {
                _deleteResult.value = DeleteResult.Error(e.message ?: "Failed to delete entry")
            }
        }
    }
    
    /**
     * Clear the delete result.
     */
    fun clearDeleteResult() {
        _deleteResult.value = null
    }
    
    /**
     * Get formatted entry information for display.
     * 
     * @return Formatted entry info or null if entry is not loaded
     */
    fun getFormattedEntryInfo(): FormattedEntryInfo? {
        val entry = _entry.value ?: return null
        
        return FormattedEntryInfo(
            title = entry.title,
            content = entry.content,
            formattedDate = entry.getFormattedDate(),
            formattedTime = entry.getFormattedTime(),
            moodEmoji = entry.getMoodEmoji(),
            moodText = getMoodText(entry.mood),
            category = entry.category,
            hasImage = entry.imagePath != null,
            imagePath = entry.imagePath
        )
    }
    
    /**
     * Get human-readable mood text.
     * 
     * @param mood The mood value (1-5)
     * @return Human-readable mood description
     */
    private fun getMoodText(mood: Int): String {
        return when (mood) {
            1 -> "Very Sad"
            2 -> "Sad"
            3 -> "Neutral"
            4 -> "Happy"
            5 -> "Very Happy"
            else -> "Unknown"
        }
    }
    
    /**
     * Check if the entry has an image attachment.
     * 
     * @return true if the entry has an image
     */
    fun hasImage(): Boolean {
        return _entry.value?.imagePath != null
    }
    
    /**
     * Get the image path for the current entry.
     * 
     * @return The image path or null if no image
     */
    fun getImagePath(): String? {
        return _entry.value?.imagePath
    }
    
    /**
     * Data class containing formatted entry information for display.
     */
    data class FormattedEntryInfo(
        val title: String,
        val content: String,
        val formattedDate: String,
        val formattedTime: String,
        val moodEmoji: String,
        val moodText: String,
        val category: String,
        val hasImage: Boolean,
        val imagePath: String?
    )
    
    /**
     * Sealed class representing delete operation results.
     */
    sealed class DeleteResult {
        object Success : DeleteResult()
        data class Error(val message: String) : DeleteResult()
    }
}
