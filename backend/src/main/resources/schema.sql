CREATE TABLE IF NOT EXISTS tickets (
    id VARCHAR(64) PRIMARY KEY,
    title VARCHAR(100) NOT NULL,
    description VARCHAR(2000) NOT NULL,
    category VARCHAR(32) NOT NULL,
    priority VARCHAR(32) NOT NULL,
    creator_id VARCHAR(64) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    sla_deadline TIMESTAMP NOT NULL,
    status VARCHAR(32) NOT NULL,
    assigned_technician_id VARCHAR(64),
    resolution_note VARCHAR(2000),
    resolved_at TIMESTAMP,
    reopen_count INT NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS ticket_audit_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    ticket_id VARCHAR(64) NOT NULL,
    previous_state VARCHAR(32),
    new_state VARCHAR(32) NOT NULL,
    performed_by_id VARCHAR(64) NOT NULL,
    event_timestamp TIMESTAMP NOT NULL,
    note VARCHAR(2000) NOT NULL,
    seq_order INT NOT NULL,
    CONSTRAINT fk_audit_ticket FOREIGN KEY (ticket_id) REFERENCES tickets (id) ON DELETE CASCADE
);