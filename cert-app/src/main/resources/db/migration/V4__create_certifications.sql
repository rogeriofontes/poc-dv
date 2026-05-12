-- Certification catalog
CREATE TABLE certifications.certifications (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name            VARCHAR(200)    NOT NULL,
    code            VARCHAR(20)     NOT NULL,
    level           VARCHAR(20)     NOT NULL,
    description     VARCHAR(1000),
    exam_cost       DECIMAL(10,2),
    validity_years  INT             NOT NULL DEFAULT 3,
    prerequisites   VARCHAR(500),
    active          BOOLEAN         NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    version         BIGINT          NOT NULL DEFAULT 0,
    CONSTRAINT uk_certification_code UNIQUE (code),
    CONSTRAINT ck_certification_level CHECK (level IN ('FOUNDATIONAL', 'ASSOCIATE', 'PROFESSIONAL', 'SPECIALTY'))
);

-- Employee certifications (obtained)
CREATE TABLE certifications.employee_certifications (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_id         UUID            NOT NULL,
    certification_id    UUID            NOT NULL,
    obtained_at         DATE            NOT NULL,
    expires_at          DATE            NOT NULL,
    credential_number   VARCHAR(100),
    score               INT,
    status              VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    created_by          VARCHAR(150),
    updated_by          VARCHAR(150),
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    version             BIGINT          NOT NULL DEFAULT 0,
    CONSTRAINT ck_emp_cert_status CHECK (status IN ('ACTIVE', 'EXPIRING_SOON', 'EXPIRED')),
    CONSTRAINT fk_emp_cert_employee FOREIGN KEY (employee_id) REFERENCES employees.employees(id),
    CONSTRAINT fk_emp_cert_certification FOREIGN KEY (certification_id) REFERENCES certifications.certifications(id)
);

-- Certification evidences
CREATE TABLE certifications.certification_evidences (
    id                          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    employee_certification_id   UUID            NOT NULL,
    evidence_type               VARCHAR(30)     NOT NULL,
    file_url                    VARCHAR(500),
    external_url                VARCHAR(500),
    file_name                   VARCHAR(200),
    description                 VARCHAR(500),
    created_at                  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at                  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    version                     BIGINT          NOT NULL DEFAULT 0,
    CONSTRAINT ck_evidence_type CHECK (evidence_type IN ('PDF_CERTIFICATE', 'CREDLY_BADGE', 'SCREENSHOT', 'AWS_TRANSCRIPT', 'OTHER')),
    CONSTRAINT fk_evidence_emp_cert FOREIGN KEY (employee_certification_id) REFERENCES certifications.employee_certifications(id) ON DELETE CASCADE
);

CREATE INDEX idx_emp_cert_employee ON certifications.employee_certifications(employee_id);
CREATE INDEX idx_emp_cert_status ON certifications.employee_certifications(status);
CREATE INDEX idx_emp_cert_expires ON certifications.employee_certifications(expires_at);
CREATE INDEX idx_evidence_emp_cert ON certifications.certification_evidences(employee_certification_id);
