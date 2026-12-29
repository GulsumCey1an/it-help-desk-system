package com.helpdesk.domain;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Allocates unique ticket identifiers of the form HD-nnnnnn (SR-05).
 * Thread-safe: concurrent submissions never receive the same identifier (NFR-04).
 */
public class TicketIdGenerator {

    private final AtomicLong sequence;

    public TicketIdGenerator() {
        this(0);
    }

    /** Continues after the highest number that is already stored (KAN-40, restart safety). */
    public TicketIdGenerator(long lastUsed) {
        this.sequence = new AtomicLong(lastUsed);
    }

    public String next() {
        return String.format("HD-%06d", sequence.incrementAndGet());
    }
}
