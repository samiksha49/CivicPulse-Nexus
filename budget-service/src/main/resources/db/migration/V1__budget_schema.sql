-- Budget Service owns this database. Welfare sends payment events; no cross-database foreign key.
CREATE TABLE department_budget (
    id BIGSERIAL PRIMARY KEY,
    department VARCHAR(80) NOT NULL,
    fiscal_year VARCHAR(9) NOT NULL,
    allocated_amount NUMERIC(15,2) NOT NULL CHECK (allocated_amount > 0),
    spent_amount NUMERIC(15,2) NOT NULL DEFAULT 0 CHECK (spent_amount >= 0),
    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now(),
    CONSTRAINT uq_dept_year UNIQUE (department, fiscal_year)
);
CREATE TABLE expense (
    id BIGSERIAL PRIMARY KEY,
    budget_id BIGINT NOT NULL REFERENCES department_budget(id),
    category VARCHAR(40) NOT NULL,
    amount NUMERIC(12,2) NOT NULL CHECK (amount > 0),
    description VARCHAR(300),
    source_type VARCHAR(30) NOT NULL,
    source_ref VARCHAR(60) NOT NULL UNIQUE,
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);
CREATE INDEX idx_expense_budget_created ON expense(budget_id, created_at DESC);
CREATE TABLE audit_log (
    id BIGSERIAL PRIMARY KEY,
    actor VARCHAR(80) NOT NULL,
    action VARCHAR(60) NOT NULL,
    entity VARCHAR(40) NOT NULL,
    entity_id VARCHAR(40),
    details VARCHAR(500),
    created_at TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT now()
);
INSERT INTO department_budget (department, fiscal_year, allocated_amount, spent_amount) VALUES
    ('Housing', '2026-27', 2400000, 2088000),
    ('Health', '2026-27', 5000000, 3100000),
    ('Education', '2026-27', 4200000, 2900000);

-- Opening balances are represented in the expense ledger as well as spent_amount.
INSERT INTO expense (budget_id, category, amount, description, source_type, source_ref)
SELECT id, 'OPENING_BALANCE', spent_amount, 'Opening balance imported for FY 2026-27', 'SEED',
       'OPENING-' || upper(replace(department, ' ', '-')) || '-2026-27'
FROM department_budget WHERE fiscal_year = '2026-27' AND spent_amount > 0;
