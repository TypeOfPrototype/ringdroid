package com.ringdroidNG.ui.editor

import com.ringdroidNG.soundfile.SoundFile

sealed class EditorUiState {
    data object Loading : EditorUiState()
    data class Success(
        val soundFile: SoundFile,
        val waveformData: IntArray, // Simplified waveform representation
        val frameLens: IntArray,
        val frameOffsets: IntArray,
        val startFrame: Int = 0,
        val endFrame: Int = 0,
        val playbackPosition: Int = 0,
        val isPlaying: Boolean = false,
        val maxFrame: Int = 0
    ) : EditorUiState()
    data class Error(val message: String) : EditorUiState()
}
