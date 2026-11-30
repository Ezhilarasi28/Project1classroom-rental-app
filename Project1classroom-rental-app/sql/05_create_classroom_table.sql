USE classroom_booking_db;

CREATE TABLE IF NOT EXISTS classroom (
    classroom_id INT PRIMARY KEY AUTO_INCREMENT,
    classroom_name VARCHAR(100) NOT NULL UNIQUE,
    capacity INT NOT NULL,
    is_accessible BOOLEAN NOT NULL DEFAULT FALSE
);


SELECT * FROM classroom;