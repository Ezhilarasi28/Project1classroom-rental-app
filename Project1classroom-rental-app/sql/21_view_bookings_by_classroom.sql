USE classroom_booking_db;

SELECT
    b.booking_id,
    c.classroom_name,
    cu.name AS customer_name,
    b.booking_date,
    b.start_time,
    b.end_time,
    b.comments
FROM booking b
JOIN classroom c
    ON b.classroom_id = c.classroom_id
JOIN customers cu
    ON b.customer_id = cu.customer_id
WHERE c.classroom_id = 1
ORDER BY b.booking_date, b.start_time;