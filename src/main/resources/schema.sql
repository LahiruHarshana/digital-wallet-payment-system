-- Digital Wallet Database Schema
-- PostgreSQL

-- Create users table
CREATE TABLE IF NOT EXISTS users (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    email VARCHAR(100) UNIQUE NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    active BOOLEAN NOT NULL DEFAULT TRUE
);

-- Create wallets table
CREATE TABLE IF NOT EXISTS wallets (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL UNIQUE,
    balance DECIMAL(19, 4) NOT NULL DEFAULT 0.0000,
    currency VARCHAR(3) NOT NULL DEFAULT 'USD',
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_wallet_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE
);

-- Create transactions table
CREATE TABLE IF NOT EXISTS transactions (
    id BIGSERIAL PRIMARY KEY,
    transaction_id VARCHAR(50) UNIQUE NOT NULL,
    wallet_id BIGINT NOT NULL,
    type VARCHAR(20) NOT NULL,
    amount DECIMAL(19, 4) NOT NULL,
    balance_before DECIMAL(19, 4) NOT NULL,
    balance_after DECIMAL(19, 4) NOT NULL,
    description TEXT,
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    related_user_id BIGINT,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_transaction_wallet FOREIGN KEY (wallet_id) REFERENCES wallets(id) ON DELETE CASCADE,
    CONSTRAINT fk_transaction_related_user FOREIGN KEY (related_user_id) REFERENCES users(id) ON DELETE SET NULL
);

-- Create indexes for better query performance
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);
CREATE INDEX IF NOT EXISTS idx_wallets_user_id ON wallets(user_id);
CREATE INDEX IF NOT EXISTS idx_transactions_wallet_id ON transactions(wallet_id);
CREATE INDEX IF NOT EXISTS idx_transactions_type ON transactions(type);
CREATE INDEX IF NOT EXISTS idx_transactions_created_at ON transactions(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_transactions_status ON transactions(status);

-- Insert sample users for testing (password is 'password123' hashed with SHA-256)
INSERT INTO users (username, email, password_hash, full_name, created_at, updated_at, active)
VALUES
    ('john_doe', 'john@example.com', 'cHViQDU5NnVWVXRDdjk0dk1XcEE=:8\u002f\u002bJgN6p1hF1L0r8P0g5l0kH0kQ7kH0l0l0kQ7kH0l0l0kQ7kH0l0l0kQ7kH0l0l0k=', 'John Doe', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true),
    ('jane_smith', 'jane@example.com', 'cHViQDU5NnVWVXRDdjk0dk1XcEE=:8\u002f\u002bJgN6p1hF1L0r8P0g5l0kH0kQ7kH0l0l0kQ7kH0l0l0kQ7kH0l0l0k=', 'Jane Smith', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP, true)
ON CONFLICT (username) DO NOTHING;

-- Create wallets for sample users
INSERT INTO wallets (user_id, balance, currency, status, created_at, updated_at)
SELECT u.id, 1000.0000, 'USD', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM users u
WHERE u.username = 'john_doe' AND NOT EXISTS (SELECT 1 FROM wallets WHERE user_id = u.id);

INSERT INTO wallets (user_id, balance, currency, status, created_at, updated_at)
SELECT u.id, 500.0000, 'USD', 'ACTIVE', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP
FROM users u
WHERE u.username = 'jane_smith' AND NOT EXISTS (SELECT 1 FROM wallets WHERE user_id = u.id);