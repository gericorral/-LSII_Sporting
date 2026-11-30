package com.tecnocampus.LS2.protube_back.auth.infrastructure.adapter.in.web;

import com.tecnocampus.LS2.protube_back.auth.application.port.in.ProfileUseCase;
import com.tecnocampus.LS2.protube_back.auth.application.port.out.SessionPort;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/profiles")
@Tag(name = "Profiles", description = "Operaciones relacionadas con los perfiles de usuario")
public class ProfileController {
    private static final int MAX_DISPLAY_NAME_LENGTH = 50;
    private final ProfileUseCase profileUseCase;
    private final SessionPort sessionPort;

    public ProfileController(ProfileUseCase profileUseCase, SessionPort sessionPort) {
        this.profileUseCase = profileUseCase;
        this.sessionPort = sessionPort;
    }

    @GetMapping("/me")
    @Operation(summary = "Obtener perfil propio", description = "Devuelve el perfil del usuario autenticado")
    public ResponseEntity<?> getOwnProfile() {
        UUID userId = sessionPort.currentUserId();
        if (userId == null) return unauthorized();
        return ResponseEntity.ok(ProfileResponse.from(profileUseCase.get(userId)));
    }

    @PutMapping("/me")
    @Operation(summary = "Actualizar perfil propio", description = "Actualiza el perfil del usuario autenticado")
    public ResponseEntity<?> updateOwnProfile(@RequestBody ProfileRequest request) {
        UUID userId = sessionPort.currentUserId();
        if (userId == null) return unauthorized();
        Map<String, String> error = request.validationError();
        if (error != null) return ResponseEntity.badRequest().body(error);
        return ResponseEntity.ok(ProfileResponse.from(profileUseCase.update(userId, request.toUpdate())));
    }

    @GetMapping("/{userId}")
    @Operation(summary = "Obtener perfil público", description = "Devuelve el perfil público de un usuario")
    public ResponseEntity<?> getPublicProfile(@PathVariable UUID userId) {
        ProfileUseCase.Profile profile = profileUseCase.get(userId);
        return profile.publicProfile()
                ? ResponseEntity.ok(ProfileResponse.from(profile))
                : ResponseEntity.status(HttpStatus.NOT_FOUND).build();
    }

    private ResponseEntity<Map<String, String>> unauthorized() {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", "Authentication required"));
    }

    @ExceptionHandler(ProfileUseCase.ProfileNotFoundException.class)
    ResponseEntity<Void> notFound() {
        return ResponseEntity.notFound().build();
    }

    public record ProfileRequest(
            String displayName, String description, String avatarPath,
            String website, String location, Boolean publicProfile
    ) {
        Map<String, String> validationError() {
            if (displayName != null && displayName.length() > MAX_DISPLAY_NAME_LENGTH)
                return Map.of("field", "displayName", "message",
                        "Display name must be at most " + MAX_DISPLAY_NAME_LENGTH + " characters.");
            if (description != null && description.length() > 2000)
                return Map.of("field", "description", "message", "Description must be at most 2000 characters.");
            if (website != null && website.length() > 500)
                return Map.of("field", "website", "message", "Website must be at most 500 characters.");
            if (!isBlank(website) && !isHttpUrl(website))
                return Map.of("field", "website", "message", "Website must be an http or https URL.");
            if (!isBlank(avatarPath) && !isHttpUrl(avatarPath) && !avatarPath.trim().startsWith("/media/"))
                return Map.of("field", "avatarPath", "message", "Avatar URL must be an http or https URL.");
            if (location != null && location.length() > 200)
                return Map.of("field", "location", "message", "Location must be at most 200 characters.");
            return null;
        }

        ProfileUseCase.ProfileUpdate toUpdate() {
            return new ProfileUseCase.ProfileUpdate(blankToNull(displayName), blankToNull(description),
                    blankToNull(avatarPath), blankToNull(website), blankToNull(location),
                    publicProfile == null || publicProfile);
        }

        private static boolean isBlank(String value) {
            return value == null || value.isBlank();
        }

        private static String blankToNull(String value) {
            return isBlank(value) ? null : value.trim();
        }

        private static boolean isHttpUrl(String value) {
            try {
                java.net.URI uri = new java.net.URI(value.trim());
                String scheme = uri.getScheme();
                return uri.getHost() != null
                        && ("http".equalsIgnoreCase(scheme) || "https".equalsIgnoreCase(scheme));
            } catch (java.net.URISyntaxException exception) {
                return false;
            }
        }
    }

    public record ProfileResponse(
            UUID userId, String username, String displayName, String description,
            String avatarPath, String website, String location, boolean publicProfile
    ) {
        static ProfileResponse from(ProfileUseCase.Profile profile) {
            return new ProfileResponse(profile.userId(), profile.username(), profile.displayName(),
                    profile.description(), profile.avatarPath(), profile.website(), profile.location(),
                    profile.publicProfile());
        }
    }
}