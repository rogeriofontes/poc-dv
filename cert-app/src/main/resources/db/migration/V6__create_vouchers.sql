CREATE TABLE vouchers.vouchers (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    code                VARCHAR(100)    NOT NULL,
    voucher_type        VARCHAR(20)     NOT NULL,
    certification_id    UUID,
    value               DECIMAL(10,2),
    discount_percentage INT,
    expires_at          DATE            NOT NULL,
    source              VARCHAR(200),
    status              VARCHAR(20)     NOT NULL DEFAULT 'AVAILABLE',
    assigned_to         UUID,
    assigned_at         TIMESTAMP WITH TIME ZONE,
    used_at             TIMESTAMP WITH TIME ZONE,
    created_by          VARCHAR(150),
    updated_by          VARCHAR(150),
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    version             BIGINT          NOT NULL DEFAULT 0,
    CONSTRAINT uk_voucher_code UNIQUE (code),
    CONSTRAINT ck_voucher_type CHECK (voucher_type IN ('FULL_DISCOUNT', 'PARTIAL_DISCOUNT', 'FREE_RETAKE')),
    CONSTRAINT ck_voucher_status CHECK (status IN ('AVAILABLE', 'RESERVED', 'USED', 'EXPIRED')),
    CONSTRAINT fk_voucher_cert FOREIGN KEY (certification_id) REFERENCES certifications.certifications(id),
    CONSTRAINT fk_voucher_assigned FOREIGN KEY (assigned_to) REFERENCES employees.employees(id)
);

CREATE INDEX idx_voucher_status ON vouchers.vouchers(status);
CREATE INDEX idx_voucher_expires ON vouchers.vouchers(expires_at);
CREATE INDEX idx_voucher_assigned ON vouchers.vouchers(assigned_to);
