-- Before inserting bookings, check the customer, user and classroom IDs.


USE classroom_booking_db;

SELECT * FROM customers;

SELECT user_id, customer_id, full_name
FROM user_account;

SELECT * FROM classroom;




INSERT INTO booking
    (customer_id, user_id, classroom_id,
     booking_date, start_time, end_time, comments)
VALUES
    (1, 2, 1, '2026-12-10',
     '09:00:00', '11:00:00', 'Projector required'),

    (2, 3, 3, '2026-12-10',
     '12:00:00', '14:00:00', NULL),

    (3, 4, 5, '2026-12-11',
     '10:00:00', '13:00:00', 'Company training'),

    (4, 5, 7, '2026-12-12',
     '09:00:00', '15:00:00', 'Team meeting');


     SELECT * FROM booking;


     SELECT
    b.booking_id,
    cu.name AS customer_name,
    c.classroom_name,
    b.booking_date,
    b.start_time,
    b.end_time,
    b.comments
FROM booking b
JOIN customers cu
    ON b.customer_id = cu.customer_id
JOIN classroom c
    ON b.classroom_id = c.classroom_id;

