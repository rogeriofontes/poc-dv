CREATE TABLE study_plans.study_plans (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    title               VARCHAR(200)    NOT NULL,
    description         VARCHAR(1000),
    employee_id         UUID            NOT NULL,
    certification_id    UUID            NOT NULL,
    mentor_id           UUID,
    start_date          DATE,
    target_exam_date    DATE,
    status              VARCHAR(20)     NOT NULL DEFAULT 'DRAFT',
    progress_percentage INT             NOT NULL DEFAULT 0,
    created_by          VARCHAR(150),
    updated_by          VARCHAR(150),
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    version             BIGINT          NOT NULL DEFAULT 0,
    CONSTRAINT ck_study_plan_status CHECK (status IN ('DRAFT', 'IN_PROGRESS', 'COMPLETED', 'CANCELLED')),
    CONSTRAINT fk_study_plan_employee FOREIGN KEY (employee_id) REFERENCES employees.employees(id),
    CONSTRAINT fk_study_plan_cert FOREIGN KEY (certification_id) REFERENCES certifications.certifications(id),
    CONSTRAINT fk_study_plan_mentor FOREIGN KEY (mentor_id) REFERENCES employees.employees(id)
);

CREATE TABLE study_plans.study_goals (
    id                  UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    study_plan_id       UUID            NOT NULL,
    title               VARCHAR(200)    NOT NULL,
    description         VARCHAR(1000),
    resource_url        VARCHAR(500),
    resource_type       VARCHAR(50),
    due_date            DATE,
    status              VARCHAR(20)     NOT NULL DEFAULT 'PENDING',
    progress_percentage INT             NOT NULL DEFAULT 0,
    order_index         INT             NOT NULL DEFAULT 0,
    created_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    version             BIGINT          NOT NULL DEFAULT 0,
    CONSTRAINT ck_goal_status CHECK (status IN ('PENDING', 'IN_PROGRESS', 'COMPLETED')),
    CONSTRAINT fk_goal_study_plan FOREIGN KEY (study_plan_id) REFERENCES study_plans.study_plans(id) ON DELETE CASCADE
);

CREATE INDEX idx_study_plan_employee ON study_plans.study_plans(employee_id);
CREATE INDEX idx_study_plan_status ON study_plans.study_plans(status);
CREATE INDEX idx_goal_study_plan ON study_plans.study_goals(study_plan_id);
