USE classroom_booking_db;
INSERT INTO classroom_equipment
    (classroom_id, equipment_id)
VALUES
    (1, 1), (1, 2), (1, 8),
    (2, 2), (2, 4), (2, 8),
    (3, 1), (3, 3), (3, 8),
    (4, 1), (4, 2), (4, 4),
    (5, 1), (5, 5), (5, 6),
    (6, 2), (6, 3), (6, 8),
    (7, 1), (7, 4), (7, 7),
    (8, 2), (8, 4), (8, 8),
    (9, 1), (9, 5), (9, 6),
    (10, 1), (10, 7), (10, 8),
    (11, 2), (11, 4), (11, 8),
    (12, 1), (12, 3), (12, 8),
    (13, 1), (13, 2), (13, 4),
    (14, 1), (14, 5), (14, 6),
    (15, 3), (15, 4), (15, 8),
    (16, 1), (16, 2), (16, 8),
    (17, 1), (17, 4), (17, 7),
    (18, 2), (18, 3), (18, 8),
    (19, 1), (19, 5), (19, 6),
    (20, 1), (20, 7), (20, 8);


SELECT * FROM classroom;

SELECT * FROM equipment;

SELECT * FROM classroom_equipment;

SELECT COUNT(*) AS total_assignments
FROM classroom_equipment;

-- View classroom names with equipment names
-- We can use SQL JOIN to get meaningful information instead of only IDs.

SELECT
    c.classroom_name,
    e.equipment_name
FROM classroom_equipment ce
JOIN classroom c
    ON ce.classroom_id = c.classroom_id
JOIN equipment e
    ON ce.equipment_id = e.equipment_id
ORDER BY c.classroom_name, e.equipment_name;
