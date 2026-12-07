-- Run once in MySQL Workbench, connected to your local MySQL server.
CREATE DATABASE IF NOT EXISTS rwh_db CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
USE rwh_db;
-- Java automatically executes src/main/resources/schema.sql at startup.
-- Alternatively, open and execute that file in this same schema manually.
-- Optional (recommended): create a dedicated local app account.
-- Replace the example password before uncommenting these two statements.
-- CREATE USER 'rwh_app'@'localhost' IDENTIFIED BY 'REPLACE_WITH_YOUR_PASSWORD';
-- GRANT SELECT, INSERT, UPDATE, DELETE, CREATE, CREATE VIEW, SHOW VIEW, REFERENCES, DROP ON rwh_db.* TO 'rwh_app'@'localhost';
