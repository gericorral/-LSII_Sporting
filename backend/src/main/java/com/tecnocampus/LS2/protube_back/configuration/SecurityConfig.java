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

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

@Configuration
public class SecurityConfig {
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
     * and the backend-served bundle on port 8080). Redirect back to the configured origin the OAuth callback
     * arrived on, falling back to the first configured one so arbitrary hosts are never trusted.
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
            String origin = requestOrigin(request);
            for (String candidate : candidates) {
                if (candidate.equalsIgnoreCase(origin)) {
                    return candidate;
                }
            }
        }
        return candidates.get(0);
    }

    private static String withoutTrailingSlash(String url) {
        String result = url;
        while (result.endsWith("/")) {
            result = result.substring(0, result.length() - 1);
        }
        return result;
    }

    private static String requestOrigin(HttpServletRequest request) {
        String scheme = request.getScheme();
        int port = request.getServerPort();
        boolean defaultPort = port <= 0
                || ("http".equalsIgnoreCase(scheme) && port == 80)
                || ("https".equalsIgnoreCase(scheme) && port == 443);
        return scheme + "://" + request.getServerName() + (defaultPort ? "" : ":" + port);
    }

    private String errorMessage(Exception exception) {
        Throwable cause = exception.getCause() instanceof GoogleAccountConflictException
                ? exception.getCause() : exception;
        return cause.getMessage() == null ? "Google sign-in failed." : cause.getMessage();
    }
}