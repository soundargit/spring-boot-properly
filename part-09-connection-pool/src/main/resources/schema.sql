CREATE TABLE orders (id BIGINT AUTO_INCREMENT PRIMARY KEY, item VARCHAR(100), status VARCHAR(20));
CREATE TABLE audit_log (id BIGINT AUTO_INCREMENT PRIMARY KEY, message VARCHAR(200));

-- Lets a query take a known time: CALL SLEEP(600) runs for 600 ms inside the database.
CREATE ALIAS SLEEP FOR 'java.lang.Thread.sleep(long)';
