package lexicon.se.dao;

import lexicon.se.model.Booking;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface BookingDAO {

    // Create a new booking
    Booking save(Booking booking);

    // Find a booking by ID
    Optional<Booking> findById(int bookingId);

    // Retrieve all bookings
    List<Booking> findAll();

    // Find bookings for a specific classroom
    List<Booking> findByClassroomId(int classroomId);

    // Find bookings for a specific customer
    List<Booking> findByCustomerId(int customerId);

    // Find all upcoming bookings
    List<Booking> findUpcomingBookings();

    // Check whether a classroom is already booked
    boolean hasOverlappingBooking(
            int classroomId,
            LocalDate bookingDate,
            LocalTime startTime,
            LocalTime endTime
    );

    // Update optional booking comments
    boolean updateComments(int bookingId, String comments);
}