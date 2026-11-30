-- view all customers

USE classroom_booking_db;

SELECT * FROM customers
ORDER BY name;

-- Register new customer

INSERT INTO customers
    (customer_type, name, email, phone, organisation_name)
VALUES
    ('INDIVIDUAL', 'Divya',
     'divya@example.com', '0700000005', NULL);

     -- Search specific customer
SELECT * FROM customers
WHERE email = 'divya@example.com';

-- update customer details

UPDATE customers
SET phone = '0700000006'
WHERE email = 'divya@example.com';

-- Delete temporary test customer
DELETE FROM customers
WHERE email = 'divya@example.com';

SELECT * FROM customers;
