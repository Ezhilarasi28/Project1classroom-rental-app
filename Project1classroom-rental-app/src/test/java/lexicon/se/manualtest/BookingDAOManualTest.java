package lexicon.se.manualtest;

import lexicon.se.config.DatabaseConnection;
import lexicon.se.dao.*;
import lexicon.se.dao.impl.*;
import lexicon.se.enums.CustomerType;
import lexicon.se.enums.RoleType;
import lexicon.se.model.*;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.UUID;

public class BookingDAOManualTest {

    public static void main(String[] args) {

        BookingDAO bookingDAO = new BookingDAOImpl();
        CustomerDAO customerDAO = new CustomerDAOImpl();
        ClassroomDAO classroomDAO = new ClassroomDAOImpl();
        UserAccountDAO userAccountDAO = new UserAccountDAOImpl();
        RoleDAO roleDAO = new RoleDAOImpl();

        int customerId = 0;
        int userId = 0;
        int classroomId = 0;

        String uniqueId = UUID.randomUUID().toString();
        String email = "test-" + uniqueId + "@example.com";

        LocalDate date = LocalDate.now().plusDays(1);

        try {

            // Create a temporary customer
            Customer customer = customerDAO.save(
                    new Customer(
                            CustomerType.INDIVIDUAL,
                            "Booking Test Customer",
                            email,
                            "0701234567",
                            null
                    )
            );

            customerId = customer.getCustomerId();

            // Get the existing role
            Role role = roleDAO.findByName(
                    RoleType.INDIVIDUAL_USER
            ).orElseThrow();

            // Create a temporary user account
            UserAccount user = userAccountDAO.save(
                    new UserAccount(
                            customer,
                            role,
                            "Booking Test User",
                            email,
                            "dummyHash"
                    )
            );

            userId = user.getUserId();

            // Create a temporary classroom
            Classroom classroom = classroomDAO.save(
                    new Classroom(
                            "Booking Test Room-" + uniqueId,
                            30,
                            true
                    )
            );

            classroomId = classroom.getClassroomId();

            // Test 1: Save booking
            System.out.println("=== Save Booking Test ===");

            Booking booking = new Booking(
                    customer,
                    user,
                    classroom,
                    date,
                    LocalTime.of(9, 0),
                    LocalTime.of(12, 0),
                    "Training session"
            );

            Booking savedBooking = bookingDAO.save(booking);

            int bookingId = savedBooking.getBookingId();

            System.out.println("Booking ID: " + bookingId);
            System.out.println("Booking date: " + date);

            // Test 2: Find by ID
            System.out.println("\n=== Find By ID Test ===");

            bookingDAO.findById(bookingId).ifPresentOrElse(
                    result -> System.out.println(result.getComments()),
                    () -> System.out.println("Booking not found")
            );

            // Test 3: Find all bookings
            System.out.println("\n=== Find All Bookings Test ===");

            System.out.println("Total bookings: "
                    + bookingDAO.findAll().size());

            // Test 4: Find bookings by classroom
            System.out.println("\n=== Find By Classroom Test ===");

            System.out.println("Classroom bookings: "
                    + bookingDAO.findByClassroomId(classroomId).size());

            // Test 5: Find bookings by customer
            System.out.println("\n=== Find By Customer Test ===");

            System.out.println("Customer bookings: "
                    + bookingDAO.findByCustomerId(customerId).size());

            // Test 6: Find upcoming bookings
            System.out.println("\n=== Upcoming Bookings Test ===");

            boolean upcoming = bookingDAO.findUpcomingBookings()
                    .stream()
                    .anyMatch(item ->
                            item.getBookingId() == bookingId);

            System.out.println("Test booking found: " + upcoming);

            // Test 7: Update booking comments
            System.out.println("\n=== Update Comments Test ===");

            System.out.println("Updated: "
                    + bookingDAO.updateComments(
                    bookingId,
                    "Projector required"
            ));

            bookingDAO.findById(bookingId).ifPresent(
                    result -> System.out.println(result.getComments())
            );

            // Test 8: Check overlapping time
            System.out.println("\n=== Overlapping Booking Test ===");

            boolean overlapping = bookingDAO.hasOverlappingBooking(
                    classroomId,
                    date,
                    LocalTime.of(10, 0),
                    LocalTime.of(11, 0)
            );

            System.out.println("Overlapping booking: " + overlapping);

            // Test 9: Prevent double booking
            System.out.println("\n=== Double Booking Prevention Test ===");

            Booking duplicateBooking = new Booking(
                    customer,
                    user,
                    classroom,
                    date,
                    LocalTime.of(10, 0),
                    LocalTime.of(11, 0),
                    "Overlapping session"
            );

            try {

                bookingDAO.save(duplicateBooking);

                System.out.println("FAIL: Double booking allowed");

            } catch (IllegalStateException e) {

                System.out.println("PASS: Double booking prevented");
                System.out.println(e.getMessage());
            }

            // Test 10: Check classroom availability
            System.out.println("\n=== Booked Classroom Availability Test ===");

            int testRoomId = classroomId;

            boolean available = classroomDAO.findAvailableRooms(
                            date,
                            LocalTime.of(10, 0),
                            LocalTime.of(11, 0),
                            30,
                            java.util.List.of(),
                            true
                    )
                    .stream()
                    .anyMatch(room ->
                            room.getClassroomId() == testRoomId);

            System.out.println("Booked classroom available: "
                    + available);

            // Test 11: Allow non-overlapping booking
            System.out.println("\n=== Non-Overlapping Booking Test ===");

            Booking secondBooking = new Booking(
                    customer,
                    user,
                    classroom,
                    date,
                    LocalTime.of(12, 0),
                    LocalTime.of(14, 0),
                    "Afternoon session"
            );

            Booking savedSecondBooking =
                    bookingDAO.save(secondBooking);

            System.out.println("Second booking ID: "
                    + savedSecondBooking.getBookingId());

        } catch (Exception e) {

            System.out.println("Test failed: " + e.getMessage());
            e.printStackTrace();

        } finally {

            // Remove temporary test records
            System.out.println("\n=== Test Data Cleanup ===");

            try {

                if (classroomId > 0) {

                    deleteTestBookings(classroomId);

                    System.out.println("Classroom deleted: "
                            + classroomDAO.delete(classroomId));
                }

                if (userId > 0) {

                    System.out.println("User deleted: "
                            + userAccountDAO.delete(userId));
                }

                if (customerId > 0) {

                    System.out.println("Customer deleted: "
                            + customerDAO.delete(customerId));
                }

            } catch (Exception e) {

                System.out.println("Cleanup failed: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    // Delete bookings belonging to the temporary classroom
    private static void deleteTestBookings(int classroomId)
            throws SQLException {

        String sql = "DELETE FROM booking WHERE classroom_id = ?";

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, classroomId);

            System.out.println("Test bookings deleted: "
                    + statement.executeUpdate());
        }
    }
}