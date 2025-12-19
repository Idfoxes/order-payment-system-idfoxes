CREATE TABLE IF NOT EXISTS orders (
    id  UUID PRIMARY KEY DEFAULT uuidv7(),
    address TEXT,
    client_estimate NUMERIC(19,2),
    final_amount NUMERIC(19,2),
    authorized_amount NUMERIC(19,2),
    captured_amount NUMERIC(19,2),
    payment_status VARCHAR(255),
    failure_reason TEXT,
    customer_id BIGINT,
    created_at TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX IF NOT EXISTS idx_orders_payment_status ON orders (payment_status);