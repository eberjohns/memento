package com.eberjohns.memento.app.feature.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eberjohns.memento.core.model.DayViewData
import com.eberjohns.memento.core.repository.DiaryRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

data class DiaryUiState(
    val date: String = "",
    val dayLabel: String = "",
    val dayView: DayViewData? = null,
    val draftBody: String = "",
    val saveStatus: String = "",
)

@OptIn(ExperimentalCoroutinesApi::class)
class DiaryViewModel(
    private val diaryRepository: DiaryRepository,
) : ViewModel() {

    private val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val labelFmt = SimpleDateFormat("dd/MM/yyyy EEE", Locale.US)
    private val timeFmt = SimpleDateFormat("HH:mm", Locale.US)

    private val dayOffsetState = MutableStateFlow(0)
    private val draftBodyState = MutableStateFlow("")
    private val lastLoadedDate = MutableStateFlow("")
    private val saveStatusState = MutableStateFlow("")
    private var autoSaveJob: Job? = null

    private val dayViewFlow = dayOffsetState.flatMapLatest { offset ->
        val (dateStr, startMs, endMs) = dayBounds(offset)
        diaryRepository.observeDayView(dateStr, startMs, endMs)
    }

    val uiState: StateFlow<DiaryUiState> = combine(
        dayViewFlow,
        draftBodyState,
        saveStatusState,
        dayOffsetState,
    ) { dayView, draftBody, status, offset ->
        if (lastLoadedDate.value != dayView.date) {
            lastLoadedDate.value = dayView.date
            draftBodyState.value = dayView.diaryEntry?.body ?: ""
            saveStatusState.value = if (dayView.diaryEntry != null) "Saved" else ""
        }
        val cal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, offset) }
        DiaryUiState(
            date = dayView.date,
            dayLabel = labelFmt.format(cal.time).uppercase(Locale.US),
            dayView = dayView,
            draftBody = draftBody,
            saveStatus = status,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = DiaryUiState(),
    )

    fun onPreviousDay() {
        flushSaveImmediately()
        dayOffsetState.value -= 1
    }

    fun onNextDay() {
        flushSaveImmediately()
        dayOffsetState.value += 1
    }

    fun onJumpToToday() {
        flushSaveImmediately()
        dayOffsetState.value = 0
    }

    fun onBodyChange(newBody: String) {
        val prevBody = draftBodyState.value
        val formatted = if (
            newBody.length == prevBody.length + 1 &&
            newBody.endsWith("\n") &&
            prevBody.lines().lastOrNull()?.trimStart()?.startsWith("- ") == true &&
            prevBody.lines().lastOrNull()?.trim() != "-"
        ) {
            "$newBody- "
        } else {
            newBody
        }
        draftBodyState.value = formatted
        scheduleAutoSave()
    }

    fun onInsertTimestampBullet() {
        val current = draftBodyState.value
        val nowTime = timeFmt.format(Date())
        val prefix = when {
            current.isBlank() -> ""
            current.endsWith("\n") -> ""
            else -> "\n"
        }
        draftBodyState.value = "$current$prefix- $nowTime - "
        scheduleAutoSave()
    }

    private fun scheduleAutoSave() {
        val currentDate = uiState.value.date.ifBlank { return }
        autoSaveJob?.cancel()
        saveStatusState.value = "Saving..."
        autoSaveJob = viewModelScope.launch {
            delay(450L)
            diaryRepository.saveDiaryEntry(currentDate, draftBodyState.value)
            saveStatusState.value = "Saved"
        }
    }

    private fun flushSaveImmediately() {
        autoSaveJob?.cancel()
        val currentDate = lastLoadedDate.value.ifBlank { return }
        val body = draftBodyState.value
        if (saveStatusState.value == "Saving...") {
            viewModelScope.launch {
                diaryRepository.saveDiaryEntry(currentDate, body)
            }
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
