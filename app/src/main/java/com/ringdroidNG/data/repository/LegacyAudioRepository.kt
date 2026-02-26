package com.ringdroidNG.data.repository

import com.ringdroidNG.soundfile.SoundFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import javax.inject.Inject

class LegacyAudioRepository @Inject constructor() : AudioRepository {

    override suspend fun loadSoundFile(path: String): Result<SoundFile> {
        return withContext(Dispatchers.IO) {
            try {
                val listener = object : SoundFile.ProgressListener {
                    override fun reportProgress(fractionComplete: Double): Boolean {
                        return true
                    }
                }
                val soundFile = SoundFile.create(path, listener)
                if (soundFile != null) {
                    Result.success(soundFile)
                } else {
                    Result.failure(Exception("Failed to load sound file"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    override suspend fun saveSoundFile(
        soundFile: SoundFile,
        outFile: File,
        startFrame: Int,
        endFrame: Int
    ): Result<Unit> {
        return withContext(Dispatchers.IO) {
            try {
                soundFile.WriteWAVFile(outFile, startFrame, endFrame - startFrame)
                Result.success(Unit)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
