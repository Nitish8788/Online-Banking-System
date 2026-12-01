# 🏦 Online Banking System

A secure, feature-rich web-based banking application built using **Java, JSP, Servlets, MySQL, and Apache Tomcat**.

Manage accounts, perform banking transactions, track finances, calculate EMIs, manage Fixed Deposits, and generate statements — all through a single platform.

---

## 📌 About the Project

Online Banking System is a web application designed to simulate real-world banking operations. It provides users with a convenient interface for managing their accounts and performing financial activities while offering administrative tools for managing the banking system.

The application follows a structured backend architecture using Java Servlets, JSP, JDBC, and MySQL, with Maven for build and dependency management.

---

## ✨ Features

### 🔐 Authentication & Security
- User registration and login
- Secure password hashing using BCrypt
- Input validation
- Session-based authentication

### 💳 Banking Operations
- Account dashboard and balance overview
- Deposit functionality
- Withdrawal functionality
- Fund transfer
- Transaction history
- Transaction filtering

### 👤 Profile Management
- View profile details
- Manage user profile

### 🏦 Financial Services
- Fixed Deposit (FD) management
- EMI Calculator
- Financial calculations

### 📄 Statements & Reports
- Download bank statements in PDF format
- Export transactions to CSV
- Transaction records and history

### 🛠️ Admin Panel
- Administrative dashboard
- User and account management
- Transaction monitoring

### 🧪 Testing
- Automated unit testing using JUnit
- Input validation tests
- Financial calculation tests
- Password utility tests
- PDF utility tests
- CSV utility tests

---

## 🧰 Tech Stack

| Technology | Usage |
|---|---|
| Java 17 | Backend development |
| JSP | Dynamic web pages |
| Java Servlets | Request handling and backend logic |
| JDBC | Database connectivity |
| MySQL | Database management |
| Apache Tomcat | Application server |
| Maven | Build and dependency management |
| JUnit | Unit testing |
| BCrypt | Password hashing |
| HTML & CSS | Frontend |
| Git & GitHub | Version control |

---

## 📂 Project Structure

```text
Online-Banking-System/
│
├── src/
│   ├── main/
│   │   ├── java/com/bank/
│   │   │   ├── dao/          # Database access layer
│   │   │   ├── model/        # Data models
│   │   │   ├── servlet/      # Controllers & request handling
│   │   │   └── util/         # Utilities & validation
│   │   │
│   │   ├── resources/        # Application configuration
│   │   └── webapp/           # JSP, CSS & web resources
│   │
│   └── test/                # Automated test cases
│
├── sql/
│   └── schema.sql           # Database schema
│
├── pom.xml                  # Maven configuration
└── README.md
```

---

## ⚙️ Requirements

Make sure the following are installed:

- Java JDK 17
- Apache Maven
- MySQL Server
- Apache Tomcat 9 or compatible version
- Git

---

## 🚀 Installation & Setup

### 1. Clone the Repository

```bash
git clone https://github.com/Nitish8788/Online-Banking-System.git
```

```bash
cd Online-Banking-System
```

## Login details
| Role | Email | Password |
|------|-------|----------|
| Admin | admin@gramin.bank | admin123 |
| Customer | Register from the "Create account" page | your own password |

The admin account is created automatically the first time the app starts
(see `DbInitListener.java`). Please change this password in a real deployment.

### 2. Configure the Database

1. Start your MySQL server.
2. Create the required database.
3. Import the database schema from `sql/schema.sql`.
4. Update database credentials in:

```text
src/main/resources/config.properties
```

### 3. Build the Project

Run the following command:

```bash
mvn clean package
```

This will compile the application, execute tests, and generate the WAR file.

### 4. Deploy on Apache Tomcat

Copy the generated WAR file to your Tomcat `webapps` directory:

```bash
cp target/bank.war /path/to/tomcat/webapps/
```

Start or restart Tomcat after deployment.

### 5. Access the Application

Open your browser:

```text
http://localhost:8080/bank/
```

---

## 🧪 Test Results

The project includes automated tests for core application utilities and logic.

| Test Suite | Status |
|---|---|
| ValidatorTest | ✅ Passed |
| FinanceUtilTest | ✅ Passed |
| PasswordUtilTest | ✅ Passed |
| PdfUtilTest | ✅ Passed |
| CsvUtilTest | ✅ Passed |
| **Total Tests** | **25 Passed** |

### Build Verification

```text
Tests run: 25
Failures: 0
Errors: 0
Skipped: 0

BUILD SUCCESS
```

---

## 🔒 Security

- BCrypt password hashing
- Server-side input validation
- Session-based authentication
- Database-backed application architecture

> This application is developed for educational and demonstration purposes and is not intended for real-world banking transactions.

---

## 🔮 Future Improvements

- OTP-based verification
- Two-factor authentication
- Email notifications
- Enhanced dashboard analytics
- Improved security monitoring
- Additional banking services
- UI and responsive design improvements

---

## 👨‍💻 Author

**Nitish Yadav**

GitHub: [@Nitish8788](https://github.com/Nitish8788)

---

## ⭐ Show Your Support

If you like this project, consider giving the repository a ⭐ on GitHub.

---

<p align="center">
  Built with Java ☕ and passion for development.
</p>
