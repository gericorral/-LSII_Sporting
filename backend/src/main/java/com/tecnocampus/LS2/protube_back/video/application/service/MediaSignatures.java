package com.tecnocampus.LS2.protube_back.video.application.service;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Locale;
import java.util.Optional;

/**
 * Detects media types from their leading bytes so uploads cannot pass validation by declaring a
 * misleading MIME type.
 */
final class MediaSignatures {
    static final int HEADER_LENGTH = 12;

    private MediaSignatures() {
    }

    /**
     * Wraps the stream so its header can be inspected and then replayed to the storage adapter.
     */
    static BufferedInputStream replayable(InputStream content) {
        return content instanceof BufferedInputStream buffered ? buffered : new BufferedInputStream(content);
    }

    static byte[] peekHeader(BufferedInputStream content) throws IOException {
        content.mark(HEADER_LENGTH);
        byte[] header = content.readNBytes(HEADER_LENGTH);
        content.reset();
        return header;
    }

    static boolean isMp4(byte[] header) {
        return header.length >= 8 && ascii(header, 4, 4).equals("ftyp");
    }

    static Optional<String> imageType(byte[] header) {
        if (header.length >= 3 && (header[0] & 0xFF) == 0xFF && (header[1] & 0xFF) == 0xD8
                && (header[2] & 0xFF) == 0xFF) {
            return Optional.of("image/jpeg");
        }
        if (header.length >= 8 && Arrays.equals(Arrays.copyOf(header, 8),
                new byte[]{(byte) 0x89, 'P', 'N', 'G', '\r', '\n', 0x1A, '\n'})) {
            return Optional.of("image/png");
        }
        if (header.length >= 6) {
            String gif = ascii(header, 0, 6);
            if (gif.equals("GIF87a") || gif.equals("GIF89a")) {
                return Optional.of("image/gif");
            }
        }
        if (header.length >= 12 && ascii(header, 0, 4).equals("RIFF") && ascii(header, 8, 4).equals("WEBP")) {
            return Optional.of("image/webp");
        }
        return Optional.empty();
    }

    static boolean matchesImageType(byte[] header, String declaredType) {
        String declared = declaredType == null ? "" : declaredType.toLowerCase(Locale.ROOT);
        return imageType(header).map(declared::equals).orElse(false);
    }

    private static String ascii(byte[] bytes, int offset, int length) {
        return new String(bytes, offset, length, StandardCharsets.US_ASCII);
    }
}
