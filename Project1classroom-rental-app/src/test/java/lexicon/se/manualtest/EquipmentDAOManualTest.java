package lexicon.se.manualtest;

import lexicon.se.dao.EquipmentDAO;
import lexicon.se.dao.impl.EquipmentDAOImpl;
import lexicon.se.model.Equipment;

import java.util.UUID;

public class EquipmentDAOManualTest {

    public static void main(String[] args) {

        EquipmentDAO equipmentDAO = new EquipmentDAOImpl();

        int equipmentId = 0;

        String name = "Test Equipment-" + UUID.randomUUID();

        try {

            // Test 1: Save equipment
            System.out.println("=== Save Equipment Test ===");

            Equipment equipment = new Equipment(name);

            Equipment savedEquipment = equipmentDAO.save(equipment);

            equipmentId = savedEquipment.getEquipmentId();

            System.out.println("Equipment ID: " + equipmentId);
            System.out.println("Name: " + savedEquipment.getName());

            // Test 2: Find by ID
            System.out.println("\n=== Find By ID Test ===");

            equipmentDAO.findById(equipmentId).ifPresentOrElse(
                    result -> System.out.println(result.getName()),
                    () -> System.out.println("Equipment not found")
            );

            // Test 3: Find by name
            System.out.println("\n=== Find By Name Test ===");

            equipmentDAO.findByName(name).ifPresentOrElse(
                    result -> System.out.println(result.getName()),
                    () -> System.out.println("Equipment not found")
            );

            // Test 4: Find all equipment
            System.out.println("\n=== Find All Equipment Test ===");

            equipmentDAO.findAll().forEach(result ->
                    System.out.println(result.getEquipmentId()
                            + " - " + result.getName())
            );

            // Test 5: Find equipment by classroom ID
            System.out.println("\n=== Find By Classroom ID Test ===");

            equipmentDAO.findByClassroomId(1).forEach(result ->
                    System.out.println(result.getName())
            );

            // Test 6: Update equipment
            System.out.println("\n=== Update Equipment Test ===");

            savedEquipment.setName("Updated-" + name);

            boolean updated = equipmentDAO.update(savedEquipment);

            System.out.println("Updated: " + updated);

            equipmentDAO.findById(equipmentId).ifPresent(
                    result -> System.out.println(result.getName())
            );

        } catch (Exception e) {

            System.out.println("Test failed: " + e.getMessage());
            e.printStackTrace();

        } finally {

            // Test 7: Delete temporary equipment
            try {

                if (equipmentId > 0) {

                    System.out.println("\n=== Delete Equipment Test ===");

                    System.out.println("Deleted: "
                            + equipmentDAO.delete(equipmentId));

                    System.out.println("Equipment still exists: "
                            + equipmentDAO.findById(equipmentId).isPresent());
                }

            } catch (Exception e) {

                System.out.println("Cleanup failed: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}