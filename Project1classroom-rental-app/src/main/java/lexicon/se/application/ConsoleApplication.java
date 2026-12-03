package lexicon.se.application;

import java.util.Scanner;

// Controls the main console application
public class ConsoleApplication {

    private final InputHelper input;

    // Constructor
    public ConsoleApplication(Scanner scanner) {
        this.input = new InputHelper(scanner);
    }

    // Starts the application
    public void start() {

        boolean running = true;

        while (running) {

            displayWelcomeMenu();

            int choice = input.readInt(
                    "Enter your choice: ");

            switch (choice) {

                case 1 -> login();

                case 2 -> register();

                case 3 -> {
                    running = false;
                    System.out.println(
                            "Thank you for using Classroom Rental App!"
                    );
                }

                default -> System.out.println(
                        "Invalid choice. Please select 1 to 3."
                );
            }
        }
    }

    // Displays the welcome menu
    private void displayWelcomeMenu() {

        System.out.println(
                "\n========================================");
        System.out.println(
                "     CLASSROOM RENTAL APPLICATION");
        System.out.println(
                "========================================");

        System.out.println("1. Login");
        System.out.println("2. Register");
        System.out.println("3. Exit");

        System.out.println(
                "----------------------------------------");
    }

    // Handles user login
    private void login() {

        System.out.println("\n=== LOGIN ===");

        // Login logic will be added next
        System.out.println("Login feature coming soon.");
    }

    // Handles customer registration
    private void register() {

        System.out.println("\n=== REGISTRATION ===");

        // Registration logic will be added next
        System.out.println("Registration feature coming soon.");
    }
}