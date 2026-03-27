package com.example.meetingtranscriberoffline.presentation.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.meetingtranscriberoffline.data.local.entity.MeetingEntity
import com.example.meetingtranscriberoffline.domain.uscase.meeting.GetMeetingByIdUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Created by John Ralph Dela Rosa on 3/25/2026.
 */
class ResultViewModel(
    private val getMeetingByIdUseCase: GetMeetingByIdUseCase
) : ViewModel() {

    private val _meeting = MutableStateFlow<MeetingEntity?>(null)
    val meeting: StateFlow<MeetingEntity?> = _meeting

    fun loadMeeting(id: String) {
        viewModelScope.launch {
            _meeting.value = getMeetingByIdUseCase(id)
        }
    }
}