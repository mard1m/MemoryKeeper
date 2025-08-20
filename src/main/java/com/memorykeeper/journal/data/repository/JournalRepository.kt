package com.memorykeeper.journal.data.repository

import androidx.lifecycle.LiveData
import com.memorykeeper.journal.data.JournalEntry
import com.memorykeeper.journal.data.dao.JournalEntryDao

/**
 * Repository class that acts as a single source of truth for journal data.
 * This class abstracts the data layer and provides a clean API for the ViewModels
 * to interact with the database. It follows the Repository pattern to separate
 * data access logic from business logic.
 *
 * @property journalEntryDao The DAO for database operations
 */
class JournalRepository(private val journalEntryDao: JournalEntryDao) {
    
    /**
     * Get all journal entries as LiveData.
     * 
     * @return LiveData list of all journal entries
     */
    fun getAllEntries(): LiveData<List<JournalEntry>> {
        return journalEntryDao.getAllEntries()
    }
    
    /**
     * Get a specific journal entry by ID.
     * 
     * @param entryId The ID of the entry to retrieve
     * @return LiveData of the journal entry
     */
    fun getEntryById(entryId: Long): LiveData<JournalEntry?> {
        return journalEntryDao.getEntryById(entryId)
    }
    
    /**
     * Insert a new journal entry.
     * 
     * @param entry The journal entry to insert
     * @return The ID of the newly inserted entry
     */
    suspend fun insertEntry(entry: JournalEntry): Long {
        return journalEntryDao.insertEntry(entry)
    }
    
    /**
     * Update an existing journal entry.
     * 
     * @param entry The journal entry to update
     */
    suspend fun updateEntry(entry: JournalEntry) {
        journalEntryDao.updateEntry(entry)
    }
    
    /**
     * Delete a journal entry.
     * 
     * @param entry The journal entry to delete
     */
    suspend fun deleteEntry(entry: JournalEntry) {
        journalEntryDao.deleteEntry(entry)
    }
    
    /**
     * Delete a journal entry by ID.
     * 
     * @param entryId The ID of the entry to delete
     */
    suspend fun deleteEntryById(entryId: Long) {
        journalEntryDao.deleteEntryById(entryId)
    }
    
    /**
     * Search journal entries by query.
     * 
     * @param searchQuery The search term
     * @return LiveData list of matching entries
     */
    fun searchEntries(searchQuery: String): LiveData<List<JournalEntry>> {
        return journalEntryDao.searchEntries(searchQuery)
    }
    
    /**
     * Get entries by category.
     * 
     * @param category The category to filter by
     * @return LiveData list of entries in the category
     */
    fun getEntriesByCategory(category: String): LiveData<List<JournalEntry>> {
        return journalEntryDao.getEntriesByCategory(category)
    }
    
    /**
     * Get entries by mood.
     * 
     * @param mood The mood value to filter by
     * @return LiveData list of entries with the mood
     */
    fun getEntriesByMood(mood: Int): LiveData<List<JournalEntry>> {
        return journalEntryDao.getEntriesByMood(mood)
    }
    
    /**
     * Get the total count of entries.
     * 
     * @return LiveData integer representing the count
     */
    fun getEntryCount(): LiveData<Int> {
        return journalEntryDao.getEntryCount()
    }
    
    /**
     * Get entries by date.
     * 
     * @param date The date to filter by
     * @return LiveData list of entries on the date
     */
    fun getEntriesByDate(date: Long): LiveData<List<JournalEntry>> {
        return journalEntryDao.getEntriesByDate(date)
    }
}
