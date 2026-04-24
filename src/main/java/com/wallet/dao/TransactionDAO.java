package com.wallet.dao;

import com.wallet.model.Transaction;
import com.wallet.model.Wallet;
import com.wallet.util.DatabaseUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class TransactionDAO {
    private static final String INSERT_SQL = "INSERT INTO transactions (transaction_id, wallet_id, type, amount, balance_before, balance_after, description, status, related_user_id, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SELECT_BY_ID_SQL = "SELECT * FROM transactions WHERE id = ?";
    private static final String SELECT_BY_TRANSACTION_ID_SQL = "SELECT * FROM transactions WHERE transaction_id = ?";
    private static final String SELECT_BY_WALLET_ID_SQL = "SELECT * FROM transactions WHERE wallet_id = ? ORDER BY created_at DESC";
    private static final String SELECT_BY_WALLET_ID_WITH_LIMIT_SQL = "SELECT * FROM transactions WHERE wallet_id = ? ORDER BY created_at DESC LIMIT ?";
    private static final String UPDATE_STATUS_SQL = "UPDATE transactions SET status = ? WHERE id = ?";

    public Transaction create(Transaction transaction) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, transaction.getTransactionId());
            stmt.setLong(2, transaction.getWalletId());
            stmt.setString(3, transaction.getType());
            stmt.setBigDecimal(4, transaction.getAmount());
            stmt.setBigDecimal(5, transaction.getBalanceBefore());
            stmt.setBigDecimal(6, transaction.getBalanceAfter());
            stmt.setString(7, transaction.getDescription());
            stmt.setString(8, transaction.getStatus());
            if (transaction.getRelatedUserId() != null) {
                stmt.setLong(9, transaction.getRelatedUserId());
            } else {
                stmt.setNull(9, Types.BIGINT);
            }
            stmt.setTimestamp(10, Timestamp.valueOf(transaction.getCreatedAt()));

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        transaction.setId(rs.getLong(1));
                    }
                }
            }
            return transaction;
        }
    }

    public Optional<Transaction> findById(Long id) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID_SQL)) {

            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToTransaction(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<Transaction> findByTransactionId(String transactionId) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_TRANSACTION_ID_SQL)) {

            stmt.setString(1, transactionId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToTransaction(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Transaction> findByWalletId(Long walletId) throws SQLException {
        List<Transaction> transactions = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_WALLET_ID_SQL)) {

            stmt.setLong(1, walletId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSetToTransaction(rs));
                }
            }
        }
        return transactions;
    }

    public List<Transaction> findByWalletIdWithLimit(Long walletId, int limit) throws SQLException {
        List<Transaction> transactions = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_WALLET_ID_WITH_LIMIT_SQL)) {

            stmt.setLong(1, walletId);
            stmt.setInt(2, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    transactions.add(mapResultSetToTransaction(rs));
                }
            }
        }
        return transactions;
    }

    public boolean updateStatus(Long transactionId, String status) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_STATUS_SQL)) {

            stmt.setString(1, status);
            stmt.setLong(2, transactionId);

            return stmt.executeUpdate() > 0;
        }
    }

    public Transaction createDepositTransaction(Long walletId, BigDecimal amount, BigDecimal balanceBefore, BigDecimal balanceAfter, String description) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setWalletId(walletId);
        transaction.setType(Transaction.TYPE_DEPOSIT);
        transaction.setAmount(amount);
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setDescription(description);
        transaction.setStatus(Transaction.STATUS_COMPLETED);
        return create(transaction);
    }

    public Transaction createWithdrawalTransaction(Long walletId, BigDecimal amount, BigDecimal balanceBefore, BigDecimal balanceAfter, String description) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setWalletId(walletId);
        transaction.setType(Transaction.TYPE_WITHDRAWAL);
        transaction.setAmount(amount);
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setDescription(description);
        transaction.setStatus(Transaction.STATUS_COMPLETED);
        return create(transaction);
    }

    public Transaction createTransferTransaction(Long walletId, Long relatedUserId, BigDecimal amount, BigDecimal balanceBefore, BigDecimal balanceAfter, String description, boolean isSender) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setWalletId(walletId);
        transaction.setRelatedUserId(relatedUserId);
        transaction.setType(isSender ? Transaction.TYPE_TRANSFER : Transaction.TYPE_RECEIVE);
        transaction.setAmount(amount);
        transaction.setBalanceBefore(balanceBefore);
        transaction.setBalanceAfter(balanceAfter);
        transaction.setDescription(description);
        transaction.setStatus(Transaction.STATUS_COMPLETED);
        return create(transaction);
    }

    private Transaction mapResultSetToTransaction(ResultSet rs) throws SQLException {
        Transaction transaction = new Transaction();
        transaction.setId(rs.getLong("id"));
        transaction.setTransactionId(rs.getString("transaction_id"));
        transaction.setWalletId(rs.getLong("wallet_id"));
        transaction.setType(rs.getString("type"));
        transaction.setAmount(rs.getBigDecimal("amount"));
        transaction.setBalanceBefore(rs.getBigDecimal("balance_before"));
        transaction.setBalanceAfter(rs.getBigDecimal("balance_after"));
        transaction.setDescription(rs.getString("description"));
        transaction.setStatus(rs.getString("status"));
        long relatedUserId = rs.getLong("related_user_id");
        if (!rs.wasNull()) {
            transaction.setRelatedUserId(relatedUserId);
        }
        transaction.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        return transaction;
    }
}