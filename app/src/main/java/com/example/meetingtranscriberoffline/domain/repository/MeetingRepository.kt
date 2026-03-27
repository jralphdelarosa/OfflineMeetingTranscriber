package com.example.meetingtranscriberoffline.domain.repository

import com.example.meetingtranscriberoffline.data.local.entity.MeetingEntity

/**
 * Created by John Ralph Dela Rosa on 3/25/2026.
 */
interface MeetingRepository {

    suspend fun saveMeeting(meeting: MeetingEntity)

    suspend fun getMeetings(): List<MeetingEntity>

    suspend fun getMeetingById(id: String): MeetingEntity?

}