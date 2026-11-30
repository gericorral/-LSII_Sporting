package com.tecnocampus.LS2.protube_back.video.application.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.tecnocampus.LS2.protube_back.video.Mp4Samples;
import com.tecnocampus.LS2.protube_back.video.domain.port.in.UploadVideoUseCase;
import com.tecnocampus.LS2.protube_back.video.infrastructure.adapter.out.storage.FileVideoPublicationAdapter;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class VideoUploadServiceTest {

    @Test
    void publishesVideoMetadataAndThumbnail(@TempDir Path store) throws Exception {
        VideoUploadService service = service(store);

        var result = service.upload(
                " Uploaded title ", " Description ", file(new byte[] {1, 2, 3}), thumbnail(), UUID.randomUUID()
        );

        assertEquals("Uploaded title", result.title());
        assertEquals("Description", result.description());
        try (var files = Files.list(store)) {
            assertEquals(3, files.count());
        }
        assertEquals("Uploaded title", new ObjectMapper()
                .readTree(store.resolve(result.id() + ".json").toFile()).path("title").asText());
        assertEquals("Description", new ObjectMapper()
                .readTree(store.resolve(result.id() + ".json").toFile()).path("meta").path("description").asText());
        assertEquals(true, Files.isRegularFile(store.resolve(result.id() + ".png")));
        assertEquals(4, result.duration());
        assertEquals(4, new ObjectMapper()
                .readTree(store.resolve(result.id() + ".json").toFile()).path("duration").asInt());
    }

    @Test
    void rejectsFilesWhoseContentDoesNotMatchTheDeclaredType(@TempDir Path store) throws Exception {
        VideoUploadService service = service(store);
        byte[] text = "this is not a video".getBytes();

        var fakeVideo = assertThrows(UploadVideoUseCase.InvalidUploadException.class, () -> service.upload(
                "Title", "Description",
                new UploadVideoUseCase.VideoFile(new ByteArrayInputStream(text), text.length, "video/mp4"),
                thumbnail(), UUID.randomUUID()));
        var fakeImage = assertThrows(UploadVideoUseCase.InvalidUploadException.class, () -> service.upload(
                "Title", "Description", file(new byte[] {1}),
                new UploadVideoUseCase.ThumbnailFile(new ByteArrayInputStream(text), text.length, "image/png"),
                UUID.randomUUID()));
        var mismatchedImage = assertThrows(UploadVideoUseCase.InvalidUploadException.class, () -> service.upload(
                "Title", "Description", file(new byte[] {1}),
                new UploadVideoUseCase.ThumbnailFile(new ByteArrayInputStream(Mp4Samples.PNG_HEADER),
                        Mp4Samples.PNG_HEADER.length, "image/jpeg"),
                UUID.randomUUID()));

        assertEquals("The video file is not a valid MP4.", fakeVideo.getMessage());
        assertEquals("The thumbnail is not a valid JPEG, PNG, WebP or GIF image.", fakeImage.getMessage());
        assertEquals("The thumbnail is not a valid JPEG, PNG, WebP or GIF image.", mismatchedImage.getMessage());
        try (var files = Files.list(store)) {
            assertEquals(0, files.count());
        }
    }

    @Test
    void reportsUnreadableUploadsAsFailures(@TempDir Path store) {
        VideoUploadService service = service(store);
        InputStream broken = new InputStream() {
            @Override
            public int read() throws IOException {
                throw new IOException("connection reset");
            }
        };

        assertThrows(UploadVideoUseCase.UploadFailedException.class, () -> service.upload(
                "Title", "Description", new UploadVideoUseCase.VideoFile(broken, 10, "video/mp4"),
                thumbnail(), UUID.randomUUID()));
    }

    @Test
    void rejectsMissingMetadataAndUnsupportedFiles(@TempDir Path store) {
        VideoUploadService service = service(store);

        assertThrows(UploadVideoUseCase.InvalidUploadException.class, () -> service.upload(
                "", "Description", file(new byte[] {1}), thumbnail(), UUID.randomUUID()));
        assertThrows(UploadVideoUseCase.InvalidUploadException.class, () -> service.upload(
                "Title", "Description",
                new UploadVideoUseCase.VideoFile(new ByteArrayInputStream(new byte[] {1}), 1, "video/x-msvideo"),
                thumbnail(), UUID.randomUUID()));
        assertThrows(UploadVideoUseCase.InvalidUploadException.class, () -> service.upload(
                "Title", "", file(new byte[] {1}), thumbnail(), UUID.randomUUID()));
        assertThrows(UploadVideoUseCase.InvalidUploadException.class, () -> service.upload(
                "Title", "Description", null, thumbnail(), UUID.randomUUID()));
        assertThrows(UploadVideoUseCase.InvalidUploadException.class, () -> service.upload(
                "Title", "Description", file(new byte[0]), thumbnail(), UUID.randomUUID()));
        assertThrows(UploadVideoUseCase.InvalidUploadException.class, () -> service.upload(
                "x".repeat(256), "Description", file(new byte[] {1}), thumbnail(), UUID.randomUUID()));
        assertThrows(UploadVideoUseCase.InvalidUploadException.class, () -> service.upload(
                "Title", "Description",
                new UploadVideoUseCase.VideoFile(new ByteArrayInputStream(new byte[] {1}),
                        100L * 1024 * 1024 + 1, "video/mp4"),
                thumbnail(), UUID.randomUUID()));
        assertThrows(UploadVideoUseCase.InvalidUploadException.class, () -> service.upload(
                "Title", "Description", file(new byte[] {1}), null, UUID.randomUUID()));
        assertThrows(UploadVideoUseCase.InvalidUploadException.class, () -> service.upload(
                "Title", "Description", file(new byte[] {1}),
                new UploadVideoUseCase.ThumbnailFile(new ByteArrayInputStream(new byte[] {1}), 1, "text/plain"),
                UUID.randomUUID()));
    }

    @Test
    void wrapsPublicationFailure(@TempDir Path store) {
        VideoUploadService service = new VideoUploadService(
                (id, title, description, ownerId, video, thumbnail) -> {
                    throw new IllegalStateException("disk full");
                }
        );

        assertThrows(UploadVideoUseCase.UploadFailedException.class, () -> service.upload(
                "Title", "Description", file(new byte[] {1}), thumbnail(), UUID.randomUUID()));
    }

    @Test
    void rejectsNullFileContentAndPropagatesInvalidUpload(@TempDir Path store) {
        VideoUploadService service = service(store);

        assertThrows(UploadVideoUseCase.InvalidUploadException.class, () -> service.upload(
                "Title", "Description",
                new UploadVideoUseCase.VideoFile(null, 1, "video/mp4"),
                thumbnail(), UUID.randomUUID()));
        assertThrows(UploadVideoUseCase.InvalidUploadException.class, () -> service.upload(
                "Title", "Description", file(new byte[] {1}),
                new UploadVideoUseCase.ThumbnailFile(null, 1, "image/png"),
                UUID.randomUUID()));
        assertThrows(UploadVideoUseCase.InvalidUploadException.class, () -> service.upload(
                "Title", "Description", file(new byte[] {1}),
                new UploadVideoUseCase.ThumbnailFile(new ByteArrayInputStream(new byte[] {1}), 0, "image/png"),
                UUID.randomUUID()));

        VideoUploadService propagating = new VideoUploadService(
                (id, title, description, ownerId, video, thumbnail) -> {
                    throw new UploadVideoUseCase.InvalidUploadException("Rejected by storage");
                }
        );
        assertThrows(UploadVideoUseCase.InvalidUploadException.class, () -> propagating.upload(
                "Title", "Description", file(new byte[] {1}), thumbnail(), UUID.randomUUID()));
    }

    private VideoUploadService service(Path store) {
        return new VideoUploadService(new FileVideoPublicationAdapter(store.toString(), new ObjectMapper()));
    }

    /**
     * Prefixes non-empty content with a valid MP4 header so validation reaches the rule under test.
     */
    private UploadVideoUseCase.VideoFile file(byte[] content) {
        byte[] bytes = content.length == 0 ? content : Mp4Samples.concat(Mp4Samples.mp4WithDuration(1000, 4000), content);
        return new UploadVideoUseCase.VideoFile(new ByteArrayInputStream(bytes), bytes.length, "video/mp4");
    }

    private UploadVideoUseCase.ThumbnailFile thumbnail() {
        return new UploadVideoUseCase.ThumbnailFile(
                new ByteArrayInputStream(Mp4Samples.PNG_HEADER), Mp4Samples.PNG_HEADER.length, "image/png");
    }
}