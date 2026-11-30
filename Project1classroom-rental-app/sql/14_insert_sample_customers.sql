USE classroom_booking_db;

INSERT INTO customers
    (customer_type, name, email, phone, organisation_name)
VALUES
    ('INDIVIDUAL', 'Anu',
     'anu@example.com', '0700000001', NULL),

    ('INDIVIDUAL', 'Priya',
     'priya@example.com', '0700000002', NULL),

    ('CORPORATE', 'Ezhil',
     'ezhil@example.com', '0700000003', 'TechNova AB'),

    ('CORPORATE', 'Nandi',
     'nandi@example.com', '0700000004', 'Future Skills AB');


     SELECT * FROM customers;