package com.ringdroidNG.ui.editor

import com.ringdroidNG.data.repository.AudioRepository
import com.ringdroidNG.soundfile.SoundFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.MockitoAnnotations

class EditorViewModelTest {

    @Mock
    lateinit var mockRepository: AudioRepository

    @Mock
    lateinit var mockSoundFile: SoundFile

    private lateinit var viewModel: EditorViewModel

    @Before
    fun setup() {
        MockitoAnnotations.openMocks(this)
        Dispatchers.setMain(UnconfinedTestDispatcher())
        viewModel = EditorViewModel(mockRepository)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is Loading`() {
        assertEquals(EditorUiState.Loading, viewModel.uiState.value)
    }

    // Further tests would require mocking static methods or final classes (SoundFile)
    // which is hard with Mockito. For now, this validates the test setup.
}
