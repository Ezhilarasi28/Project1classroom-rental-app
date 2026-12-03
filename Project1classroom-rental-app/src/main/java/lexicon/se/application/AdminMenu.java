package lexicon.se.application;
import lexicon.se.model.Classroom;
import lexicon.se.model.Equipment;
import lexicon.se.service.ClassroomService;
import java.util.List;

import lexicon.se.model.UserAccount;

// Handles admin menu operations
public class AdminMenu {
    private final InputHelper input;
    private final ClassroomService classroomService;

    // Constructor
    public AdminMenu(InputHelper input) {
        this.classroomService = new ClassroomService();
        this.input = input;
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

                case 2 -> System.out.println("Manage equipment");

                case 3 -> System.out.println("View customers");

                case 4 -> System.out.println("View bookings by room");

                case 5 -> System.out.println("View bookings by customer");

                case 6 -> System.out.println("View upcoming bookings");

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

                case 2 -> System.out.println("Add classroom");

                case 3 -> System.out.println("Update classroom");

                case 4 -> System.out.println("Delete classroom");

                case 5 -> System.out.println("Assign equipment");

                case 6 -> System.out.println("Remove equipment");

                case 7 -> running = false;

                default -> System.out.println(
                        "Invalid choice. Please select 1 to 7.");
            }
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
        }


