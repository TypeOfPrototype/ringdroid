package com.ringdroidNG.soundfile

import android.media.MediaCodec
import android.media.MediaExtractor
import android.media.MediaFormat
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.nio.ShortBuffer

class SoundFile private constructor() {
    private var mInputFile: File? = null

    // Member variables representing the audio file information.
    private var mFileType: String? = null
    var fileSize: Int = 0
        private set
    var avgBitrate: Int = 0
        private set
    var sampleRate: Int = 0
        private set
    var channels: Int = 0
        private set
    var numSamples: Int = 0
        private set
    var decodedBytes: ByteBuffer? = null
        private set
    var decodedSamples: ShortBuffer? = null
        private set
    var numFrames: Int = 0
        private set
    var frameGains: IntArray? = null
        private set
    var frameLens: IntArray? = null
        private set
    var frameOffsets: IntArray? = null
        private set
    private var mProgressListener: ProgressListener? = null

    interface ProgressListener {
        fun reportProgress(fractionComplete: Double): Boolean
    }

    class InvalidInputException(message: String?) : Exception(message)

    fun setProgressListener(progressListener: ProgressListener?) {
        mProgressListener = progressListener
    }

    @Throws(java.io.IOException::class, InvalidInputException::class)
    private fun ReadFile(inputFile: File) {
        var extractor: MediaExtractor? = MediaExtractor()
        var format: MediaFormat? = null
        var i: Int
        mInputFile = inputFile
        val components = mInputFile!!.path.split("\\.".toRegex()).dropLastWhile { it.isEmpty() }.toTypedArray()
        mFileType = components[components.size - 1]
        fileSize = mInputFile!!.length().toInt()
        try {
            extractor!!.setDataSource(mInputFile!!.path)
        } catch (e: Exception) {
            throw InvalidInputException("Failed to setDataSource: " + e.message)
        }
        val numTracks = extractor!!.trackCount
        i = 0
        while (i < numTracks) {
            format = extractor!!.getTrackFormat(i)
            if (format.getString(MediaFormat.KEY_MIME)!!.startsWith("audio/")) {
                extractor!!.selectTrack(i)
                break
            }
            i++
        }
        if (i == numTracks) {
            throw InvalidInputException("No audio track found in " + mInputFile)
        }
        channels = format!!.getInteger(MediaFormat.KEY_CHANNEL_COUNT)
        sampleRate = format!!.getInteger(MediaFormat.KEY_SAMPLE_RATE)
        val durationUs = format!!.getLong(MediaFormat.KEY_DURATION)

        val mime = format!!.getString(MediaFormat.KEY_MIME)!!
        var codec: MediaCodec? = MediaCodec.createDecoderByType(mime)
        codec!!.configure(format, null, null, 0)
        codec!!.start()

        var decodedSamplesSize = 1024 * 1024
        var decodedSamples = ByteArray(decodedSamplesSize)
        val inputBuffers = codec!!.inputBuffers
        var outputBuffers = codec!!.outputBuffers
        var sampleSize: Int
        val info = MediaCodec.BufferInfo()
        var presentationTime: Long
        var totSizeRead = 0
        var doneReading = false

        var numSamplesRead = 0
        var firstSampleData: Long = -1

        while (true) {
            val inputBufferIndex = codec!!.dequeueInputBuffer(100)
            if (!doneReading && inputBufferIndex >= 0) {
                sampleSize = extractor!!.readSampleData(inputBuffers[inputBufferIndex], 0)
                if (firstSampleData < 0 || extractor!!.sampleTime < firstSampleData) {
                    firstSampleData = extractor!!.sampleTime
                }
                if (sampleSize < 0) {
                    codec!!.queueInputBuffer(
                        inputBufferIndex, 0, 0, -1, MediaCodec.BUFFER_FLAG_END_OF_STREAM
                    )
                    doneReading = true
                } else {
                    presentationTime = extractor!!.sampleTime
                    codec!!.queueInputBuffer(inputBufferIndex, 0, sampleSize, presentationTime, 0)
                    extractor!!.advance()
                    totSizeRead += sampleSize
                    if (mProgressListener != null) {
                        if (!mProgressListener!!.reportProgress((totSizeRead.toFloat() / fileSize).toDouble())) {
                            extractor!!.release()
                            extractor = null
                            codec!!.stop()
                            codec!!.release()
                            codec = null
                            return
                        }
                    }
                }
            }

            val outputBufferIndex = codec!!.dequeueOutputBuffer(info, 100)
            if (outputBufferIndex >= 0 && info.size > 0) {
                if (numSamplesRead * 2 * channels + info.size > decodedSamples.size) {
                    val newDecodedSamplesSize = (decodedSamplesSize * 1.2).toInt()
                    val newDecodedSamples = ByteArray(newDecodedSamplesSize)
                    System.arraycopy(decodedSamples, 0, newDecodedSamples, 0, numSamplesRead * 2 * channels)
                    decodedSamples = newDecodedSamples
                    decodedSamplesSize = newDecodedSamplesSize
                }

                val buffer = outputBuffers[outputBufferIndex]
                buffer.get(decodedSamples, numSamplesRead * 2 * channels, info.size)
                buffer.clear()
                codec!!.releaseOutputBuffer(outputBufferIndex, false)

                val samplesRead = info.size / (2 * channels)
                numSamplesRead += samplesRead

            } else if (outputBufferIndex == MediaCodec.INFO_OUTPUT_BUFFERS_CHANGED) {
                outputBuffers = codec!!.getOutputBuffers()
            } else if (outputBufferIndex == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED) {
                // handle format change
            }
            if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                break
            }
        }

