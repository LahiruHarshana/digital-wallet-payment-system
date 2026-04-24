package com.wallet.servlet;

import com.wallet.dao.UserDAO;
import com.wallet.dao.WalletDAO;
import com.wallet.model.User;
import com.wallet.model.Wallet;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.sql.SQLException;
import java.util.Optional;

@WebServlet(name = "AuthServlet", urlPatterns = {"/auth/*"})
public class AuthServlet extends BaseServlet {
    private final UserDAO userDAO;
    private final WalletDAO walletDAO;

    public AuthServlet() {
        this.userDAO = new UserDAO();
        this.walletDAO = new WalletDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getPathInfo();
        if (action == null || action.equals("/") || action.equals("/login")) {
            showLoginForm(request, response);
        } else if (action.equals("/register")) {
            showRegisterForm(request, response);
        } else if (action.equals("/logout")) {
            logout(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
        
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String action = request.getPathInfo();
        if (action == null || action.equals("/") || action.equals("/login")) {
            login(request, response);
        } else if (action.equals("/register")) {
            register(request, response);
        } else {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void showLoginForm(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String errorMessage = getErrorMessage(request);
        if (errorMessage != null) {
            request.setAttribute(ERROR_MESSAGE_KEY, errorMessage);
        }
        forward(request, response, "login");
    }

    private void showRegisterForm(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String errorMessage = getErrorMessage(request);
        if (errorMessage != null) {
            request.setAttribute(ERROR_MESSAGE_KEY, errorMessage);
        }
        forward(request, response, "register");
    }

    private void login(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            request.setAttribute(ERROR_MESSAGE_KEY, "Username and password are required");
            forward(request, response, "login");
            return;
        }

        try {
            if (userDAO.authenticate(username, password)) {
                Optional<User> userOpt = userDAO.findByUsername(username);
                if (userOpt.isPresent()) {
                    User user = userOpt.get();
                    setSessionAttribute(request, USER_SESSION_KEY, user);

                    Optional<Wallet> walletOpt = walletDAO.findByUserId(user.getId());
                    if (walletOpt.isPresent()) {
                        setSessionAttribute(request, WALLET_SESSION_KEY, walletOpt.get());
                    }
                    redirect(response, getContextPath(request) + "/dashboard");
                } else {
                    request.setAttribute(ERROR_MESSAGE_KEY, "User not found");
                    forward(request, response, "login");
                }
            } else {
                request.setAttribute(ERROR_MESSAGE_KEY, "Invalid username or password");
                forward(request, response, "login");
            }
        } catch (SQLException e) {
            getServletContext().log("Database error during login", e);
            request.setAttribute(ERROR_MESSAGE_KEY, "An error occurred. Please try again.");
            forward(request, response, "login");
        }
    }

    private void register(HttpServletRequest request, HttpServletResponse response) throws ServletException, IOException {
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");
        String fullName = request.getParameter("fullName");

        if (username == null || username.trim().isEmpty() ||
            email == null || email.trim().isEmpty() ||
            password == null || password.trim().isEmpty() ||
            fullName == null || fullName.trim().isEmpty()) {
            request.setAttribute(ERROR_MESSAGE_KEY, "All fields are required");
            forward(request, response, "register");
            return;
        }

        if (!password.equals(confirmPassword)) {
            request.setAttribute(ERROR_MESSAGE_KEY, "Passwords do not match");
            forward(request, response, "register");
            return;
        }

        if (password.length() < 6) {
            request.setAttribute(ERROR_MESSAGE_KEY, "Password must be at least 6 characters long");
            forward(request, response, "register");
            return;
        }

        try {
            if (userDAO.existsByUsername(username)) {
                request.setAttribute(ERROR_MESSAGE_KEY, "Username already exists");
                forward(request, response, "register");
                return;
            }

            if (userDAO.existsByEmail(email)) {
                request.setAttribute(ERROR_MESSAGE_KEY, "Email already exists");
                forward(request, response, "register");
                return;
            }

            User user = new User(username, email, password, fullName);
            user = userDAO.create(user);

            Wallet wallet = walletDAO.createWalletForUser(user.getId());

            setSuccessMessage(request, "Registration successful! Please login.");
            redirect(response, getContextPath(request) + "/auth/login");

        } catch (SQLException e) {
            getServletContext().log("Database error during registration", e);
            request.setAttribute(ERROR_MESSAGE_KEY, "An error occurred. Please try again.");
            forward(request, response, "register");
        }
    }

    private void logout(HttpServletRequest request, HttpServletResponse response) throws IOException {
        invalidateSession(request);
        setSuccessMessage(request, "You have been logged out successfully.");
        redirect(response, getContextPath(request) + "/auth/login");
    }
}