USE classroom_booking_db;

SELECT
    b.booking_id,
    cu.name AS customer_name,
    cu.customer_type,
    c.classroom_name,
    b.booking_date,
    b.start_time,
    b.end_time,
    b.comments
FROM booking b
JOIN customers cu
    ON b.customer_id = cu.customer_id
JOIN classroom c
    ON b.classroom_id = c.classroom_id
WHERE b.booking_date > CURDATE()
OR (
    b.booking_date = CURDATE()
    AND b.end_time > CURTIME()
)
ORDER BY b.booking_date, b.start_time;