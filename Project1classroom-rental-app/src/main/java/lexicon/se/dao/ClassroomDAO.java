package lexicon.se.dao;

import lexicon.se.model.Classroom;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

public interface ClassroomDAO {

    // Add a new classroom
    Classroom save(Classroom classroom);

    // Find a classroom by ID
    Optional<Classroom> findById(int classroomId);

    // Find a classroom by name
    Optional<Classroom> findByName(String name);

    // Retrieve all classrooms
    List<Classroom> findAll();

    // Search for available classrooms
    List<Classroom> findAvailableRooms(
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            int capacity,
            List<Integer> equipmentIds,
            boolean accessible
    );

    // Update classroom details
    boolean update(Classroom classroom);

    // Delete a classroom
    boolean delete(int classroomId);

    // Assign equipment to a classroom
    boolean addEquipment(int classroomId, int equipmentId);

    // Remove equipment from a classroom
    boolean removeEquipment(int classroomId, int equipmentId);
}