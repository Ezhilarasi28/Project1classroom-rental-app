package lexicon.se.application;

import lexicon.se.enums.CustomerType;
import lexicon.se.model.Customer;
import lexicon.se.model.UserAccount;
import lexicon.se.service.AuthService;
import java.util.Scanner;
import lexicon.se.enums.RoleType;

// Controls the main console application
public class ConsoleApplication {

    private final InputHelper input;
    private final AuthService authService;


    // Constructor
    public ConsoleApplication(Scanner scanner) {
        this.input = new InputHelper(scanner);
        this.authService = new AuthService();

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

        System.out.println("\n=============== LOGIN ===============");

        // Collect login details
        String email = input.readString("Enter email: ");

        String password = input.readString("Enter password: ");

        try {

            // Validate email and password
            UserAccount user = authService.login(email, password);

            // Display successful login message
            System.out.println("\nLogin successful!");
            // Get the role of the logged-in user
            RoleType roleType = user.getRole().getRoleName();

            // Open the menu based on the user role
            if (roleType == RoleType.ADMIN) {

                AdminMenu adminMenu = new AdminMenu(input);
                adminMenu.start(user);

            } else if (roleType == RoleType.COMPANY_USER
                    || roleType == RoleType.INDIVIDUAL_USER) {

                // Open the customer menu
                CustomerMenu customerMenu = new CustomerMenu(input);
                customerMenu.start(user);

            }else {
                System.out.println("Unknown user role.");
            }

            // Admin and customer menus will be connected next

        } catch (IllegalArgumentException e) {

            // Handle invalid login details
            System.out.println("Login failed: " + e.getMessage());

        } catch (RuntimeException e) {

            // Handle unexpected errors
            System.out.println("Login failed. Please try again.");
        }
    }

    // Handles customer registration
    private void register() {

        System.out.println("\n=== CUSTOMER REGISTRATION ===");

        System.out.println("1. Individual customer");
        System.out.println("2. Company customer");
        System.out.println("3. Back");

        int choice = input.readInt("Select customer type: ");

        CustomerType customerType;

        switch (choice) {

            case 1 -> customerType = CustomerType.INDIVIDUAL;

            case 2 -> customerType = CustomerType.CORPORATE;

            case 3 -> {
                return;
            }

            default -> {
                System.out.println("Invalid customer type.");
                return;
            }
        }

        // Collect customer details
        String name = input.readString("Enter full name: ");

        String organisationName = null;

        // Ask organisation name only for company customers
        if (customerType == CustomerType.CORPORATE) {

            organisationName = input.readString(
                    "Enter organisation name: ");
        }

        String email = input.readString("Enter email: ");

        String phone = input.readString("Enter phone number: ");

        String password = input.readString(
                "Create password (minimum 6 characters): ");

        // Confirm registration
        if (!input.readYesNo("Confirm registration (yes/no): ")) {

            System.out.println("Registration cancelled.");
            return;
        }

        try {

            // Create customer object
            Customer customer = new Customer(
                    customerType,
                    name,
                    email,
                    phone,
                    organisationName
            );

            // Register customer and create user account
            UserAccount user = authService.register(
                    customer, password);

            System.out.println("\nRegistration successful!");

            System.out.println("Welcome, " + user.getFullName());

            System.out.println("Please login to continue.");

        } catch (IllegalArgumentException e) {

            System.out.println(
                    "Registration failed: " + e.getMessage());

        } catch (RuntimeException e) {

            System.out.println(
                    "Registration failed. Please try again.");
        }
    }
}