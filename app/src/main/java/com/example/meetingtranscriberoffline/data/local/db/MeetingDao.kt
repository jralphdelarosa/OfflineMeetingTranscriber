package com.example.meetingtranscriberoffline.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.meetingtranscriberoffline.data.local.entity.MeetingEntity

/**
 * Created by John Ralph Dela Rosa on 3/25/2026.
 */
@Dao
interface MeetingDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(meeting: MeetingEntity)

    @Query("SELECT * FROM meetings ORDER BY createdAt DESC")
    suspend fun getMeetings(): List<MeetingEntity>

    @Query("SELECT * FROM meetings WHERE id = :id LIMIT 1")
    suspend fun getMeetingById(id: String): MeetingEntity?
}