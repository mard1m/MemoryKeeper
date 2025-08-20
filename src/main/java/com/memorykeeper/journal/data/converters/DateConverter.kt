package com.memorykeeper.journal.data.converters

import androidx.room.TypeConverter
import java.util.Date

/**
 * Type converter for Room database to handle Date objects.
 * This class provides methods to convert Date objects to and from Long values
 * for storage in the SQLite database.
 */
class DateConverter {
    
    /**
     * Converts a Long timestamp to a Date object.
     * 
     * @param timestamp The timestamp in milliseconds since epoch
     * @return Date object, or null if timestamp is null
     */
    @TypeConverter
    fun fromTimestamp(timestamp: Long?): Date? {
        return timestamp?.let { Date(it) }
    }
    
    /**
     * Converts a Date object to a Long timestamp.
     * 
     * @param date The Date object to convert
     * @return Long timestamp in milliseconds since epoch, or null if date is null
     */
    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}
