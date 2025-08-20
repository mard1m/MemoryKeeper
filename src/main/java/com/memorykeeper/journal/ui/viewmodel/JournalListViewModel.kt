package com.memorykeeper.journal.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.memorykeeper.journal.data.JournalEntry
import com.memorykeeper.journal.data.repository.JournalRepository
import kotlinx.coroutines.launch

/**
 * ViewModel for the journal entries list screen.
 * This class manages the UI state and business logic for displaying,
 * searching, and filtering journal entries. It follows the MVVM pattern
 * and uses LiveData to observe data changes.
 *
 * @property repository The repository for data operations
 */
class JournalListViewModel(private val repository: JournalRepository) : ViewModel() {
    
    /**
     * LiveData containing all journal entries.
     */
    private val _entries = MutableLiveData<List<JournalEntry>>()
    val entries: LiveData<List<JournalEntry>> = _entries
    
    /**
     * LiveData containing filtered/search results.
     */
    private val _filteredEntries = MutableLiveData<List<JournalEntry>>()
    val filteredEntries: LiveData<List<JournalEntry>> = _filteredEntries
    
    /**
     * LiveData indicating if a search is active.
     */
    private val _isSearchActive = MutableLiveData<Boolean>()
    val isSearchActive: LiveData<Boolean> = _isSearchActive
    
    /**
     * Current search query.
     */
    private var currentSearchQuery = ""
    
    /**
     * Current filter category.
     */
    private var currentCategory = "All"
    
    /**
     * Current mood filter.
     */
    private var currentMoodFilter = -1 // -1 means no mood filter
    
    init {
        loadEntries()
    }
    
    /**
     * Load all journal entries from the repository.
     */
    private fun loadEntries() {
        viewModelScope.launch {
            repository.getAllEntries().observeForever { entries ->
                _entries.value = entries
                applyFilters()
            }
        }
    }
    
    /**
     * Search entries by query.
     * 
     * @param query The search query
     */
    fun searchEntries(query: String) {
        currentSearchQuery = query
        _isSearchActive.value = query.isNotEmpty()
        applyFilters()
    }
    
    /**
     * Filter entries by category.
     * 
     * @param category The category to filter by
     */
    fun filterByCategory(category: String) {
        currentCategory = category
        applyFilters()
    }
    
    /**
     * Filter entries by mood.
     * 
     * @param mood The mood value to filter by (-1 for no filter)
     */
    fun filterByMood(mood: Int) {
        currentMoodFilter = mood
        applyFilters()
    }
    
    /**
     * Apply all active filters to the entries.
     */
    private fun applyFilters() {
        val allEntries = _entries.value ?: return
        
        var filtered = allEntries
        
        // Apply search filter
        if (currentSearchQuery.isNotEmpty()) {
            filtered = filtered.filter { entry ->
                entry.title.contains(currentSearchQuery, ignoreCase = true) ||
                entry.content.contains(currentSearchQuery, ignoreCase = true)
            }
        }
        
        // Apply category filter
        if (currentCategory != "All") {
            filtered = filtered.filter { entry ->
                entry.category == currentCategory
            }
        }
        
        // Apply mood filter
        if (currentMoodFilter != -1) {
            filtered = filtered.filter { entry ->
                entry.mood == currentMoodFilter
            }
        }
        
        _filteredEntries.value = filtered
    }
    
    /**
     * Clear all active filters and show all entries.
     */
    fun clearFilters() {
        currentSearchQuery = ""
        currentCategory = "All"
        currentMoodFilter = -1
        _isSearchActive.value = false
        _filteredEntries.value = _entries.value
    }
    
    /**
     * Delete a journal entry.
     * 
     * @param entry The entry to delete
     */
    fun deleteEntry(entry: JournalEntry) {
        viewModelScope.launch {
            repository.deleteEntry(entry)
        }
    }
    
    /**
     * Get available categories from existing entries.
     * 
     * @return List of unique categories
     */
    fun getAvailableCategories(): List<String> {
        val categories = _entries.value?.map { it.category }?.distinct() ?: emptyList()
        return listOf("All") + categories.sorted()
    }
    
    /**
     * Get the current filter state.
     * 
     * @return Triple of (searchQuery, category, mood)
     */
    fun getCurrentFilters(): Triple<String, String, Int> {
        return Triple(currentSearchQuery, currentCategory, currentMoodFilter)
    }
}
