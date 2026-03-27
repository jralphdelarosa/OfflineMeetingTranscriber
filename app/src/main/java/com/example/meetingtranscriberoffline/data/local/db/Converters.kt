package com.example.meetingtranscriberoffline.data.local.db

import androidx.room.TypeConverter

/**
 * Created by John Ralph Dela Rosa on 3/25/2026.
 */
class Converters {

    @TypeConverter
    fun fromList(value: List<String>): String {
        return value.joinToString("|||")
    }

    @TypeConverter
    fun toList(value: String): List<String> {
        if (value.isEmpty()) return emptyList()
        return value.split("|||")
    }
}