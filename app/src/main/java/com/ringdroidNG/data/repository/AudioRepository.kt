package com.ringdroidNG.data.repository

import com.ringdroidNG.soundfile.SoundFile
import java.io.File

interface AudioRepository {
    suspend fun loadSoundFile(path: String): Result<SoundFile>
    suspend fun saveSoundFile(soundFile: SoundFile, outFile: File, startFrame: Int, endFrame: Int): Result<Unit>
}
