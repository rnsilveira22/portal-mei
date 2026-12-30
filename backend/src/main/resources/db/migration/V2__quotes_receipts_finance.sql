-- Quotes, receipts, financial entries, document sequences

CREATE TABLE document_sequences (
    mei_id      UUID NOT NULL,
    doc_type    VARCHAR(20) NOT NULL,
    year        INT NOT NULL,
    last_number INT NOT NULL DEFAULT 0,
    PRIMARY KEY (mei_id, doc_type, year)
);

CREATE TABLE quotes (
    id              UUID PRIMARY KEY,
    mei_id          UUID NOT NULL REFERENCES meis(id),
    number          VARCHAR(30) NOT NULL,
    status          VARCHAR(30) NOT NULL DEFAULT 'DRAFT',
    client_name     VARCHAR(255) NOT NULL,
    client_email    VARCHAR(255),
    client_phone    VARCHAR(50),
    client_document VARCHAR(30),
    valid_until     DATE,
    notes           TEXT,
    discount_amount NUMERIC(12,2) NOT NULL DEFAULT 0,
    total_amount    NUMERIC(12,2) NOT NULL DEFAULT 0,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (mei_id, number)
);

CREATE INDEX idx_quotes_mei_created ON quotes(mei_id, created_at DESC);

CREATE TABLE quote_items (
    id          UUID PRIMARY KEY,
    quote_id    UUID NOT NULL REFERENCES quotes(id) ON DELETE CASCADE,
    description VARCHAR(500) NOT NULL,
    quantity    NUMERIC(12,3) NOT NULL,
    unit_price  NUMERIC(12,2) NOT NULL,
    total_price NUMERIC(12,2) NOT NULL,
    sort_order  INT NOT NULL DEFAULT 0
);

CREATE INDEX idx_quote_items_quote ON quote_items(quote_id);

CREATE TABLE receipts (
    id              UUID PRIMARY KEY,
    mei_id          UUID NOT NULL REFERENCES meis(id),
    number          VARCHAR(30) NOT NULL,
    payer_name      VARCHAR(255) NOT NULL,
    payer_document  VARCHAR(30),
    description     TEXT NOT NULL,
    amount          NUMERIC(12,2) NOT NULL,
    payment_method  VARCHAR(80),
    issued_at       DATE NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (mei_id, number)
);

CREATE INDEX idx_receipts_mei_issued ON receipts(mei_id, issued_at DESC);

CREATE TABLE financial_entries (
    id            UUID PRIMARY KEY,
    mei_id        UUID NOT NULL REFERENCES meis(id),
    type          VARCHAR(20) NOT NULL,
    category      VARCHAR(80),
    amount        NUMERIC(12,2) NOT NULL,
    entry_date    DATE NOT NULL,
    payment_date  DATE,
    description   TEXT,
    quote_id      UUID REFERENCES quotes(id),
    receipt_id    UUID REFERENCES receipts(id),
    created_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    deleted_at    TIMESTAMPTZ
);

CREATE INDEX idx_financial_mei_date ON financial_entries(mei_id, entry_date DESC);
CREATE INDEX idx_financial_mei_type ON financial_entries(mei_id, type);
