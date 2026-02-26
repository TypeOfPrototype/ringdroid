package com.ringdroidNG.data.repository

import kotlinx.coroutines.runBlocking
import org.junit.Test
import org.junit.Assert.*

class LegacyAudioRepositoryTest {

    @Test
    fun `loadSoundFile fails with invalid path`() = runBlocking {
        val repository = LegacyAudioRepository()
        val result = repository.loadSoundFile("invalid/path.mp3")
        assertTrue(result.isFailure)
    }
}
