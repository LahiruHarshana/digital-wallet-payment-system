package com.wallet.servlet;

import com.wallet.dao.TransactionDAO;
import com.wallet.dao.UserDAO;
import com.wallet.dao.WalletDAO;
import com.wallet.model.Transaction;
import com.wallet.model.User;
import com.wallet.model.Wallet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

@WebServlet(name = "WalletServlet", urlPatterns = {"/dashboard", "/wallet/*"})
public class WalletServlet extends BaseServlet {
    private final UserDAO userDAO;
    private final WalletDAO walletDAO;
    private final TransactionDAO transactionDAO;

    public WalletServlet() {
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

        String action = request.getPathInfo();
        if (action == null || action.equals("/") || action.equals("/dashboard")) {
            showDashboard(request, response, user);
        } else if (action.equals("/deposit")) {
            showDepositForm(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        User user = getSessionAttribute(request, USER_SESSION_KEY);
        if (user == null) {
            redirect(response, getContextPath(request) + "/auth/login");
            return;
        }

        String action = request.getPathInfo();
        if (action == null || action.equals("/deposit")) {
            deposit(request, response, user);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showDashboard(HttpServletRequest request, HttpServletResponse response, User user) throws ServletException, IOException {
        try {
            Optional<Wallet> walletOpt = walletDAO.findByUserId(user.getId());
            if (walletOpt.isEmpty()) {
                walletOpt = Optional.of(walletDAO.createWalletForUser(user.getId()));
            }

            Wallet wallet = walletOpt.get();
            setSessionAttribute(request, WALLET_SESSION_KEY, wallet);

            List<Transaction> recentTransactions = transactionDAO.findByWalletIdWithLimit(wallet.getId(), 50);

            request.setAttribute("user", user);
            request.setAttribute("wallet", wallet);
            request.setAttribute("transactions", recentTransactions);

            String errorMessage = getErrorMessage(request);
            String successMessage = getSuccessMessage(request);
            if (errorMessage != null) {
                request.setAttribute(ERROR_MESSAGE_KEY, errorMessage);
            }
            if (successMessage != null) {
                request.setAttribute(SUCCESS_MESSAGE_KEY, successMessage);
            }

            forward(request, response, "dashboard");

        } catch (SQLException e) {
            getServletContext().log("Database error loading dashboard", e);
            request.setAttribute(ERROR_MESSAGE_KEY, "An error occurred loading your dashboard.");
            forward(request, response, "dashboard");
        }
    }

    private void showDepositForm(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        forward(request, response, "deposit");
    }

    private void deposit(HttpServletRequest request, HttpServletResponse response, User user) throws ServletException, IOException {
        String amountStr = request.getParameter("amount");
        String description = request.getParameter("description");

        if (amountStr == null || amountStr.trim().isEmpty()) {
            setErrorMessage(request, "Amount is required");
            redirect(response, getContextPath(request) + "/wallet/deposit");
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
            redirect(response, getContextPath(request) + "/wallet/deposit");
            return;
        }

        try {
            Optional<Wallet> walletOpt = walletDAO.findByUserId(user.getId());
            if (walletOpt.isEmpty()) {
                setErrorMessage(request, "Wallet not found");
                redirect(response, getContextPath(request) + "/dashboard");
                return;
            }

            Wallet wallet = walletOpt.get();
            BigDecimal balanceBefore = wallet.getBalance();
            BigDecimal balanceAfter = balanceBefore.add(amount);

            boolean updated = walletDAO.updateBalance(wallet.getId(), balanceAfter);
            if (!updated) {
                setErrorMessage(request, "Failed to update wallet balance");
                redirect(response, getContextPath(request) + "/wallet/deposit");
                return;
            }

            if (description == null || description.trim().isEmpty()) {
                description = "Deposit to wallet";
            }

            transactionDAO.createDepositTransaction(wallet.getId(), amount, balanceBefore, balanceAfter, description);

            setSuccessMessage(request, "Successfully deposited " + amount + " to your wallet");
            redirect(response, getContextPath(request) + "/dashboard");

        } catch (SQLException e) {
            getServletContext().log("Database error during deposit", e);
            setErrorMessage(request, "An error occurred during the deposit. Please try again.");
            redirect(response, getContextPath(request) + "/wallet/deposit");
        }
    }
}