<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html>
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Deposit - Digital Wallet</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/css/style.css">
</head>
<body>
    <nav class="navbar">
        <div class="nav-brand">
            <a href="${pageContext.request.contextPath}/dashboard">Digital Wallet</a>
        </div>
        <div class="nav-links">
            <a href="${pageContext.request.contextPath}/dashboard" class="nav-link">Dashboard</a>
            <a href="${pageContext.request.contextPath}/wallet/deposit" class="nav-link active">Deposit</a>
            <a href="${pageContext.request.contextPath}/transfer" class="nav-link">Transfer</a>
        </div>
        <div class="nav-user">
            <span>Welcome, ${sessionScope.user.fullName}</span>
            <a href="${pageContext.request.contextPath}/auth/logout" class="btn btn-outline">Logout</a>
        </div>
    </nav>

    <div class="container">
        <div class="card deposit-card">
            <h2>Deposit Funds</h2>
            <p class="card-subtitle">Add money to your wallet</p>

            <form action="${pageContext.request.contextPath}/wallet/deposit" method="post" class="form">
                <div class="form-group">
                    <label for="amount">Amount (USD)</label>
                    <input type="number" id="amount" name="amount" required min="0.01" step="0.01" placeholder="0.00">
                </div>

                <div class="form-group">
                    <label for="description">Description (Optional)</label>
                    <input type="text" id="description" name="description" placeholder="e.g., Salary deposit">
                </div>

                <div class="form-actions">
                    <a href="${pageContext.request.contextPath}/dashboard" class="btn btn-outline">Cancel</a>
                    <button type="submit" class="btn btn-primary">Deposit</button>
                </div>
            </form>
        </div>
    </div>

    <footer class="footer">
        <p>&copy; 2024 Digital Wallet Payment System. All rights reserved.</p>
    </footer>
</body>
</html>