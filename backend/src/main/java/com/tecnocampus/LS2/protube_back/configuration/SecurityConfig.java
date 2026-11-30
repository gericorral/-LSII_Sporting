package com.tecnocampus.LS2.protube_back.configuration;

import com.tecnocampus.LS2.protube_back.auth.application.service.GoogleOAuthService;
import com.tecnocampus.LS2.protube_back.auth.infrastructure.adapter.out.persistence.JdbcGoogleAccountAdapter.GoogleAccountConflictException;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationFailureHandler;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.beans.factory.annotation.Value;
import jakarta.servlet.http.HttpServletRequest;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

@Configuration
public class SecurityConfig {
    private static final String GOOGLE_SIGN_IN_FAILED = "Google sign-in failed.";
    private static final String LOCAL_ACCOUNT_CONFLICT =
            "A local account already uses this email. Sign in with your password; Google was not linked.";

    @Value("${pro_tube.frontend.url:http://localhost:5173}")
    private String frontendUrl;

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http,
                                             AuthenticationSuccessHandler oauthSuccessHandler,
                                             AuthenticationFailureHandler oauthFailureHandler) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html",
                                "/oauth2/**", "/login/**", "/api/**", "/media/**", "/").permitAll()
                        .anyRequest().permitAll())
                .oauth2Login(oauth -> oauth
                        .successHandler(oauthSuccessHandler)
                        .failureHandler(oauthFailureHandler));
        return http.build();
    }

    @Bean
    AuthenticationSuccessHandler oauthSuccessHandler(GoogleOAuthService service) {
        return (request, response, authentication) -> {
            try {
                OAuth2User principal = (OAuth2User) authentication.getPrincipal();
                var user = service.authenticate(principal.getAttribute("sub"), principal.getAttribute("email"),
                        principal.getAttribute("name"));
                request.getSession(true).setAttribute("authenticatedUserId", user.getId());
                response.sendRedirect(frontendBaseUrl(request) + "/#oauth-success");
            } catch (RuntimeException exception) {
                response.sendRedirect(frontendBaseUrl(request) + "/#login?oauthError=" +
                        URLEncoder.encode(errorMessage(exception), StandardCharsets.UTF_8));
            }
        };
    }

    @Bean
    AuthenticationFailureHandler oauthFailureHandler() {
        return (request, response, exception) -> response.sendRedirect(
                frontendBaseUrl(request) + "/#login?oauthError=" +
                        URLEncoder.encode(errorMessage(exception), StandardCharsets.UTF_8));
    }

    /**
     * The frontend may be reachable through several origins (for example the Nginx container on port 80
     * and the backend-served bundle on port 8080). Only configured origins are ever returned: the request
     * contributes just its port and whether it is secure, so the Host header cannot steer the redirect.
     */
    String frontendBaseUrl(HttpServletRequest request) {
        List<String> candidates = Arrays.stream(frontendUrl.split(","))
                .map(String::trim)
                .filter(candidate -> !candidate.isEmpty())
                .map(SecurityConfig::withoutTrailingSlash)
                .toList();
        if (candidates.isEmpty()) {
            return "";
        }
        if (request != null) {
            boolean secure = request.isSecure();
            int requestPort = effectivePort(secure, request.getServerPort());
            for (String candidate : candidates) {
                if (servesPort(candidate, secure, requestPort)) {
                    return candidate;
                }
            }
        }
        return candidates.get(0);
    }

    private static boolean servesPort(String candidate, boolean secure, int port) {
        try {
            URI uri = URI.create(candidate);
            boolean candidateSecure = "https".equalsIgnoreCase(uri.getScheme());
            return candidateSecure == secure && effectivePort(candidateSecure, uri.getPort()) == port;
        } catch (IllegalArgumentException invalidConfiguration) {
            return false;
        }
    }

    private static int effectivePort(boolean secure, int port) {
        if (port > 0) {
            return port;
        }
        return secure ? 443 : 80;
    }

    private static String withoutTrailingSlash(String url) {
        String result = url;
        while (result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    /**
     * Only fixed messages are placed in the redirect so provider or request data is never reflected.
     */
    private static String errorMessage(Exception exception) {
        boolean localAccountConflict = exception instanceof GoogleAccountConflictException
                || exception.getCause() instanceof GoogleAccountConflictException;
        return localAccountConflict ? LOCAL_ACCOUNT_CONFLICT : GOOGLE_SIGN_IN_FAILED;
    }
}