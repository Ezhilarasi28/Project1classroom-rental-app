USE classroom_booking_db;

CREATE TABLE IF NOT EXISTS equipment (
    equipment_id INT PRIMARY KEY AUTO_INCREMENT,
    equipment_name VARCHAR(100) NOT NULL UNIQUE
);

DESCRIBE equipment;