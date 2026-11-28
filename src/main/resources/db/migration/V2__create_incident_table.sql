CREATE TABLE incident (
                          id BIGSERIAL PRIMARY KEY,
                          endpoint_id BIGINT NOT NULL REFERENCES monitored_endpoint(id) ON DELETE CASCADE,
                          status VARCHAR(20) NOT NULL,
                          started_at TIMESTAMPTZ NOT NULL,
                          resolved_at TIMESTAMPTZ,
                          duration_seconds BIGINT,
                          cause VARCHAR(1000)
);

CREATE INDEX idx_incident_endpoint_started
    ON incident(endpoint_id, started_at DESC);

CREATE INDEX idx_incident_status
    ON incident(status);

-- At most one OPEN incident per endpoint.
CREATE UNIQUE INDEX idx_incident_one_open_per_endpoint
    ON incident(endpoint_id)
    WHERE status = 'OPEN';