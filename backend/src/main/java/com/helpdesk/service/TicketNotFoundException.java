package com.helpdesk.service;

/** Thrown when no ticket exists with the requested ID. */
public class TicketNotFoundException extends RuntimeException {
    public TicketNotFoundException(String id) {
        super("Ticket not found: " + id);
    }
}
