CREATE TABLE notification (
                              id BIGSERIAL PRIMARY KEY,

                              incident_id BIGINT NOT NULL
                                  REFERENCES incident(id) ON DELETE CASCADE,

                              endpoint_id BIGINT NOT NULL
                                  REFERENCES monitored_endpoint(id) ON DELETE CASCADE,

                              event_type VARCHAR(30) NOT NULL,

                              recipient VARCHAR(255) NOT NULL,

                              subject VARCHAR(500) NOT NULL,

                              body TEXT NOT NULL,

                              status VARCHAR(20) NOT NULL DEFAULT 'PENDING',

                              attempts INTEGER NOT NULL DEFAULT 0,

                              created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                              updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                              next_attempt_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),

                              claimed_at TIMESTAMPTZ,

                              sent_at TIMESTAMPTZ,

                              last_error TEXT,

                              CONSTRAINT chk_notification_status
                                  CHECK (status IN ('PENDING', 'PROCESSING', 'SENT', 'FAILED')),

                              CONSTRAINT chk_notification_event
                                  CHECK (event_type IN ('INCIDENT_OPENED', 'INCIDENT_RESOLVED')),

                              CONSTRAINT chk_notification_attempts
                                  CHECK (attempts >= 0),

                              CONSTRAINT uq_notification_incident_event
                                  UNIQUE (incident_id, event_type)
);

CREATE INDEX idx_notification_pending
    ON notification(next_attempt_at, created_at)
    WHERE status = 'PENDING';

CREATE INDEX idx_notification_processing
    ON notification(claimed_at)
    WHERE status = 'PROCESSING';

CREATE INDEX idx_notification_incident
    ON notification(incident_id);