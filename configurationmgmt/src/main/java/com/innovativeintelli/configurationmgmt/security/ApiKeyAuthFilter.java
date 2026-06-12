package com.innovativeintelli.configurationmgmt.security;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Collections;

/**
 * Authenticates machine-to-machine requests using a static API key supplied in the
 * {@code X-API-Key} header and compared against the configured {@code app.apiKey}.
 *
 * Modeled on {@link JwtAuthenticationFilter}: it is non-blocking (always continues the
 * chain) and only populates the security context when it can positively authenticate,
 * so it never tears down an authentication established by another filter.
 */
public class ApiKeyAuthFilter extends OncePerRequestFilter {

    private static final String API_KEY_HEADER = "X-API-Key";

    @Value("${app.apiKey:}")
    private String configuredApiKey;

    private static final Logger logger = LoggerFactory.getLogger(ApiKeyAuthFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain) throws ServletException, IOException {
        try {
            String apiKey = request.getHeader(API_KEY_HEADER);

            // Only act when an API key is present, nobody has authenticated yet, and the key matches.
            if (StringUtils.hasText(apiKey)
                    && SecurityContextHolder.getContext().getAuthentication() == null
                    && isValidApiKey(apiKey)) {

                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        "api-client",
                        null,
                        Collections.singletonList(new SimpleGrantedAuthority("ROLE_API_CLIENT")));
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception ex) {
            logger.error("Could not set api key authentication in security context", ex);
        }

        filterChain.doFilter(request, response);
    }

    private boolean isValidApiKey(String providedKey) {
        // Fail closed: with no key configured, no request can authenticate via the API key path.
        if (!StringUtils.hasText(configuredApiKey)) {
            return false;
        }
        // Constant-time comparison to avoid leaking the key through response timing.
        return MessageDigest.isEqual(
                configuredApiKey.getBytes(StandardCharsets.UTF_8),
                providedKey.getBytes(StandardCharsets.UTF_8));
    }
}
