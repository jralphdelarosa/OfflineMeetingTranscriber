package com.example.meetingtranscriberoffline.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.meetingtranscriberoffline.data.local.entity.MeetingEntity
import com.example.meetingtranscriberoffline.domain.uscase.meeting.GetMeetingsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/**
 * Created by John Ralph Dela Rosa on 3/25/2026.
 */
class HomeViewModel(
    private val getMeetingsUseCase: GetMeetingsUseCase
) : ViewModel() {

    private val _meetings = MutableStateFlow<List<MeetingEntity>>(emptyList())
    val meetings: StateFlow<List<MeetingEntity>> = _meetings

    init {
        loadMeetings()
    }

    private fun loadMeetings() {
        viewModelScope.launch {
            _meetings.value = getMeetingsUseCase()
        }
    }
}