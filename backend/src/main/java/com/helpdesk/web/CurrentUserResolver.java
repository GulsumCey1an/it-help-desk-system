package com.helpdesk.web;

import com.helpdesk.domain.User;
import com.helpdesk.service.UserDirectory;
import org.springframework.stereotype.Component;

/**
 * Simulated identity: the caller names a synthetic user in the X-User-Id header.
 * Not an authentication mechanism (design decision 3 in the SRS); authorization
 * rules are still enforced server-side.
 */
@Component
public class CurrentUserResolver {

    public static final String HEADER = "X-User-Id";

    private final UserDirectory users;

    public CurrentUserResolver(UserDirectory users) {
        this.users = users;
    }

    public User resolve(String headerValue) {
        if (headerValue == null || headerValue.isBlank()) {
            throw new UnknownUserException("Missing " + HEADER + " header");
        }
        try {
            return users.findById(Long.valueOf(headerValue.trim()))
                    .orElseThrow(() -> new UnknownUserException("Unknown user " + headerValue));
        } catch (NumberFormatException e) {
            throw new UnknownUserException("Invalid " + HEADER + " header");
        }
    }

    public User require(Long id, String role) {
        return users.findById(id).orElseThrow(() -> new IllegalArgumentException("Unknown " + role + " " + id));
    }
}
