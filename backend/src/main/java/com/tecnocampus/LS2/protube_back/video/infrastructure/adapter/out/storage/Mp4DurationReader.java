package com.tecnocampus.LS2.protube_back.video.infrastructure.adapter.out.storage;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Optional;

/**
 * Reads the playback duration from the ISO base media {@code moov/mvhd} box of an MP4 file without
 * external tools such as ffprobe, which are not available in the runtime image.
 */
final class Mp4DurationReader {
    private static final int BOX_HEADER = 8;

    private Mp4DurationReader() {
    }

    static Optional<Integer> readSeconds(Path file) {
        try (FileChannel channel = FileChannel.open(file, StandardOpenOption.READ)) {
            Optional<long[]> moov = findBox(channel, 0, channel.size(), "moov");
            if (moov.isEmpty()) {
                return Optional.empty();
            }
            Optional<long[]> mvhd = findBox(channel, moov.get()[0], moov.get()[1], "mvhd");
            if (mvhd.isEmpty()) {
                return Optional.empty();
            }
            return readMovieHeader(channel, mvhd.get()[0]);
        } catch (IOException | RuntimeException exception) {
            return Optional.empty();
        }
    }

    /**
     * Returns {payloadStart, payloadEnd} of the first box of the given type in [start, end).
     */
    private static Optional<long[]> findBox(FileChannel channel, long start, long end, String type)
            throws IOException {
        long position = start;
        while (position + BOX_HEADER <= end) {
            ByteBuffer header = read(channel, position, BOX_HEADER);
            long size = Integer.toUnsignedLong(header.getInt());
            String boxType = new String(new byte[]{header.get(), header.get(), header.get(), header.get()},
                    StandardCharsets.US_ASCII);
            long headerLength = BOX_HEADER;
            if (size == 1) {
                size = read(channel, position + BOX_HEADER, 8).getLong();
                headerLength += 8;
            } else if (size == 0) {
                size = end - position;
            }
            if (size < headerLength || position + size > end) {
                return Optional.empty();
            }
            if (boxType.equals(type)) {
                return Optional.of(new long[]{position + headerLength, position + size});
            }
            position += size;
        }
        return Optional.empty();
    }

    private static Optional<Integer> readMovieHeader(FileChannel channel, long payloadStart) throws IOException {
        int version = read(channel, payloadStart, 1).get();
        long timescale;
        long duration;
        if (version == 1) {
            ByteBuffer fields = read(channel, payloadStart + 4 + 16, 12);
            timescale = Integer.toUnsignedLong(fields.getInt());
            duration = fields.getLong();
        } else {
            ByteBuffer fields = read(channel, payloadStart + 4 + 8, 8);
            timescale = Integer.toUnsignedLong(fields.getInt());
            duration = Integer.toUnsignedLong(fields.getInt());
        }
        if (timescale == 0 || duration <= 0) {
            return Optional.empty();
        }
        return Optional.of((int) Math.round((double) duration / timescale));
    }

    private static ByteBuffer read(FileChannel channel, long position, int length) throws IOException {
        ByteBuffer buffer = ByteBuffer.allocate(length);
        while (buffer.hasRemaining()) {
            if (channel.read(buffer, position + buffer.position()) < 0) {
                throw new IOException("Unexpected end of MP4 file");
            }
        }
        buffer.flip();
        return buffer;
    }
}
