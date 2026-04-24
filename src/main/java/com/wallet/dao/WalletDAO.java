package com.wallet.dao;

import com.wallet.model.Wallet;
import com.wallet.util.DatabaseUtil;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

public class WalletDAO {
    private static final String INSERT_SQL = "INSERT INTO wallets (user_id, balance, currency, status, created_at, updated_at) VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SELECT_BY_ID_SQL = "SELECT * FROM wallets WHERE id = ?";
    private static final String SELECT_BY_USER_ID_SQL = "SELECT * FROM wallets WHERE user_id = ?";
    private static final String UPDATE_BALANCE_SQL = "UPDATE wallets SET balance = ?, updated_at = ? WHERE id = ?";
    private static final String UPDATE_STATUS_SQL = "UPDATE wallets SET status = ?, updated_at = ? WHERE id = ?";
    private static final String UPDATE_STATUS_BY_USER_ID_SQL = "UPDATE wallets SET status = ?, updated_at = ? WHERE user_id = ?";

    public Wallet create(Wallet wallet) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(INSERT_SQL, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setLong(1, wallet.getUserId());
            stmt.setBigDecimal(2, wallet.getBalance());
            stmt.setString(3, wallet.getCurrency());
            stmt.setString(4, wallet.getStatus());
            stmt.setTimestamp(5, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now()));

            int affectedRows = stmt.executeUpdate();
            if (affectedRows > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        wallet.setId(rs.getLong(1));
                    }
                }
            }
            return wallet;
        }
    }

    public Optional<Wallet> findById(Long id) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_ID_SQL)) {

            stmt.setLong(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToWallet(rs));
                }
            }
        }
        return Optional.empty();
    }

    public Optional<Wallet> findByUserId(Long userId) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(SELECT_BY_USER_ID_SQL)) {

            stmt.setLong(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapResultSetToWallet(rs));
                }
            }
        }
        return Optional.empty();
    }

    public boolean updateBalance(Long walletId, BigDecimal newBalance) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_BALANCE_SQL)) {

            stmt.setBigDecimal(1, newBalance);
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(3, walletId);

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateStatus(Long walletId, String status) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_STATUS_SQL)) {

            stmt.setString(1, status);
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(3, walletId);

            return stmt.executeUpdate() > 0;
        }
    }

    public boolean updateStatusByUserId(Long userId, String status) throws SQLException {
        try (Connection conn = DatabaseUtil.getConnection();
             PreparedStatement stmt = conn.prepareStatement(UPDATE_STATUS_BY_USER_ID_SQL)) {

            stmt.setString(1, status);
            stmt.setTimestamp(2, Timestamp.valueOf(LocalDateTime.now()));
            stmt.setLong(3, userId);

            return stmt.executeUpdate() > 0;
        }
    }

    public Wallet createWalletForUser(Long userId) throws SQLException {
        Wallet wallet = new Wallet(userId);
        return create(wallet);
    }

    private Wallet mapResultSetToWallet(ResultSet rs) throws SQLException {
        Wallet wallet = new Wallet();
        wallet.setId(rs.getLong("id"));
        wallet.setUserId(rs.getLong("user_id"));
        wallet.setBalance(rs.getBigDecimal("balance"));
        wallet.setCurrency(rs.getString("currency"));
        wallet.setStatus(rs.getString("status"));
        wallet.setCreatedAt(rs.getTimestamp("created_at").toLocalDateTime());
        wallet.setUpdatedAt(rs.getTimestamp("updated_at").toLocalDateTime());
        return wallet;
    }
}