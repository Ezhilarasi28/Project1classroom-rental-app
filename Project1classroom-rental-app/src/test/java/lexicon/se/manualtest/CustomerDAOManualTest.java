package lexicon.se.manualtest;

import lexicon.se.dao.CustomerDAO;
import lexicon.se.dao.impl.CustomerDAOImpl;
import lexicon.se.enums.CustomerType;
import lexicon.se.model.Customer;

import java.util.UUID;

public class CustomerDAOManualTest {

    public static void main(String[] args) {

        CustomerDAO customerDAO = new CustomerDAOImpl();

        // Create a unique email for test data
        String email = "test-" + UUID.randomUUID() + "@example.com";

        Customer customer = new Customer(
                CustomerType.INDIVIDUAL,
                "Manual Test Customer",
                email,
                "0701234567",
                null
        );

        int customerId = 0;

        try {

            // Test 1: Save customer
            System.out.println("=== Save Customer Test ===");

            Customer savedCustomer = customerDAO.save(customer);
            customerId = savedCustomer.getCustomerId();

            System.out.println("Customer ID: " + customerId);
            System.out.println("Name: " + savedCustomer.getName());

            // Test 2: Find customer by ID
            System.out.println("\n=== Find By ID Test ===");

            customerDAO.findById(customerId).ifPresentOrElse(
                    result -> System.out.println(result.getName()),
                    () -> System.out.println("Customer not found")
            );

            // Test 3: Find customer by email
            System.out.println("\n=== Find By Email Test ===");

            customerDAO.findByEmail(email).ifPresentOrElse(
                    result -> System.out.println(result.getEmail()),
                    () -> System.out.println("Customer not found")
            );

            // Test 4: Find all customers
            System.out.println("\n=== Find All Customers Test ===");

            System.out.println("Total customers: "
                    + customerDAO.findAll().size());

            // Test 5: Update customer
            System.out.println("\n=== Update Customer Test ===");

            savedCustomer.setName("Updated Test Customer");

            boolean updated = customerDAO.update(savedCustomer);

            System.out.println("Updated: " + updated);

            customerDAO.findById(customerId).ifPresent(
                    result -> System.out.println(result.getName())
            );

        } catch (Exception e) {
            System.out.println("Test failed: " + e.getMessage());
            e.printStackTrace();
        }
        finally {

            // Test 6: Delete only the test customer
            if (customerId > 0) {

                System.out.println("\n=== Delete Customer Test ===");

                boolean deleted = customerDAO.delete(customerId);

                System.out.println("Deleted: " + deleted);

                System.out.println("Customer still exists: "
                        + customerDAO.findById(customerId).isPresent());
            }
        }
    }
}
