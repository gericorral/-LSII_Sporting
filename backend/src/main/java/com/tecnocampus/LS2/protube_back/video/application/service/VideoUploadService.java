package com.tecnocampus.LS2.protube_back.video.application.service;

import com.tecnocampus.LS2.protube_back.video.domain.model.VideoSummary;
import com.tecnocampus.LS2.protube_back.video.domain.port.in.UploadVideoUseCase;
import com.tecnocampus.LS2.protube_back.video.domain.port.out.VideoPublicationPort;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.util.UUID;

@Service
public class VideoUploadService implements UploadVideoUseCase {
    private static final long MAX_FILE_SIZE = 100L * 1024 * 1024;
    private static final String MP4_CONTENT_TYPE = "video/mp4";
    private static final java.util.Set<String> THUMBNAIL_CONTENT_TYPES =
            java.util.Set.of("image/jpeg", "image/png", "image/webp", "image/gif");

    private final VideoPublicationPort publicationPort;

    public VideoUploadService(VideoPublicationPort publicationPort) {
        this.publicationPort = publicationPort;
    }

    @Override
    @CacheEvict(value = {"videoCatalog", "videoDetail"}, allEntries = true)
    public VideoSummary upload(String title, String description, VideoFile video,
                               ThumbnailFile thumbnail, UUID ownerId) {
        validate(title, description, video, thumbnail);
        BufferedInputStream videoContent = MediaSignatures.replayable(video.content());
        BufferedInputStream thumbnailContent = MediaSignatures.replayable(thumbnail.content());
        validateSignatures(videoContent, thumbnailContent, thumbnail.contentType());
        try {
            return publicationPort.publish(
                    UUID.randomUUID().toString(), title.trim(), description.trim(), ownerId,
                    new VideoFile(videoContent, video.size(), video.contentType()),
                    new ThumbnailFile(thumbnailContent, thumbnail.size(), thumbnail.contentType())
            );
        } catch (RuntimeException exception) {
            if (exception instanceof InvalidUploadException) {
                throw exception;
            }
            throw new UploadFailedException("Unable to publish the video", exception);
        }
    }

    private void validateSignatures(BufferedInputStream video, BufferedInputStream thumbnail,
                                    String thumbnailContentType) {
        try {
            if (!MediaSignatures.isMp4(MediaSignatures.peekHeader(video))) {
                throw new InvalidUploadException("The video file is not a valid MP4.");
            }
            if (!MediaSignatures.matchesImageType(MediaSignatures.peekHeader(thumbnail), thumbnailContentType)) {
                throw new InvalidUploadException("The thumbnail is not a valid JPEG, PNG, WebP or GIF image.");
            }
        } catch (IOException exception) {
            throw new UploadFailedException("Unable to read the uploaded files", exception);
        }
    }

    private void validate(String title, String description, VideoFile video, ThumbnailFile thumbnail) {
        if (title == null || title.isBlank() || title.trim().length() > 255) {
            throw new InvalidUploadException("Title is required and must contain at most 255 characters.");
        }
        if (description == null || description.isBlank()) {
            throw new InvalidUploadException("Description is required.");
        }
        if (video == null || video.content() == null || video.size() <= 0) {
            throw new InvalidUploadException("A video file is required.");
        }
        if (video.size() > MAX_FILE_SIZE) {
            throw new InvalidUploadException("Video files must not exceed 100 MB.");
        }
        if (!MP4_CONTENT_TYPE.equalsIgnoreCase(video.contentType())) {
            throw new InvalidUploadException("Only MP4 video files are supported.");
        }
        if (thumbnail == null || thumbnail.content() == null || thumbnail.size() <= 0) {
            throw new InvalidUploadException("An image thumbnail is required.");
        }
        if (!THUMBNAIL_CONTENT_TYPES.contains(
                thumbnail.contentType() == null ? "" : thumbnail.contentType().toLowerCase(java.util.Locale.ROOT))) {
            throw new InvalidUploadException("Only JPEG, PNG, WebP or GIF thumbnails are supported.");
        }
    }
}
