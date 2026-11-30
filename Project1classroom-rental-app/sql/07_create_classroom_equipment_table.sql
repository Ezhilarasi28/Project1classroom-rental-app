USE classroom_booking_db;

CREATE TABLE IF NOT EXISTS classroom_equipment (
    classroom_id INT NOT NULL,
    equipment_id INT NOT NULL,

    PRIMARY KEY (classroom_id, equipment_id),

    FOREIGN KEY (classroom_id)
        REFERENCES classroom(classroom_id),

    FOREIGN KEY (equipment_id)
        REFERENCES equipment(equipment_id)
);

DESCRIBE classroom_equipment;