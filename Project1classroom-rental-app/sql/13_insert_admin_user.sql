USE classroom_booking_db;

INSERT INTO user_account
    (customer_id, role_id, full_name, email, password_hash)
VALUES (
    NULL,
    (SELECT role_id FROM role WHERE role_name = 'ADMIN'),
    'System Admin',
    'admin@classroom.com',
    'PASTE_YOUR_GENERATED_HASH_HERE'
);


SELECT
    u.user_id,
    u.full_name,
    u.email,
    r.role_name
FROM user_account u
JOIN role r ON u.role_id = r.role_id;