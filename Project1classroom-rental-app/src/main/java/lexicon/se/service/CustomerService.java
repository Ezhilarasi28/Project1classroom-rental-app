package lexicon.se.service;

import lexicon.se.dao.CustomerDAO;
import lexicon.se.dao.impl.CustomerDAOImpl;
import lexicon.se.enums.CustomerType;
import lexicon.se.model.Customer;

import java.util.List;
import java.util.Optional;

/*
 Handles customer operations, validation
 and business rules.
 */
public class CustomerService {

    // DAO reference to communicate with the database
    private final CustomerDAO customerDAO;

    // Constructor to initialise the CustomerDAO
    public CustomerService() {
        this.customerDAO = new CustomerDAOImpl();
    }

    /*
      Registers a new customer after validating
      the customer details.
     */
    public Customer registerCustomer(Customer customer) {

        // Validate customer details before saving
        validateCustomer(customer);

        // Check if the email already exists in the database
        if (customerDAO.findByEmail(customer.getEmail()).isPresent()) {
            throw new IllegalArgumentException(
                    "Email already exists."
            );
        }

        // Save the valid customer and return the saved object
        return customerDAO.save(customer);
    }

    /*
      Finds a customer using the customer ID.
      Optional is used because the customer may not exist.
     */
    public Optional<Customer> findById(int customerId) {
        return customerDAO.findById(customerId);
    }

    /*
      Finds a customer using their email address.
     */
    public Optional<Customer> findByEmail(String email) {
        return customerDAO.findByEmail(email);
    }

    /*
      Retrieves all registered customers from the database.
     */
    public List<Customer> findAllCustomers() {
        return customerDAO.findAll();
    }

    /*
      Validates customer details.
      This method is private because it is only used
      inside the CustomerService class.
     */
    private void validateCustomer(Customer customer) {

        // Check if the customer object is null
        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer cannot be null."
            );
        }

        // Check if the customer name is null or empty
        if (customer.getName() == null ||
                customer.getName().isBlank()) {
            throw new IllegalArgumentException(
                    "Customer name is required."
            );
        }

        // Check if the email is null or has an invalid format
        // Regular expression is used to validate the email
        if (customer.getEmail() == null ||
                !customer.getEmail().matches(
                        "^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException(
                    "Invalid email address."
            );
        }

        // Check if the phone number is null or empty
        if (customer.getPhone() == null ||
                customer.getPhone().isBlank()) {
            throw new IllegalArgumentException(
                    "Phone number is required."
            );
        }

        // Check if the customer type is selected
        // Customer type can be INDIVIDUAL or CORPORATE
        if (customer.getCustomerType() == null) {
            throw new IllegalArgumentException(
                    "Customer type is required."
            );
        }

        // Corporate customers must provide an organisation name
        // Individual customers do not need an organisation name
        if (customer.getCustomerType() == CustomerType.CORPORATE &&
                (customer.getOrganisationName() == null ||
                        customer.getOrganisationName().isBlank())) {
            throw new IllegalArgumentException(
                    "Organisation name is required."
            );
        }
    }
}