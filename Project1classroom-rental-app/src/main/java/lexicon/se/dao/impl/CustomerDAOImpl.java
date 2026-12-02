package lexicon.se.dao.impl;
import lexicon.se.config.DatabaseConnection;
import lexicon.se.dao.CustomerDAO;
import lexicon.se.enums.CustomerType;
import lexicon.se.model.Customer;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class CustomerDAOImpl implements CustomerDAO {
    //Register a new customer
    @Override
    public Customer save(Customer customer) {
        String sql = """
                INSERT INTO customers
                (customer_type, name, email, phone, organisation_name)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, customer.getCustomerType().name());
            statement.setString(2, customer.getName());
            statement.setString(3, customer.getEmail());
            statement.setString(4, customer.getPhone());
            statement.setString(5, customer.getOrganisationName());

            statement.executeUpdate();

            // Get the generated customer ID
            try (ResultSet result = statement.getGeneratedKeys()) {
                if (result.next()) {
                    customer.setCustomerId(result.getInt(1));
                } else {
                    throw new SQLException("Customer ID not generated");
                }
            }

            return customer;

        }catch (SQLException e){
            throw new RuntimeException("Failed to save customer",e);

        }
    }
    // Find a customer by ID
    @Override
    public Optional<Customer> findById(int customerId) {

        String sql = "SELECT * FROM customers WHERE customer_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(mapCustomer(result));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find customer", e);
        }
    }

    // Find a customer by email
    @Override
    public Optional<Customer> findByEmail(String email) {

        String sql = "SELECT * FROM customers WHERE email = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return Optional.of(mapCustomer(result));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find customer by email", e);
        }
    }

    // Get all customers
    @Override
    public List<Customer> findAll() {

        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT * FROM customers";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                customers.add(mapCustomer(result));
            }

            return customers;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load customers", e);
        }
    }

    // Update customer details
    @Override
    public boolean update(Customer customer) {

        String sql = """
            UPDATE customers
            SET customer_type = ?, name = ?, email = ?,
                phone = ?, organisation_name = ?
            WHERE customer_id = ?
            """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, customer.getCustomerType().name());
            statement.setString(2, customer.getName());
            statement.setString(3, customer.getEmail());
            statement.setString(4, customer.getPhone());
            statement.setString(5, customer.getOrganisationName());
            statement.setInt(6, customer.getCustomerId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update customer", e);
        }
    }

    // Delete a customer by ID
    @Override
    public boolean delete(int customerId) {

        String sql = "DELETE FROM customers WHERE customer_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete customer", e);
        }
    }

    // Convert a database record into a Customer object
    private Customer mapCustomer(ResultSet result) throws SQLException {

        return new Customer(
                result.getInt("customer_id"),
                CustomerType.valueOf(result.getString("customer_type")),
                result.getString("name"),
                result.getString("email"),
                result.getString("phone"),
                result.getString("organisation_name")
        );
    }
}
