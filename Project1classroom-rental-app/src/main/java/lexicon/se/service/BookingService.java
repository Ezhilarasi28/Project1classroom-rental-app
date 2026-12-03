package lexicon.se.service;

import lexicon.se.dao.BookingDAO;
import lexicon.se.dao.CustomerDAO;
import lexicon.se.dao.ClassroomDAO;
import lexicon.se.dao.UserAccountDAO;

import lexicon.se.dao.impl.BookingDAOImpl;
import lexicon.se.dao.impl.CustomerDAOImpl;
import lexicon.se.dao.impl.ClassroomDAOImpl;
import lexicon.se.dao.impl.UserAccountDAOImpl;

import lexicon.se.model.Booking;
import lexicon.se.model.UserAccount;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;


public class BookingService {

    // DAO references for database operations
    private final BookingDAO bookingDAO;
    private final CustomerDAO customerDAO;
    private final ClassroomDAO classroomDAO;
    private final UserAccountDAO userAccountDAO;

    // Initialise DAO objects
    public BookingService() {

        this.bookingDAO = new BookingDAOImpl();
        this.customerDAO = new CustomerDAOImpl();
        this.classroomDAO = new ClassroomDAOImpl();
        this.userAccountDAO = new UserAccountDAOImpl();
    }

    /*
      Creates a new booking after validation.
     */
    public Booking createBooking(Booking booking) {

        // Validate booking details
        validateBooking(booking);

        // Get the selected classroom ID
        int classroomId =
                booking.getClassroom().getClassroomId();

        // Check for overlapping bookings
        boolean alreadyBooked =
                bookingDAO.hasOverlappingBooking(
                        classroomId,
                        booking.getBookingDate(),
                        booking.getStartTime(),
                        booking.getEndTime()
                );

        // Prevent double booking
        if (alreadyBooked) {

            throw new IllegalArgumentException(
                    "Classroom is already booked for this time."
            );
        }

        // Save the booking in the database
        return bookingDAO.save(booking);
    }

    /*
      Finds a booking using its ID.
     */
    public Optional<Booking> findById(int bookingId) {

        return bookingDAO.findById(bookingId);
    }

    /*
      Retrieves all bookings from the database.
     */
    public List<Booking> findAllBookings() {

        return bookingDAO.findAll();
    }

    /*
      Retrieves bookings for a specific classroom.
     */
    public List<Booking> findByClassroomId(int classroomId) {

        // Check whether the classroom exists
        if (classroomDAO.findById(classroomId).isEmpty()) {

            throw new IllegalArgumentException(
                    "Classroom not found."
            );
        }

        return bookingDAO.findByClassroomId(classroomId);
    }

    /*
      Retrieves bookings for a specific customer.
     */
    public List<Booking> findByCustomerId(int customerId) {

        // Check whether the customer exists
        if (customerDAO.findById(customerId).isEmpty()) {

            throw new IllegalArgumentException(
                    "Customer not found."
            );
        }

        return bookingDAO.findByCustomerId(customerId);
    }

    /*
      Retrieves all upcoming bookings.
     */
    public List<Booking> findUpcomingBookings() {

        return bookingDAO.findUpcomingBookings();
    }

    /*
      Updates optional booking comments.
     */
    public boolean updateComments(
            int bookingId, String comments) {

        // Check whether the booking exists
        if (bookingDAO.findById(bookingId).isEmpty()) {

            throw new IllegalArgumentException(
                    "Booking not found."
            );
        }

        // Update the booking comments
        return bookingDAO.updateComments(
                bookingId, comments
        );
    }

    /*
      Validates booking details before saving.
     */
    private void validateBooking(Booking booking) {

        // Check whether the booking object is null
        if (booking == null) {

            throw new IllegalArgumentException(
                    "Booking cannot be null."
            );
        }

        // Validate customer
        if (booking.getCustomer() == null) {

            throw new IllegalArgumentException(
                    "Customer is required."
            );
        }

        // Validate user account
        if (booking.getUserAccount() == null) {

            throw new IllegalArgumentException(
                    "User account is required."
            );
        }

        // Validate classroom
        if (booking.getClassroom() == null) {

            throw new IllegalArgumentException(
                    "Classroom is required."
            );
        }

        // Validate booking date
        if (booking.getBookingDate() == null) {

            throw new IllegalArgumentException(
                    "Booking date is required."
            );
        }

        // Prevent bookings in the past
        if (booking.getBookingDate()
                .isBefore(LocalDate.now())) {

            throw new IllegalArgumentException(
                    "Booking date cannot be in the past."
            );
        }

        // Validate start and end times
        if (booking.getStartTime() == null ||
                booking.getEndTime() == null) {

            throw new IllegalArgumentException(
                    "Start time and end time are required."
            );
        }

        // End time must be after start time
        if (!booking.getEndTime()
                .isAfter(booking.getStartTime())) {

            throw new IllegalArgumentException(
                    "End time must be after start time."
            );
        }

        // Prevent booking a past time on today's date
        if (booking.getBookingDate().equals(LocalDate.now())
                && booking.getStartTime()
                .isBefore(LocalTime.now())) {

            throw new IllegalArgumentException(
                    "Start time cannot be in the past."
            );
        }

        // Get customer ID
        int customerId =
                booking.getCustomer().getCustomerId();

        // Get user account ID
        int userId =
                booking.getUserAccount().getUserId();

        // Get classroom ID
        int classroomId =
                booking.getClassroom().getClassroomId();

        // Check whether the customer exists
        if (customerDAO.findById(customerId).isEmpty()) {

            throw new IllegalArgumentException(
                    "Customer not found."
            );
        }

        // Retrieve the user account from the database
        UserAccount existingUser =
                userAccountDAO.findById(userId)
                        .orElseThrow(() ->
                                new IllegalArgumentException(
                                        "User account not found."
                                ));

        // Check whether the user belongs to the customer
        if (existingUser.getCustomer() == null ||
                existingUser.getCustomer().getCustomerId()
                        != customerId) {

            throw new IllegalArgumentException(
                    "User account does not belong to this customer."
            );
        }

        // Check whether the classroom exists
        if (classroomDAO.findById(classroomId).isEmpty()) {

            throw new IllegalArgumentException(
                    "Classroom not found."
            );
        }

        // Comments are optional.
        // Null or empty comments are allowed.
    }
}