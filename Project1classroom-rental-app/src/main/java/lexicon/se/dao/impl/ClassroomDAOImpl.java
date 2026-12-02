package lexicon.se.dao.impl;

import lexicon.se.config.DatabaseConnection;
import lexicon.se.dao.ClassroomDAO;
import lexicon.se.dao.EquipmentDAO;
import lexicon.se.model.Classroom;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ClassroomDAOImpl implements ClassroomDAO {

    private final EquipmentDAO equipmentDAO = new EquipmentDAOImpl();

    // Save a new classroom
    @Override
    public Classroom save(Classroom classroom) {

        String sql = """
                INSERT INTO classroom
                (classroom_name, capacity, is_accessible)
                VALUES (?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(
                     sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, classroom.getName());
            statement.setInt(2, classroom.getCapacity());
            statement.setBoolean(3, classroom.isAccessible());

            statement.executeUpdate();

            try (ResultSet result = statement.getGeneratedKeys()) {
                if (result.next()) {
                    classroom.setClassroomId(result.getInt(1));
                }
            }

            return classroom;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to save classroom", e);
        }
    }

    // Find a classroom by ID
    @Override
    public Optional<Classroom> findById(int classroomId) {

        String sql = "SELECT * FROM classroom WHERE classroom_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, classroomId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapClassroom(result));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find classroom by ID", e);
        }
    }

    // Find a classroom by name
    @Override
    public Optional<Classroom> findByName(String name) {

        String sql = "SELECT * FROM classroom WHERE classroom_name = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, name);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapClassroom(result));
                }
            }

            return Optional.empty();

        } catch (SQLException e) {
            throw new RuntimeException("Failed to find classroom by name", e);
        }
    }

    // Retrieve all classrooms
    @Override
    public List<Classroom> findAll() {

        List<Classroom> classrooms = new ArrayList<>();

        String sql = "SELECT * FROM classroom";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                classrooms.add(mapClassroom(result));
            }

            return classrooms;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to load classrooms", e);
        }
    }

    // Search available classrooms using Stream API
    @Override
    public List<Classroom> findAvailableRooms(
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            int capacity,
            List<Integer> equipmentIds,
            boolean accessible) {

        // Validate search details
        if (date == null || startTime == null || endTime == null) {
            throw new IllegalArgumentException("Date and time are required");
        }

        if (!startTime.isBefore(endTime)) {
            throw new IllegalArgumentException("Invalid time range");
        }

        if (capacity < 0) {
            throw new IllegalArgumentException("Invalid capacity");
        }

        // Get classrooms from the database
        List<Classroom> classrooms = findAll();

        return classrooms.stream()

                // Check minimum capacity
                .filter(room -> room.getCapacity() >= capacity)

                // Check accessibility
                .filter(room -> !accessible || room.isAccessible())

                // Check required equipment
                .filter(room -> hasRequiredEquipment(room, equipmentIds))

                // Check booking availability
                .filter(room -> isRoomAvailable(
                        room.getClassroomId(),
                        date,
                        startTime,
                        endTime))

                .toList();
    }

    // Check whether the room has all required equipment
    private boolean hasRequiredEquipment(
            Classroom classroom,
            List<Integer> equipmentIds) {

        if (equipmentIds == null || equipmentIds.isEmpty()) {
            return true;
        }

        return equipmentIds.stream()
                .allMatch(id -> classroom.getEquipment()
                        .stream()
                        .anyMatch(equipment ->
                                equipment.getEquipmentId() == id));
    }

    // Check whether the room is already booked
    private boolean isRoomAvailable(
            int classroomId,
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime) {

        String sql = """
                SELECT booking_id FROM booking
                WHERE classroom_id = ?
                AND booking_date = ?
                AND start_time < ?
                AND end_time > ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, classroomId);
            statement.setDate(2, Date.valueOf(date));
            statement.setTime(3, Time.valueOf(endTime));
            statement.setTime(4, Time.valueOf(startTime));

            try (ResultSet result = statement.executeQuery()) {

                // No overlapping booking means the room is available
                return !result.next();
            }

        } catch (SQLException e) {
            throw new RuntimeException("Failed to check room availability", e);
        }
    }

    // Update classroom details
    @Override
    public boolean update(Classroom classroom) {

        String sql = """
                UPDATE classroom
                SET classroom_name = ?,
                    capacity = ?,
                    is_accessible = ?
                WHERE classroom_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, classroom.getName());
            statement.setInt(2, classroom.getCapacity());
            statement.setBoolean(3, classroom.isAccessible());
            statement.setInt(4, classroom.getClassroomId());

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to update classroom", e);
        }
    }

    // Delete a classroom
    @Override
    public boolean delete(int classroomId) {

        String sql = "DELETE FROM classroom WHERE classroom_id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, classroomId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete classroom", e);
        }
    }

    // Assign equipment to a classroom
    @Override
    public boolean addEquipment(int classroomId, int equipmentId) {

        String sql = """
                INSERT INTO classroom_equipment
                (classroom_id, equipment_id)
                VALUES (?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, classroomId);
            statement.setInt(2, equipmentId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to assign equipment", e);
        }
    }

    // Remove equipment from a classroom
    @Override
    public boolean removeEquipment(int classroomId, int equipmentId) {

        String sql = """
                DELETE FROM classroom_equipment
                WHERE classroom_id = ?
                AND equipment_id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, classroomId);
            statement.setInt(2, equipmentId);

            return statement.executeUpdate() > 0;

        } catch (SQLException e) {
            throw new RuntimeException("Failed to remove equipment", e);
        }
    }

    // Convert SQL records into Classroom objects
    private Classroom mapClassroom(ResultSet result)
            throws SQLException {

        Classroom classroom = new Classroom(
                result.getInt("classroom_id"),
                result.getString("classroom_name"),
                result.getInt("capacity"),
                result.getBoolean("is_accessible")
        );

        classroom.setEquipment(
                equipmentDAO.findByClassroomId(
                        classroom.getClassroomId())
        );

        return classroom;
    }
}