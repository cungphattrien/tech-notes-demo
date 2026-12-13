-- Order event log: every important thing that happens to an order (cancel, refund, failed refund) is one row.
-- note is limited to 200 characters: enough for a reason or one error message.
CREATE TABLE order_events (
    id         BIGSERIAL    PRIMARY KEY,
    order_id   BIGINT       NOT NULL REFERENCES orders (id) ON DELETE CASCADE,
    type       TEXT         NOT NULL,
    note       VARCHAR(200),
    created_at TIMESTAMP    NOT NULL
);

CREATE INDEX idx_order_events_order_id ON order_events (order_id);
