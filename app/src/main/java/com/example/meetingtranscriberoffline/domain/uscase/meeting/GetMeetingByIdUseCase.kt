package com.example.meetingtranscriberoffline.domain.uscase.meeting

import com.example.meetingtranscriberoffline.data.local.entity.MeetingEntity
import com.example.meetingtranscriberoffline.domain.repository.MeetingRepository

/**
 * Created by John Ralph Dela Rosa on 3/25/2026.
 */
class GetMeetingByIdUseCase(
    private val repository: MeetingRepository
) {
    suspend operator fun invoke(id: String): MeetingEntity? {
        return repository.getMeetingById(id)
    }
}