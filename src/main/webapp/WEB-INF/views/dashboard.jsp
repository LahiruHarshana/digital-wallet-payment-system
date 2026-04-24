<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Dashboard - Digital Wallet</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <nav class="navbar">
        <div class="nav-brand">
            <a href="${pageContext.request.contextPath}/dashboard">Digital Wallet</a>
        </div>
        <div class="nav-links">
            <a href="${pageContext.request.contextPath}/dashboard" class="nav-link active">Dashboard</a>
            <a href="${pageContext.request.contextPath}/wallet/deposit" class="nav-link">Deposit</a>
            <a href="${pageContext.request.contextPath}/transfer" class="nav-link">Transfer</a>
        </div>
        <div class="nav-user">
            <span>Welcome, ${sessionScope.user.fullName}</span>
            <a href="${pageContext.request.contextPath}/auth/logout" class="btn btn-outline">Logout</a>
        </div>
    </nav>

    <div class="container">
        <% if (request.getAttribute("successMessage") != null) { %>
            <div class="alert alert-success">
                ${successMessage}
            </div>
        <% } %>

        <% if (request.getAttribute("errorMessage") != null) { %>
            <div class="alert alert-error">
                ${errorMessage}
            </div>
        <% } %>

        <div class="dashboard-grid">
            <div class="card wallet-card">
                <h2>Your Wallet</h2>
                <div class="wallet-balance">
                    <span class="currency">$</span>
                    <span class="amount"><fmt:formatNumber value="${wallet.balance}" pattern="#,##0.00"/></span>
                </div>
                <p class="wallet-status">Status: <span class="status-badge status-${wallet.status}">${wallet.status}</span></p>
                <div class="wallet-actions">
                    <a href="${pageContext.request.contextPath}/wallet/deposit" class="btn btn-primary">Deposit</a>
                    <a href="${pageContext.request.contextPath}/transfer" class="btn btn-secondary">Transfer</a>
                </div>
            </div>

            <div class="card user-card">
                <h2>Account Info</h2>
                <div class="user-info">
                    <p><strong>Username:</strong> ${user.username}</p>
                    <p><strong>Email:</strong> ${user.email}</p>
                    <p><strong>Member Since:</strong> ${user.createdAt}</p>
                </div>
            </div>
        </div>

        <div class="card transaction-card">
            <h2>Transaction History</h2>
            <div class="table-responsive">
                <table class="transaction-table">
                    <thead>
                        <tr>
                            <th>Date</th>
                            <th>Type</th>
                            <th>Amount</th>
                            <th>Description</th>
                            <th>Status</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:choose>
                            <c:when test="${empty transactions}">
                                <tr>
                                    <td colspan="5" class="text-center">No transactions yet</td>
                                </tr>
                            </c:when>
                            <c:otherwise>
                                <c:forEach var="tx" items="${transactions}">
                                    <tr>
                                        <td>${tx.createdAt}</td>
                                        <td>
                                            <span class="tx-type tx-type-${tx.type}">${tx.type}</span>
                                        </td>
                                        <td class="${tx.type == 'TRANSFER' ? 'text-danger' : (tx.type == 'RECEIVE' || tx.type == 'DEPOSIT' ? 'text-success' : '')}">
                                            <c:choose>
                                                <c:when test='${tx.type == "TRANSFER"}'>-</c:when>
                                                <c:when test='${tx.type == "RECEIVE" || tx.type == "DEPOSIT"}'>+</c:when>
                                            </c:choose>
                                            $<fmt:formatNumber value="${tx.amount}" pattern="#,##0.00"/>
                                        </td>
                                        <td>${tx.description}</td>
                                        <td><span class="status-badge status-${tx.status}">${tx.status}</span></td>
                                    </tr>
                                </c:forEach>
                            </c:otherwise>
                        </c:choose>
                    </tbody>
                </table>
            </div>
        </div>
    </div>

    <footer class="footer">
        <p>&copy; 2024 Digital Wallet Payment System. All rights reserved.</p>
    </footer>
</body>
</html>