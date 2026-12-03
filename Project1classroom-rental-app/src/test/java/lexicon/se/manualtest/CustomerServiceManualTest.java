package lexicon.se.manualtest;

import lexicon.se.dao.CustomerDAO;
import lexicon.se.dao.impl.CustomerDAOImpl;
import lexicon.se.enums.CustomerType;
import lexicon.se.model.Customer;
import lexicon.se.service.CustomerService;

import java.util.UUID;

public class CustomerServiceManualTest {

    public static void main(String[] args) {

        // Create service and DAO objects
        CustomerService customerService = new CustomerService();
        CustomerDAO customerDAO = new CustomerDAOImpl();

        // Store IDs for database cleanup
        int individualId = 0;
        int corporateId = 0;

        // Generate a unique email for testing
        String email = "test-" + UUID.randomUUID()
                + "@example.com";

        try {

            // Test 1: Register a valid individual customer
            System.out.println("=== TC01: Valid Customer ===");

            Customer customer = new Customer(
                    CustomerType.INDIVIDUAL,
                    "Test Customer",
                    email,
                    "0701234567",
                    null
            );

            Customer savedCustomer =
                    customerService.registerCustomer(customer);

            individualId = savedCustomer.getCustomerId();

            System.out.println("Registered: " + (individualId > 0));
            System.out.println("Customer ID: " + individualId);

            // Test 2: Duplicate email validation
            testValidation("TC02: Duplicate Email", () -> {

                Customer duplicate = new Customer(
                        CustomerType.INDIVIDUAL,
                        "Duplicate Customer",
                        email,
                        "0701234567",
                        null
                );

                customerService.registerCustomer(duplicate);

            }, "Email already exists.");

            // Test 3: Invalid email validation
            testValidation("TC03: Invalid Email", () -> {

                Customer invalidCustomer = new Customer(
                        CustomerType.INDIVIDUAL,
                        "Test Customer",
                        "invalid-email",
                        "0701234567",
                        null
                );

                customerService.registerCustomer(invalidCustomer);

            }, "Invalid email address.");

            // Test 4: Empty customer name
            testValidation("TC04: Empty Name", () -> {

                Customer invalidCustomer = new Customer(
                        CustomerType.INDIVIDUAL,
                        "",
                        email,
                        "0701234567",
                        null
                );

                customerService.registerCustomer(invalidCustomer);

            }, "Customer name is required.");

            // Test 5: Empty phone number
            testValidation("TC05: Empty Phone", () -> {

                Customer invalidCustomer = new Customer(
                        CustomerType.INDIVIDUAL,
                        "Test Customer",
                        email,
                        "",
                        null
                );

                customerService.registerCustomer(invalidCustomer);

            }, "Phone number is required.");

            // Test 6: Missing customer type
            testValidation("TC06: Missing Customer Type", () -> {

                Customer invalidCustomer = new Customer(
                        null,
                        "Test Customer",
                        email,
                        "0701234567",
                        null
                );

                customerService.registerCustomer(invalidCustomer);

            }, "Customer type is required.");

            // Test 7: Missing organisation name
            testValidation("TC07: Missing Organisation Name", () -> {

                Customer invalidCustomer = new Customer(
                        CustomerType.CORPORATE,
                        "Test Customer",
                        email,
                        "0701234567",
                        null
                );

                customerService.registerCustomer(invalidCustomer);

            }, "Organisation name is required.");

            // Test 8: Register a valid corporate customer
            System.out.println("\n=== TC08: Corporate Customer ===");

            Customer corporateCustomer = new Customer(
                    CustomerType.CORPORATE,
                    "Test Company Contact",
                    "company-" + email,
                    "0709876543",
                    "Test Company AB"
            );

            Customer savedCorporate =
                    customerService.registerCustomer(corporateCustomer);

            corporateId = savedCorporate.getCustomerId();

            System.out.println("Registered: " + (corporateId > 0));

            // Test 9: Find customer by ID
            System.out.println("\n=== TC09: Find By ID ===");

            System.out.println("Customer found: "
                    + customerService.findById(individualId).isPresent());

            // Test 10: Find customer by email
            System.out.println("\n=== TC10: Find By Email ===");

            System.out.println("Customer found: "
                    + customerService.findByEmail(email).isPresent());

            // Test 11: Retrieve all customers
            System.out.println("\n=== TC11: Find All Customers ===");

            System.out.println("Total customers: "
                    + customerService.findAllCustomers().size());

        } catch (Exception e) {

            // Display unexpected errors
            System.out.println("Test failed: " + e.getMessage());
            e.printStackTrace();

        } finally {

            // Delete temporary customers after testing
            System.out.println("\n=== Database Cleanup ===");

            if (individualId > 0) {
                System.out.println("Individual customer deleted: "
                        + customerDAO.delete(individualId));
            }

            if (corporateId > 0) {
                System.out.println("Corporate customer deleted: "
                        + customerDAO.delete(corporateId));
            }
        }
    }

    /**
     * Reusable method to test validation rules.
     * Runnable allows us to pass a Lambda expression.
     */
    private static void testValidation(
            String testName,
            Runnable test,
            String expectedMessage) {

        System.out.println("\n=== " + testName + " ===");

        try {

            // Execute the test
            test.run();

            // Fail if invalid data is accepted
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
}