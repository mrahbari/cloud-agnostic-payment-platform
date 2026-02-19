-- V3_0__Create_Payments_Tables.sql
-- Payment processing schema

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Payment status enum type
DO $$ BEGIN
    CREATE TYPE payment_status AS ENUM (
        'PENDING', 'AUTHORIZED', 'CAPTURED', 'FAILED', 'REFUNDED', 'PARTIALLY_REFUNDED', 'CANCELLED'
    );
EXCEPTION
    WHEN duplicate_object THEN null;
END $$;

-- Payments table
CREATE TABLE payments (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    payer_id UUID NOT NULL,
    payer_wallet_id UUID NOT NULL,
    recipient_id UUID NOT NULL,
    recipient_wallet_id UUID NOT NULL,
    amount NUMERIC(19,2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status payment_status NOT NULL DEFAULT 'PENDING',
    payment_type VARCHAR(20) NOT NULL DEFAULT 'TRANSFER',
    description VARCHAR(500),
    idempotency_key VARCHAR(100) UNIQUE,
    authorization_code VARCHAR(50),
    captured_amount NUMERIC(19,2) DEFAULT 0.00,
    refunded_amount NUMERIC(19,2) DEFAULT 0.00,
    failure_code VARCHAR(50),
    failure_reason VARCHAR(500),
    risk_score INTEGER,
    metadata JSONB,
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP WITH TIME ZONE,
    authorized_at TIMESTAMP WITH TIME ZONE,
    captured_at TIMESTAMP WITH TIME ZONE,
    
    CONSTRAINT chk_payments_amount CHECK (amount > 0),
    CONSTRAINT chk_payments_captured CHECK (captured_amount >= 0 AND captured_amount <= amount),
    CONSTRAINT chk_payments_refunded CHECK (refunded_amount >= 0 AND refunded_amount <= captured_amount),
    CONSTRAINT chk_payments_currency CHECK (currency IN ('USD', 'EUR', 'GBP', 'CAD', 'AUD', 'JPY', 'CHF')),
    CONSTRAINT chk_payments_type CHECK (payment_type IN ('TRANSFER', 'PAYMENT', 'REFUND'))
);

-- Authorizations table
CREATE TABLE payment_authorizations (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    payment_id UUID NOT NULL REFERENCES payments(id),
    authorization_code VARCHAR(50) NOT NULL,
    amount NUMERIC(19,2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    expires_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT chk_auth_status CHECK (status IN ('ACTIVE', 'CAPTURED', 'VOIDED', 'EXPIRED'))
);

-- Captures table
CREATE TABLE payment_captures (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    payment_id UUID NOT NULL REFERENCES payments(id),
    authorization_id UUID NOT NULL REFERENCES payment_authorizations(id),
    amount NUMERIC(19,2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    settlement_date DATE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT chk_capture_status CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED'))
);

-- Refunds table
CREATE TABLE payment_refunds (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    payment_id UUID NOT NULL REFERENCES payments(id),
    capture_id UUID REFERENCES payment_captures(id),
    amount NUMERIC(19,2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    reason VARCHAR(500),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    refund_reference VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    processed_at TIMESTAMP WITH TIME ZONE,
    
    CONSTRAINT chk_refund_status CHECK (status IN ('PENDING', 'COMPLETED', 'FAILED'))
);

-- Settlements table
CREATE TABLE settlements (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    batch_id VARCHAR(50) NOT NULL,
    total_amount NUMERIC(19,2) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    settlement_date DATE NOT NULL,
    processed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT chk_settlement_status CHECK (status IN ('PENDING', 'PROCESSING', 'COMPLETED', 'FAILED'))
);

-- Settlement items table
CREATE TABLE settlement_items (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    settlement_id UUID NOT NULL REFERENCES settlements(id),
    payment_id UUID NOT NULL REFERENCES payments(id),
    capture_id UUID NOT NULL REFERENCES payment_captures(id),
    amount NUMERIC(19,2) NOT NULL,
    fee_amount NUMERIC(19,2) DEFAULT 0.00,
    net_amount NUMERIC(19,2) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- Indexes
CREATE INDEX idx_payments_payer ON payments(payer_id);
CREATE INDEX idx_payments_recipient ON payments(recipient_id);
CREATE INDEX idx_payments_status ON payments(status);
CREATE INDEX idx_payments_created_at ON payments(created_at DESC);
CREATE INDEX idx_payments_idempotency ON payments(idempotency_key);
CREATE INDEX idx_authorizations_payment ON payment_authorizations(payment_id);
CREATE INDEX idx_captures_payment ON payment_captures(payment_id);
CREATE INDEX idx_refunds_payment ON payment_refunds(payment_id);
CREATE INDEX idx_settlements_batch ON settlements(batch_id);
CREATE INDEX idx_settlement_items_settlement ON settlement_items(settlement_id);

-- Comments
COMMENT ON TABLE payments IS 'Core payment transactions';
COMMENT ON TABLE payment_authorizations IS 'Payment authorization holds';
COMMENT ON TABLE payment_captures IS 'Captured payment amounts';
COMMENT ON TABLE payment_refunds IS 'Payment refunds';
COMMENT ON TABLE settlements IS 'Daily settlement batches';
COMMENT ON TABLE settlement_items IS 'Individual items in a settlement batch';
