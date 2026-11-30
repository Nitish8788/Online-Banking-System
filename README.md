# GRAMIN Bank – Web Based Bank Management System

Java Web project (Servlet + JSP + JDBC + MySQL) built for GUVI x Galgotias Project Board – Review 2.

## Features
- Register (auto-creates a bank account) and Login/Logout (session based)
- Deposit, Withdraw, Transfer between accounts (atomic DB transactions)
- Transaction history, responsive UI (mobile + desktop, dark mode)
- Security: PreparedStatements (SQL injection safe), hashed passwords, HTML escaping (XSS)

## Project structure
```
sql/schema.sql                      database design (users, accounts, transactions)
src/main/java/com/bank/util         DBConnection, PasswordUtil
src/main/java/com/bank/model        User, Account, Txn, BankException
src/main/java/com/bank/dao          UserDAO, AccountDAO (all SQL lives here)
src/main/java/com/bank/servlet      Login, Register, Logout, Dashboard, Transaction
src/main/webapp                     JSP pages + css/style.css
src/test/java                       JUnit tests
```

## Database (ER summary)
users (1) --- (1) accounts (1) --- (many) transactions

## Requirements
JDK 17+, Maven 3.8+, MySQL 8+, Apache Tomcat 10.1+ (Jakarta Servlet 6)

## Run
1. `mysql -u root -p < sql/schema.sql`
2. (Optional) set env vars `DB_URL`, `DB_USER`, `DB_PASS` (default: localhost, root/root)
3. `mvn clean package` (runs tests too)
4. Copy `target/bank.war` to Tomcat `webapps/` and open http://localhost:8080/bank/

## Team
Add team member names and roles here.
