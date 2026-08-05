package com.finpilot.backend.common.security;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.util.UUID;

/**
 * Temporary current-user resolution from an "X-User-Id" header, standing in until the
 * platform authentication module (AUTH-015) issues verified sessions/tokens. Every
 * endpoint scopes queries through {@link #getCurrentUserId()} so no user can ever read
 * or act on another user's data.
 */
@Component
public class HeaderCurrentUserProvider implements CurrentUserProvider {

    private static final String USER_ID_HEADER = "X-User-Id";

    @Override
    public UUID getCurrentUserId() {
        ServletRequestAttributes attributes =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
        if (attributes == null) {
            throw new IllegalStateException("No active HTTP request");
        }
        HttpServletRequest request = attributes.getRequest();
        String header = request.getHeader(USER_ID_HEADER);
        if (header == null || header.isBlank()) {
            throw new IllegalStateException("Missing " + USER_ID_HEADER + " header");
        }
        return UUID.fromString(header);
    }
}
