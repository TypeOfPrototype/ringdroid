package com.ringdroid.soundfile;

import java.util.Arrays;

public class MP4HeaderTest {
    public static void main(String[] args) {
        testMP4HeaderBasic();
        testMP4HeaderInvalidInput();
        testMP4HeaderDifferentConfigs();
        testMP4HeaderToString();
        System.out.println("All tests passed!");
    }

    private static void assertTrue(boolean condition, String message) {
        if (!condition) {
            throw new RuntimeException(message);
        }
    }

    public static void testMP4HeaderBasic() {
        int sampleRate = 44100;
        int numChannels = 2;
        int[] frameSizes = new int[] {2, 100, 200};
        int bitrate = 128000;

        byte[] header = MP4Header.getMP4Header(sampleRate, numChannels, frameSizes, bitrate);

        assertTrue(header != null, "Header should not be null");
        assertTrue(header.length > 0, "Header length should be greater than 0");

        assertTrue(containsAtom(header, "ftyp"), "Missing ftyp atom");
        assertTrue(containsAtom(header, "moov"), "Missing moov atom");
        assertTrue(containsAtom(header, "mdat"), "Missing mdat atom");

        MP4Header headerObj = new MP4Header(sampleRate, numChannels, frameSizes, bitrate);
        byte[] header2 = headerObj.getMP4Header();
        assertTrue(Arrays.equals(header, header2), "Static and instance headers should be equal");

        System.out.println("testMP4HeaderBasic passed");
    }

    private static boolean containsAtom(byte[] header, String type) {
        for (int i = 0; i <= header.length - 4; i++) {
            if (header[i] == type.charAt(0) &&
                header[i+1] == type.charAt(1) &&
                header[i+2] == type.charAt(2) &&
                header[i+3] == type.charAt(3)) {
                return true;
            }
        }
        return false;
    }

    public static void testMP4HeaderInvalidInput() {
        int sampleRate = 44100;
        int numChannels = 2;
        int bitrate = 128000;

        assertTrue(MP4Header.getMP4Header(sampleRate, numChannels, null, bitrate) == null,
            "Header should be null for null frameSizes");

        assertTrue(MP4Header.getMP4Header(sampleRate, numChannels, new int[] {2}, bitrate) == null,
            "Header should be null for short frameSizes");

        assertTrue(MP4Header.getMP4Header(sampleRate, numChannels, new int[] {3, 100}, bitrate) == null,
            "Header should be null if first frame size is not 2");

        System.out.println("testMP4HeaderInvalidInput passed");
    }

    public static void testMP4HeaderDifferentConfigs() {
        int[] sampleRates = {8000, 16000, 44100, 48000};
        int[] channels = {1, 2};
        int[] frameSizes = {2, 50, 50, 50};
        int bitrate = 64000;

        for (int sr : sampleRates) {
            for (int c : channels) {
                byte[] header = MP4Header.getMP4Header(sr, c, frameSizes, bitrate);
                assertTrue(header != null, "Header should not be null for " + sr + "Hz, " + c + " channels");
                assertTrue(containsAtom(header, "ftyp"), "Missing ftyp atom for " + sr + "Hz");
                assertTrue(containsAtom(header, "moov"), "Missing moov atom for " + sr + "Hz");
                assertTrue(containsAtom(header, "mdat"), "Missing mdat atom for " + sr + "Hz");
            }
        }
        System.out.println("testMP4HeaderDifferentConfigs passed");
    }

    public static void testMP4HeaderToString() {
        int[] frameSizes = new int[] {2, 10, 10};
        MP4Header headerObj = new MP4Header(44100, 2, frameSizes, 128000);
        String str = headerObj.toString();
        assertTrue(str != null && !str.isEmpty(), "toString() should return non-empty string");
        assertTrue(str.matches("(?s)[0-9A-F\\s\\n]+"), "toString() should only contain hex chars, spaces and newlines");
        System.out.println("testMP4HeaderToString passed");
    }
}
