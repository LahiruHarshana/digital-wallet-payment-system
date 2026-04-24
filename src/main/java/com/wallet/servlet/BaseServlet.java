package com.wallet.servlet;

import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public abstract class BaseServlet extends HttpServlet {

    protected static final String USER_SESSION_KEY = "user";
    protected static final String WALLET_SESSION_KEY = "wallet";
    protected static final String ERROR_MESSAGE_KEY = "errorMessage";
    protected static final String SUCCESS_MESSAGE_KEY = "successMessage";

    protected void setSessionAttribute(HttpServletRequest request, String key, Object value) {
        request.getSession().setAttribute(key, value);
    }

    protected <T> T getSessionAttribute(HttpServletRequest request, String key) {
        return (T) request.getSession().getAttribute(key);
    }

    protected void removeSessionAttribute(HttpServletRequest request, String key) {
        request.getSession().removeAttribute(key);
    }

    protected void invalidateSession(HttpServletRequest request) {
        request.getSession().invalidate();
    }

    protected void setErrorMessage(HttpServletRequest request, String message) {
        setSessionAttribute(request, ERROR_MESSAGE_KEY, message);
    }

    protected void setSuccessMessage(HttpServletRequest request, String message) {
        setSessionAttribute(request, SUCCESS_MESSAGE_KEY, message);
    }

    protected String getErrorMessage(HttpServletRequest request) {
        String message = getSessionAttribute(request, ERROR_MESSAGE_KEY);
        removeSessionAttribute(request, ERROR_MESSAGE_KEY);
        return message;
    }

    protected String getSuccessMessage(HttpServletRequest request) {
        String message = getSessionAttribute(request, SUCCESS_MESSAGE_KEY);
        removeSessionAttribute(request, SUCCESS_MESSAGE_KEY);
        return message;
    }

    protected void forward(HttpServletRequest request, HttpServletResponse response, String jspPath) throws ServletException, IOException {
        request.getRequestDispatcher("/WEB-INF/views/" + jspPath + ".jsp").forward(request, response);
    }

    protected void redirect(HttpServletResponse response, String url) throws IOException {
        response.sendRedirect(response.encodeRedirectURL(url));
    }

    protected String getContextPath(HttpServletRequest request) {
        return request.getContextPath();
    }

    protected void clearMessages(HttpServletRequest request) {
        removeSessionAttribute(request, ERROR_MESSAGE_KEY);
        removeSessionAttribute(request, SUCCESS_MESSAGE_KEY);
    }
}