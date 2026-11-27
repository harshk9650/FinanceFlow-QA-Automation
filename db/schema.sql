-- Reference schema (Hibernate creates the same tables with ddl-auto=update)
CREATE DATABASE IF NOT EXISTS financeflow;
USE financeflow;

CREATE TABLE IF NOT EXISTS users (
  id            BIGINT AUTO_INCREMENT PRIMARY KEY,
  email         VARCHAR(255) NOT NULL UNIQUE,
  password_hash VARCHAR(255) NOT NULL,
  name          VARCHAR(255),
  role          VARCHAR(20) DEFAULT 'USER'
);

CREATE TABLE IF NOT EXISTS transactions (
  id          BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id     BIGINT NOT NULL,
  amount      DECIMAL(12,2) NOT NULL,
  type        VARCHAR(10) NOT NULL,
  category    VARCHAR(100) NOT NULL,
  description VARCHAR(200),
  txn_date    DATE NOT NULL,
  INDEX idx_txn_user_date (user_id, txn_date)
);

CREATE TABLE IF NOT EXISTS budgets (
  id           BIGINT AUTO_INCREMENT PRIMARY KEY,
  user_id      BIGINT NOT NULL,
  category     VARCHAR(100) NOT NULL,
  month        VARCHAR(7) NOT NULL,
  limit_amount DECIMAL(12,2) NOT NULL,
  UNIQUE KEY uq_budget (user_id, category, month)
);
