package com.helpdesk.domain;

public enum Priority {
    LOW(48), MEDIUM(24), HIGH(8), CRITICAL(2);

    private final int slaHours;

    Priority(int slaHours) {
        this.slaHours = slaHours;
    }

    public int getSlaHours() {
        return slaHours;
    }

    /** CR-01: the next higher priority; CRITICAL stays CRITICAL. */
    public Priority next() {
        return this == CRITICAL ? CRITICAL : values()[ordinal() + 1];
    }
}
