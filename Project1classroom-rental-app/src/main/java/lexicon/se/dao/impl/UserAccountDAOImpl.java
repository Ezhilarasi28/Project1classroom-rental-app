package lexicon.se.dao.impl;

import lexicon.se.config.DatabaseConnection;
import lexicon.se.dao.CustomerDAO;
import lexicon.se.dao.RoleDAO;
import lexicon.se.dao.UserAccountDAO;
import lexicon.se.model.Customer;
import lexicon.se.model.Role;
import lexicon.se.model.UserAccount;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class UserAccountDAOImpl implements UserAccountDAO {

    // Reuse existing DAO classes
    private final CustomerDAO customerDAO = new CustomerDAOImpl();
    private final RoleDAO roleDAO = new RoleDAOImpl();

    // Register a new user
    @Override
    public UserAccount save(UserAccount userAccount) {

        String sql = """
                INSERT INTO user_account
                (customer_id, role_id, full_name, email, password_hash)
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            setUserDetails(statement, userAccount);

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    userAccount.setUserId(keys.getInt(1));
                }
            }

            return userAccount;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to save user account", e);
        }
    }

    // Find a user by ID
    @Override
    public Optional<UserAccount> findById(int userId) {

        String sql = "SELECT * FROM user_account WHERE user_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapUserAccount(result));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user by ID", e);
        }
    }

    // Find a user by email during login
    @Override
    public Optional<UserAccount> findByEmail(String email) {

        String sql = "SELECT * FROM user_account WHERE email = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, email);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapUserAccount(result));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user by email", e);
        }
    }

    // Find all users linked to a customer
    @Override
    public List<UserAccount> findByCustomerId(int customerId) {

        List<UserAccount> users = new ArrayList<>();

        String sql = """
                SELECT * FROM user_account
                WHERE customer_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, customerId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    users.add(mapUserAccount(result));
                }
            }

            return users;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find customer users", e);
        }
    }

    // Retrieve all user accounts
    @Override
    public List<UserAccount> findAll() {

        List<UserAccount> users = new ArrayList<>();

        String sql = "SELECT * FROM user_account";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                users.add(mapUserAccount(result));
            }

            return users;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load user accounts", e);
        }
    }

    // Update user account details
    @Override
    public boolean update(UserAccount userAccount) {

        String sql = """
                UPDATE user_account
                SET customer_id = ?, role_id = ?,
                    full_name = ?, email = ?, password_hash = ?
                WHERE user_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            setUserDetails(statement, userAccount);

            statement.setInt(6, userAccount.getUserId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update user account", e);
        }
    }

    // Delete a user account
    @Override
    public boolean delete(int userId) {

        String sql = "DELETE FROM user_account WHERE user_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete user account", e);
        }
    }

    // Set values for INSERT and UPDATE
    private void setUserDetails(
            PreparedStatement statement,
            UserAccount userAccount) throws SQLException {

        // Admin may not have a customer ID
        if (userAccount.getCustomer() == null) {
            statement.setNull(1, Types.INTEGER);
        } else {
            statement.setInt(1,
                    userAccount.getCustomer().getCustomerId());
        }

        statement.setInt(2, userAccount.getRole().getRoleId());
        statement.setString(3, userAccount.getFullName());
        statement.setString(4, userAccount.getEmail());
        statement.setString(5, userAccount.getPasswordHash());
    }

    // Convert a database record into a UserAccount object
    private UserAccount mapUserAccount(ResultSet result)
            throws SQLException {

        int customerId = result.getInt("customer_id");

        Customer customer = null;

        // Load customer only when customer_id is not NULL
        if (!result.wasNull()) {
            customer = customerDAO.findById(customerId)
                    .orElseThrow(() ->
                            new IllegalStateException("Customer not found"));
        }

        // Load the user role
        Role role = roleDAO.findById(result.getInt("role_id"))
                .orElseThrow(() ->
                        new IllegalStateException("Role not found"));

        return new UserAccount(
                result.getInt("user_id"),
                customer,
                role,
                result.getString("full_name"),
                result.getString("email"),
                result.getString("password_hash")
        );
    }
}