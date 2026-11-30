USE classroom_booking_db;

INSERT INTO classroom
    (classroom_name, capacity, is_accessible)
VALUES
    ('Room 101', 10, TRUE),
    ('Room 102', 15, FALSE),
    ('Room 103', 20, TRUE),
    ('Room 104', 25, TRUE),
    ('Room 105', 30, FALSE),
    ('Room 106', 35, TRUE),
    ('Room 107', 40, TRUE),
    ('Room 108', 45, FALSE),
    ('Room 109', 50, TRUE),
    ('Room 110', 60, TRUE),
    ('Room 201', 10, FALSE),
    ('Room 202', 15, TRUE),
    ('Room 203', 20, FALSE),
    ('Room 204', 25, TRUE),
    ('Room 205', 30, TRUE),
    ('Room 206', 35, FALSE),
    ('Room 207', 40, TRUE),
    ('Room 208', 45, TRUE),
    ('Room 209', 50, FALSE),
    ('Room 210', 60, TRUE);




SELECT * FROM classroom;
-- Check the total number of classrooms

SELECT COUNT(*) AS total_classrooms
FROM classroom;



