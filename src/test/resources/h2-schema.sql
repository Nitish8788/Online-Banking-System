CREATE TABLE users (
  id INT AUTO_INCREMENT PRIMARY KEY,
  full_name VARCHAR(100) NOT NULL,
  email VARCHAR(120) NOT NULL UNIQUE,
  password_hash VARCHAR(80) NOT NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  role VARCHAR(10) NOT NULL DEFAULT 'USER'
);
CREATE TABLE accounts (
  id INT AUTO_INCREMENT PRIMARY KEY,
  user_id INT NOT NULL,
  account_no VARCHAR(12) NOT NULL UNIQUE,
  balance DECIMAL(15,2) NOT NULL DEFAULT 0.00 CHECK (balance >= 0),
  status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE',
  FOREIGN KEY (user_id) REFERENCES users(id)
);
CREATE TABLE transactions (
  id INT AUTO_INCREMENT PRIMARY KEY,
  account_id INT NOT NULL,
  type VARCHAR(20) NOT NULL,
  amount DECIMAL(15,2) NOT NULL,
  description VARCHAR(200),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  FOREIGN KEY (account_id) REFERENCES accounts(id)
);
CREATE TABLE fixed_deposits (
  id INT AUTO_INCREMENT PRIMARY KEY,
  account_id INT NOT NULL,
  amount DECIMAL(15,2) NOT NULL,
  rate DECIMAL(5,2) NOT NULL,
  months INT NOT NULL,
  maturity_amount DECIMAL(15,2) NOT NULL,
  started_on DATE NOT NULL,
  matures_on DATE NOT NULL,
  status VARCHAR(10) NOT NULL DEFAULT 'ACTIVE',
  FOREIGN KEY (account_id) REFERENCES accounts(id)
);
CREATE TABLE loans (
  id INT AUTO_INCREMENT PRIMARY KEY,
  account_id INT NOT NULL,
  amount DECIMAL(15,2) NOT NULL,
  rate DECIMAL(5,2) NOT NULL,
  months INT NOT NULL,
  emi DECIMAL(15,2) NOT NULL,
  status VARCHAR(10) NOT NULL DEFAULT 'PENDING',
  applied_on DATE NOT NULL,
  decided_on DATE NULL,
  FOREIGN KEY (account_id) REFERENCES accounts(id)
);
CREATE TABLE beneficiaries (
  id INT AUTO_INCREMENT PRIMARY KEY,
  account_id INT NOT NULL,
  nickname VARCHAR(60) NOT NULL,
  beneficiary_account_no VARCHAR(12) NOT NULL,
  UNIQUE (account_id, beneficiary_account_no),
  FOREIGN KEY (account_id) REFERENCES accounts(id)
);
