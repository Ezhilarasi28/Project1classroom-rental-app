package lexicon.se.application;

import lexicon.se.model.UserAccount;

// Handles customer menu operations
public class CustomerMenu {

    private final InputHelper input;

    // Constructor
    public CustomerMenu(InputHelper input) {
        this.input = input;
    }

    // Starts the customer menu
    public void start(UserAccount user) {

        boolean running = true;

        System.out.println("\nWelcome, " + user.getFullName());

        while (running) {

            displayMenu();

            int choice = input.readInt("Enter your choice: ");

            switch (choice) {

                case 1 -> System.out.println("View classrooms");

                case 2 -> System.out.println("Search available rooms");

                case 3 -> System.out.println("Create booking");

                case 4 -> System.out.println("View my bookings");

                case 5 -> {
                    running = false;
                    System.out.println("Logout successful!");
                }

                default -> System.out.println(
                        "Invalid choice. Please select 1 to 5.");
            }
        }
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