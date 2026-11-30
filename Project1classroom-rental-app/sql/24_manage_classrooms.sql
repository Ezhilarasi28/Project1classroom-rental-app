
-- view all class room
USE classroom_booking_db;

SELECT * FROM classroom
ORDER BY classroom_name;

-- add new classroom
INSERT INTO classroom
    (classroom_name, capacity, is_accessible)
VALUES
    ('Room 301', 30, TRUE);

    SELECT * FROM classroom;

    -- Update classroom details

    UPDATE classroom
SET capacity = 40,
    is_accessible = TRUE
WHERE classroom_name = 'Room 301';


-- Delete a classroom

DELETE FROM classroom
WHERE classroom_name = 'Room 301';


SELECT * FROM classroom;

SELECT COUNT(*) AS total_classrooms
FROM classroom;