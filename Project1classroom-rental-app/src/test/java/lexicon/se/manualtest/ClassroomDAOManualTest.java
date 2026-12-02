package lexicon.se.manualtest;

import lexicon.se.dao.ClassroomDAO;
import lexicon.se.dao.EquipmentDAO;
import lexicon.se.dao.impl.ClassroomDAOImpl;
import lexicon.se.dao.impl.EquipmentDAOImpl;
import lexicon.se.model.Classroom;
import lexicon.se.model.Equipment;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class ClassroomDAOManualTest {

    public static void main(String[] args) {

        ClassroomDAO classroomDAO = new ClassroomDAOImpl();
        EquipmentDAO equipmentDAO = new EquipmentDAOImpl();

        int classroomId = 0;
        int equipmentId = 0;

        String name = "Test Classroom-" + UUID.randomUUID();

        try {

            // Test 1: Save classroom
            System.out.println("=== Save Classroom Test ===");

            Classroom classroom = new Classroom(
                    name,
                    30,
                    true
            );

            Classroom savedClassroom = classroomDAO.save(classroom);

            classroomId = savedClassroom.getClassroomId();

            System.out.println("Classroom ID: " + classroomId);
            System.out.println("Name: " + savedClassroom.getName());

            // Test 2: Find by ID
            System.out.println("\n=== Find By ID Test ===");

            classroomDAO.findById(classroomId).ifPresentOrElse(
                    room -> System.out.println(room.getName()),
                    () -> System.out.println("Classroom not found")
            );

            // Test 3: Find by name
            System.out.println("\n=== Find By Name Test ===");

            classroomDAO.findByName(name).ifPresentOrElse(
                    room -> System.out.println(room.getName()),
                    () -> System.out.println("Classroom not found")
            );

            // Test 4: Find all classrooms
            System.out.println("\n=== Find All Classrooms Test ===");

            System.out.println("Total classrooms: "
                    + classroomDAO.findAll().size());

            // Test 5: Update classroom
            System.out.println("\n=== Update Classroom Test ===");

            savedClassroom.setCapacity(40);

            System.out.println("Updated: "
                    + classroomDAO.update(savedClassroom));

            classroomDAO.findById(classroomId).ifPresent(
                    room -> System.out.println(
                            "Capacity: " + room.getCapacity())
            );

            // Get existing projector equipment
            Equipment equipment = equipmentDAO.findByName("Projector")
                    .orElseThrow();

            equipmentId = equipment.getEquipmentId();

            // Test 6: Add equipment
            System.out.println("\n=== Add Equipment Test ===");

            System.out.println("Equipment added: "
                    + classroomDAO.addEquipment(
                    classroomId, equipmentId));

            equipmentDAO.findByClassroomId(classroomId)
                    .forEach(item ->
                            System.out.println(item.getName()));

            // Test 7: Search available classrooms
            System.out.println("\n=== Find Available Rooms Test ===");

            List<Classroom> availableRooms =
                    classroomDAO.findAvailableRooms(
                            LocalDate.now().plusDays(1),
                            LocalTime.of(9, 0),
                            LocalTime.of(12, 0),
                            40,
                            List.of(equipmentId),
                            true
                    );

            availableRooms.forEach(room ->
                    System.out.println(room.getName()
                            + " - Capacity: " + room.getCapacity())
            );

            int testRoomId = classroomId;

            System.out.println("Test classroom available: "
                    + availableRooms.stream().anyMatch(
                    room -> room.getClassroomId() == testRoomId));

            // Test 8: Remove equipment
            System.out.println("\n=== Remove Equipment Test ===");

            System.out.println("Equipment removed: "
                    + classroomDAO.removeEquipment(
                    classroomId, equipmentId));

            System.out.println("Remaining equipment: "
                    + equipmentDAO.findByClassroomId(classroomId).size());

        } catch (Exception e) {

            System.out.println("Test failed: " + e.getMessage());
            e.printStackTrace();

        } finally {

            // Test 9: Delete temporary classroom
            try {

                if (classroomId > 0) {

                    if (equipmentId > 0) {
                        classroomDAO.removeEquipment(
                                classroomId, equipmentId);
                    }

                    System.out.println("\n=== Delete Classroom Test ===");

                    System.out.println("Deleted: "
                            + classroomDAO.delete(classroomId));

                    System.out.println("Classroom still exists: "
                            + classroomDAO.findById(classroomId).isPresent());
                }

            } catch (Exception e) {

                System.out.println("Cleanup failed: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}