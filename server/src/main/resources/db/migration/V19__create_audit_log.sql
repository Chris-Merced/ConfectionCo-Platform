-- Admin-only audit trail for order submissions and payment/order errors
-- (failed/expired Stripe checkouts, failed refunds, webhook processing errors),
-- so the admin can match a submission to its eventual payment outcome.
CREATE TABLE audit_log (
    id               BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    event_type       VARCHAR(64) NOT NULL,
    severity         VARCHAR(16) NOT NULL,
    order_id         BIGINT REFERENCES orders(id) ON DELETE SET NULL,
    stripe_event_id  VARCHAR(255),
    message          TEXT NOT NULL,
    detail           TEXT,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_audit_log_created_at ON audit_log (created_at DESC);
CREATE INDEX idx_audit_log_order_id ON audit_log (order_id) WHERE order_id IS NOT NULL;
