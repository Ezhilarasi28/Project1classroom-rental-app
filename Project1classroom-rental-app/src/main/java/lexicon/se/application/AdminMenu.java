package lexicon.se.application;

import lexicon.se.model.UserAccount;

// Handles admin menu operations
public class AdminMenu {

    private final InputHelper input;

    // Constructor
    public AdminMenu(InputHelper input) {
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

                case 1 -> System.out.println("Manage classrooms");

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
}
