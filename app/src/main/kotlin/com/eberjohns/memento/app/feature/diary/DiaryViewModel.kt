package com.eberjohns.memento.app.feature.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eberjohns.memento.core.model.DayViewData
import com.eberjohns.memento.core.repository.DiaryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class DiaryUiState(
    val date: String = "",
    val dayView: DayViewData? = null,
    val draftBody: String = "",
    val savedMessage: String? = null,
)

@OptIn(ExperimentalCoroutinesApi::class)
class DiaryViewModel(
    private val diaryRepository: DiaryRepository,
) : ViewModel() {

    private val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val dayOffsetState = MutableStateFlow(0)
    private val draftBodyState = MutableStateFlow("")
    private val lastLoadedDate = MutableStateFlow("")
    private val savedMessageState = MutableStateFlow<String?>(null)

    private val dayViewFlow = dayOffsetState.flatMapLatest { offset ->
        val (dateStr, startMs, endMs) = dayBounds(offset)
        diaryRepository.observeDayView(dateStr, startMs, endMs)
    }

    val uiState: StateFlow<DiaryUiState> = combine(
        dayViewFlow,
        draftBodyState,
        savedMessageState,
    ) { dayView, draftBody, savedMsg ->
        if (lastLoadedDate.value != dayView.date) {
            lastLoadedDate.value = dayView.date
            draftBodyState.value = dayView.diaryEntry?.body ?: ""
        }
        DiaryUiState(
            date = dayView.date,
            dayView = dayView,
            draftBody = draftBody,
            savedMessage = savedMsg,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = DiaryUiState(),
    )

    fun onPreviousDay() {
        savedMessageState.value = null
        dayOffsetState.value -= 1
    }

    fun onNextDay() {
        savedMessageState.value = null
        dayOffsetState.value += 1
    }

    fun onBodyChange(body: String) {
        savedMessageState.value = null
        draftBodyState.value = body
    }

    fun onSaveEntry() {
        val currentDate = uiState.value.date.ifBlank { return }
        viewModelScope.launch {
            diaryRepository.saveDiaryEntry(currentDate, draftBodyState.value)
            savedMessageState.value = "Diary saved"
        }
    }

    private fun dayBounds(offsetDays: Int): Triple<String, Long, Long> {
        val cal = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, offsetDays)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startMs = cal.timeInMillis
        val dateStr = dateFmt.format(cal.time)
        cal.add(Calendar.DAY_OF_YEAR, 1)
        val endMs = cal.timeInMillis
        return Triple(dateStr, startMs, endMs)
    }
}
