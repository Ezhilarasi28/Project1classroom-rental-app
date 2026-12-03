package lexicon.se.manualtest;

import lexicon.se.config.DatabaseConnection;
import lexicon.se.dao.CustomerDAO;
import lexicon.se.dao.UserAccountDAO;
import lexicon.se.dao.impl.CustomerDAOImpl;
import lexicon.se.dao.impl.UserAccountDAOImpl;
import lexicon.se.enums.CustomerType;
import lexicon.se.model.Booking;
import lexicon.se.model.Classroom;
import lexicon.se.model.Customer;
import lexicon.se.model.UserAccount;
import lexicon.se.service.AuthService;
import lexicon.se.service.BookingService;
import lexicon.se.service.ClassroomService;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class BookingServiceManualTest {

    public static void main(String[] args) {

        // Create service objects
        BookingService bookingService =
                new BookingService();

        AuthService authService =
                new AuthService();

        ClassroomService classroomService =
                new ClassroomService();

        // DAO objects for cleanup
        CustomerDAO customerDAO =
                new CustomerDAOImpl();

        UserAccountDAO userAccountDAO =
                new UserAccountDAOImpl();

        // Store temporary records for cleanup
        List<Integer> bookingIds = new ArrayList<>();
        List<Integer> customerIds = new ArrayList<>();
        List<Integer> userIds = new ArrayList<>();
        List<Integer> classroomIds = new ArrayList<>();

        // Generate unique test information
        String uniqueId = UUID.randomUUID().toString();

        LocalDate bookingDate =
                LocalDate.now().plusDays(1);

        LocalTime startTime = LocalTime.of(9, 0);
        LocalTime endTime = LocalTime.of(11, 0);

        try {

            // Create first temporary customer
            Customer customer = new Customer(
                    CustomerType.INDIVIDUAL,
                    "Test Booking Customer",
                    "booking-" + uniqueId + "@example.com",
                    "0701234567",
                    null
            );

            UserAccount user =
                    authService.register(customer, "Test123");

            Customer savedCustomer = user.getCustomer();

            customerIds.add(savedCustomer.getCustomerId());
            userIds.add(user.getUserId());


            // Create second temporary customer
            Customer secondCustomer = new Customer(
                    CustomerType.INDIVIDUAL,
                    "Second Test Customer",
                    "second-" + uniqueId + "@example.com",
                    "0707654321",
                    null
            );

            UserAccount secondUser =
                    authService.register(
                            secondCustomer, "Test123"
                    );

            customerIds.add(
                    secondUser.getCustomer().getCustomerId()
            );

            userIds.add(secondUser.getUserId());


            // Create first temporary classroom
            Classroom room1 =
                    classroomService.addClassroom(
                            new Classroom(
                                    "Booking Room A-" + uniqueId,
                                    30,
                                    true
                            )
                    );

            classroomIds.add(room1.getClassroomId());


            // Create second temporary classroom
            Classroom room2 =
                    classroomService.addClassroom(
                            new Classroom(
                                    "Booking Room B-" + uniqueId,
                                    25,
                                    false
                            )
                    );

            classroomIds.add(room2.getClassroomId());


            // TC01: Create valid booking
            System.out.println(
                    "\n=== TC01: Create Valid Booking ==="
            );

            Booking booking = new Booking(
                    savedCustomer,
                    user,
                    room1,
                    bookingDate,
                    startTime,
                    endTime,
                    "Projector required"
            );

            Booking savedBooking =
                    bookingService.createBooking(booking);

            bookingIds.add(savedBooking.getBookingId());

            System.out.println("Booking created: "
                    + (savedBooking.getBookingId() > 0));

            System.out.println("Booking ID: "
                    + savedBooking.getBookingId());

            System.out.println("Comments: "
                    + savedBooking.getComments());


            // TC02: Create booking without comments
            System.out.println(
                    "\n=== TC02: Booking Without Comments ==="
            );

            Booking noComments = bookingService.createBooking(
                    new Booking(
                            savedCustomer, user, room1,
                            bookingDate,
                            LocalTime.of(14, 0),
                            LocalTime.of(15, 0),
                            null
                    )
            );

            bookingIds.add(noComments.getBookingId());

            System.out.println("Booking created: "
                    + (noComments.getBookingId() > 0));

            System.out.println("Comments optional: "
                    + (bookingService
                    .findById(noComments.getBookingId())
                    .orElseThrow().getComments() == null));


            // TC03: Same date and time
            testValidation("TC03: Same Date And Time", () -> {

                createTestBooking(
                        bookingService, bookingIds,
                        new Booking(
                                savedCustomer, user, room1,
                                bookingDate,
                                startTime, endTime, null
                        )
                );

            }, "Classroom is already booked for this time.");


            // TC04: Partially overlapping booking
            testValidation("TC04: Partial Overlap", () -> {

                createTestBooking(
                        bookingService, bookingIds,
                        new Booking(
                                savedCustomer, user, room1,
                                bookingDate,
                                LocalTime.of(10, 0),
                                LocalTime.of(12, 0),
                                null
                        )
                );

            }, "Classroom is already booked for this time.");


            // TC05: Booking inside existing booking
            testValidation("TC05: Inside Booking", () -> {

                createTestBooking(
                        bookingService, bookingIds,
                        new Booking(
                                savedCustomer, user, room1,
                                bookingDate,
                                LocalTime.of(9, 30),
                                LocalTime.of(10, 30),
                                null
                        )
                );

            }, "Classroom is already booked for this time.");


            // TC06: Booking covering existing booking
            testValidation("TC06: Covering Booking", () -> {

                createTestBooking(
                        bookingService, bookingIds,
                        new Booking(
                                savedCustomer, user, room1,
                                bookingDate,
                                LocalTime.of(8, 0),
                                LocalTime.of(12, 0),
                                null
                        )
                );

            }, "Classroom is already booked for this time.");


            // TC07: Booking immediately before
            System.out.println(
                    "\n=== TC07: Booking Before ==="
            );

            Booking before = createTestBooking(
                    bookingService, bookingIds,
                    new Booking(
                            savedCustomer, user, room1,
                            bookingDate,
                            LocalTime.of(8, 0),
                            LocalTime.of(9, 0),
                            null
                    )
            );

            System.out.println("Booking allowed: "
                    + (before.getBookingId() > 0));


            // TC08: Booking immediately after
            System.out.println(
                    "\n=== TC08: Booking After ==="
            );

            Booking after = createTestBooking(
                    bookingService, bookingIds,
                    new Booking(
                            savedCustomer, user, room1,
                            bookingDate,
                            LocalTime.of(11, 0),
                            LocalTime.of(13, 0),
                            null
                    )
            );

            System.out.println("Booking allowed: "
                    + (after.getBookingId() > 0));


            // TC09: Same time, different classroom
            System.out.println(
                    "\n=== TC09: Different Classroom ==="
            );

            Booking differentRoom = createTestBooking(
                    bookingService, bookingIds,
                    new Booking(
                            savedCustomer, user, room2,
                            bookingDate,
                            startTime, endTime, null
                    )
            );

            System.out.println("Booking allowed: "
                    + (differentRoom.getBookingId() > 0));


            // TC10: Same time, different date
            System.out.println(
                    "\n=== TC10: Different Date ==="
            );

            Booking differentDate = createTestBooking(
                    bookingService, bookingIds,
                    new Booking(
                            savedCustomer, user, room1,
                            bookingDate.plusDays(1),
                            startTime, endTime, null
                    )
            );

            System.out.println("Booking allowed: "
                    + (differentDate.getBookingId() > 0));


            // TC11: Past booking date
            testValidation("TC11: Past Date", () -> {

                createTestBooking(
                        bookingService, bookingIds,
                        new Booking(
                                savedCustomer, user, room1,
                                LocalDate.now().minusDays(1),
                                startTime, endTime, null
                        )
                );

            }, "Booking date cannot be in the past.");


            // TC12: End time before start time
            testValidation("TC12: Invalid Time", () -> {

                createTestBooking(
                        bookingService, bookingIds,
                        new Booking(
                                savedCustomer, user, room1,
                                bookingDate,
                                LocalTime.of(12, 0),
                                LocalTime.of(10, 0),
                                null
                        )
                );

            }, "End time must be after start time.");


            // TC13: Same start and end time
            testValidation("TC13: Same Start And End Time", () -> {

                createTestBooking(
                        bookingService, bookingIds,
                        new Booking(
                                savedCustomer, user, room1,
                                bookingDate,
                                startTime, startTime, null
                        )
                );

            }, "End time must be after start time.");


            // TC14: Missing customer
            testValidation("TC14: Missing Customer", () -> {

                createTestBooking(
                        bookingService, bookingIds,
                        new Booking(
                                null, user, room1,
                                bookingDate,
                                startTime, endTime, null
                        )
                );

            }, "Customer is required.");


            // TC15: Missing classroom
            testValidation("TC15: Missing Classroom", () -> {

                createTestBooking(
                        bookingService, bookingIds,
                        new Booking(
                                savedCustomer, user, null,
                                bookingDate,
                                startTime, endTime, null
                        )
                );

            }, "Classroom is required.");


            // TC16: Missing user account
            testValidation("TC16: Missing User Account", () -> {

                createTestBooking(
                        bookingService, bookingIds,
                        new Booking(
                                savedCustomer, null, room1,
                                bookingDate,
                                startTime, endTime, null
                        )
                );

            }, "User account is required.");


            // TC17: User belongs to another customer
            testValidation("TC17: Wrong User Account", () -> {

                createTestBooking(
                        bookingService, bookingIds,
                        new Booking(
                                savedCustomer, secondUser, room1,
                                bookingDate,
                                startTime, endTime, null
                        )
                );

            }, "User account does not belong to this customer.");


            // TC18: Find booking by ID
            System.out.println(
                    "\n=== TC18: Find Booking By ID ==="
            );

            System.out.println("Booking found: "
                    + bookingService.findById(
                    savedBooking.getBookingId()
            ).isPresent());


            // TC19: Find all bookings
            System.out.println(
                    "\n=== TC19: Find All Bookings ==="
            );

            List<Booking> allBookings =
                    bookingService.findAllBookings();

            System.out.println("Total bookings: "
                    + allBookings.size());

            boolean bookingFound = allBookings.stream()
                    .anyMatch(item ->
                            item.getBookingId()
                                    == savedBooking.getBookingId());

            System.out.println("Test booking found: "
                    + bookingFound);


            // TC20: Find bookings by classroom
            System.out.println(
                    "\n=== TC20: Find Bookings By Classroom ==="
            );

            List<Booking> roomBookings =
                    bookingService.findByClassroomId(
                            room1.getClassroomId()
                    );

            boolean correctRoomBookings =
                    roomBookings.size() == 5
                            && roomBookings.stream()
                            .allMatch(item ->
                                    item.getClassroom()
                                            .getClassroomId()
                                            == room1.getClassroomId());

            System.out.println("Room bookings: "
                    + roomBookings.size());

            System.out.println("Correct classroom bookings: "
                    + correctRoomBookings);


            // TC21: Find bookings by customer
            System.out.println(
                    "\n=== TC21: Find Bookings By Customer ==="
            );

            List<Booking> customerBookings =
                    bookingService.findByCustomerId(
                            savedCustomer.getCustomerId()
                    );

            boolean correctCustomerBookings =
                    customerBookings.size() == 6
                            && customerBookings.stream()
                            .allMatch(item ->
                                    item.getCustomer()
                                            .getCustomerId()
                                            == savedCustomer.getCustomerId());

            System.out.println("Customer bookings: "
                    + customerBookings.size());

            System.out.println("Correct customer bookings: "
                    + correctCustomerBookings);


            // TC22: Find upcoming bookings
            System.out.println(
                    "\n=== TC22: Find Upcoming Bookings ==="
            );

            List<Booking> upcomingBookings =
                    bookingService.findUpcomingBookings();

            boolean upcomingFound = bookingIds.stream()
                    .allMatch(id ->
                            upcomingBookings.stream()
                                    .anyMatch(item ->
                                            item.getBookingId() == id));

            System.out.println("Upcoming bookings: "
                    + upcomingBookings.size());

            System.out.println("Test bookings found: "
                    + upcomingFound);


            // TC23: Update booking comments
            System.out.println(
                    "\n=== TC23: Update Booking Comments ==="
            );

            String newComments =
                    "Projector and whiteboard required";

            boolean updated = bookingService.updateComments(
                    savedBooking.getBookingId(),
                    newComments
            );

            System.out.println("Comments updated: "
                    + updated);

            Booking updatedBooking =
                    bookingService.findById(
                            savedBooking.getBookingId()
                    ).orElseThrow();

            System.out.println("New comments: "
                    + updatedBooking.getComments());

            System.out.println("Comments correct: "
                    + newComments.equals(
                    updatedBooking.getComments()
            ));


        } catch (Exception e) {

            System.out.println("Test failed: "
                    + e.getMessage());

            e.printStackTrace();

        } finally {

            System.out.println(
                    "\n=== Database Cleanup ==="
            );

            // Delete temporary bookings first
            for (int bookingId : bookingIds) {

                try {

                    System.out.println(
                            "Booking " + bookingId + " deleted: "
                                    + deleteTestBooking(bookingId)
                    );

                } catch (Exception e) {

                    System.out.println(
                            "Booking cleanup failed: "
                                    + e.getMessage()
                    );
                }
            }

            // Delete temporary user accounts
            for (int userId : userIds) {

                try {

                    System.out.println(
                            "User " + userId + " deleted: "
                                    + userAccountDAO.delete(userId)
                    );

                } catch (Exception e) {

                    System.out.println(
                            "User cleanup failed: "
                                    + e.getMessage()
                    );
                }
            }

            // Delete temporary customers
            for (int customerId : customerIds) {

                try {

                    System.out.println(
                            "Customer " + customerId + " deleted: "
                                    + customerDAO.delete(customerId)
                    );

                } catch (Exception e) {

                    System.out.println(
                            "Customer cleanup failed: "
                                    + e.getMessage()
                    );
                }
            }

            // Delete temporary classrooms
            for (int classroomId : classroomIds) {

                try {

                    System.out.println(
                            "Classroom " + classroomId + " deleted: "
                                    + classroomService.deleteClassroom(
                                    classroomId)
                    );

                } catch (Exception e) {

                    System.out.println(
                            "Classroom cleanup failed: "
                                    + e.getMessage()
                    );
                }
            }
        }
    }


    /*
      Creates a booking and stores its ID for cleanup.
     */
    private static Booking createTestBooking(
            BookingService bookingService,
            List<Integer> bookingIds,
            Booking booking) {

        Booking savedBooking =
                bookingService.createBooking(booking);

        bookingIds.add(savedBooking.getBookingId());

        return savedBooking;
    }


    /*
      Reusable method for testing validation rules.
     */
    private static void testValidation(
            String testName,
            Runnable test,
            String expectedMessage) {

        System.out.println("\n=== " + testName + " ===");

        try {

            test.run();

            System.out.println(
                    "FAIL: Invalid booking accepted"
            );

        } catch (IllegalArgumentException e) {

            if (expectedMessage.equals(e.getMessage())) {

                System.out.println("PASS: "
                        + e.getMessage());

            } else {

                System.out.println("FAIL: "
                        + e.getMessage());
            }
        }
    }


    /*
      Deletes only a temporary booking using its ID.
     This method is used only for manual testing.
     */
    private static boolean deleteTestBooking(int bookingId)
            throws SQLException {

        String sql =
                "DELETE FROM booking WHERE booking_id = ?";

        try (Connection connection =
                     DatabaseConnection.getConnection();

             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setInt(1, bookingId);

            return statement.executeUpdate() > 0;
        }
    }
}