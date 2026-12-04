package lexicon.se.application;
import lexicon.se.model.Classroom;
import lexicon.se.model.Equipment;
import lexicon.se.model.Booking;
import lexicon.se.service.ClassroomService;
import lexicon.se.service.EquipmentService;
import lexicon.se.service.BookingService;

import java.util.List;
import java.util.ArrayList;
import java.time.LocalDate;
import java.time.LocalTime;

import lexicon.se.model.UserAccount;

// Handles customer menu operations
public class CustomerMenu {

    private final InputHelper input;
    private final ClassroomService classroomService;
    private final EquipmentService equipmentService;
    private final BookingService bookingService;

    // Constructor
    public CustomerMenu(InputHelper input) {
        this.input = input;
        this.classroomService = new ClassroomService();
        this.equipmentService = new EquipmentService();
        this.bookingService = new BookingService();
    }

    // Starts the customer menu
    public void start(UserAccount user) {

        boolean running = true;

        System.out.println("\nWelcome, " + user.getFullName());

        while (running) {

            displayMenu();

            int choice = input.readInt("Enter your choice: ");

            switch (choice) {

                case 1 -> viewClassrooms();
                case 2 -> searchAvailableRooms();

                case 3 -> createBooking(user);
                case 4 -> viewMyBookings(user);

                case 5 -> {
                    running = false;
                    System.out.println("Logout successful!");
                }

                default -> System.out.println(
                        "Invalid choice. Please select 1 to 5.");
            }
        }
    }
    private void createBooking(UserAccount user) {

        System.out.println("\n========== CREATE BOOKING ==========");

        try {
            // Read customer requirements
            LocalDate date = input.readDate(
                    "Enter booking date (YYYY-MM-DD): ");

            LocalTime startTime = input.readTime(
                    "Enter start time (HH:mm): ");

            LocalTime endTime = input.readTime(
                    "Enter end time (HH:mm): ");

            int capacity = input.readInt(
                    "Enter required capacity: ");

            boolean accessible = input.readYesNo(
                    "Require accessibility (yes/no): ");

            List<Integer> equipmentIds = selectEquipment();

            // Search available classrooms
            List<Classroom> classrooms =
                    classroomService.findAvailableRooms(
                            date, startTime, endTime,
                            capacity, equipmentIds, accessible);

            displayAvailableRooms(classrooms);

            // Stop if no classrooms are available
            if (classrooms.isEmpty()) {
                return;
            }

            // Select a classroom from the available list
            int classroomId = input.readInt(
                    "Enter classroom ID to book: ");

            Classroom selectedClassroom = classrooms.stream()
                    .filter(room -> room.getClassroomId() == classroomId)
                    .findFirst()
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Please select an available classroom ID."));

            // Read optional comments
            String comments = input.readString(
                    "Enter comments (or press Enter for none): ");

            // Display booking summary
            System.out.println("\n========== BOOKING SUMMARY ==========");
            System.out.println("Customer: " + user.getFullName());
            System.out.println("Classroom: " + selectedClassroom.getName());
            System.out.println("Date: " + date);
            System.out.println("Start time: " + startTime);
            System.out.println("End time: " + endTime);
            System.out.println("Comments: " +
                    (comments.isBlank() ? "None" : comments));

            // Confirm booking
            boolean confirmed = input.readYesNo(
                    "Confirm booking (yes/no): ");

            if (!confirmed) {
                System.out.println("Booking cancelled.");
                return;
            }

            // Check classroom availability again
            boolean stillAvailable = classroomService.findAvailableRooms(
                            date, startTime, endTime,
                            capacity, equipmentIds, accessible)
                    .stream()
                    .anyMatch(room -> room.getClassroomId() == classroomId);

            if (!stillAvailable) {
                System.out.println("Classroom is no longer available.");
                return;
            }

            // Create booking object
            Booking booking = new Booking(
                    user.getCustomer(),
                    user,
                    selectedClassroom,
                    date,
                    startTime,
                    endTime,
                    comments
            );

            // Save booking using the service layer
            Booking savedBooking = bookingService.createBooking(booking);

            System.out.println("\nBooking created successfully!");
            System.out.println("Booking ID: " +
                    savedBooking.getBookingId());

        } catch (RuntimeException e) {
            System.out.println("Booking failed: " + e.getMessage());
        }
    }
    private void viewMyBookings(UserAccount user) {

        System.out.println("\n========== MY BOOKINGS ==========");

        try {
            // Get the logged-in customer's ID
            int customerId = user.getCustomer().getCustomerId();

            // Load bookings for this customer
            List<Booking> bookings =
                    bookingService.findByCustomerId(customerId);

            if (bookings.isEmpty()) {
                System.out.println("No bookings found.");
                return;
            }

            // Display booking details
            for (Booking booking : bookings) {

                System.out.println("----------------------------------------");

                System.out.println("Booking ID: " +
                        booking.getBookingId());

                System.out.println("Classroom: " +
                        booking.getClassroom().getName());

                System.out.println("Booked by: " +
                        booking.getUserAccount().getFullName());

                System.out.println("Date: " +
                        booking.getBookingDate());

                System.out.println("Start time: " +
                        booking.getStartTime());

                System.out.println("End time: " +
                        booking.getEndTime());

                String comments = booking.getComments();

                System.out.println("Comments: " +
                        (comments == null || comments.isBlank()
                                ? "None" : comments));
            }

            System.out.println("----------------------------------------");
            System.out.println("Total bookings: " + bookings.size());

        } catch (RuntimeException e) {
            System.out.println("Failed to load bookings: " + e.getMessage());
        }
    }
    // Display all classrooms to the customer
    private void viewClassrooms() {

        try {
            List<Classroom> classrooms =
                    classroomService.findAllClassrooms();

            System.out.println("\n========== ALL CLASSROOMS ==========");

            if (classrooms.isEmpty()) {
                System.out.println("No classrooms found.");
                return;
            }

            for (Classroom classroom : classrooms) {

                System.out.println("----------------------------------------");

                System.out.println("Classroom ID: " +
                        classroom.getClassroomId());

                System.out.println("Classroom name: " +
                        classroom.getName());

                System.out.println("Capacity: " +
                        classroom.getCapacity());

                System.out.println("Accessible: " +
                        (classroom.isAccessible() ? "Yes" : "No"));

                // Get equipment names using Stream API
                List<String> equipmentNames = classroom.getEquipment()
                        .stream()
                        .map(Equipment::getName)
                        .toList();

                System.out.println("Equipment: " +
                        (equipmentNames.isEmpty()
                                ? "None"
                                : String.join(", ", equipmentNames)));
            }

            System.out.println("----------------------------------------");

            System.out.println("Total classrooms: " +
                    classrooms.size());

        } catch (RuntimeException e) {
            System.out.println("Failed to load classrooms: " +
                    e.getMessage());
        }
    }
    // Search for available classrooms
    private void searchAvailableRooms() {

        System.out.println("\n========== SEARCH AVAILABLE ROOMS ==========");

        try {
            LocalDate date =
                    input.readDate("Enter booking date (YYYY-MM-DD): ");

            LocalTime startTime =
                    input.readTime("Enter start time (HH:mm): ");

            LocalTime endTime =
                    input.readTime("Enter end time (HH:mm): ");

            int capacity =
                    input.readInt("Enter required capacity: ");

            boolean accessible =
                    input.readYesNo("Require accessibility (yes/no): ");

            List<Integer> equipmentIds = selectEquipment();

            // Search using the customer's requirements
            List<Classroom> classrooms =
                    classroomService.findAvailableRooms(
                            date,
                            startTime,
                            endTime,
                            capacity,
                            equipmentIds,
                            accessible
                    );

            displayAvailableRooms(classrooms);

        } catch (RuntimeException e) {
            System.out.println("Search failed: " + e.getMessage());
        }
    }
    // Allow the customer to select required equipment
    private List<Integer> selectEquipment() {

        List<Equipment> equipmentList =
                equipmentService.findAllEquipment();

        List<Integer> equipmentIds = new ArrayList<>();

        System.out.println("\nAvailable equipment:");

        for (Equipment equipment : equipmentList) {
            System.out.println(
                    equipment.getEquipmentId() + ". " +
                            equipment.getName());
        }

        String selection = input.readString(
                "Enter equipment IDs separated by commas " +
                        "(or press Enter for none): ");

        if (selection.isBlank()) {
            return equipmentIds;
        }

        for (String value : selection.split(",", -1)) {

            int equipmentId;

            try {
                equipmentId = Integer.parseInt(value.trim());
            } catch (NumberFormatException e) {
                throw new IllegalArgumentException(
                        "Invalid equipment ID.");
            }

            boolean exists = equipmentList.stream()
                    .anyMatch(equipment ->
                            equipment.getEquipmentId() == equipmentId);

            if (!exists) {
                throw new IllegalArgumentException(
                        "Equipment not found: " + equipmentId);
            }

            // Prevent duplicate equipment IDs
            if (!equipmentIds.contains(equipmentId)) {
                equipmentIds.add(equipmentId);
            }
        }

        return equipmentIds;
    }
    // Display classrooms that match the search requirements
    private void displayAvailableRooms(List<Classroom> classrooms) {

        System.out.println("\n========== AVAILABLE CLASSROOMS ==========");

        if (classrooms.isEmpty()) {
            System.out.println("No available classrooms found.");
            return;
        }

        for (Classroom classroom : classrooms) {

            System.out.println("----------------------------------------");

            System.out.println("Classroom ID: " +
                    classroom.getClassroomId());

            System.out.println("Classroom name: " +
                    classroom.getName());

            System.out.println("Capacity: " +
                    classroom.getCapacity());

            System.out.println("Accessible: " +
                    (classroom.isAccessible() ? "Yes" : "No"));

            List<String> equipmentNames = classroom.getEquipment()
                    .stream()
                    .map(Equipment::getName)
                    .toList();

            System.out.println("Equipment: " +
                    (equipmentNames.isEmpty()
                            ? "None"
                            : String.join(", ", equipmentNames)));
        }

        System.out.println("----------------------------------------");

        System.out.println("Total available classrooms: " +
                classrooms.size());
    }

    // Displays customer menu options
    private void displayMenu() {

        System.out.println("\n========================================");
        System.out.println("            CUSTOMER MENU");
        System.out.println("========================================");

        System.out.println("1. View classrooms");
        System.out.println("2. Search available rooms");
        System.out.println("3. Create booking");
        System.out.println("4. View my bookings");
        System.out.println("5. Logout");

        System.out.println("----------------------------------------");
    }
}