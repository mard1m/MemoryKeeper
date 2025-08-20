package com.memorykeeper.journal.data.converters

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.util.Date

class DateConverterTest {

    private val converter = DateConverter()

    @Test
    fun `fromTimestamp returns null for null`() {
        assertNull(converter.fromTimestamp(null))
    }

    @Test
    fun `fromTimestamp converts to Date`() {
        val now = System.currentTimeMillis()
        val date = converter.fromTimestamp(now)!!
        assertEquals(now, date.time)
    }

    @Test
    fun `dateToTimestamp returns null for null`() {
        assertNull(converter.dateToTimestamp(null))
    }

    @Test
    fun `dateToTimestamp converts to Long`() {
        val date = Date(1700000000000)
        val timestamp = converter.dateToTimestamp(date)
        assertEquals(1700000000000, timestamp)
    }
}
