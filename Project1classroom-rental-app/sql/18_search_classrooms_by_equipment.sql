USE classroom_booking_db;

SELECT
    c.classroom_id,
    c.classroom_name,
    c.capacity,
    c.is_accessible,
    e.equipment_name
FROM classroom c
JOIN classroom_equipment ce
    ON c.classroom_id = ce.classroom_id
JOIN equipment e
    ON ce.equipment_id = e.equipment_id
WHERE e.equipment_name = 'Projector'
AND c.capacity >= 20
AND NOT EXISTS (
    SELECT 1
    FROM booking b
    WHERE b.classroom_id = c.classroom_id
    AND b.booking_date = '2026-12-10'
    AND b.start_time < '11:00:00'
    AND b.end_time > '09:00:00'
);