CREATE TABLE users (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    email VARCHAR(255) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE UNIQUE INDEX uk_users_email
    ON users (LOWER(email));


CREATE TABLE monthly_budgets (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    reference_month DATE NOT NULL,
    monthly_income NUMERIC(14, 2) NOT NULL DEFAULT 0,
    reserved_amount NUMERIC(14, 2) NOT NULL DEFAULT 0,

    UNIQUE (user_id, reference_month),
    UNIQUE (user_id, id),

    CHECK (EXTRACT(DAY FROM reference_month) = 1),
    CHECK (monthly_income >= 0),
    CHECK (reserved_amount >= 0)
);


CREATE TABLE categories (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    name VARCHAR(100) NOT NULL,
    color VARCHAR(7) NOT NULL DEFAULT '#E8BFCC',

    UNIQUE (user_id, id),
    UNIQUE (user_id, name)
);


CREATE TABLE category_budgets (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    monthly_budget_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    limit_amount NUMERIC(14, 2) NOT NULL,

    FOREIGN KEY (user_id, monthly_budget_id)
        REFERENCES monthly_budgets(user_id, id),

    FOREIGN KEY (user_id, category_id)
        REFERENCES categories(user_id, id),

    UNIQUE (monthly_budget_id, category_id),

    CHECK (limit_amount >= 0)
);


CREATE TABLE cards (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    name VARCHAR(100) NOT NULL,
    last_four CHAR(4) NOT NULL,
    closing_day SMALLINT NOT NULL,
    due_day SMALLINT NOT NULL,

    UNIQUE (user_id, id),

    CHECK (last_four ~ '^[0-9]{4}$'),
    CHECK (closing_day BETWEEN 1 AND 31),
    CHECK (due_day BETWEEN 1 AND 31)
);


CREATE TABLE transactions (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    category_id BIGINT,
    card_id BIGINT,
    description VARCHAR(255) NOT NULL,
    amount NUMERIC(14, 2) NOT NULL,
    type VARCHAR(20) NOT NULL,
    payment_method VARCHAR(20),
    transaction_date DATE NOT NULL,
    due_date DATE,
    status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    FOREIGN KEY (user_id, category_id)
        REFERENCES categories(user_id, id),

    FOREIGN KEY (user_id, card_id)
        REFERENCES cards(user_id, id),

    CHECK (amount > 0),
    CHECK (type IN ('INCOME', 'EXPENSE')),
    CHECK (payment_method IN ('PIX', 'CASH', 'DEBIT', 'CREDIT')),
    CHECK (status IN ('PENDING', 'CONFIRMED')),
    CHECK (type <> 'EXPENSE' OR
        (category_id IS NOT NULL AND payment_method IS NOT NULL)),
    CHECK (
        (payment_method = 'CREDIT' AND card_id IS NOT NULL)
        OR
        (payment_method IS DISTINCT FROM 'CREDIT' AND card_id IS NULL)
    ),
    CHECK (status <> 'PENDING' OR due_date IS NOT NULL)
);


CREATE TABLE financial_goals (
    id BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id BIGINT NOT NULL REFERENCES users(id),
    name VARCHAR(100) NOT NULL,
    target_amount NUMERIC(14, 2) NOT NULL,
    saved_amount NUMERIC(14, 2) NOT NULL DEFAULT 0,
    target_date DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CHECK (target_amount > 0),
    CHECK (saved_amount >= 0)
);


CREATE INDEX idx_transactions_user_date
    ON transactions(user_id, transaction_date);

CREATE INDEX idx_transactions_pending_due_date
    ON transactions(user_id, due_date)
    WHERE status = 'PENDING';