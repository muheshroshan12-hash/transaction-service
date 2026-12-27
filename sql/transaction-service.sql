CREATE TABLE bank_accounts (
    id UUID PRIMARY KEY,
    customer_id UUID NOT NULL,
    account_number VARCHAR(34) NOT NULL UNIQUE,
    currency_code VARCHAR(3) NOT NULL,
    balance NUMERIC(19, 2) NOT NULL CHECK (balance >= 0),
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE bank_transactions (
    id UUID PRIMARY KEY,
    from_account_id UUID NOT NULL REFERENCES bank_accounts(id),
    to_account_id UUID NOT NULL REFERENCES bank_accounts(id),
    amount NUMERIC(19, 2) NOT NULL CHECK (amount > 0),
    currency_code VARCHAR(3) NOT NULL,
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT chk_different_transfer_accounts CHECK (from_account_id <> to_account_id)
);

CREATE INDEX idx_bank_accounts_customer_id ON bank_accounts (customer_id);
CREATE INDEX idx_bank_transactions_from_account_id ON bank_transactions (from_account_id);
CREATE INDEX idx_bank_transactions_to_account_id ON bank_transactions (to_account_id);
