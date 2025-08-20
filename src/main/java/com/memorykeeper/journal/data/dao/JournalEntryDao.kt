package com.memorykeeper.journal.data.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.memorykeeper.journal.data.JournalEntry

/**
 * Data Access Object (DAO) for JournalEntry entities.
 * This interface defines all database operations for journal entries including
 * CRUD operations and custom queries for filtering and searching.
 */
@Dao
interface JournalEntryDao {
    
    /**
     * Insert a new journal entry into the database.
     * 
     * @param entry The journal entry to insert
     * @return The ID of the newly inserted entry
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entry: JournalEntry): Long
    
    /**
     * Update an existing journal entry in the database.
     * 
     * @param entry The journal entry to update
     */
    @Update
    suspend fun updateEntry(entry: JournalEntry)
    
    /**
     * Delete a journal entry from the database.
     * 
     * @param entry The journal entry to delete
     */
    @Delete
    suspend fun deleteEntry(entry: JournalEntry)
    
    /**
     * Delete a journal entry by its ID.
     * 
     * @param entryId The ID of the entry to delete
     */
    @Query("DELETE FROM journal_entries WHERE id = :entryId")
    suspend fun deleteEntryById(entryId: Long)
    
    /**
     * Get all journal entries ordered by creation date (newest first).
     * 
     * @return LiveData list of all journal entries
     */
    @Query("SELECT * FROM journal_entries ORDER BY createdAt DESC")
    fun getAllEntries(): LiveData<List<JournalEntry>>
    
    /**
     * Get a specific journal entry by its ID.
     * 
     * @param entryId The ID of the entry to retrieve
     * @return LiveData of the journal entry, or null if not found
     */
    @Query("SELECT * FROM journal_entries WHERE id = :entryId")
    fun getEntryById(entryId: Long): LiveData<JournalEntry?>
    
    /**
     * Search journal entries by title or content.
     * 
     * @param searchQuery The search term to look for
     * @return LiveData list of matching journal entries
     */
    @Query("SELECT * FROM journal_entries WHERE title LIKE '%' || :searchQuery || '%' OR content LIKE '%' || :searchQuery || '%' ORDER BY createdAt DESC")
    fun searchEntries(searchQuery: String): LiveData<List<JournalEntry>>
    
    /**
     * Get journal entries by category.
     * 
     * @param category The category to filter by
     * @return LiveData list of entries in the specified category
     */
    @Query("SELECT * FROM journal_entries WHERE category = :category ORDER BY createdAt DESC")
    fun getEntriesByCategory(category: String): LiveData<List<JournalEntry>>
    
    /**
     * Get journal entries by mood.
     * 
     * @param mood The mood value to filter by (1-5)
     * @return LiveData list of entries with the specified mood
     */
    @Query("SELECT * FROM journal_entries WHERE mood = :mood ORDER BY createdAt DESC")
    fun getEntriesByMood(mood: Int): LiveData<List<JournalEntry>>
    
    /**
     * Get the total count of journal entries.
     * 
     * @return LiveData integer representing the total count
     */
    @Query("SELECT COUNT(*) FROM journal_entries")
    fun getEntryCount(): LiveData<Int>
    
    /**
     * Get entries created on a specific date.
     * 
     * @param date The date to filter by
     * @return LiveData list of entries created on the specified date
     */
    @Query("SELECT * FROM journal_entries WHERE DATE(createdAt/1000, 'unixepoch') = DATE(:date/1000, 'unixepoch') ORDER BY createdAt DESC")
    fun getEntriesByDate(date: Long): LiveData<List<JournalEntry>>
}
