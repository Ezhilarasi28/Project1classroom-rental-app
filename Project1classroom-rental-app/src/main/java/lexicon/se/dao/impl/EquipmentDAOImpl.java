package lexicon.se.dao.impl;

import lexicon.se.config.DatabaseConnection;
import lexicon.se.dao.EquipmentDAO;
import lexicon.se.model.Equipment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class EquipmentDAOImpl implements EquipmentDAO {

    // Add new equipment
    @Override
    public Equipment save(Equipment equipment) {

        String sql = "INSERT INTO equipment (equipment_name) VALUES (?)";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, equipment.getName());

            statement.executeUpdate();

            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (keys.next()) {
                    equipment.setEquipmentId(keys.getInt(1));
                }
            }

            return equipment;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to save equipment", e);
        }
    }

    // Find equipment by ID
    @Override
    public Optional<Equipment> findById(int equipmentId) {

        String sql = "SELECT * FROM equipment WHERE equipment_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, equipmentId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapEquipment(result));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find equipment by ID", e);
        }
    }

    // Find equipment by name
    @Override
    public Optional<Equipment> findByName(String name) {

        String sql = "SELECT * FROM equipment WHERE equipment_name = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapEquipment(result));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find equipment by name", e);
        }
    }

    // Retrieve all equipment
    @Override
    public List<Equipment> findAll() {

        List<Equipment> equipmentList = new ArrayList<>();

        String sql = "SELECT * FROM equipment";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                equipmentList.add(mapEquipment(result));
            }

            return equipmentList;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load equipment", e);
        }
    }

    // Find equipment available in a classroom
    @Override
    public List<Equipment> findByClassroomId(int classroomId) {

        List<Equipment> equipmentList = new ArrayList<>();

        String sql = """
                SELECT e.equipment_id, e.equipment_name
                FROM equipment e
                INNER JOIN classroom_equipment ce
                ON e.equipment_id = ce.equipment_id
                WHERE ce.classroom_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, classroomId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    equipmentList.add(mapEquipment(result));
                }
            }

            return equipmentList;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load classroom equipment", e);
        }
    }

    // Update equipment details
    @Override
    public boolean update(Equipment equipment) {

        String sql = """
                UPDATE equipment
                SET equipment_name = ?
                WHERE equipment_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, equipment.getName());
            statement.setInt(2, equipment.getEquipmentId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update equipment", e);
        }
    }

    // Delete equipment
    @Override
    public boolean delete(int equipmentId) {

        String sql = "DELETE FROM equipment WHERE equipment_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, equipmentId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete equipment", e);
        }
    }

    // Convert a database record into an Equipment object
    private Equipment mapEquipment(ResultSet result)
            throws SQLException {

        return new Equipment(
                result.getInt("equipment_id"),
                result.getString("equipment_name")
        );
    }
}