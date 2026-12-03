package lexicon.se.service;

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

import java.util.Optional;

/*
 Handles user registration and login.
 */
public class AuthService {

    private final CustomerService customerService;
    private final CustomerDAO customerDAO;
    private final UserAccountDAO userAccountDAO;
    private final RoleDAO roleDAO;

    // Initialise the required service and DAO objects
    public AuthService() {
        this.customerService = new CustomerService();
        this.customerDAO = new CustomerDAOImpl();
        this.userAccountDAO = new UserAccountDAOImpl();
        this.roleDAO = new RoleDAOImpl();
    }

    /*
      Registers a new customer and creates a user account.
     */
    public UserAccount register(Customer customer, String password) {

        // Check if the customer object is null
        if (customer == null) {
            throw new IllegalArgumentException(
                    "Customer cannot be null."
            );
        }

        // Validate the password
        validatePassword(password);

        // Check if the user email already exists
        if (userAccountDAO.findByEmail(customer.getEmail()).isPresent()) {
            throw new IllegalArgumentException(
                    "User email already exists."
            );
        }

        // Check if the customer type is selected
        if (customer.getCustomerType() == null) {
            throw new IllegalArgumentException(
                    "Customer type is required."
            );
        }

        // Select the role based on the customer type
        RoleType roleType;

        if (customer.getCustomerType() == CustomerType.CORPORATE) {
            roleType = RoleType.COMPANY_USER;
        } else {
            roleType = RoleType.INDIVIDUAL_USER;
        }

        // Find the existing role in the database
        Role role = roleDAO.findByName(roleType)
                .orElseThrow(() -> new IllegalStateException(
                        "Role not found."
                ));

        // Validate and save the customer
        Customer savedCustomer =
                customerService.registerCustomer(customer);

        try {

            // Create a user account for the registered customer
            UserAccount user = new UserAccount(
                    savedCustomer,
                    role,
                    savedCustomer.getName(),
                    savedCustomer.getEmail(),
                    password
            );

            // Save and return the user account
            return userAccountDAO.save(user);

        } catch (RuntimeException e) {

            // Remove the customer if account creation fails
            try {
                if (!customerDAO.delete(savedCustomer.getCustomerId())) {
                    e.addSuppressed(new IllegalStateException(
                            "Customer cleanup failed."
                    ));
                }
            } catch (RuntimeException cleanupError) {
                e.addSuppressed(cleanupError);
            }

            throw e;
        }
    }

    /*
      Checks the email and password during login.
     */
    public UserAccount login(String email, String password) {

        // Check if the email is empty
        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException(
                    "Email is required."
            );
        }

        // Check if the password is empty
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Password is required."
            );
        }

        // Find the user account using the email
        Optional<UserAccount> result =
                userAccountDAO.findByEmail(email);

        // Check if the user exists
        if (result.isEmpty()) {
            throw new IllegalArgumentException(
                    "Invalid email or password."
            );
        }

        // Get the user account from Optional
        UserAccount user = result.get();

        // Compare the entered password with the stored password
        if (!password.equals(user.getPassword())) {
            throw new IllegalArgumentException(
                    "Invalid email or password."
            );
        }

        // Return the user after successful login
        return user;
    }

    /*
      Validates the password during registration.
     */
    private void validatePassword(String password) {

        // Check if the password is empty
        if (password == null || password.isBlank()) {
            throw new IllegalArgumentException(
                    "Password is required."
            );
        }

        // Password must contain at least 6 characters
        if (password.length() < 6) {
            throw new IllegalArgumentException(
                    "Password must contain at least 6 characters."
            );
        }
    }
}