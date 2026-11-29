USE classroom_booking_db;

CREATE TABLE IF NOT EXISTS customers (
    customer_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_type ENUM('INDIVIDUAL', 'CORPORATE') NOT NULL,
    name VARCHAR(150) NOT NULL,
    email VARCHAR(255) NOT NULL,
    phone VARCHAR(20) NOT NULL,
    organisation_number VARCHAR(30) UNIQUE
);

SELECT * FROM customers;
DESCRIBE customers;

ALTER TABLE customers
DROP INDEX organisation_number,
CHANGE COLUMN organisation_number organisation_name VARCHAR(150);

DESCRIBE customers;