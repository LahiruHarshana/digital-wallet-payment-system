<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Transfer - Digital Wallet</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <nav class="navbar">
        <div class="nav-brand">
            <a href="${pageContext.request.contextPath}/dashboard">Digital Wallet</a>
        </div>
        <div class="nav-links">
            <a href="${pageContext.request.contextPath}/dashboard" class="nav-link">Dashboard</a>
            <a href="${pageContext.request.contextPath}/wallet/deposit" class="nav-link">Deposit</a>
            <a href="${pageContext.request.contextPath}/transfer" class="nav-link active">Transfer</a>
        </div>
        <div class="nav-user">
            <span>Welcome, ${sessionScope.user.fullName}</span>
            <a href="${pageContext.request.contextPath}/auth/logout" class="btn btn-outline">Logout</a>
        </div>
    </nav>

    <div class="container">
        <div class="card transfer-card">
            <h2>Transfer Funds</h2>
            <p class="card-subtitle">Send money to another user</p>

            <div class="balance-info">
                <span>Available Balance: </span>
                <strong>$<fmt:formatNumber value="${sessionScope.wallet.balance}" pattern="#,##0.00"/></strong>
            </div>

            <% if (session.getAttribute("errorMessage") != null) { %>
                <div class="alert alert-error">
                    <%= session.getAttribute("errorMessage") %>
                    <% session.removeAttribute("errorMessage"); %>
                </div>
            <% } %>

            <form action="${pageContext.request.contextPath}/transfer" method="post" class="form">
                <div class="form-group">
                    <label for="recipient">Recipient Username</label>
                    <input type="text" id="recipient" name="recipient" required autocomplete="off" placeholder="Enter username">
                </div>

                <div class="form-group">
                    <label for="amount">Amount (USD)</label>
                    <input type="number" id="amount" name="amount" required min="0.01" step="0.01" placeholder="0.00">
                </div>

                <div class="form-group">
                    <label for="description">Description (Optional)</label>
                    <input type="text" id="description" name="description" placeholder="e.g., Payment for services">
                </div>

                <div class="form-actions">
                    <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline">Cancel</a>
                    <button type="submit" class="btn btn-primary">Transfer</button>
                </div>
            </form>
        </div>
    </div>

    <footer class="footer">
        <p>&copy; 2024 Digital Wallet Payment System. All rights reserved.</p>
    </footer>
</body>
</html>