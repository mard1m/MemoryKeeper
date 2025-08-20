package com.memorykeeper.journal.data

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.memorykeeper.journal.data.converters.DateConverter
import java.util.Date

/**
 * Data class representing a journal entry.
 * This entity is stored in the Room database and contains all the information
 * about a single journal entry including text content, images, mood, and metadata.
 *
 * @property id Unique identifier for the entry (auto-generated)
 * @property title The title of the journal entry
 * @property content The main text content of the entry
 * @property imagePath Optional path to an attached image
 * @property mood The user's mood when writing the entry (1-5 scale)
 * @property category The category/tag for the entry
 * @property createdAt Timestamp when the entry was created
 * @property updatedAt Timestamp when the entry was last modified
 */
@Entity(tableName = "journal_entries")
@TypeConverters(DateConverter::class)
data class JournalEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    
    val title: String,
    
    val content: String,
    
    val imagePath: String? = null,
    
    val mood: Int = 3, // 1-5 scale: 1=very sad, 5=very happy
    
    val category: String = "General",
    
    val createdAt: Date = Date(),
    
    val updatedAt: Date = Date()
) {
    /**
     * Returns a formatted date string for display purposes
     */
    fun getFormattedDate(): String {
        return java.text.SimpleDateFormat("MMM dd, yyyy", java.util.Locale.getDefault())
            .format(createdAt)
    }
    
    /**
     * Returns a formatted time string for display purposes
     */
    fun getFormattedTime(): String {
        return java.text.SimpleDateFormat("HH:mm", java.util.Locale.getDefault())
            .format(createdAt)
    }
    
    /**
     * Returns the mood emoji based on the mood value
     */
    fun getMoodEmoji(): String {
        return when (mood) {
            1 -> "😢"
            2 -> "😔"
            3 -> "😐"
            4 -> "😊"
            5 -> "😄"
            else -> "😐"
        }
    }
}
