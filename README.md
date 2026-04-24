# Digital Wallet & Payment System

A robust, enterprise-grade digital wallet and payment system built with Java 17, Servlets, JSP, and JDBC. This project demonstrates best practices for backend development including MVC architecture, DAO pattern, ACID transactions, and proper error handling.

## Tech Stack

- **Backend**: Java 17, Java Servlets, JSP (JavaServer Pages)
- **Database Access**: Plain JDBC with DAO Design Pattern
- **Database**: PostgreSQL
- **Server**: Apache Tomcat 10.1
- **Containerization**: Docker & Docker Compose

## Architecture

The project follows the **MVC (Model-View-Controller)** pattern:

```
src/main/java/com/wallet/
├── model/          # Data models (User, Wallet, Transaction)
├── dao/            # Data Access Objects (JDBC implementations)
├── servlet/        # Controller Servlets
└── util/           # Utility classes (DatabaseUtil, PasswordUtil)
```

## Features

### Implemented Features

1. **User Management**
   - User registration with password hashing (SHA-256)
   - User login with session management
   - Secure password storage

2. **Wallet Dashboard**
   - View current wallet balance
   - Account information display
   - Transaction history

3. **Secure Transactions**
   - Money transfers between users
   - Manual JDBC transactions with `setAutoCommit(false)` for ACID compliance
   - Insufficient balance checks
   - Double-spending prevention

4. **Transaction History**
   - Complete transaction records
   - Multiple transaction types (DEPOSIT, WITHDRAWAL, TRANSFER, RECEIVE)
   - Transaction status tracking

## Project Structure

```
digital-wallet/
├── src/main/
│   ├── java/com/wallet/
│   │   ├── model/          # User.java, Wallet.java, Transaction.java
│   │   ├── dao/            # UserDAO.java, WalletDAO.java, TransactionDAO.java
│   │   ├── servlet/        # AuthServlet.java, WalletServlet.java, TransferServlet.java
│   │   └── util/           # DatabaseUtil.java, PasswordUtil.java
│   ├── resources/
│   │   ├── database.properties
│   │   └── schema.sql
│   └── webapp/
│       ├── WEB-INF/
│       │   ├── web.xml
│       │   └── views/      # JSP pages
│       ├── css/
│       └── js/
├── docker-compose.yml
├── pom.xml
└── README.md
```

## Getting Started

### Prerequisites

- Docker & Docker Compose
- Java 17+ (for local development)
- Maven 3.6+ (for local development)

### Quick Start with Docker

1. **Build the application**

```bash
mvn clean package -DskipTests
```

2. **Start the services**

```bash
docker-compose up -d
```

3. **Wait for services to be ready**

The application will be available at: `http://localhost:8080/wallet`

4. **Stop the services**

```bash
docker-compose down
```

### Local Development

1. **Start PostgreSQL using Docker**

```bash
docker run -d \
  --name wallet-postgres \
  -e POSTGRES_DB=wallet_db \
  -e POSTGRES_USER=wallet_user \
  -e POSTGRES_PASSWORD=wallet_pass \
  -p 5432:5432 \
  -v postgres_data:/var/lib/postgresql/data \
  postgres:15-alpine
```

2. **Initialize the database**

```bash
docker exec -i wallet-postgres psql -U wallet_user -d wallet_db < src/main/resources/schema.sql
```

3. **Build and run**

```bash
mvn clean package -DskipTests
cp target/wallet.war $CATALINA_HOME/webapps/
```

4. **Access the application**

Navigate to: `http://localhost:8080/wallet`

## Usage

### Register a New User

1. Click "Create one" on the login page
2. Fill in the registration form
3. A wallet will be automatically created

### Make a Deposit

1. Login to your account
2. Click "Deposit" in the navigation
3. Enter the amount and description
4. Submit the deposit

### Transfer Money

1. Login to your account
2. Click "Transfer" in the navigation
3. Enter the recipient's username
4. Enter the amount and optional description
5. Submit the transfer

## Database Schema

The system uses three main tables:

- **users**: Stores user account information
- **wallets**: Stores wallet balances and status
- **transactions**: Stores all transaction records

See `src/main/resources/schema.sql` for the complete schema definition.

## Security Features

- Password hashing with SHA-256 and salt
- Session-based authentication
- SQL injection prevention via PreparedStatements
- ACID-compliant transactions for financial operations
- Input validation on all forms

## Error Handling

The application includes comprehensive error handling:

- Form validation with user-friendly messages
- Database error handling with logging
- Custom error pages for 404 and 500 errors
- Transaction rollback on failure

## Configuration

Environment variables can be used to configure the database connection:

| Variable | Default | Description |
|----------|---------|-------------|
| DB_HOST | postgres | Database host |
| DB_PORT | 5432 | Database port |
| DB_NAME | wallet_db | Database name |
| DB_USER | wallet_user | Database user |
| DB_PASSWORD | wallet_pass | Database password |

## License

This project is for demonstration purposes.

## Screenshots

The application features:

- Clean, responsive UI design
- Login/Registration forms
- Dashboard with wallet balance and transaction history
- Deposit and Transfer forms