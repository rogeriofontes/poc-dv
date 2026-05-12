CREATE TABLE squads.squads (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name        VARCHAR(150)    NOT NULL,
    description VARCHAR(500),
    department  VARCHAR(100),
    leader_id   UUID,
    status      VARCHAR(20)     NOT NULL DEFAULT 'ACTIVE',
    created_by  VARCHAR(150),
    updated_by  VARCHAR(150),
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    version     BIGINT          NOT NULL DEFAULT 0,
    CONSTRAINT uk_squad_name UNIQUE (name),
    CONSTRAINT ck_squad_status CHECK (status IN ('ACTIVE', 'INACTIVE')),
    CONSTRAINT fk_squad_leader FOREIGN KEY (leader_id) REFERENCES employees.employees(id)
);

CREATE TABLE squads.squad_memberships (
    id          UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    squad_id    UUID            NOT NULL,
    employee_id UUID            NOT NULL,
    role        VARCHAR(20)     NOT NULL DEFAULT 'MEMBER',
    joined_at   TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    left_at     TIMESTAMP WITH TIME ZONE,
    created_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    updated_at  TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT NOW(),
    version     BIGINT          NOT NULL DEFAULT 0,
    CONSTRAINT ck_member_role CHECK (role IN ('LEADER', 'MEMBER')),
    CONSTRAINT fk_membership_squad FOREIGN KEY (squad_id) REFERENCES squads.squads(id) ON DELETE CASCADE,
    CONSTRAINT fk_membership_employee FOREIGN KEY (employee_id) REFERENCES employees.employees(id)
);

CREATE INDEX idx_membership_squad ON squads.squad_memberships(squad_id);
CREATE INDEX idx_membership_employee ON squads.squad_memberships(employee_id);
CREATE INDEX idx_membership_active ON squads.squad_memberships(squad_id) WHERE left_at IS NULL;
