package com.ringdroidNG.ui.editor

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ringdroidNG.data.repository.AudioRepository
import com.ringdroidNG.soundfile.SoundFile
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import javax.inject.Inject

@HiltViewModel
class EditorViewModel @Inject constructor(
    private val audioRepository: AudioRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<EditorUiState>(EditorUiState.Loading)
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    fun loadAudio(path: String) {
        viewModelScope.launch {
            _uiState.value = EditorUiState.Loading
            audioRepository.loadSoundFile(path)
                .onSuccess { soundFile ->
                    val numFrames = soundFile.numFrames
                    // Provide safe fallback arrays if null
                    val gains = soundFile.frameGains ?: IntArray(numFrames)
                    val lens = soundFile.frameLens ?: IntArray(numFrames)
                    val offsets = soundFile.frameOffsets ?: IntArray(numFrames)

                    _uiState.value = EditorUiState.Success(
                        soundFile = soundFile,
                        waveformData = gains,
                        frameLens = lens,
                        frameOffsets = offsets,
                        maxFrame = numFrames,
                        endFrame = numFrames // Default selection is full file
                    )
                }
                .onFailure { error ->
                    _uiState.value = EditorUiState.Error(error.message ?: "Unknown error")
                }
        }
    }

    fun updateSelection(start: Int, end: Int) {
        _uiState.update { currentState ->
            if (currentState is EditorUiState.Success) {
                currentState.copy(
                    startFrame = start.coerceIn(0, currentState.maxFrame),
                    endFrame = end.coerceIn(0, currentState.maxFrame)
                )
            } else {
                currentState
            }
        }
    }

    fun updatePlaybackPosition(position: Int) {
        _uiState.update { currentState ->
            if (currentState is EditorUiState.Success) {
                currentState.copy(playbackPosition = position)
            } else {
                currentState
            }
        }
    }

    fun setPlaying(isPlaying: Boolean) {
        _uiState.update { currentState ->
            if (currentState is EditorUiState.Success) {
                currentState.copy(isPlaying = isPlaying)
            } else {
                currentState
            }
        }
    }

    fun saveSelection(outFile: File, onComplete: (Result<Unit>) -> Unit) {
        val currentState = _uiState.value
        if (currentState is EditorUiState.Success) {
            viewModelScope.launch {
                val result = audioRepository.saveSoundFile(
                    currentState.soundFile,
                    outFile,
                    currentState.startFrame,
                    currentState.endFrame
                )
                onComplete(result)
            }
        } else {
            onComplete(Result.failure(Exception("Not loaded")))
        }
    }
}
