package com.memorykeeper.journal.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.memorykeeper.journal.data.converters.DateConverter
import com.memorykeeper.journal.data.dao.JournalEntryDao

/**
 * Room database class for the journal application.
 * This class manages the SQLite database and provides access to DAOs.
 * It follows the singleton pattern to ensure only one database instance exists.
 *
 * @property DATABASE_NAME The name of the database file
 * @property DATABASE_VERSION The current version of the database schema
 */
@Database(
    entities = [JournalEntry::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(DateConverter::class)
abstract class JournalDatabase : RoomDatabase() {
    
    /**
     * Abstract method to get the JournalEntryDao.
     * Room will implement this method automatically.
     */
    abstract fun journalEntryDao(): JournalEntryDao
    
    companion object {
        @Volatile
        private var INSTANCE: JournalDatabase? = null
        
        const val DATABASE_NAME = "journal_database"
        const val DATABASE_VERSION = 1
        
        /**
         * Gets the database instance, creating it if necessary.
         * This method ensures thread safety and follows the singleton pattern.
         *
         * @param context The application context
         * @return The database instance
         */
        fun getDatabase(context: Context): JournalDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    JournalDatabase::class.java,
                    DATABASE_NAME
                )
                .fallbackToDestructiveMigration()
                .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
