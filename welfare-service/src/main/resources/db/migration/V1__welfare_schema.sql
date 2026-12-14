-- Welfare Service owns this database. No cross-service foreign keys are used.
CREATE TABLE welfare_scheme (
    id BIGSERIAL PRIMARY KEY,
    code VARCHAR(30) NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    department VARCHAR(80) NOT NULL,
    description VARCHAR(500),
    allocated_budget NUMERIC(15,2) NOT NULL CHECK (allocated_budget > 0),
    benefit_amount NUMERIC(12,2) NOT NULL CHECK (benefit_amount > 0),
    min_age INT NOT NULL DEFAULT 0 CHECK (min_age >= 0),
    max_age INT NOT NULL DEFAULT 120 CHECK (max_age <= 120),
    max_annual_income NUMERIC(12,2) NOT NULL CHECK (max_annual_income >= 0),
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT chk_scheme_age_range CHECK (min_age <= max_age),
    CONSTRAINT chk_scheme_dates CHECK (end_date >= start_date)
);
CREATE TABLE beneficiary (
    id BIGSERIAL PRIMARY KEY,
    scheme_id BIGINT NOT NULL REFERENCES welfare_scheme(id),
    citizen_id BIGINT NOT NULL,
    citizen_name VARCHAR(120) NOT NULL,
    declared_income NUMERIC(12,2) NOT NULL CHECK (declared_income >= 0),
    status VARCHAR(20) NOT NULL,
    rejection_reason VARCHAR(500),
    enrolled_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_scheme_citizen UNIQUE (scheme_id, citizen_id)
);
CREATE INDEX idx_beneficiary_scheme_status ON beneficiary(scheme_id, status);
CREATE TABLE disbursement (
    id BIGSERIAL PRIMARY KEY,
    beneficiary_id BIGINT NOT NULL REFERENCES beneficiary(id),
    scheme_id BIGINT NOT NULL REFERENCES welfare_scheme(id),
    amount NUMERIC(12,2) NOT NULL CHECK (amount > 0),
    payment_period VARCHAR(7) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    reference VARCHAR(40),
    created_by VARCHAR(80) NOT NULL,
    approved_by VARCHAR(80),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    paid_at TIMESTAMP WITH TIME ZONE,
    CONSTRAINT uq_beneficiary_period UNIQUE (beneficiary_id, payment_period)
);
CREATE INDEX idx_disbursement_scheme_status ON disbursement(scheme_id, status);
CREATE TABLE audit_log (
    id BIGSERIAL PRIMARY KEY,
    actor VARCHAR(80) NOT NULL,
    action VARCHAR(60) NOT NULL,
    entity VARCHAR(40) NOT NULL,
    entity_id VARCHAR(40),
    details VARCHAR(500),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);
INSERT INTO welfare_scheme (code, name, department, description, allocated_budget, benefit_amount,
    min_age, max_age, max_annual_income, status, start_date, end_date)
VALUES ('PMAY', 'PM Awas Yojana', 'Housing', 'Housing support for low-income families',
    2400000, 2400, 18, 70, 15000, 'ACTIVE', '2026-04-01', '2027-03-31');
