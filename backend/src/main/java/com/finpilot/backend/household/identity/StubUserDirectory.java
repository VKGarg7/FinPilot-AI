package com.finpilot.backend.household.identity;

import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;
import java.util.regex.Pattern;

/**
 * Placeholder standing in for the real identity/user directory pending AUTH-015. Never
 * resolves an existing account (there's no registry to check yet) — every invite is
 * treated as a new-user sign-up invite — but does perform real email/phone shape
 * validation so the "must resolve to a valid recipient" rule has a real effect today.
 */
@Component
public class StubUserDirectory implements UserDirectory {

    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9]{10,15}$");

    @Override
    public Optional<UUID> findUserIdByContact(String contact) {
        return Optional.empty();
    }

    @Override
    public boolean isValidContact(String contact) {
        if (contact == null || contact.isBlank()) {
            return false;
        }
        String trimmed = contact.trim();
        return EMAIL.matcher(trimmed).matches() || PHONE.matcher(trimmed).matches();
    }
}
