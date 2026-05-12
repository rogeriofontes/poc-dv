CREATE TABLE employees.employees (
    id              UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    full_name       VARCHAR(200)    NOT NULL,
    email           VARCHAR(150)    NOT NULL,
    position        VARCHAR(100),
    department      VARCHAR(100),
    phone           VARCHAR(50),
    aws_account_id  VARCHAR(100),
    status          VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    created_by      VARCHAR(150),
    updated_by      VARCHAR(150),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    version         BIGINT          NOT NULL DEFAULT 0,
    CONSTRAINT uk_employee_email UNIQUE (email),
    CONSTRAINT ck_employee_status CHECK (status IN ('ACTIVE', 'INACTIVE', 'ON_LEAVE'))
);

CREATE INDEX idx_employee_department ON employees.employees(department);
CREATE INDEX idx_employee_status ON employees.employees(status);
CREATE INDEX idx_employee_full_name ON employees.employees(LOWER(full_name));
