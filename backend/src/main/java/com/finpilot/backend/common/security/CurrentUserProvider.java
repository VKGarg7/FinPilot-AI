package com.finpilot.backend.common.security;

import java.util.UUID;

/**
 * Resolves the authenticated user for the current request. Isolated behind an
 * interface so feature modules don't depend on how authentication is ultimately
 * implemented (session, JWT, etc.) — swap the implementation once the platform's auth
 * mechanism (AUTH-015) is built.
 */
public interface CurrentUserProvider {

    UUID getCurrentUserId();
}
