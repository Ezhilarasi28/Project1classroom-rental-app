package lexicon.se.application;
import lexicon.se.model.Classroom;
import lexicon.se.model.Equipment;
import lexicon.se.service.ClassroomService;
import java.util.List;
import lexicon.se.service.EquipmentService;
import java.util.Optional;
import lexicon.se.model.Customer;
import lexicon.se.model.Booking;
import lexicon.se.service.CustomerService;
import lexicon.se.service.BookingService;

import lexicon.se.model.UserAccount;

// Handles admin menu operations
public class AdminMenu {
    private final InputHelper input;
    private final ClassroomService classroomService;
    private final EquipmentService equipmentService;
    private final CustomerService customerService;
    private final BookingService bookingService;


    // Constructor
    public AdminMenu(InputHelper input) {
        this.classroomService = new ClassroomService();
        this.equipmentService = new EquipmentService();
        this.input = input;
        this.customerService = new CustomerService();
        this.bookingService = new BookingService();
    }

    // Starts the admin menu
    public void start(UserAccount user) {

        boolean running = true;

        System.out.println("\nWelcome, " + user.getFullName());

        while (running) {

            displayMenu();

            int choice = input.readInt("Enter your choice: ");

            switch (choice) {
                case 1 -> manageClassrooms();

                case 2 -> manageEquipment();

                case 3 -> viewCustomers();
                case 4 -> viewBookingsByRoom();
                case 5 -> viewBookingsByCustomer();
                case 6 -> viewUpcomingBookings();

                case 7 -> {
                    running = false;
                    System.out.println("Logout successful!");
                }

                default -> System.out.println(
                        "Invalid choice. Please select 1 to 7.");
            }
        }
    }
    // Displays the admin menu
    private void displayMenu() {

        System.out.println("\n========================================");
        System.out.println("              ADMIN MENU");
        System.out.println("========================================");

        System.out.println("1. Manage classrooms");
        System.out.println("2. Manage equipment");
        System.out.println("3. View customers");
        System.out.println("4. View bookings by room");
        System.out.println("5. View bookings by customer");
        System.out.println("6. View upcoming bookings");
        System.out.println("7. Logout");

        System.out.println("----------------------------------------");
    }
    // Handles classroom management operations
    private void manageClassrooms() {

        boolean running = true;

        while (running) {

            System.out.println("\n========================================");
            System.out.println("         CLASSROOM MANAGEMENT");
            System.out.println("========================================");

            System.out.println("1. View all classrooms");
            System.out.println("2. Add classroom");
            System.out.println("3. Update classroom");
            System.out.println("4. Delete classroom");
            System.out.println("5. Assign equipment");
            System.out.println("6. Remove equipment");
            System.out.println("7. Back");

            System.out.println("----------------------------------------");

            int choice = input.readInt("Enter your choice: ");

            switch (choice) {

                case 1 -> viewAllClassrooms();

                case 2 -> addClassroom();

                case 3 -> updateClassroom();

                case 4 -> deleteClassroom();

                case 5 -> assignEquipment();

                case 6 -> removeEquipment();

                case 7 -> running = false;

                default -> System.out.println(
                        "Invalid choice. Please select 1 to 7.");
            }//closes switch
        }//closes while loop
    }

