package com.ringdroidNG.soundfile

class WAVHeader(
    private val mSampleRate: Int,
    private val mChannels: Int,
    private val mNumSamples: Int
) {
    private var mHeader: ByteArray? = null
    private val mNumBytesPerSample: Int = 2 * mChannels

    init {
        setHeader()
    }

    fun getWAVHeader(): ByteArray? {
        return mHeader
    }

    private fun setHeader() {
        val header = ByteArray(46)
        var offset = 0
        var size: Int

        System.arraycopy(byteArrayOf('R'.code.toByte(), 'I'.code.toByte(), 'F'.code.toByte(), 'F'.code.toByte()), 0, header, offset, 4)
        offset += 4
        size = 36 + mNumSamples * mNumBytesPerSample
        header[offset++] = (size and 0xFF).toByte()
        header[offset++] = (size shr 8 and 0xFF).toByte()
        header[offset++] = (size shr 16 and 0xFF).toByte()
        header[offset++] = (size shr 24 and 0xFF).toByte()
        System.arraycopy(byteArrayOf('W'.code.toByte(), 'A'.code.toByte(), 'V'.code.toByte(), 'E'.code.toByte()), 0, header, offset, 4)
        offset += 4

        System.arraycopy(byteArrayOf('f'.code.toByte(), 'm'.code.toByte(), 't'.code.toByte(), ' '.code.toByte()), 0, header, offset, 4)
        offset += 4
        System.arraycopy(byteArrayOf(0x10, 0, 0, 0), 0, header, offset, 4)
        offset += 4
        System.arraycopy(byteArrayOf(1, 0), 0, header, offset, 2)
        offset += 2
        header[offset++] = (mChannels and 0xFF).toByte()
        header[offset++] = (mChannels shr 8 and 0xFF).toByte()
        header[offset++] = (mSampleRate and 0xFF).toByte()
        header[offset++] = (mSampleRate shr 8 and 0xFF).toByte()
        header[offset++] = (mSampleRate shr 16 and 0xFF).toByte()
        header[offset++] = (mSampleRate shr 24 and 0xFF).toByte()
        val byteRate = mSampleRate * mNumBytesPerSample
        header[offset++] = (byteRate and 0xFF).toByte()
        header[offset++] = (byteRate shr 8 and 0xFF).toByte()
        header[offset++] = (byteRate shr 16 and 0xFF).toByte()
        header[offset++] = (byteRate shr 24 and 0xFF).toByte()
        header[offset++] = (mNumBytesPerSample and 0xFF).toByte()
        header[offset++] = (mNumBytesPerSample shr 8 and 0xFF).toByte()
        System.arraycopy(byteArrayOf(0x10, 0), 0, header, offset, 2)
        offset += 2

        System.arraycopy(byteArrayOf('d'.code.toByte(), 'a'.code.toByte(), 't'.code.toByte(), 'a'.code.toByte()), 0, header, offset, 4)
        offset += 4
        size = mNumSamples * mNumBytesPerSample
        header[offset++] = (size and 0xFF).toByte()
        header[offset++] = (size shr 8 and 0xFF).toByte()
        header[offset++] = (size shr 16 and 0xFF).toByte()
        header[offset++] = (size shr 24 and 0xFF).toByte()
        mHeader = header
    }

    companion object {
        fun getWAVHeader(sampleRate: Int, numChannels: Int, numSamples: Int): ByteArray? {
            return WAVHeader(sampleRate, numChannels, numSamples).mHeader
        }
    }
}
