package com.example.enarah.data.local

import androidx.room.TypeConverter

// Room can only store simple types, so lists (levels, services, specialists) are saved as one text value.
class Converters {
    @TypeConverter
    fun fromStringList(value: List<String>): String = value.joinToString(SEPARATOR)

    @TypeConverter
    fun toStringList(value: String): List<String> =
        if (value.isEmpty()) emptyList() else value.split(SEPARATOR)

    private companion object {
        const val SEPARATOR = "|"
    }
}
