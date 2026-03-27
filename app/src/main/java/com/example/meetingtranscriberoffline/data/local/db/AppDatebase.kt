package com.example.meetingtranscriberoffline.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.meetingtranscriberoffline.data.local.entity.MeetingEntity

/**
 * Created by John Ralph Dela Rosa on 3/25/2026.
 */
@Database(
    entities = [MeetingEntity::class],
    version = 1
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun meetingDao(): MeetingDao
}