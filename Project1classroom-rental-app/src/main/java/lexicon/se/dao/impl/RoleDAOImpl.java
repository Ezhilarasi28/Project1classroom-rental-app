package lexicon.se.dao.impl;
import lexicon.se.config.DatabaseConnection;
import lexicon.se.dao.RoleDAO;
import lexicon.se.enums.RoleType;
import lexicon.se.model.Role;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;


public class RoleDAOImpl  implements RoleDAO {

    //find a role by ID
    @Override
    public Optional<Role> findById(int roleId) {
        String sql = "SELECT * FROM roles WHERE role_id = ?";
        try(Connection connection = DatabaseConnection.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql)){
            statement.setInt(1,roleId);
            try(ResultSet result =statement.executeQuery()){
                if (result.next()){
                    return Optional.of( mapRole(result));
                }
            }
        return Optional.empty();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find role by ID", e);
        }
    }
    // Find a role by name
    @Override
    public Optional<Role> findByName(RoleType roleName) {

        String sql = "SELECT * FROM role WHERE role_name = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, roleName.name());

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapRole(result));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find role by name", e);
        }
    }

    // Retrieve all roles
    @Override
    public List<Role> findAll() {

        List<Role> roles = new ArrayList<>();
        String sql = "SELECT * FROM role";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                roles.add(mapRole(result));
            }

            return roles;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load roles", e);
        }
    }

    // Convert a database record into a Role object
    private Role mapRole(ResultSet result) throws SQLException {

        return new Role(
                result.getInt("role_id"),
                RoleType.valueOf(result.getString("role_name"))
        );
    }
}
