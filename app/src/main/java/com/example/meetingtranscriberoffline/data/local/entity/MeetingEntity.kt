package com.example.meetingtranscriberoffline.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Created by John Ralph Dela Rosa on 3/25/2026.
 */
@Entity(tableName = "meetings")
data class MeetingEntity(

    @PrimaryKey
    val id: String,

    val duration: Long,
    val title: String,
    val filePath: String,
    val transcription: String,

    val summary: String,

    val actionItems: List<String>,
    val keyPoints: List<String>,
    val decisions: List<String>,

    val createdAt: Long
)