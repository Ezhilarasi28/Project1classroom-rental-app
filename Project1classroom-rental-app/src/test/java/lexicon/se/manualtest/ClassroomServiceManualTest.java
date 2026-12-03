package lexicon.se.manualtest;

import lexicon.se.model.Classroom;
import lexicon.se.service.ClassroomService;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

public class ClassroomServiceManualTest {

    public static void main(String[] args) {

        // Create the classroom service object
        ClassroomService classroomService =
                new ClassroomService();

        // Store classroom ID for database cleanup
        int classroomId = 0;

        // Generate a unique classroom name
        String roomName = "Test Room-" + UUID.randomUUID();

        try {

            // TC01: Add a valid classroom
            System.out.println("=== TC01: Add Classroom ===");

            Classroom classroom = new Classroom(
                    roomName,
                    30,
                    true
            );

            Classroom savedClassroom =
                    classroomService.addClassroom(classroom);

            classroomId = savedClassroom.getClassroomId();

            System.out.println("Classroom created: "
                    + (classroomId > 0));

            System.out.println("Classroom ID: " + classroomId);
            System.out.println("Name: " + savedClassroom.getName());


            // TC02: Reject duplicate classroom name
            testValidation("TC02: Duplicate Name", () -> {

                Classroom duplicate = new Classroom(
                        roomName,
                        20,
                        false
                );

                classroomService.addClassroom(duplicate);

            }, "Classroom name already exists.");


            // TC03: Reject empty classroom name
            testValidation("TC03: Empty Name", () -> {

                Classroom invalid = new Classroom(
                        "",
                        30,
                        true
                );

                classroomService.addClassroom(invalid);

            }, "Classroom name is required.");


            // TC04: Reject invalid capacity
            testValidation("TC04: Invalid Capacity", () -> {

                Classroom invalid = new Classroom(
                        "Invalid Room",
                        0,
                        true
                );

                classroomService.addClassroom(invalid);

            }, "Capacity must be greater than zero.");


            // TC05: Find classroom by ID
            System.out.println("\n=== TC05: Find By ID ===");

            System.out.println("Classroom found: "
                    + classroomService.findById(classroomId)
                    .isPresent());


            // TC06: Find classroom by name
            System.out.println("\n=== TC06: Find By Name ===");

            System.out.println("Classroom found: "
                    + classroomService.findByName(roomName)
                    .isPresent());


            // TC07: Retrieve all classrooms
            System.out.println("\n=== TC07: Find All Classrooms ===");

            List<Classroom> allRooms =
                    classroomService.findAllClassrooms();

            System.out.println("Total classrooms: "
                    + allRooms.size());


            // TC08: Search classrooms by capacity
            System.out.println("\n=== TC08: Search By Capacity ===");

            List<Classroom> capacityRooms =
                    classroomService.findByCapacity(25);

            // Check that all returned rooms have enough capacity
            boolean validCapacity = capacityRooms.stream()
                    .allMatch(room -> room.getCapacity() >= 25);

            // Check that the temporary room is included
            boolean testRoomFound = capacityRooms.stream()
                    .anyMatch(room -> roomName.equals(room.getName()));

            System.out.println("Matching classrooms: "
                    + capacityRooms.size());

            System.out.println("Capacity filter correct: "
                    + (validCapacity && testRoomFound));


            // TC09: Search accessible classrooms
            System.out.println("\n=== TC09: Accessible Classrooms ===");

            List<Classroom> accessibleRooms =
                    classroomService.findAccessibleClassrooms();

            // Check that all returned rooms are accessible
            boolean validAccessibility = accessibleRooms.stream()
                    .allMatch(Classroom::isAccessible);

            // Check that the temporary room is included
            boolean accessibleTestRoomFound =
                    accessibleRooms.stream()
                            .anyMatch(room ->
                                    roomName.equals(room.getName()));

            System.out.println("Accessible classrooms: "
                    + accessibleRooms.size());

            System.out.println("Accessibility filter correct: "
                    + (validAccessibility && accessibleTestRoomFound));


            // TC10: Search available classrooms
            System.out.println("\n=== TC10: Available Rooms ===");

            // Use tomorrow as the booking date
            LocalDate bookingDate =
                    LocalDate.now().plusDays(1);

            List<Classroom> availableRooms =
                    classroomService.findAvailableRooms(
                            bookingDate,
                            LocalTime.of(9, 0),
                            LocalTime.of(11, 0),
                            25,
                            List.of(),
                            true
                    );

            // Display matching classroom details
            availableRooms.forEach(room ->
                    System.out.println(
                            room.getName()
                                    + " | Capacity: "
                                    + room.getCapacity()
                    )
            );

            // Verify that the temporary room is available
            boolean availableTestRoomFound =
                    availableRooms.stream()
                            .anyMatch(room ->
                                    roomName.equals(room.getName()));

            // Verify capacity and accessibility
            boolean validAvailableRooms =
                    availableRooms.stream()
                            .allMatch(room ->
                                    room.getCapacity() >= 25
                                            && room.isAccessible());

            System.out.println("Available rooms: "
                    + availableRooms.size());

            System.out.println("Availability search correct: "
                    + (availableTestRoomFound && validAvailableRooms));


            // TC11: Reject past booking date
            testValidation("TC11: Past Booking Date", () -> {

                classroomService.findAvailableRooms(
                        LocalDate.now().minusDays(1),
                        LocalTime.of(9, 0),
                        LocalTime.of(11, 0),
                        25,
                        List.of(),
                        true
                );

            }, "Booking date cannot be in the past.");


            // TC12: Reject invalid booking time
            testValidation("TC12: Invalid Booking Time", () -> {

                classroomService.findAvailableRooms(
                        LocalDate.now().plusDays(1),
                        LocalTime.of(11, 0),
                        LocalTime.of(9, 0),
                        25,
                        List.of(),
                        true
                );

            }, "End time must be after start time.");


            // TC13: Update classroom details
            System.out.println("\n=== TC13: Update Classroom ===");

            savedClassroom.setCapacity(40);

            boolean updated =
                    classroomService.updateClassroom(savedClassroom);

            System.out.println("Updated: " + updated);

            // Retrieve the classroom to verify the update
            classroomService.findById(classroomId)
                    .ifPresent(room -> {

                        System.out.println("New capacity: "
                                + room.getCapacity());

                        System.out.println("Capacity updated: "
                                + (room.getCapacity() == 40));
                    });

        } catch (Exception e) {

            // Display unexpected errors
            System.out.println("Test failed: " + e.getMessage());
            e.printStackTrace();

        } finally {

            // TC14: Delete the temporary classroom
            System.out.println("\n=== TC14: Delete Classroom ===");

            if (classroomId > 0) {

                try {

                    boolean deleted =
                            classroomService.deleteClassroom(
                                    classroomId
                            );

                    System.out.println("Deleted: " + deleted);

                    System.out.println("Classroom still exists: "
                            + classroomService.findById(classroomId)
                            .isPresent());

                } catch (Exception e) {

                    System.out.println("Cleanup failed: "
                            + e.getMessage());
                }
            }
        }
    }

    /**
     * Reusable method for testing validation rules.
     * Runnable allows us to pass Lambda expressions.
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