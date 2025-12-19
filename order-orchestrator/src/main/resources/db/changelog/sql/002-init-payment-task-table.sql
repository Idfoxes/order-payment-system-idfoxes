CREATE TABLE IF NOT EXISTS payment_tasks (
    id UUID PRIMARY KEY DEFAULT uuidv7(),
    order_id UUID NOT NULL,
    task_status VARCHAR(50),
    task_step VARCHAR(50),
    attempts INT DEFAULT 0,
    next_attempt_at TIMESTAMP WITH TIME ZONE,
    locked_until TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE
);

CREATE INDEX IF NOT EXISTS idx_payment_tasks_status ON payment_tasks (task_status);
CREATE INDEX IF NOT EXISTS idx_payment_tasks_next_attempt ON payment_tasks (next_attempt_at);
CREATE INDEX IF NOT EXISTS idx_payment_tasks_order_id ON payment_tasks (order_id);