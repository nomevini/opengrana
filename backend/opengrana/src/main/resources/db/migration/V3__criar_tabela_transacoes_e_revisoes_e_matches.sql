-- Transações manuais e importadas (Open Finance). Saldo derivado de POSTED, sem REVERSED e sem soft delete.
CREATE TABLE transactions (
    id BIGSERIAL PRIMARY KEY,
    public_id UUID NOT NULL UNIQUE,
    account_id BIGINT NOT NULL REFERENCES accounts(id) ON DELETE RESTRICT,

    amount NUMERIC(19,4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    posted_at DATE NOT NULL,
    description VARCHAR(255) NOT NULL,

    source VARCHAR(20) NOT NULL,
    external_id VARCHAR(255) NULL,
    connection_id VARCHAR(255) NULL,

    provider_status VARCHAR(20) NOT NULL DEFAULT 'POSTED',
    ignored BOOLEAN NOT NULL DEFAULT false,
    deleted_at TIMESTAMP NULL,

    version BIGINT NOT NULL DEFAULT 0,
    created_at TIMESTAMP NOT NULL DEFAULT now(),
    updated_at TIMESTAMP NOT NULL DEFAULT now(),

    CONSTRAINT chk_transactions_source CHECK (source IN ('MANUAL', 'OPEN_FINANCE')),
    CONSTRAINT chk_transactions_provider_status CHECK (provider_status IN ('POSTED', 'PENDING', 'REVERSED')),
    CONSTRAINT chk_transactions_currency CHECK (char_length(currency) = 3 AND currency = upper(currency)),
    CONSTRAINT chk_transactions_manual_deleted CHECK (source = 'MANUAL' OR deleted_at IS NULL),
    CONSTRAINT chk_transactions_origin CHECK (
        (source = 'MANUAL' AND external_id IS NULL AND connection_id IS NULL)
        OR (source = 'OPEN_FINANCE' AND external_id IS NOT NULL AND connection_id IS NOT NULL)
    )
);

CREATE INDEX idx_transactions_account_posted
    ON transactions(account_id, posted_at)
    WHERE deleted_at IS NULL;

CREATE UNIQUE INDEX uq_transactions_connection_external
    ON transactions(connection_id, external_id)
    WHERE external_id IS NOT NULL AND connection_id IS NOT NULL;

CREATE INDEX idx_transactions_deleted
    ON transactions(deleted_at)
    WHERE deleted_at IS NOT NULL AND source = 'MANUAL';

CREATE TRIGGER trg_transactions_updated_at
    BEFORE UPDATE ON transactions
    FOR EACH ROW EXECUTE FUNCTION set_updated_at();

-- Revisões de alterações do fato (tabela própria com JSONB).
CREATE TABLE transaction_revisions (
    id BIGSERIAL PRIMARY KEY,
    transaction_id BIGINT NOT NULL REFERENCES transactions(id) ON DELETE CASCADE,
    changed_by VARCHAR(20) NOT NULL,
    changed_at TIMESTAMP NOT NULL DEFAULT now(),
    before_json JSONB NOT NULL,
    after_json JSONB NOT NULL,

    CONSTRAINT chk_transaction_revisions_changed_by CHECK (changed_by IN ('USER', 'PROVIDER', 'SYSTEM'))
);

CREATE INDEX idx_transaction_revisions_transaction_id
    ON transaction_revisions(transaction_id, changed_at);

-- Conciliação manual × importada (um fato contado uma vez).
CREATE TABLE transaction_matches (
    id BIGSERIAL PRIMARY KEY,
    manual_transaction_id BIGINT NOT NULL UNIQUE REFERENCES transactions(id) ON DELETE CASCADE,
    external_transaction_id BIGINT NOT NULL UNIQUE REFERENCES transactions(id) ON DELETE RESTRICT,
    confirmed_by VARCHAR(255) NOT NULL,
    confirmed_at TIMESTAMP NOT NULL DEFAULT now()
);
