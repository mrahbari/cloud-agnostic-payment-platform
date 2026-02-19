-- V5_0__Create_Risk_Fraud_Tables.sql
-- Risk and fraud detection schema

CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- Fraud rules table
CREATE TABLE fraud_rules (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    rule_name VARCHAR(100) NOT NULL UNIQUE,
    rule_type VARCHAR(50) NOT NULL,
    description VARCHAR(500),
    priority INTEGER NOT NULL DEFAULT 100,
    is_active BOOLEAN NOT NULL DEFAULT true,
    conditions JSONB NOT NULL,
    action VARCHAR(50) NOT NULL,
    threshold_value NUMERIC(19,2),
    threshold_period_seconds INTEGER,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    
    CONSTRAINT chk_rule_type CHECK (rule_type IN (
        'VELOCITY', 'AMOUNT_THRESHOLD', 'GEOLOCATION', 'DEVICE', 'BLACKLIST', 'BEHAVIORAL'
    )),
    CONSTRAINT chk_rule_action CHECK (action IN ('BLOCK', 'FLAG', 'ALLOW_WITH_MONITORING')),
    CONSTRAINT chk_rule_priority CHECK (priority BETWEEN 1 AND 1000)
);

-- Risk assessments table
CREATE TABLE risk_assessments (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    transaction_id UUID NOT NULL,
    user_id UUID NOT NULL,
    risk_score INTEGER NOT NULL,
    risk_level VARCHAR(20) NOT NULL,
    assessment_result VARCHAR(50) NOT NULL,
    triggered_rules JSONB,
    assessment_data JSONB,
    assessed_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    assessed_by VARCHAR(100),
    
    CONSTRAINT chk_risk_score CHECK (risk_score BETWEEN 0 AND 100),
    CONSTRAINT chk_risk_level CHECK (risk_level IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    CONSTRAINT chk_assessment_result CHECK (assessment_result IN ('APPROVED', 'REVIEW', 'BLOCKED'))
);

-- Blacklist table
CREATE TABLE blacklist (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    entity_type VARCHAR(50) NOT NULL,
    entity_value VARCHAR(255) NOT NULL,
    reason VARCHAR(500),
    is_active BOOLEAN NOT NULL DEFAULT true,
    expires_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    
    CONSTRAINT chk_blacklist_entity CHECK (entity_type IN ('USER', 'EMAIL', 'IP', 'DEVICE', 'CARD', 'ACCOUNT')),
    CONSTRAINT unq_blacklist_entity UNIQUE (entity_type, entity_value)
);

-- Device fingerprints table
CREATE TABLE device_fingerprints (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID,
    device_id VARCHAR(255) NOT NULL,
    fingerprint_hash VARCHAR(512) NOT NULL,
    device_info JSONB,
    ip_address INET,
    is_trusted BOOLEAN NOT NULL DEFAULT false,
    first_seen_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    last_seen_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT unq_device_fingerprint UNIQUE (device_id, fingerprint_hash)
);

-- Transaction velocity tracking (for real-time fraud detection)
CREATE TABLE transaction_velocity (
    id UUID PRIMARY KEY DEFAULT uuid_generate_v4(),
    user_id UUID NOT NULL,
    window_start TIMESTAMP WITH TIME ZONE NOT NULL,
    window_end TIMESTAMP WITH TIME ZONE NOT NULL,
    transaction_count INTEGER NOT NULL DEFAULT 0,
    total_amount NUMERIC(19,2) NOT NULL DEFAULT 0.00,
    currency VARCHAR(3) NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT unq_velocity_window UNIQUE (user_id, window_start, currency)
);

-- Indexes
CREATE INDEX idx_fraud_rules_active ON fraud_rules(is_active) WHERE is_active = true;
CREATE INDEX idx_risk_assessments_transaction ON risk_assessments(transaction_id);
CREATE INDEX idx_risk_assessments_user ON risk_assessments(user_id);
CREATE INDEX idx_blacklist_active ON blacklist(entity_type, entity_value) WHERE is_active = true;
CREATE INDEX idx_device_fingerprints_user ON device_fingerprints(user_id);
CREATE INDEX idx_device_fingerprints_hash ON device_fingerprints(fingerprint_hash);
CREATE INDEX idx_velocity_user ON transaction_velocity(user_id, window_end DESC);

-- Comments
COMMENT ON TABLE fraud_rules IS 'Configurable fraud detection rules';
COMMENT ON TABLE risk_assessments IS 'Risk assessment results for transactions';
COMMENT ON TABLE blacklist IS 'Blacklisted entities for fraud prevention';
COMMENT ON TABLE device_fingerprints IS 'Device identification for fraud detection';
COMMENT ON TABLE transaction_velocity IS 'Real-time transaction velocity tracking';
