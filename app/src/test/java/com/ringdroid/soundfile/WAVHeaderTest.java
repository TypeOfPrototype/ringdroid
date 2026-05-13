package com.ringdroid.soundfile;

import java.lang.reflect.Field;

/**
 * Standalone test for WAVHeader.
 * This project does not have a standard JUnit setup, so utility classes are tested
 * using standalone classes with a main method.
 */
public class WAVHeaderTest {
    public static void main(String[] args) {
        try {
            testToString();
            testToStringWithNullHeader();
            System.out.println("All tests passed!");
        } catch (Throwable t) {
            t.printStackTrace();
            System.exit(1);
        }
    }

    private static void testToString() {
        // sampleRate = 44100 (0xAC44), numChannels = 2, numSamples = 100 (0x64)
        // mNumBytesPerSample = 4
        // RIFF size = 36 + 100 * 4 = 436 (0x000001B4)
        // byteRate = 44100 * 4 = 176400 (0x0002B110)
        // data size = 100 * 4 = 400 (0x00000190)

        WAVHeader header = new WAVHeader(44100, 2, 100);
        String output = header.toString();

        // Expected format: 32 bytes (8 * 4-byte chunks) per line, space every 4 bytes.
        // Line 1 (32 bytes):
        // 52494646 (RIFF)
        // B4010000 (size 436)
        // 57415645 (WAVE)
        // 666D7420 (fmt )
        // 10000000 (16)
        // 01000200 (format 1, channels 2)
        // 44AC0000 (44100)
        // 10B10200 (176400)
        // Line 2 (12 bytes):
        // 04001000 (4, 16)
        // 64617461 (data)
        // 90010000 (400)

        String expected = "52494646 B4010000 57415645 666D7420 10000000 01000200 44AC0000 10B10200\n" +
                          "04001000 64617461 90010000";

        if (!expected.equals(output)) {
            throw new AssertionError("testToString failed!\nExpected:\n" + expected + "\nActual:\n" + output);
        }
    }

    private static void testToStringWithNullHeader() throws Exception {
        WAVHeader header = new WAVHeader(44100, 2, 100);
        Field field = WAVHeader.class.getDeclaredField("mHeader");
        field.setAccessible(true);
        field.set(header, null);

        String output = header.toString();
        if (!"".equals(output)) {
            throw new AssertionError("testToStringWithNullHeader failed! Expected empty string, got: " + output);
        }
    }
}
