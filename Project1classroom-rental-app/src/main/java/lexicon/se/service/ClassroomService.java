package lexicon.se.service;

import lexicon.se.dao.ClassroomDAO;
import lexicon.se.dao.impl.ClassroomDAOImpl;
import lexicon.se.model.Classroom;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;
import lexicon.se.dao.BookingDAO;
import lexicon.se.dao.impl.BookingDAOImpl;


public class ClassroomService {

    // DAO reference for database operations
    private final ClassroomDAO classroomDAO;
    private final BookingDAO bookingDAO;

    // Initialise the ClassroomDAO
    public ClassroomService() {

        this.classroomDAO = new ClassroomDAOImpl();
        this.bookingDAO = new BookingDAOImpl();
    }

    /*
      Adds a new classroom after validation.
     */
    public Classroom addClassroom(Classroom classroom) {

        // Validate classroom details
        validateClassroom(classroom);

        // Prevent duplicate classroom names
        if (classroomDAO.findByName(classroom.getName()).isPresent()) {
            throw new IllegalArgumentException(
                    "Classroom name already exists."
            );
        }

        // Save the classroom in the database
        return classroomDAO.save(classroom);
    }

    /*
      Finds a classroom using its ID.
     */
    public Optional<Classroom> findById(int classroomId) {
        return classroomDAO.findById(classroomId);
    }

    /*
      Finds a classroom using its name.
     */
    public Optional<Classroom> findByName(String name) {
        return classroomDAO.findByName(name);
    }

    /*
      Retrieves all classrooms from the database.
     */
    public List<Classroom> findAllClassrooms() {
        return classroomDAO.findAll();
    }

    /*
      Finds classrooms with the required capacity.
      Uses Stream API and Lambda expressions.
     */
    public List<Classroom> findByCapacity(int capacity) {

        // Capacity must be greater than zero
        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be greater than zero."
            );
        }

        // Filter classrooms based on capacity
        return classroomDAO.findAll()
                .stream()
                .filter(room -> room.getCapacity() >= capacity)
                .toList();
    }

    /*
      Finds classrooms that are accessible.
     */
    public List<Classroom> findAccessibleClassrooms() {

        // Filter accessible classrooms using a method reference
        return classroomDAO.findAll()
                .stream()
                .filter(Classroom::isAccessible)
                .toList();
    }

    /*
      Searches for available classrooms based on date, time, capacity, equipment and accessibility.
     */
    public List<Classroom> findAvailableRooms(
            LocalDate date,
            LocalTime startTime,
            LocalTime endTime,
            int capacity,
            List<Integer> equipmentIds,
            boolean accessible) {

        // Validate the search date
        if (date == null) {
            throw new IllegalArgumentException(
                    "Booking date is required."
            );
        }

        // Prevent searching for past dates
        if (date.isBefore(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Booking date cannot be in the past."
            );
        }

        // Validate start and end times
        if (startTime == null || endTime == null) {
            throw new IllegalArgumentException(
                    "Start time and end time are required."
            );
        }

        // End time must be after start time
        if (!endTime.isAfter(startTime)) {
            throw new IllegalArgumentException(
                    "End time must be after start time."
            );
        }

        // Validate required capacity
        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be greater than zero."
            );
        }

        // Use an empty list if no equipment is required
        if (equipmentIds == null) {
            equipmentIds = List.of();
        }

        // Search available classrooms using the DAO
        return classroomDAO.findAvailableRooms(
                date,
                startTime,
                endTime,
                capacity,
                equipmentIds,
                accessible
        );
    }

    /*
      Updates an existing classroom.
     */
    public boolean updateClassroom(Classroom classroom) {

        // Validate classroom details
        validateClassroom(classroom);

        // Check if the classroom exists
        if (classroomDAO.findById(
                classroom.getClassroomId()).isEmpty()) {

            throw new IllegalArgumentException(
                    "Classroom not found."
            );
        }

        // Check if another classroom has the same name
        Optional<Classroom> existingClassroom =
                classroomDAO.findByName(classroom.getName());

        if (existingClassroom.isPresent() &&
                existingClassroom.get().getClassroomId()
                        != classroom.getClassroomId()) {

            throw new IllegalArgumentException(
                    "Classroom name already exists."
            );
        }

        // Update classroom details in the database
        return classroomDAO.update(classroom);
    }

    /*
      Deletes a classroom using its ID.
     */
    public boolean deleteClassroom(int classroomId) {

        // Check whether the classroom exists
        if (classroomDAO.findById(classroomId).isEmpty()) {
            throw new IllegalArgumentException(
                    "Classroom not found.");
        }

        // Prevent deletion if the classroom has bookings
        if (!bookingDAO.findByClassroomId(classroomId).isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot delete classroom. It has existing bookings.");
        }

        // Delete the classroom if there are no bookings
        return classroomDAO.delete(classroomId);

    }

    /*
      Assigns equipment to an existing classroom.
     */
    public boolean addEquipment(
            int classroomId, int equipmentId) {

        // Check if the classroom exists
        if (classroomDAO.findById(classroomId).isEmpty()) {
            throw new IllegalArgumentException(
                    "Classroom not found."
            );
        }

        // Validate equipment ID
        if (equipmentId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid equipment ID."
            );
        }

        // Assign equipment using the DAO
        return classroomDAO.addEquipment(
                classroomId, equipmentId
        );
    }

    /*
      Removes equipment from a classroom.
     */
    public boolean removeEquipment(
            int classroomId, int equipmentId) {

        // Check if the classroom exists
        if (classroomDAO.findById(classroomId).isEmpty()) {
            throw new IllegalArgumentException(
                    "Classroom not found."
            );
        }

        // Validate equipment ID
        if (equipmentId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid equipment ID."
            );
        }

        // Remove equipment using the DAO
        return classroomDAO.removeEquipment(
                classroomId, equipmentId
        );
    }

    /*
      Validates classroom details before saving
      or updating the classroom.
     */
    private void validateClassroom(Classroom classroom) {

        // Check if the classroom object is null
        if (classroom == null) {
            throw new IllegalArgumentException(
                    "Classroom cannot be null."
            );
        }

        // Check if the classroom name is empty
        if (classroom.getName() == null ||
                classroom.getName().isBlank()) {

            throw new IllegalArgumentException(
                    "Classroom name is required."
            );
        }

        // Check if the classroom capacity is valid
        if (classroom.getCapacity() <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be greater than zero."
            );
        }
    }
}