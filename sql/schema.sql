CREATE TABLE search_recovery_events (
    event_id             UUID PRIMARY KEY,
    occurred_at          TIMESTAMPTZ NOT NULL,
    session_id           VARCHAR(128) NOT NULL,
    customer_key         VARCHAR(128),
    original_query       TEXT NOT NULL,
    interpreted_query    TEXT,
    recovery_type        VARCHAR(64),
    applied_mode         VARCHAR(32),
    recovery_confidence  NUMERIC(8,6),
    product_id           VARCHAR(128),
    rank_position        INTEGER,
    event_type           VARCHAR(32) NOT NULL,
    experiment_id        VARCHAR(128),
    variant_id           VARCHAR(64)
);

CREATE INDEX idx_search_recovery_session
    ON search_recovery_events(session_id, occurred_at);

CREATE INDEX idx_search_recovery_query
    ON search_recovery_events(original_query, occurred_at);

CREATE INDEX idx_search_recovery_experiment
    ON search_recovery_events(experiment_id, variant_id, occurred_at);
