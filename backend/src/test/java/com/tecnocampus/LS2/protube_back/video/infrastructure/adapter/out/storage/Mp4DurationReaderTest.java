package com.tecnocampus.LS2.protube_back.video.infrastructure.adapter.out.storage;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

import static com.tecnocampus.LS2.protube_back.video.Mp4Samples.*;
import static org.junit.jupiter.api.Assertions.assertEquals;

class Mp4DurationReaderTest {
    @TempDir
    Path directory;

    @Test
    void readsVersionZeroMovieHeaderAndRoundsToSeconds() throws IOException {
        assertEquals(Optional.of(11), Mp4DurationReader.readSeconds(write(mp4WithDuration(1000, 10_500))));
    }

    @Test
    void readsVersionOneHeaderInsideLargeAndOpenEndedBoxes() throws IOException {
        byte[] moov = largeBox("moov", concat(box("trak", new byte[4]), mvhdV1(600, 46_800)));
        assertEquals(Optional.of(78), Mp4DurationReader.readSeconds(write(concat(ftyp(), moov))));

        byte[] openEnded = box("moov", mvhdV0(90_000, 270_000));
        ByteBuffer.wrap(openEnded).putInt(0, 0);
        assertEquals(Optional.of(3), Mp4DurationReader.readSeconds(write(concat(ftyp(), openEnded))));
    }

    @Test
    void returnsEmptyWhenTheDurationCannotBeRead() throws IOException {
        assertEquals(Optional.empty(), Mp4DurationReader.readSeconds(write(ftyp())));
        assertEquals(Optional.empty(), Mp4DurationReader.readSeconds(
                write(concat(ftyp(), box("moov", box("trak", new byte[4]))))));
        assertEquals(Optional.empty(), Mp4DurationReader.readSeconds(write(mp4WithDuration(0, 100))));
        assertEquals(Optional.empty(), Mp4DurationReader.readSeconds(write(mp4WithDuration(1000, 0))));
        assertEquals(Optional.empty(), Mp4DurationReader.readSeconds(write("not a video at all".getBytes())));
        assertEquals(Optional.empty(), Mp4DurationReader.readSeconds(directory.resolve("missing.mp4")));

        byte[] oversized = box("moov", mvhdV0(1000, 5000));
        ByteBuffer.wrap(oversized).putInt(0, 5000);
        assertEquals(Optional.empty(), Mp4DurationReader.readSeconds(write(concat(ftyp(), oversized))));

        byte[] undersized = box("moov", mvhdV0(1000, 5000));
        ByteBuffer.wrap(undersized).putInt(0, 4);
        assertEquals(Optional.empty(), Mp4DurationReader.readSeconds(write(concat(ftyp(), undersized))));

        byte[] truncatedHeader = box("moov", box("mvhd", new byte[]{0, 0, 0, 0}));
        assertEquals(Optional.empty(), Mp4DurationReader.readSeconds(write(concat(ftyp(), truncatedHeader))));
    }

    private Path write(byte[] content) throws IOException {
        Path file = Files.createTempFile(directory, "sample", ".mp4");
        Files.write(file, content);
        return file;
    }
}
