package com.example.meetingtranscriberoffline.data.repository

import com.example.meetingtranscriberoffline.data.local.db.MeetingDao
import com.example.meetingtranscriberoffline.data.local.entity.MeetingEntity
import com.example.meetingtranscriberoffline.domain.repository.MeetingRepository

/**
 * Created by John Ralph Dela Rosa on 3/25/2026.
 */
class MeetingRepositoryImpl(
    private val dao: MeetingDao
) : MeetingRepository {

    override suspend fun saveMeeting(meeting: MeetingEntity) {
        dao.insert(meeting)
    }

    override suspend fun getMeetings(): List<MeetingEntity> {
        return dao.getMeetings()
    }

    override suspend fun getMeetingById(id: String): MeetingEntity? {
        return dao.getMeetingById(id)
    }
}