
package lexicon.se.junit;

import lexicon.se.enums.CustomerType;
import lexicon.se.model.Customer;
import lexicon.se.model.Classroom;
import lexicon.se.model.Booking;
import lexicon.se.model.UserAccount;

import lexicon.se.service.CustomerService;
import lexicon.se.service.ClassroomService;
import lexicon.se.service.BookingService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ClassroomRentalAppTest {

    private CustomerService customerService;
    private ClassroomService classroomService;
    private BookingService bookingService;
    private Booking booking;

    // Prepare fresh objects before every test
    @BeforeEach
    void setUp() {

        customerService = new CustomerService();
        classroomService = new ClassroomService();
        bookingService = new BookingService();

        booking = new Booking(
                new Customer(),
                new UserAccount(),
                new Classroom(),
                LocalDate.now().plusDays(1),
                LocalTime.of(9, 0),
                LocalTime.of(12, 0),
                "JUnit test"
        );
    }

    // ========================================
    // CUSTOMER SERVICE TESTS
    // ========================================

    // TC01 - Reject null customer
    @Test
    void shouldRejectNullCustomer() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> customerService.registerCustomer(null)
        );

        assertEquals(
                "Customer cannot be null.",
                exception.getMessage()
        );
    }

    // TC02 - Reject empty customer name
    @Test
    void shouldRejectEmptyCustomerName() {

        Customer customer = new Customer(
                CustomerType.INDIVIDUAL,
                "",
                "john@example.com",
                "0701234567",
                null
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> customerService.registerCustomer(customer)
        );

        assertEquals(
                "Customer name is required.",
                exception.getMessage()
        );
    }

    // TC03 - Reject invalid email
    @Test
    void shouldRejectInvalidEmail() {

        Customer customer = new Customer(
                CustomerType.INDIVIDUAL,
                "John Smith",
                "invalid-email",
                "0701234567",
                null
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> customerService.registerCustomer(customer)
        );

        assertEquals(
                "Invalid email address.",
                exception.getMessage()
        );
    }

    // TC04 - Reject empty phone number
    @Test
    void shouldRejectEmptyPhoneNumber() {

        Customer customer = new Customer(
                CustomerType.INDIVIDUAL,
                "John Smith",
                "john@example.com",
                "",
                null
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> customerService.registerCustomer(customer)
        );

        assertEquals(
                "Phone number is required.",
                exception.getMessage()
        );
    }

    // TC05 - Reject missing organisation name
    @Test
    void shouldRejectMissingOrganisationName() {

        Customer customer = new Customer(
                CustomerType.CORPORATE,
                "David Wilson",
                "david@example.com",
                "0701234567",
                ""
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> customerService.registerCustomer(customer)
        );

        assertEquals(
                "Organisation name is required.",
                exception.getMessage()
        );
    }

    // ========================================
    // CLASSROOM SERVICE TESTS
    // ========================================

    // TC06 - Reject null classroom
    @Test
    void shouldRejectNullClassroom() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> classroomService.addClassroom(null)
        );

        assertEquals(
                "Classroom cannot be null.",
                exception.getMessage()
        );
    }

    // TC07 - Reject empty classroom name
    @Test
    void shouldRejectEmptyClassroomName() {

        Classroom classroom = new Classroom(
                "", 30, true
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> classroomService.addClassroom(classroom)
        );

        assertEquals(
                "Classroom name is required.",
                exception.getMessage()
        );
    }

    // TC08 - Reject zero capacity
    @Test
    void shouldRejectZeroCapacity() {

        Classroom classroom = new Classroom(
                "Test Room", 0, true
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> classroomService.addClassroom(classroom)
        );

        assertEquals(
                "Capacity must be greater than zero.",
                exception.getMessage()
        );
    }

    // TC09 - Reject negative capacity
    @Test
    void shouldRejectNegativeCapacity() {

        Classroom classroom = new Classroom(
                "Test Room", -10, true
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> classroomService.addClassroom(classroom)
        );

        assertEquals(
                "Capacity must be greater than zero.",
                exception.getMessage()
        );
    }

    // TC10 - Reject past search date
    @Test
    void shouldRejectPastSearchDate() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> classroomService.findAvailableRooms(
                        LocalDate.now().minusDays(1),
                        LocalTime.of(9, 0),
                        LocalTime.of(12, 0),
                        30,
                        List.of(),
                        true
                )
        );

        assertEquals(
                "Booking date cannot be in the past.",
                exception.getMessage()
        );
    }

    // TC11 - Reject invalid search time
    @Test
    void shouldRejectInvalidSearchTime() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> classroomService.findAvailableRooms(
                        LocalDate.now().plusDays(1),
                        LocalTime.of(12, 0),
                        LocalTime.of(9, 0),
                        30,
                        List.of(),
                        true
                )
        );

        assertEquals(
                "End time must be after start time.",
                exception.getMessage()
        );
    }

    // ========================================
    // BOOKING SERVICE TESTS
    // ========================================

    // TC12 - Reject null booking
    @Test
    void shouldRejectNullBooking() {

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.createBooking(null)
        );

        assertEquals(
                "Booking cannot be null.",
                exception.getMessage()
        );
    }

    // TC13 - Reject missing customer
    @Test
    void shouldRejectMissingCustomer() {

        booking.setCustomer(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.createBooking(booking)
        );

        assertEquals(
                "Customer is required.",
                exception.getMessage()
        );
    }

    // TC14 - Reject missing user account
    @Test
    void shouldRejectMissingUserAccount() {

        booking.setUserAccount(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.createBooking(booking)
        );

        assertEquals(
                "User account is required.",
                exception.getMessage()
        );
    }

    // TC15 - Reject missing classroom
    @Test
    void shouldRejectMissingClassroom() {

        booking.setClassroom(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.createBooking(booking)
        );

        assertEquals(
                "Classroom is required.",
                exception.getMessage()
        );
    }

    // TC16 - Reject past booking date
    @Test
    void shouldRejectPastBookingDate() {

        booking.setBookingDate(
                LocalDate.now().minusDays(1)
        );

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.createBooking(booking)
        );

        assertEquals(
                "Booking date cannot be in the past.",
                exception.getMessage()
        );
    }

    // TC17 - Reject missing booking date
    @Test
    void shouldRejectMissingBookingDate() {

        booking.setBookingDate(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.createBooking(booking)
        );

        assertEquals(
                "Booking date is required.",
                exception.getMessage()
        );
    }

    // TC18 - Reject end time before start time
    @Test
    void shouldRejectInvalidTimeRange() {

        booking.setStartTime(LocalTime.of(12, 0));
        booking.setEndTime(LocalTime.of(9, 0));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.createBooking(booking)
        );

        assertEquals(
                "End time must be after start time.",
                exception.getMessage()
        );
    }

    // TC19 - Reject same start and end time
    @Test
    void shouldRejectSameStartAndEndTime() {

        booking.setStartTime(LocalTime.of(9, 0));
        booking.setEndTime(LocalTime.of(9, 0));

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.createBooking(booking)
        );

        assertEquals(
                "End time must be after start time.",
                exception.getMessage()
        );
    }

    // TC20 - Reject missing start time
    @Test
    void shouldRejectMissingStartTime() {

        booking.setStartTime(null);

        IllegalArgumentException exception = assertThrows(
                IllegalArgumentException.class,
                () -> bookingService.createBooking(booking)
        );

        assertEquals(
                "Start time and end time are required.",
                exception.getMessage()
        );
    }
}

