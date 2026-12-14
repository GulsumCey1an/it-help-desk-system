package com.helpdesk.web;

/** The request does not identify a known (synthetic) user. Mapped to HTTP 401. */
public class UnknownUserException extends RuntimeException {
    public UnknownUserException(String message) {
        super(message);
    }
}
