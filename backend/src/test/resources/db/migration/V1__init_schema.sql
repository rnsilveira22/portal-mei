-- Test schema (H2 compatible)

CREATE TABLE users (
    id              UUID PRIMARY KEY,
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    name            VARCHAR(255) NOT NULL,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE meis (
    id              UUID PRIMARY KEY,
    owner_user_id   UUID NOT NULL UNIQUE REFERENCES users(id),
    legal_name      VARCHAR(255),
    trade_name      VARCHAR(255),
    cnpj            VARCHAR(18),
    email           VARCHAR(255),
    phone           VARCHAR(50),
    address_street  VARCHAR(255),
    address_number  VARCHAR(50),
    address_city    VARCHAR(120),
    address_state   CHAR(2),
    address_zip     VARCHAR(20),
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE plans (
    code            VARCHAR(50) PRIMARY KEY,
    name            VARCHAR(120) NOT NULL,
    description     VARCHAR(1000),
    active          BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE plan_limits (
    id              UUID PRIMARY KEY,
    plan_code       VARCHAR(50) NOT NULL REFERENCES plans(code),
    resource        VARCHAR(80) NOT NULL,
    limit_value     INTEGER
);

CREATE TABLE subscriptions (
    id              UUID PRIMARY KEY,
    mei_id          UUID NOT NULL REFERENCES meis(id),
    plan_code       VARCHAR(50) NOT NULL REFERENCES plans(code),
    status          VARCHAR(30) NOT NULL,
    started_at      TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    ends_at         TIMESTAMP WITH TIME ZONE
);

INSERT INTO plans (code, name, description, active) VALUES
('FREE', 'Gratuito', 'Plano gratuito', TRUE),
('PRO', 'Profissional', 'Plano pago', TRUE);

INSERT INTO plan_limits (id, plan_code, resource, limit_value) VALUES
('11111111-1111-1111-1111-111111111111', 'FREE', 'QUOTES_PER_MONTH', 15),
('22222222-2222-2222-2222-222222222222', 'FREE', 'RECEIPTS_PER_MONTH', 15),
('33333333-3333-3333-3333-333333333333', 'FREE', 'FINANCIAL_ENTRIES_PER_MONTH', 100);
