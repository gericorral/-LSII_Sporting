package com.tecnocampus.LS2.protube_back.video;

import java.io.ByteArrayOutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;

/**
 * Builds minimal ISO base media files so upload and duration tests do not need binary fixtures.
 */
public final class Mp4Samples {
    public static final byte[] PNG_HEADER = {(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n', 0, 0, 0, 0};

    private Mp4Samples() {
    }

    public static byte[] ftyp() {
        return box("ftyp", "isom\0\0\0\0isomiso2".getBytes(StandardCharsets.US_ASCII));
    }

    public static byte[] mp4WithDuration(long timescale, long duration) {
        return concat(ftyp(), box("moov", mvhdV0(timescale, duration)));
    }

    public static byte[] mvhdV0(long timescale, long duration) {
        ByteBuffer payload = ByteBuffer.allocate(4 + 8 + 8);
        payload.putInt(0);
        payload.putInt(0).putInt(0);
        payload.putInt((int) timescale).putInt((int) duration);
        return box("mvhd", payload.array());
    }

    public static byte[] mvhdV1(long timescale, long duration) {
        ByteBuffer payload = ByteBuffer.allocate(4 + 16 + 12);
        payload.putInt(0x01000000);
        payload.putLong(0).putLong(0);
        payload.putInt((int) timescale).putLong(duration);
        return box("mvhd", payload.array());
    }

    public static byte[] box(String type, byte[] payload) {
        ByteBuffer buffer = ByteBuffer.allocate(8 + payload.length);
        buffer.putInt(8 + payload.length);
        buffer.put(type.getBytes(StandardCharsets.US_ASCII));
        buffer.put(payload);
        return buffer.array();
    }

    public static byte[] largeBox(String type, byte[] payload) {
        ByteBuffer buffer = ByteBuffer.allocate(16 + payload.length);
        buffer.putInt(1);
        buffer.put(type.getBytes(StandardCharsets.US_ASCII));
        buffer.putLong(16L + payload.length);
        buffer.put(payload);
        return buffer.array();
    }

    public static byte[] concat(byte[]... parts) {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        for (byte[] part : parts) {
            output.writeBytes(part);
        }
        return output.toByteArray();
    }
}
