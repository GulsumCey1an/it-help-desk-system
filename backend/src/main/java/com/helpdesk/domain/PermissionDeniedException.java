package com.helpdesk.domain;

/** Thrown when the acting user's role or relationship to a ticket does not permit the operation. */
public class PermissionDeniedException extends RuntimeException {
    public PermissionDeniedException(String message) {
        super(message);
    }
}
