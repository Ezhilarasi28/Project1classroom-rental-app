package lexicon.se.dao.impl;

import lexicon.se.config.DatabaseConnection;
import lexicon.se.dao.*;
import lexicon.se.model.*;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

public class BookingDAOImpl implements BookingDAO {

    // Reuse existing DAO classes
    private final CustomerDAO customerDAO = new CustomerDAOImpl();
    private final UserAccountDAO userAccountDAO = new UserAccountDAOImpl();
    private final ClassroomDAO classroomDAO = new ClassroomDAOImpl();

    // Create a new booking
    @Override
    public Booking save(Booking booking) {

        if (booking.getBookingDate() == null
                || booking.getStartTime() == null
                || booking.getEndTime() == null
                || !booking.getStartTime().isBefore(booking.getEndTime())) {

            throw new IllegalArgumentException("Invalid booking date or time");
        }

        String sql = """
                INSERT INTO booking
                (customer_id, user_id, classroom_id,
                booking_date, start_time, end_time, comments)
                VALUES (?, ?, ?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection()) {

            // Start a transaction
            connection.setAutoCommit(false);

            try {

                // Lock the classroom during booking
                String lockSql = """
                        SELECT classroom_id FROM classroom
                        WHERE classroom_id = ?
                        FOR UPDATE
                        """;

                try (PreparedStatement lockStatement =
                             connection.prepareStatement(lockSql)) {

                    lockStatement.setInt(1,
                            booking.getClassroom().getClassroomId());

                    try (ResultSet result = lockStatement.executeQuery()) {

                        if (!result.next()) {
                            throw new IllegalArgumentException(
                                    "Classroom not found");
                        }
                    }
                }

                // Check for overlapping bookings
                if (checkOverlap(
                        connection,
                        booking.getClassroom().getClassroomId(),
                        booking.getBookingDate(),
                        booking.getStartTime(),
                        booking.getEndTime())) {

                    throw new IllegalStateException(
                            "Classroom is already booked");
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(
                                     sql, Statement.RETURN_GENERATED_KEYS)) {

                    statement.setInt(1,
                            booking.getCustomer().getCustomerId());

                    statement.setInt(2,
                            booking.getUserAccount().getUserId());

                    statement.setInt(3,
                            booking.getClassroom().getClassroomId());

                    statement.setDate(4,
                            Date.valueOf(booking.getBookingDate()));

                    statement.setTime(5,
                            Time.valueOf(booking.getStartTime()));

                    statement.setTime(6,
                            Time.valueOf(booking.getEndTime()));

                    statement.setString(7, booking.getComments());

                    statement.executeUpdate();

                    try (ResultSet keys = statement.getGeneratedKeys()) {

                        if (keys.next()) {
                            booking.setBookingId(keys.getInt(1));
                        }
                    }
                }

                // Save the transaction
                connection.commit();

                return booking;

            } catch (SQLException | RuntimeException e) {

                // Cancel the transaction if an error occurs
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to save booking", e);
        }
    }

    // Find a booking by ID
    @Override
    public Optional<Booking> findById(int bookingId) {

        String sql = "SELECT * FROM booking WHERE booking_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, bookingId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapBooking(result));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find booking", e);
        }
    }

    // Retrieve all bookings
    @Override
    public List<Booking> findAll() {

        List<Booking> bookings = new ArrayList<>();

        String sql = "SELECT * FROM booking";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                bookings.add(mapBooking(result));
            }

            return bookings;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load bookings", e);
        }
    }

    // Find bookings for a specific classroom
    @Override
    public List<Booking> findByClassroomId(int classroomId) {

        return findAll().stream()

                .filter(booking ->
                        booking.getClassroom().getClassroomId()
                                == classroomId)

                .toList();
    }

    // Find bookings for a specific customer
    @Override
    public List<Booking> findByCustomerId(int customerId) {

        return findAll().stream()

                .filter(booking ->
                        booking.getCustomer().getCustomerId()
                                == customerId)

                .toList();
    }

    // Find and sort upcoming bookings
    @Override
    public List<Booking> findUpcomingBookings() {

        LocalDateTime now = LocalDateTime.now();

        return findAll().stream()

                .filter(booking ->
                        !LocalDateTime.of(
                                        booking.getBookingDate(),
                                        booking.getStartTime())
                                .isBefore(now))

                .sorted(Comparator
                        .comparing(Booking::getBookingDate)
                        .thenComparing(Booking::getStartTime))

                .toList();
    }

    // Check whether a classroom is already booked
    @Override
    public boolean hasOverlappingBooking(
            int classroomId,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime) {

        try (Connection connection = DatabaseConnection.getConnection()) {

            return checkOverlap(
                    connection,
                    classroomId,
                    bookingDate,
                    startTime,
                    endTime);

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to check overlapping bookings", e);
        }
    }

    // Check overlapping bookings using the same connection
    private boolean checkOverlap(
            Connection connection,
            int classroomId,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime) throws SQLException {

        String sql = """
                SELECT booking_id FROM booking
                WHERE classroom_id = ?
                AND booking_date = ?
                AND start_time < ?
                AND end_time > ?
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, classroomId);
            statement.setDate(2, Date.valueOf(bookingDate));
            statement.setTime(3, Time.valueOf(endTime));
            statement.setTime(4, Time.valueOf(startTime));

            try (ResultSet result = statement.executeQuery()) {

                return result.next();
            }
        }
    }

    // Update booking comments
    @Override
    public boolean updateComments(int bookingId, String comments) {

        String sql = """
                UPDATE booking
                SET comments = ?
                WHERE booking_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, comments);
            statement.setInt(2, bookingId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Failed to update booking comments", e);
        }
    }

    // Convert a database record into a Booking object
    private Booking mapBooking(ResultSet result)
            throws SQLException {

        Customer customer = customerDAO
                .findById(result.getInt("customer_id"))
                .orElseThrow(() ->
                        new IllegalStateException("Customer not found"));

        UserAccount userAccount = userAccountDAO
                .findById(result.getInt("user_id"))
                .orElseThrow(() ->
                        new IllegalStateException("User not found"));

        Classroom classroom = classroomDAO
                .findById(result.getInt("classroom_id"))
                .orElseThrow(() ->
                        new IllegalStateException("Classroom not found"));

        return new Booking(
                result.getInt("booking_id"),
                customer,
                userAccount,
                classroom,
                result.getDate("booking_date").toLocalDate(),
                result.getTime("start_time").toLocalTime(),
                result.getTime("end_time").toLocalTime(),
                result.getString("comments")
        );
    }
}