        this.numSamples = numSamplesRead
        this.decodedBytes = ByteBuffer.wrap(decodedSamples)
        this.decodedBytes!!.order(ByteOrder.LITTLE_ENDIAN)
        this.decodedSamples = this.decodedBytes!!.asShortBuffer()

        this.frameGains = IntArray(numSamplesRead / samplesPerFrame)
        this.frameLens = IntArray(numSamplesRead / samplesPerFrame)
        this.frameOffsets = IntArray(numSamplesRead / samplesPerFrame)

        if (format!!.containsKey(MediaFormat.KEY_BIT_RATE)) {
             avgBitrate = format!!.getInteger(MediaFormat.KEY_BIT_RATE)
        } else {
             avgBitrate = 0
        }

        extractor!!.release()
        codec!!.stop()
        codec!!.release()
    }

    @Throws(java.io.IOException::class)
    fun WriteWAVFile(outputFile: File?, startFrame: Int, numFrames: Int) {
        val startTime = startFrame.toFloat() * samplesPerFrame / sampleRate
        val endTime = (startFrame + numFrames).toFloat() * samplesPerFrame / sampleRate
        WriteWAVFile(outputFile, startTime, endTime)
    }

    @Throws(java.io.IOException::class)
    fun WriteWAVFile(outputFile: File?, startTime: Float, endTime: Float) {
        val startOffset = (startTime * sampleRate).toInt() * 2 * channels
        var numSamples = ((endTime - startTime) * sampleRate).toInt()

        val outputStream = FileOutputStream(outputFile)
        outputStream.write(WAVHeader.getWAVHeader(sampleRate, channels, numSamples)!!)

        val buffer = ByteArray(1024 * channels * 2)
        decodedBytes!!.position(startOffset)
        var numBytesLeft = numSamples * channels * 2
        while (numBytesLeft >= buffer.size) {
            if (decodedBytes!!.remaining() < buffer.size) {
                for (i in decodedBytes!!.remaining() until buffer.size) {
                    buffer[i] = 0
                }
                decodedBytes!!.get(buffer, 0, decodedBytes!!.remaining())
            } else {
                decodedBytes!!.get(buffer)
            }
            if (channels == 2) {
                swapLeftRightChannels(buffer)
            }
            outputStream.write(buffer)
            numBytesLeft -= buffer.size
        }
        if (numBytesLeft > 0) {
            if (decodedBytes!!.remaining() < numBytesLeft) {
                for (i in decodedBytes!!.remaining() until numBytesLeft) {
                    buffer[i] = 0
                }
                decodedBytes!!.get(buffer, 0, decodedBytes!!.remaining())
            } else {
                decodedBytes!!.get(buffer, 0, numBytesLeft)
            }
            if (channels == 2) {
                swapLeftRightChannels(buffer)
            }
            outputStream.write(buffer, 0, numBytesLeft)
        }
        outputStream.close()
    }

    private fun swapLeftRightChannels(buffer: ByteArray) {
        val left = ByteArray(2)
        val right = ByteArray(2)
        if (buffer.size % 4 != 0) {
            return
        }
        var offset = 0
        while (offset < buffer.size) {
            left[0] = buffer[offset]
            left[1] = buffer[offset + 1]
            right[0] = buffer[offset + 2]
            right[1] = buffer[offset + 3]
            buffer[offset] = right[0]
            buffer[offset + 1] = right[1]
            buffer[offset + 2] = left[0]
            buffer[offset + 3] = left[1]
            offset += 4
        }
    }

    companion object {
        private const val samplesPerFrame = 1024

        @Throws(java.io.IOException::class, InvalidInputException::class)
        fun create(fileName: String?, progressListener: ProgressListener?): SoundFile? {
            val f = File(fileName)
            if (!f.exists()) {
                throw java.io.FileNotFoundException(fileName)
            }
            val soundFile = SoundFile()
            soundFile.setProgressListener(progressListener)
            soundFile.ReadFile(f)
            return soundFile
        }

        fun getSupportedExtensions(): Array<String> {
            return arrayOf("mp3", "wav", "3gpp", "3gp", "amr", "aac", "m4a", "ogg")
        }
    }
}
