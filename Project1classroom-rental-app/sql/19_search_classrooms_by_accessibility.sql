USE classroom_booking_db;

SELECT
    c.classroom_id,
    c.classroom_name,
    c.capacity,
    c.is_accessible
FROM classroom c
WHERE c.is_accessible = TRUE
AND c.capacity >= 20
AND NOT EXISTS (
    SELECT 1
    FROM booking b
    WHERE b.classroom_id = c.classroom_id
    AND b.booking_date = '2026-12-10'
    AND b.start_time < '11:00:00'
    AND b.end_time > '09:00:00'
);