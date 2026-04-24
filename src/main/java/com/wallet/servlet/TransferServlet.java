package com.wallet.servlet;

import com.wallet.dao.TransactionDAO;
import com.wallet.dao.UserDAO;
import com.wallet.dao.WalletDAO;
import com.wallet.model.Transaction;
import com.wallet.model.User;
import com.wallet.model.Wallet;
import com.wallet.util.DatabaseUtil;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@WebServlet(name = "TransferServlet", urlPatterns = {"/transfer"})
public class TransferServlet extends BaseServlet {
    private final UserDAO userDAO;
    private final WalletDAO walletDAO;
    private final TransactionDAO transactionDAO;

    public TransferServlet() {
        this.userDAO = new UserDAO();
        this.walletDAO = new WalletDAO();
        this.transactionDAO = new TransactionDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = getSessionAttribute(request, USER_SESSION_KEY);
        if (user == null) {
            redirect(response, getContextPath(request) + "/auth/login");
            return;
        }
        forward(request, response, "transfer");
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = getSessionAttribute(request, USER_SESSION_KEY);
        if (user == null) {
            redirect(response, getContextPath(request) + "/auth/login");
            return;
        }

        String recipientUsername = request.getParameter("recipient");
        String amountStr = request.getParameter("amount");
        String description = request.getParameter("description");

        if (recipientUsername == null || recipientUsername.trim().isEmpty()) {
            setErrorMessage(request, "Recipient username is required");
            redirect(response, getContextPath(request) + "/transfer");
            return;
        }

        if (recipientUsername.equals(user.getUsername())) {
            setErrorMessage(request, "You cannot transfer money to yourself");
            redirect(response, getContextPath(request) + "/transfer");
            return;
        }

        if (amountStr == null || amountStr.trim().isEmpty()) {
            setErrorMessage(request, "Amount is required");
            redirect(response, getContextPath(request) + "/transfer");
            return;
        }

        BigDecimal amount;
        try {
            amount = new BigDecimal(amountStr);
            if (amount.compareTo(BigDecimal.ZERO) <= 0) {
                throw new NumberFormatException("Amount must be positive");
            }
        } catch (NumberFormatException e) {
            setErrorMessage(request, "Invalid amount format");
            redirect(response, getContextPath(request) + "/transfer");
            return;
        }

        Connection conn = null;
        try {
            conn = DatabaseUtil.getConnection();
            conn.setAutoCommit(false);

            Optional<User> recipientOpt = userDAO.findByUsername(recipientUsername);
            if (recipientOpt.isEmpty()) {
                setErrorMessage(request, "Recipient not found");
                redirect(response, getContextPath(request) + "/transfer");
                return;
            }

            User recipient = recipientOpt.get();

            Optional<Wallet> senderWalletOpt = walletDAO.findByUserId(user.getId());
            if (senderWalletOpt.isEmpty()) {
                setErrorMessage(request, "Your wallet not found");
                redirect(response, getContextPath(request) + "/dashboard");
                return;
            }

            Optional<Wallet> recipientWalletOpt = walletDAO.findByUserId(recipient.getId());
            if (recipientWalletOpt.isEmpty()) {
                setErrorMessage(request, "Recipient wallet not found");
                redirect(response, getContextPath(request) + "/transfer");
                return;
            }

            Wallet senderWallet = senderWalletOpt.get();
            Wallet recipientWallet = recipientWalletOpt.get();

            if (!senderWallet.isActive()) {
                setErrorMessage(request, "Your wallet is not active");
                redirect(response, getContextPath(request) + "/transfer");
                return;
            }

            if (!recipientWallet.isActive()) {
                setErrorMessage(request, "Recipient wallet is not active");
                redirect(response, getContextPath(request) + "/transfer");
                return;
            }

            if (senderWallet.getBalance().compareTo(amount) < 0) {
                setErrorMessage(request, "Insufficient balance");
                redirect(response, getContextPath(request) + "/transfer");
                return;
            }

            BigDecimal senderBalanceBefore = senderWallet.getBalance();
            BigDecimal senderBalanceAfter = senderBalanceBefore.subtract(amount);

            BigDecimal recipientBalanceBefore = recipientWallet.getBalance();
            BigDecimal recipientBalanceAfter = recipientBalanceBefore.add(amount);

            walletDAO.updateBalance(senderWallet.getId(), senderBalanceAfter);
            walletDAO.updateBalance(recipientWallet.getId(), recipientBalanceAfter);

            String transferDescription = description != null && !description.trim().isEmpty()
                    ? description
                    : "Transfer to " + recipientUsername;

            String receiveDescription = description != null && !description.trim().isEmpty()
                    ? description
                    : "Transfer from " + user.getUsername();

            Transaction senderTx = new Transaction();
            senderTx.setWalletId(senderWallet.getId());
            senderTx.setType(Transaction.TYPE_TRANSFER);
            senderTx.setAmount(amount);
            senderTx.setBalanceBefore(senderBalanceBefore);
            senderTx.setBalanceAfter(senderBalanceAfter);
            senderTx.setDescription(transferDescription);
            senderTx.setStatus(Transaction.STATUS_COMPLETED);
            senderTx.setRelatedUserId(recipient.getId());
            transactionDAO.create(senderTx);

            Transaction receiverTx = new Transaction();
            receiverTx.setWalletId(recipientWallet.getId());
            receiverTx.setType(Transaction.TYPE_RECEIVE);
            receiverTx.setAmount(amount);
            receiverTx.setBalanceBefore(recipientBalanceBefore);
            receiverTx.setBalanceAfter(recipientBalanceAfter);
            receiverTx.setDescription(receiveDescription);
            receiverTx.setStatus(Transaction.STATUS_COMPLETED);
            receiverTx.setRelatedUserId(user.getId());
            transactionDAO.create(receiverTx);

            conn.commit();

            setSuccessMessage(request, "Successfully transferred " + amount + " to " + recipientUsername);
            redirect(response, getContextPath(request) + "/dashboard");

        } catch (SQLException e) {
            getServletContext().log("Database error during transfer", e);
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    getServletContext().log("Error rolling back transaction", ex);
                }
            }
            setErrorMessage(request, "An error occurred during the transfer. Please try again.");
            redirect(response, getContextPath(request) + "/transfer");
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    getServletContext().log("Error closing connection", e);
                }
            }
        }
    }
}