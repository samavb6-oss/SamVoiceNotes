package com.sams.voicenotes.ui.recording

import android.app.Application
import android.os.SystemClock
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class RecordingStatus { Idle, Recording, Paused }

data class RecordingUiState(
    val status: RecordingStatus = RecordingStatus.Idle,
    val elapsedMillis: Long = 0L,
    val savedFileName: String? = null,
    val error: String? = null
)

/** Retains recorder state across configuration changes and keeps the UI independent of MediaRecorder. */
class RecordingViewModel(application: Application) : AndroidViewModel(application) {
    private val recorder = AudioRecorder(application.applicationContext)
    private val mutableUiState = MutableStateFlow(RecordingUiState())
    val uiState: StateFlow<RecordingUiState> = mutableUiState.asStateFlow()

    private var recordingStartedAt = 0L
    private var accumulatedMillis = 0L
    private var timerJob: Job? = null

    fun startRecording() {
        if (mutableUiState.value.status != RecordingStatus.Idle) return
        runCatching { recorder.start() }
            .onSuccess {
                accumulatedMillis = 0L
                recordingStartedAt = SystemClock.elapsedRealtime()
                mutableUiState.value = RecordingUiState(status = RecordingStatus.Recording)
                startTimer()
            }
            .onFailure { publishError("Could not start recording.") }
    }

    fun pauseRecording() {
        if (mutableUiState.value.status != RecordingStatus.Recording) return
        runCatching { recorder.pause() }
            .onSuccess {
                accumulatedMillis = currentElapsedMillis()
                timerJob?.cancel()
                mutableUiState.value = mutableUiState.value.copy(
                    status = RecordingStatus.Paused,
                    elapsedMillis = accumulatedMillis
                )
            }
            .onFailure { publishError("Could not pause recording.") }
    }

    fun resumeRecording() {
        if (mutableUiState.value.status != RecordingStatus.Paused) return
        runCatching { recorder.resume() }
            .onSuccess {
                recordingStartedAt = SystemClock.elapsedRealtime()
                mutableUiState.value = mutableUiState.value.copy(status = RecordingStatus.Recording, error = null)
                startTimer()
            }
            .onFailure { publishError("Could not resume recording.") }
    }

    fun stopRecording() {
        if (mutableUiState.value.status == RecordingStatus.Idle) return
        val finalElapsed = currentElapsedMillis()
        timerJob?.cancel()
        runCatching { recorder.stop() }
            .onSuccess { file ->
                mutableUiState.value = RecordingUiState(
                    elapsedMillis = finalElapsed,
                    savedFileName = file?.name
                )
            }
            .onFailure { publishError("Recording was too short or could not be saved.") }
    }

    fun clearMessage() {
        mutableUiState.value = mutableUiState.value.copy(error = null)
    }

    override fun onCleared() {
        timerJob?.cancel()
        recorder.cancel()
        super.onCleared()
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                mutableUiState.value = mutableUiState.value.copy(elapsedMillis = currentElapsedMillis())
                delay(250)
            }
        }
    }

    private fun currentElapsedMillis(): Long = accumulatedMillis +
        if (mutableUiState.value.status == RecordingStatus.Recording) {
            SystemClock.elapsedRealtime() - recordingStartedAt
        } else {
            0L
        }

    private fun publishError(message: String) {
        timerJob?.cancel()
        recorder.cancel()
        mutableUiState.value = RecordingUiState(error = message)
    }
}
