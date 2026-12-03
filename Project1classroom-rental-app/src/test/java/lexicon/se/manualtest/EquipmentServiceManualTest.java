package lexicon.se.manualtest;

import lexicon.se.model.Equipment;
import lexicon.se.model.Classroom;
import lexicon.se.service.EquipmentService;
import lexicon.se.service.ClassroomService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class EquipmentServiceManualTest {

    public static void main(String[] args) {

        // Create service objects
        EquipmentService equipmentService =
                new EquipmentService();

        ClassroomService classroomService =
                new ClassroomService();

        // Store IDs for database cleanup
        int equipmentId = 0;
        int classroomId = 0;

        // Track equipment assignment
        boolean equipmentAssigned = false;

        // Generate unique names for testing
        String equipmentName =
                "Test Equipment-" + UUID.randomUUID();

        String classroomName =
                "Test Room-" + UUID.randomUUID();

        try {

            // TC01: Add valid equipment
            System.out.println("=== TC01: Add Equipment ===");

            Equipment equipment =
                    new Equipment(equipmentName);

            Equipment savedEquipment =
                    equipmentService.addEquipment(equipment);

            equipmentId = savedEquipment.getEquipmentId();

            System.out.println("Equipment created: "
                    + (equipmentId > 0));

            System.out.println("Equipment ID: " + equipmentId);
            System.out.println("Name: "
                    + savedEquipment.getName());


            // TC02: Reject duplicate equipment name
            testValidation("TC02: Duplicate Name", () -> {

                equipmentService.addEquipment(
                        new Equipment(equipmentName)
                );

            }, "Equipment name already exists.");


            // TC03: Reject empty equipment name
            testValidation("TC03: Empty Name", () -> {

                equipmentService.addEquipment(
                        new Equipment("")
                );

            }, "Equipment name is required.");


            // TC04: Reject null equipment
            testValidation("TC04: Null Equipment", () -> {

                equipmentService.addEquipment(null);

            }, "Equipment cannot be null.");


            // TC05: Find equipment by ID
            System.out.println("\n=== TC05: Find By ID ===");

            System.out.println("Equipment found: "
                    + equipmentService.findById(equipmentId)
                    .isPresent());


            // TC06: Find equipment by name
            System.out.println("\n=== TC06: Find By Name ===");

            System.out.println("Equipment found: "
                    + equipmentService.findByName(equipmentName)
                    .isPresent());


            // TC07: Retrieve all equipment
            System.out.println("\n=== TC07: Find All Equipment ===");

            List<Equipment> allEquipment =
                    equipmentService.findAllEquipment();

            System.out.println("Total equipment: "
                    + allEquipment.size());

            // Check that the temporary equipment is included
            boolean equipmentFound = allEquipment.stream()
                    .anyMatch(item ->
                            equipmentName.equals(item.getName()));

            System.out.println("Test equipment found: "
                    + equipmentFound);


            // TC08: Update equipment
            System.out.println("\n=== TC08: Update Equipment ===");

            String updatedName = "Updated-" + equipmentName;

            savedEquipment.setName(updatedName);

            boolean updated =
                    equipmentService.updateEquipment(savedEquipment);

            System.out.println("Updated: " + updated);

            // Verify updated equipment name
            equipmentService.findById(equipmentId)
                    .ifPresent(item -> {

                        System.out.println("New name: "
                                + item.getName());

                        System.out.println("Name updated: "
                                + updatedName.equals(item.getName()));
                    });


            // TC09: Assign equipment to a classroom
            System.out.println("\n=== TC09: Assign Equipment ===");

            // Create a temporary classroom
            Classroom classroom = new Classroom(
                    classroomName,
                    30,
                    true
            );

            Classroom savedClassroom =
                    classroomService.addClassroom(classroom);

            classroomId = savedClassroom.getClassroomId();

            // Assign temporary equipment to temporary classroom
            equipmentAssigned =
                    classroomService.addEquipment(
                            classroomId,
                            equipmentId
                    );

            System.out.println("Equipment assigned: "
                    + equipmentAssigned);


            // TC10: Find equipment assigned to a classroom
            System.out.println(
                    "\n=== TC10: Find Classroom Equipment ==="
            );

            List<Equipment> classroomEquipment =
                    equipmentService.findByClassroomId(classroomId);

            // Verify that assigned equipment is returned
            boolean assignedEquipmentFound =
                    classroomEquipment.stream()
                            .anyMatch(item ->
                                    updatedName.equals(item.getName()));

            System.out.println("Assigned equipment found: "
                    + assignedEquipmentFound);


            // TC11: Search available classrooms by equipment
            System.out.println(
                    "\n=== TC11: Search By Equipment ==="
            );

            List<Classroom> matchingRooms =
                    classroomService.findAvailableRooms(
                            LocalDate.now().plusDays(1),
                            LocalTime.of(9, 0),
                            LocalTime.of(11, 0),
                            25,
                            List.of(equipmentId),
                            true
                    );

            // Display matching classrooms
            matchingRooms.forEach(room ->
                    System.out.println(
                            "Matching room: " + room.getName()
                    )
            );

            // Check that only the temporary room is returned
            boolean correctRoomFound =
                    matchingRooms.size() == 1
                            && matchingRooms.stream()
                            .anyMatch(room ->
                                    classroomName.equals(room.getName()));

            System.out.println("Equipment search correct: "
                    + correctRoomFound);


            // TC12: Remove equipment from classroom
            System.out.println(
                    "\n=== TC12: Remove Equipment ==="
            );

            boolean removed =
                    classroomService.removeEquipment(
                            classroomId,
                            equipmentId
                    );

            System.out.println("Equipment removed: " + removed);

            if (removed) {
                equipmentAssigned = false;
            }

            // Verify that equipment is no longer assigned
            boolean stillAssigned =
                    equipmentService.findByClassroomId(classroomId)
                            .stream()
                            .anyMatch(item ->
                                    updatedName.equals(item.getName()));

            System.out.println("Equipment still assigned: "
                    + stillAssigned);

            // Verify that the room no longer matches the search
            List<Classroom> roomsAfterRemoval =
                    classroomService.findAvailableRooms(
                            LocalDate.now().plusDays(1),
                            LocalTime.of(9, 0),
                            LocalTime.of(11, 0),
                            25,
                            List.of(equipmentId),
                            true
                    );

            System.out.println("Search after removal correct: "
                    + roomsAfterRemoval.isEmpty());


        } catch (Exception e) {

            // Display unexpected errors
            System.out.println("Test failed: " + e.getMessage());
            e.printStackTrace();

        } finally {

            // Remove temporary equipment assignment if needed
            if (equipmentAssigned) {

                try {

                    System.out.println(
                            "Equipment assignment cleanup: "
                                    + classroomService.removeEquipment(
                                    classroomId,
                                    equipmentId
                            )
                    );

                } catch (Exception e) {

                    System.out.println(
                            "Assignment cleanup failed: "
                                    + e.getMessage()
                    );
                }
            }


            // TC13: Delete temporary equipment
            System.out.println(
                    "\n=== TC13: Delete Equipment ==="
            );

            if (equipmentId > 0) {

                try {

                    boolean deleted =
                            equipmentService.deleteEquipment(
                                    equipmentId
                            );

                    System.out.println("Equipment deleted: "
                            + deleted);

                    System.out.println("Equipment still exists: "
                            + equipmentService.findById(equipmentId)
                            .isPresent());

                } catch (Exception e) {

                    System.out.println(
                            "Equipment cleanup failed: "
                                    + e.getMessage()
                    );
                }
            }


            // Delete temporary classroom
            System.out.println("\n=== Classroom Cleanup ===");

            if (classroomId > 0) {

                try {

                    boolean deleted =
                            classroomService.deleteClassroom(
                                    classroomId
                            );

                    System.out.println("Classroom deleted: "
                            + deleted);

                    System.out.println("Classroom still exists: "
                            + classroomService.findById(classroomId)
                            .isPresent());

                } catch (Exception e) {

                    System.out.println(
                            "Classroom cleanup failed: "
                                    + e.getMessage()
                    );
                }
            }
        }
    }

    /**
     * Reusable method for testing validation rules.
     * Runnable allows us to use Lambda expressions.
     */
    private static void testValidation(
            String testName,
            Runnable test,
            String expectedMessage) {

        System.out.println("\n=== " + testName + " ===");

        try {

            // Execute the test action
            test.run();

            // Invalid information should not be accepted
            System.out.println("FAIL: Invalid data accepted");

        } catch (IllegalArgumentException e) {

            // Compare expected and actual error messages
            if (expectedMessage.equals(e.getMessage())) {

                System.out.println("PASS: " + e.getMessage());

            } else {

                System.out.println("FAIL: " + e.getMessage());
            }
        }
    }
}
