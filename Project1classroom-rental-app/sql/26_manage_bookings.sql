USE classroom_booking_db;

INSERT INTO booking
    (customer_id, user_id, classroom_id,
     booking_date, start_time, end_time, comments)
SELECT
    1, 2, 1,
    '2026-12-10', '14:00:00', '16:00:00',
    'Training session'
WHERE NOT EXISTS (
    SELECT 1
    FROM booking
    WHERE classroom_id = 1
    AND booking_date = '2026-12-10'
    AND start_time < '16:00:00'
    AND end_time > '14:00:00'
);