        // Display equipment management menu
        private void manageEquipment() {

            boolean running = true;

            while (running) {

                System.out.println("\n========================================");
                System.out.println("         EQUIPMENT MANAGEMENT");
                System.out.println("========================================");
                System.out.println("1. View all equipment");
                System.out.println("2. Add equipment");
                System.out.println("3. Update equipment");
                System.out.println("4. Delete equipment");
                System.out.println("5. Back");
                System.out.println("----------------------------------------");

                int choice = input.readInt("Enter your choice: ");

                switch (choice) {
                    case 1 -> viewAllEquipment();
                    case 2 -> addEquipment();
                    case 3 -> updateEquipment();
                    case 4 -> deleteEquipment();
                    case 5 -> running = false;
                    default -> System.out.println(
                            "Invalid choice. Please select 1 to 5.");
                }
            }
        }
    // Display all equipment from the database
    private void viewAllEquipment() {

        try {
            List<Equipment> equipmentList =
                    equipmentService.findAllEquipment();

            System.out.println("\n========== ALL EQUIPMENT ==========");

            if (equipmentList.isEmpty()) {
                System.out.println("No equipment found.");
                return;
            }

            for (Equipment equipment : equipmentList) {
                System.out.println("----------------------------------------");
                System.out.println("Equipment ID: " +
                        equipment.getEquipmentId());
                System.out.println("Equipment name: " +
                        equipment.getName());
            }

            System.out.println("----------------------------------------");
            System.out.println("Total equipment: " +
                    equipmentList.size());

        } catch (RuntimeException e) {
            System.out.println("Failed to load equipment: " +
                    e.getMessage());
        }
    }
    // Create new equipment
    private void addEquipment() {

        System.out.println("\n========== ADD EQUIPMENT ==========");

        String name = input.readString("Enter equipment name: ");

        if (!input.readYesNo("Confirm creation (yes/no): ")) {
            System.out.println("Operation cancelled.");
            return;
        }

        try {
            Equipment equipment = new Equipment(name);

            Equipment savedEquipment =
                    equipmentService.addEquipment(equipment);

            System.out.println("Equipment added successfully!");
            System.out.println("Equipment ID: " +
                    savedEquipment.getEquipmentId());

        } catch (RuntimeException e) {
            System.out.println("Failed to add equipment: " +
                    e.getMessage());
        }
    }
    // Update existing equipment
    private void updateEquipment() {

        System.out.println("\n========== UPDATE EQUIPMENT ==========");

        viewAllEquipment();

        int equipmentId = input.readInt("Enter equipment ID: ");

        try {
            Optional<Equipment> result =
                    equipmentService.findById(equipmentId);

            if (result.isEmpty()) {
                System.out.println("Equipment not found.");
                return;
            }

            Equipment equipment = result.get();

            System.out.println("Current name: " +
                    equipment.getName());

            String name = input.readString("Enter new name: ");

            if (!input.readYesNo("Confirm update (yes/no): ")) {
                System.out.println("Update cancelled.");
                return;
            }

            equipment.setName(name);

            boolean updated =
                    equipmentService.updateEquipment(equipment);

            System.out.println(updated
                    ? "Equipment updated successfully!"
                    : "Equipment update failed.");

        } catch (RuntimeException e) {
            System.out.println("Failed to update equipment: " +
                    e.getMessage());
        }
    }
    // Delete existing equipment
    private void deleteEquipment() {

        System.out.println("\n========== DELETE EQUIPMENT ==========");

        viewAllEquipment();

        int equipmentId = input.readInt("Enter equipment ID: ");

        try {
            Optional<Equipment> result =
                    equipmentService.findById(equipmentId);

            if (result.isEmpty()) {
                System.out.println("Equipment not found.");
                return;
            }

            System.out.println("Selected equipment: " +
                    result.get().getName());

            // Check whether equipment is assigned to any classroom
            boolean assigned = classroomService.findAllClassrooms()
                    .stream()
                    .flatMap(classroom -> classroom.getEquipment().stream())
                    .anyMatch(equipment ->
                            equipment.getEquipmentId() == equipmentId);

            if (assigned) {
                System.out.println(
                        "Cannot delete equipment. It is assigned to a classroom.");
                return;
            }

            if (!input.readYesNo("Confirm deletion (yes/no): ")) {
                System.out.println("Deletion cancelled.");
                return;
            }

            boolean deleted =
                    equipmentService.deleteEquipment(equipmentId);

            System.out.println(deleted
                    ? "Equipment deleted successfully!"
                    : "Equipment deletion failed.");

        } catch (RuntimeException e) {
            System.out.println("Failed to delete equipment: " +
                    e.getMessage());
        }
    }



