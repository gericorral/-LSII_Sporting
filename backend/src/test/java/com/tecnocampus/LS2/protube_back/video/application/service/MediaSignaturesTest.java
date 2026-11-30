package com.tecnocampus.LS2.protube_back.video.application.service;

import org.junit.jupiter.api.Test;

import java.io.BufferedInputStream;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

import static com.tecnocampus.LS2.protube_back.video.Mp4Samples.PNG_HEADER;
import static com.tecnocampus.LS2.protube_back.video.Mp4Samples.mp4WithDuration;
import static org.junit.jupiter.api.Assertions.*;

class MediaSignaturesTest {

    @Test
    void detectsMp4AndRejectsOtherContent() {
        assertTrue(MediaSignatures.isMp4(mp4WithDuration(1000, 1000)));
        assertFalse(MediaSignatures.isMp4("this is text".getBytes(StandardCharsets.US_ASCII)));
        assertFalse(MediaSignatures.isMp4(new byte[]{1, 2, 3}));
    }

    @Test
    void detectsSupportedImageFormats() {
        assertEquals(Optional.of("image/jpeg"), MediaSignatures.imageType(new byte[]{(byte) 0xFF, (byte) 0xD8, (byte) 0xFF, 0}));
        assertEquals(Optional.of("image/png"), MediaSignatures.imageType(PNG_HEADER));
        assertEquals(Optional.of("image/gif"), MediaSignatures.imageType("GIF87a......".getBytes(StandardCharsets.US_ASCII)));
        assertEquals(Optional.of("image/gif"), MediaSignatures.imageType("GIF89a......".getBytes(StandardCharsets.US_ASCII)));
        assertEquals(Optional.of("image/webp"), MediaSignatures.imageType("RIFF....WEBP".getBytes(StandardCharsets.US_ASCII)));
        assertEquals(Optional.empty(), MediaSignatures.imageType("RIFF....WAVE".getBytes(StandardCharsets.US_ASCII)));
        assertEquals(Optional.empty(), MediaSignatures.imageType("GIF90a".getBytes(StandardCharsets.US_ASCII)));
        assertEquals(Optional.empty(), MediaSignatures.imageType(new byte[]{(byte) 0xFF, (byte) 0xD8, 0}));
        assertEquals(Optional.empty(), MediaSignatures.imageType(new byte[]{(byte) 0xFF, 0, 0}));
        assertEquals(Optional.empty(), MediaSignatures.imageType(new byte[]{1, 2}));
    }

    @Test
    void requiresTheDeclaredImageTypeToMatchTheContent() {
        assertTrue(MediaSignatures.matchesImageType(PNG_HEADER, "IMAGE/PNG"));
        assertFalse(MediaSignatures.matchesImageType(PNG_HEADER, "image/jpeg"));
        assertFalse(MediaSignatures.matchesImageType(PNG_HEADER, null));
        assertFalse(MediaSignatures.matchesImageType("plain text".getBytes(StandardCharsets.US_ASCII), "image/png"));
    }

    @Test
    void peeksTheHeaderWithoutConsumingTheStream() throws IOException {
        byte[] content = mp4WithDuration(1000, 2000);
        BufferedInputStream stream = MediaSignatures.replayable(new ByteArrayInputStream(content));

        assertTrue(MediaSignatures.isMp4(MediaSignatures.peekHeader(stream)));
        assertArrayEquals(content, stream.readAllBytes());
        assertSame(stream, MediaSignatures.replayable(stream));
    }
}
