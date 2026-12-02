package lexicon.se.manualtest;

import lexicon.se.dao.RoleDAO;
import lexicon.se.dao.impl.RoleDAOImpl;
import lexicon.se.enums.RoleType;

public class RoleDAOManualTest {

    public static void main(String[] args) {

        RoleDAO roleDAO = new RoleDAOImpl();

        try {

            // Test 1: Find all roles
            System.out.println("=== Find All Roles Test ===");

            roleDAO.findAll().forEach(role ->
                    System.out.println(role.getRoleId()
                            + " - " + role.getRoleName())
            );

            // Test 2: Find role by ID
            System.out.println("\n=== Find By ID Test ===");

            roleDAO.findById(1).ifPresentOrElse(
                    role -> System.out.println(role.getRoleName()),
                    () -> System.out.println("Role not found")
            );

            // Test 3: Find role by name
            System.out.println("\n=== Find By Name Test ===");

            roleDAO.findByName(RoleType.ADMIN).ifPresentOrElse(
                    role -> System.out.println(role.getRoleName()),
                    () -> System.out.println("Role not found")
            );

            // Test 4: Search for an invalid role ID
            System.out.println("\n=== Invalid Role ID Test ===");

            System.out.println("Role exists: " +
                    roleDAO.findById(-1).isPresent());

        } catch (Exception e) {
            System.out.println("Test failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}