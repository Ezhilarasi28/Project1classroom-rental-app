USE classroom_booking_db;

CREATE TABLE IF NOT EXISTS booking (
    booking_id INT PRIMARY KEY AUTO_INCREMENT,
    customer_id INT NOT NULL,
    user_id INT NOT NULL,
    classroom_id INT NOT NULL,
    booking_date DATE NOT NULL,
    start_time TIME NOT NULL,
    end_time TIME NOT NULL,
    comments VARCHAR(500),

    FOREIGN KEY (customer_id)
        REFERENCES customers(customer_id),

    FOREIGN KEY (user_id)
        REFERENCES user_account(user_id),

    FOREIGN KEY (classroom_id)
        REFERENCES classroom(classroom_id)
);

SELECT * FROM booking;

DESCRIBE booking;