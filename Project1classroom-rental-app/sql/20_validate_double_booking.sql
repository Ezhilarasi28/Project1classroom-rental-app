USE classroom_booking_db;

SELECT COUNT(*) AS conflicting_bookings
FROM booking
WHERE classroom_id = 1
AND booking_date = '2026-12-10'
AND start_time < '12:00:00'
AND end_time > '10:00:00';