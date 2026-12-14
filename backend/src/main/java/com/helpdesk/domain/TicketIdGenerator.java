package com.helpdesk.domain;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Allocates unique ticket identifiers of the form HD-nnnnnn (SR-05).
 * Thread-safe: concurrent submissions never receive the same identifier (NFR-04).
 */
public class TicketIdGenerator {

    private final AtomicLong sequence = new AtomicLong();

    public String next() {
        return String.format("HD-%06d", sequence.incrementAndGet());
    }
}
