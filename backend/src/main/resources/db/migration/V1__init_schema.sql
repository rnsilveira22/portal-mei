-- Meu Portal MEI — schema inicial (Incremento 1)

CREATE TABLE users (
    id              UUID PRIMARY KEY,
    email           VARCHAR(255) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    name            VARCHAR(255) NOT NULL,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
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
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE plans (
    code            VARCHAR(50) PRIMARY KEY,
    name            VARCHAR(120) NOT NULL,
    description     TEXT,
    active          BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE plan_limits (
    id              UUID PRIMARY KEY,
    plan_code       VARCHAR(50) NOT NULL REFERENCES plans(code),
    resource        VARCHAR(80) NOT NULL,
    limit_value     INTEGER,
    UNIQUE (plan_code, resource)
);

CREATE TABLE subscriptions (
    id              UUID PRIMARY KEY,
    mei_id          UUID NOT NULL REFERENCES meis(id),
    plan_code       VARCHAR(50) NOT NULL REFERENCES plans(code),
    status          VARCHAR(30) NOT NULL,
    started_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    ends_at         TIMESTAMPTZ
);

CREATE INDEX idx_subscriptions_mei ON subscriptions(mei_id);

-- Seed planos
INSERT INTO plans (code, name, description, active) VALUES
('FREE', 'Gratuito', 'Plano gratuito com limites mensais', TRUE),
('PRO', 'Profissional', 'Plano pago com limites ampliados', TRUE);

INSERT INTO plan_limits (id, plan_code, resource, limit_value) VALUES
(gen_random_uuid(), 'FREE', 'QUOTES_PER_MONTH', 15),
(gen_random_uuid(), 'FREE', 'RECEIPTS_PER_MONTH', 15),
(gen_random_uuid(), 'FREE', 'FINANCIAL_ENTRIES_PER_MONTH', 100),
(gen_random_uuid(), 'PRO', 'QUOTES_PER_MONTH', NULL),
(gen_random_uuid(), 'PRO', 'RECEIPTS_PER_MONTH', NULL),
(gen_random_uuid(), 'PRO', 'FINANCIAL_ENTRIES_PER_MONTH', NULL);
