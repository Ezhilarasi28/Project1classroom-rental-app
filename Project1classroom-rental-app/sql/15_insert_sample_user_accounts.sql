USE classroom_booking_db;

INSERT INTO user_account
    (customer_id, role_id, full_name, email, password)
VALUES
    (1,
     (SELECT role_id FROM role WHERE role_name = 'INDIVIDUAL_USER'),
     'Anu', 'anu@example.com', 'Demo123'),

    (2,
     (SELECT role_id FROM role WHERE role_name = 'INDIVIDUAL_USER'),
     'Priya', 'priya@example.com', 'Demo123'),

    (3,
     (SELECT role_id FROM role WHERE role_name = 'COMPANY_USER'),
     'Ezhil', 'ezhil@example.com', 'Demo123'),

    (4,
     (SELECT role_id FROM role WHERE role_name = 'COMPANY_USER'),
     'Nandi', 'nandi@example.com', 'Demo123');


     SELECT * FROM customers;
SELECT * FROM role;



SELECT
    u.user_id,
    u.full_name,
    u.email,
    r.role_name
FROM user_account u
JOIN role r ON u.role_id = r.role_id;