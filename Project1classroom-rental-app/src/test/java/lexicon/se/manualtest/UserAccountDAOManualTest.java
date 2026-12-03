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
import lexicon.se.model.Role;
import lexicon.se.model.UserAccount;

import java.util.UUID;

public class UserAccountDAOManualTest {

    public static void main(String[] args) {

        CustomerDAO customerDAO = new CustomerDAOImpl();
        RoleDAO roleDAO = new RoleDAOImpl();
        UserAccountDAO userAccountDAO = new UserAccountDAOImpl();

        int customerId = 0;
        int userId = 0;

        String email = "test-" + UUID.randomUUID()
                + "@example.com";

        try {

            // Get the existing role
            Role role = roleDAO.findByName(RoleType.INDIVIDUAL_USER)
                    .orElseThrow();

            // Create a temporary customer
            Customer customer = new Customer(
                    CustomerType.INDIVIDUAL,
                    "Test Customer",
                    email,
                    "0701234567",
                    null
            );

            customer = customerDAO.save(customer);
            customerId = customer.getCustomerId();

            // Create a temporary user account
            UserAccount user = new UserAccount(
                    customer,
                    role,
                    "Manual Test User",
                    email,
                    "Test123"
            );

            // Test 1: Save user account
            System.out.println("=== Save User Account Test ===");

            UserAccount savedUser = userAccountDAO.save(user);
            userId = savedUser.getUserId();

            System.out.println("User ID: " + userId);
            System.out.println("Name: " + savedUser.getFullName());

            // Test 2: Find by ID
            System.out.println("\n=== Find By ID Test ===");

            userAccountDAO.findById(userId).ifPresentOrElse(
                    result -> System.out.println(result.getFullName()),
                    () -> System.out.println("User not found")
            );

            // Test 3: Find by email and check password
            System.out.println("\n=== Find By Email Test ===");

            userAccountDAO.findByEmail(email).ifPresentOrElse(
                    result -> {
                        System.out.println("Email: " + result.getEmail());

                        System.out.println("Correct password matches: "
                                + "Test123".equals(result.getPassword()));

                        System.out.println("Wrong password matches: "
                                + "Wrong123".equals(result.getPassword()));
                    },
                    () -> System.out.println("User not found")
            );

            // Test 4: Find by customer ID
            System.out.println("\n=== Find By Customer ID Test ===");

            userAccountDAO.findByCustomerId(customerId)
                    .forEach(result ->
                            System.out.println(result.getFullName()));

            // Test 5: Find all users
            System.out.println("\n=== Find All Users Test ===");

            System.out.println("Total users: "
                    + userAccountDAO.findAll().size());

            // Test 6: Update user account
            System.out.println("\n=== Update User Account Test ===");

            savedUser.setFullName("Updated Test User");
            savedUser.setPassword("NewTest123");

            boolean updated = userAccountDAO.update(savedUser);

            System.out.println("Updated: " + updated);

            userAccountDAO.findById(userId).ifPresent(
                    result -> {
                        System.out.println(result.getFullName());

            System.out.println("Password updated: "
                    + "NewTest123".equals(result.getPassword()));
        }
);

        } catch (Exception e) {

            System.out.println("Test failed: " + e.getMessage());
            e.printStackTrace();

        } finally {

            // Test 7: Delete the temporary user
            try {
                if (userId > 0) {

                    System.out.println("\n=== Delete User Account Test ===");

                    System.out.println("Deleted: "
                            + userAccountDAO.delete(userId));

                    System.out.println("User still exists: "
                            + userAccountDAO.findById(userId).isPresent());
                }

                // Delete the temporary customer
                if (customerId > 0) {

                    System.out.println("\n=== Customer Cleanup ===");

                    System.out.println("Customer deleted: "
                            + customerDAO.delete(customerId));
                }

            } catch (Exception e) {
                System.out.println("Cleanup failed: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}