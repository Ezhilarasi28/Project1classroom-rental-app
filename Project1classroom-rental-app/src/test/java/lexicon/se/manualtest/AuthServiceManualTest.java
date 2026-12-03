package lexicon.se.manualtest;

import lexicon.se.dao.CustomerDAO;
import lexicon.se.dao.RoleDAO;
import lexicon.se.dao.UserAccountDAO;

import lexicon.se.dao.impl.CustomerDAOImpl;
import lexicon.se.dao.impl.RoleDAOImpl;
import lexicon.se.dao.impl.UserAccountDAOImpl;

import lexicon.se.enums.CustomerType;
import lexicon.se.enums.RoleType;

import lexicon.se.model.Customer;
import lexicon.se.model.UserAccount;
import lexicon.se.service.AuthService;

import java.util.UUID;

public class AuthServiceManualTest {

    public static void main(String[] args) {

        // Create service and DAO objects
        AuthService authService = new AuthService();
        CustomerDAO customerDAO = new CustomerDAOImpl();
        UserAccountDAO userAccountDAO = new UserAccountDAOImpl();
        RoleDAO roleDAO = new RoleDAOImpl();

        // Store temporary accounts for database cleanup
        UserAccount individualUser = null;
        UserAccount corporateUser = null;

        // Generate unique test emails
        String email = "test-" + UUID.randomUUID()
                + "@example.com";

        String corporateEmail = "company-" + email;

        // Dummy password for testing
        String password = "Test123";

        try {

            // TC01: Register an individual customer
            System.out.println("=== TC01: Individual Registration ===");

            Customer individual = new Customer(
                    CustomerType.INDIVIDUAL,
                    "Test Individual",
                    email,
                    "0701234567",
                    null
            );

            individualUser =
                    authService.register(individual, password);

            System.out.println("Registered: "
                    + (individualUser.getUserId() > 0));

            // Get the expected individual role ID
            int expectedIndividualRoleId = roleDAO
                    .findByName(RoleType.INDIVIDUAL_USER)
                    .orElseThrow()
                    .getRoleId();

            // Get the actual role ID from the registered user
            int actualIndividualRoleId =
                    individualUser.getRole().getRoleId();

            // Compare individual role IDs
            System.out.println("Correct role: "
                    + (actualIndividualRoleId
                    == expectedIndividualRoleId));


            // TC02: Register a corporate customer
            System.out.println("\n=== TC02: Corporate Registration ===");

            Customer corporate = new Customer(
                    CustomerType.CORPORATE,
                    "Test Company Contact",
                    corporateEmail,
                    "0709876543",
                    "Test Company AB"
            );

            corporateUser =
                    authService.register(corporate, password);

            System.out.println("Registered: "
                    + (corporateUser.getUserId() > 0));

            // Get the expected corporate role ID
            int expectedCorporateRoleId = roleDAO
                    .findByName(RoleType.COMPANY_USER)
                    .orElseThrow()
                    .getRoleId();

            // Get the actual corporate role ID
            int actualCorporateRoleId =
                    corporateUser.getRole().getRoleId();

            // Compare corporate role IDs
            System.out.println("Correct role: "
                    + (actualCorporateRoleId
                    == expectedCorporateRoleId));


            // TC03: Reject duplicate email
            testValidation("TC03: Duplicate Email", () -> {

                authService.register(individual, password);

            }, "User email already exists.");


            // TC04: Reject empty password
            testValidation("TC04: Empty Password", () -> {

                authService.register(individual, "");

            }, "Password is required.");


            // TC05: Reject short password
            testValidation("TC05: Short Password", () -> {

                authService.register(individual, "123");

            }, "Password must contain at least 6 characters.");


            // TC06: Login with correct details
            System.out.println("\n=== TC06: Valid Login ===");

            UserAccount loggedInUser =
                    authService.login(email, password);

            // Compare registered and logged-in user IDs
            System.out.println("Login successful: "
                    + (loggedInUser.getUserId()
                    == individualUser.getUserId()));

            System.out.println("Name: "
                    + loggedInUser.getFullName());


            // TC07: Reject incorrect password
            testValidation("TC07: Wrong Password", () -> {

                authService.login(email, "Wrong123");

            }, "Invalid email or password.");


            // TC08: Reject unknown email
            testValidation("TC08: Unknown Email", () -> {

                authService.login("unknown-" + email, password);

            }, "Invalid email or password.");


            // TC09: Reject empty login email
            testValidation("TC09: Empty Login Email", () -> {

                authService.login("", password);

            }, "Email is required.");


            // TC10: Reject empty login password
            testValidation("TC10: Empty Login Password", () -> {

                authService.login(email, "");

            }, "Password is required.");


            // TC11: Login as a corporate customer
            System.out.println("\n=== TC11: Corporate Login ===");

            UserAccount loggedInCorporate =
                    authService.login(corporateEmail, password);

            // Compare registered and logged-in corporate user IDs
            System.out.println("Login successful: "
                    + (loggedInCorporate.getUserId()
                    == corporateUser.getUserId()));

            System.out.println("Name: "
                    + loggedInCorporate.getFullName());

        } catch (Exception e) {

            // Display unexpected errors
            System.out.println("Test failed: " + e.getMessage());
            e.printStackTrace();

        } finally {

            // Remove temporary records after testing
            System.out.println("\n=== Database Cleanup ===");

            cleanup(individualUser, userAccountDAO, customerDAO);
            cleanup(corporateUser, userAccountDAO, customerDAO);
        }
    }

    /*
     Reusable method for testing validation rules.
     Runnable allows us to use Lambda expressions.
     */
    private static void testValidation(
            String testName,
            Runnable test,
            String expectedMessage) {

        System.out.println("\n=== " + testName + " ===");

        try {

            // Execute the test action
            test.run();

            // Fail if invalid information is accepted
            System.out.println("FAIL: Invalid data accepted");

        } catch (IllegalArgumentException e) {

            // Compare expected and actual error messages
            if (expectedMessage.equals(e.getMessage())) {
                System.out.println("PASS: " + e.getMessage());
            } else {
                System.out.println("FAIL: " + e.getMessage());
            }
        }
    }

    /*
     Deletes temporary user and customer records.
     */
    private static void cleanup(
            UserAccount user,
            UserAccountDAO userAccountDAO,
            CustomerDAO customerDAO) {

        // Stop cleanup if the user was not created
        if (user == null) {
            return;
        }

        try {

            // Get the related customer ID
            int customerId =
                    user.getCustomer().getCustomerId();

            // Delete the user account first
            boolean userDeleted =
                    userAccountDAO.delete(user.getUserId());

            System.out.println("User deleted: " + userDeleted);

            // Delete the customer after deleting the user
            if (userDeleted) {
                System.out.println("Customer deleted: "
                        + customerDAO.delete(customerId));
            }

        } catch (Exception e) {

            // Display database cleanup errors
            System.out.println("Cleanup failed: "
                    + e.getMessage());
        }
    }
}