            // Retrieves and displays all classrooms
            private void viewAllClassrooms() {

                try {

                    // Retrieve classrooms from the database
                    List<Classroom> classrooms =
                            classroomService.findAllClassrooms();

                    System.out.println("\n========== ALL CLASSROOMS ==========");

                    if (classrooms.isEmpty()) {
                        System.out.println("No classrooms found.");
                        return;
                    }

                    // Display each classroom
                    for (Classroom classroom : classrooms) {

                        System.out.println("----------------------------------------");

                        System.out.println("Classroom ID: "
                                + classroom.getClassroomId());

                        System.out.println("Classroom name: "
                                + classroom.getName());

                        System.out.println("Capacity: "
                                + classroom.getCapacity());

                        System.out.println("Accessible: "
                                + (classroom.isAccessible() ? "Yes" : "No"));

                        // Get equipment names using Stream API
                        List<String> equipmentNames = classroom.getEquipment()
                                .stream()
                                .map(Equipment::getName)
                                .toList();

                        System.out.println("Equipment: "
                                + (equipmentNames.isEmpty()
                                ? "None"
                                : String.join(", ", equipmentNames)));
                    }

                    System.out.println("----------------------------------------");

                    System.out.println("Total classrooms: "
                            + classrooms.size());

                } catch (RuntimeException e) {

                    System.out.println("Failed to load classrooms: "
                            + e.getMessage());
                }
            }
    // Adds a new classroom
    private void addClassroom() {

        System.out.println("\n========== ADD CLASSROOM ==========");

        String name = input.readString("Enter classroom name: ");

        int capacity = input.readInt("Enter capacity: ");

        boolean accessible = input.readYesNo(
                "Accessible (yes/no): ");

        if (!input.readYesNo("Confirm classroom creation (yes/no): ")) {
            System.out.println("Operation cancelled.");
            return;
        }

        try {

            Classroom classroom =
                    new Classroom(name, capacity, accessible);

            Classroom savedClassroom =
                    classroomService.addClassroom(classroom);

            System.out.println("Classroom added successfully!");

            System.out.println("Classroom ID: "
                    + savedClassroom.getClassroomId());

        } catch (RuntimeException e) {

            System.out.println("Failed to add classroom: "
                    + e.getMessage());
        }
    }
    // Updates an existing classroom
    private void updateClassroom() {

        System.out.println("\n========== UPDATE CLASSROOM ==========");

        viewAllClassrooms();

        int classroomId = input.readInt("Enter classroom ID: ");

        try {

            // Find the classroom using its ID
            Optional<Classroom> result =
                    classroomService.findById(classroomId);

            if (result.isEmpty()) {
                System.out.println("Classroom not found.");
                return;
            }

            Classroom classroom = result.get();

            // Display current classroom details
            System.out.println("Current name: " + classroom.getName());
            System.out.println("Current capacity: " + classroom.getCapacity());
            System.out.println("Currently accessible: "
                    + (classroom.isAccessible() ? "Yes" : "No"));

            // Read new classroom details
            String name = input.readString("Enter new classroom name: ");

            int capacity = input.readInt("Enter new capacity: ");

            boolean accessible = input.readYesNo("Accessible (yes/no): ");

            if (!input.readYesNo("Confirm update (yes/no): ")) {
                System.out.println("Update cancelled.");
                return;
            }

            // Update the classroom object
            classroom.setName(name);
            classroom.setCapacity(capacity);
            classroom.setAccessible(accessible);

            // Save changes in the database
            boolean updated =
                    classroomService.updateClassroom(classroom);

            System.out.println(updated
                    ? "Classroom updated successfully!"
                    : "Classroom update failed.");

        } catch (RuntimeException e) {

            System.out.println("Failed to update classroom: "
                    + e.getMessage());
        }
    }
    // Deletes an existing classroom
    private void deleteClassroom() {

        System.out.println("\n========== DELETE CLASSROOM ==========");

        viewAllClassrooms();

        int classroomId = input.readInt("Enter classroom ID: ");

        try {

            // Check whether the classroom exists
            Optional<Classroom> result =
                    classroomService.findById(classroomId);

            if (result.isEmpty()) {
                System.out.println("Classroom not found.");
                return;
            }

            System.out.println("Selected classroom: "
                    + result.get().getName());

            // Ask for confirmation before deleting
            if (!input.readYesNo("Confirm deletion (yes/no): ")) {
                System.out.println("Deletion cancelled.");
                return;
            }

            // Delete classroom from the database
            boolean deleted =
                    classroomService.deleteClassroom(classroomId);

            System.out.println(deleted
                    ? "Classroom deleted successfully!"
                    : "Classroom deletion failed.");

        } catch (RuntimeException e) {

            System.out.println("Failed to delete classroom: "
                    + e.getMessage());
        }
    }
    // Assigns equipment to a classroom
    private void assignEquipment() {

        System.out.println("\n========== ASSIGN EQUIPMENT ==========");

        viewAllClassrooms();

        int classroomId = input.readInt("Enter classroom ID: ");

        try {

            // Check whether the classroom exists
            if (classroomService.findById(classroomId).isEmpty()) {
                System.out.println("Classroom not found.");
                return;
            }

            // Retrieve all equipment from the database
            List<Equipment> equipmentList =
                    equipmentService.findAllEquipment();

            if (equipmentList.isEmpty()) {
                System.out.println("No equipment found.");
                return;
            }

            System.out.println("\nAvailable equipment:");

            for (Equipment equipment : equipmentList) {

                System.out.println(equipment.getEquipmentId()
                        + ". " + equipment.getName());
            }

            int equipmentId = input.readInt("Enter equipment ID: ");

            // Check whether the equipment exists
            if (equipmentService.findById(equipmentId).isEmpty()) {
                System.out.println("Equipment not found.");
                return;
            }

            // Check whether equipment is already assigned
            boolean alreadyAssigned = equipmentService
                    .findByClassroomId(classroomId)
                    .stream()
                    .anyMatch(equipment ->
                            equipment.getEquipmentId() == equipmentId);

            if (alreadyAssigned) {
                System.out.println("Equipment is already assigned.");
                return;
            }

            if (!input.readYesNo("Confirm assignment (yes/no): ")) {
                System.out.println("Assignment cancelled.");
                return;
            }

            // Assign equipment to the classroom
            boolean assigned = classroomService.addEquipment(
                    classroomId, equipmentId);

            System.out.println(assigned
                    ? "Equipment assigned successfully!"
                    : "Equipment assignment failed.");

        } catch (RuntimeException e) {

            System.out.println("Failed to assign equipment: "
                    + e.getMessage());
        }
    }
    // Removes equipment from a classroom
    private void removeEquipment() {

        System.out.println("\n========== REMOVE EQUIPMENT ==========");

        viewAllClassrooms();

        int classroomId = input.readInt("Enter classroom ID: ");

        try {

            // Check whether the classroom exists
            if (classroomService.findById(classroomId).isEmpty()) {
                System.out.println("Classroom not found.");
                return;
            }

            // Retrieve equipment assigned to the classroom
            List<Equipment> equipmentList =
                    equipmentService.findByClassroomId(classroomId);

            if (equipmentList.isEmpty()) {
                System.out.println("No equipment assigned to this classroom.");
                return;
            }

            System.out.println("\nAssigned equipment:");

            for (Equipment equipment : equipmentList) {

                System.out.println(equipment.getEquipmentId()
                        + ". " + equipment.getName());
            }

            int equipmentId = input.readInt("Enter equipment ID: ");

            // Check whether the equipment is assigned
            boolean exists = equipmentList.stream()
                    .anyMatch(equipment ->
                            equipment.getEquipmentId() == equipmentId);

            if (!exists) {
                System.out.println(
                        "Equipment is not assigned to this classroom.");
                return;
            }

            if (!input.readYesNo("Confirm removal (yes/no): ")) {
                System.out.println("Removal cancelled.");
                return;
            }

            // Remove equipment from the classroom
            boolean removed = classroomService.removeEquipment(
                    classroomId, equipmentId);

            System.out.println(removed
                    ? "Equipment removed successfully!"
                    : "Equipment removal failed.");

        } catch (RuntimeException e) {

            System.out.println("Failed to remove equipment: "
                    + e.getMessage());
        }
    }
    // Display all registered customers
    private void viewCustomers() {

        try {
            List<Customer> customers =
                    customerService.findAllCustomers();

            System.out.println("\n========== ALL CUSTOMERS ==========");

            if (customers.isEmpty()) {
                System.out.println("No customers found.");
                return;
            }

            for (Customer customer : customers) {

                System.out.println("----------------------------------------");

                System.out.println("Customer ID: " +
                        customer.getCustomerId());

                System.out.println("Name: " +
                        customer.getName());

                System.out.println("Customer type: " +
                        customer.getCustomerType());

                System.out.println("Email: " +
                        customer.getEmail());

                System.out.println("Phone: " +
                        customer.getPhone());

                System.out.println("Organisation: " +
                        (customer.getOrganisationName() == null
                                ? "Not applicable"
                                : customer.getOrganisationName()));
            }

            System.out.println("----------------------------------------");

            System.out.println("Total customers: " +
                    customers.size());

        } catch (RuntimeException e) {
            System.out.println("Failed to load customers: " +
                    e.getMessage());
        }
    }
    // Display bookings for a selected customer
    private void viewBookingsByCustomer() {

        System.out.println("\n========== BOOKINGS BY CUSTOMER ==========");

        viewCustomers();

        int customerId =
                input.readInt("Enter customer ID: ");

        try {
            List<Booking> bookings =
                    bookingService.findByCustomerId(customerId);

            displayBookings(bookings);

        } catch (RuntimeException e) {
            System.out.println("Failed to load bookings: " +
                    e.getMessage());
        }
    }
    // Display bookings for a selected classroom
    private void viewBookingsByRoom() {

        System.out.println("\n========== BOOKINGS BY ROOM ==========");

        viewAllClassrooms();

        int classroomId =
                input.readInt("Enter classroom ID: ");

        try {
            List<Booking> bookings =
                    bookingService.findByClassroomId(classroomId);

            displayBookings(bookings);

        } catch (RuntimeException e) {
            System.out.println("Failed to load bookings: " +
                    e.getMessage());
        }
    }
    // Display all upcoming bookings
    private void viewUpcomingBookings() {

        System.out.println("\n========== UPCOMING BOOKINGS ==========");

        try {
            List<Booking> bookings =
                    bookingService.findUpcomingBookings();

            displayBookings(bookings);

        } catch (RuntimeException e) {
            System.out.println("Failed to load bookings: " +
                    e.getMessage());
        }
    }
    // Reusable method to display booking information
    private void displayBookings(List<Booking> bookings) {

        if (bookings.isEmpty()) {
            System.out.println("No bookings found.");
            return;
        }

        for (Booking booking : bookings) {

            System.out.println("----------------------------------------");

            System.out.println("Booking ID: " +
                    booking.getBookingId());

            System.out.println("Customer: " +
                    booking.getCustomer().getName());

            System.out.println("Booked by: " +
                    booking.getUserAccount().getFullName());

            System.out.println("Classroom: " +
                    booking.getClassroom().getName());

            System.out.println("Booking date: " +
                    booking.getBookingDate());

            System.out.println("Start time: " +
                    booking.getStartTime());

            System.out.println("End time: " +
                    booking.getEndTime());

            System.out.println("Comments: " +
                    (booking.getComments() == null ||
                            booking.getComments().isBlank()
                            ? "None"
                            : booking.getComments()));
        }

        System.out.println("----------------------------------------");

        System.out.println("Total bookings: " +
                bookings.size());
    }
        }


