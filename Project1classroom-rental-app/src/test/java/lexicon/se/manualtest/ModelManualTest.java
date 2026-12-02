package lexicon.se.manualtest;

import lexicon.se.model.*;
import lexicon.se.enums.CustomerType;
import lexicon.se.enums.RoleType;

import java.time.LocalDate;
import java.time.LocalTime;

public class ModelManualTest {

    public static void main(String[] args) {

        // Test Customer
        Customer customer = new Customer(
                CustomerType.INDIVIDUAL,
                "Test Customer",
                "test@example.com",
                "0701234567",
                null
        );

        System.out.println("=== Customer Test ===");
        System.out.println(customer.getName());
        System.out.println(customer.getCustomerType());
        System.out.println(customer.getEmail());

        // Test Role
        Role role = new Role(RoleType.INDIVIDUAL_USER);

        System.out.println("\n=== Role Test ===");
        System.out.println(role.getRoleName());

        // Test UserAccount
        UserAccount user = new UserAccount(
                customer,
                role,
                "Test Customer",
                "test@example.com",
                "dummyHash"
        );

        System.out.println("\n=== UserAccount Test ===");
        System.out.println(user.getFullName());
        System.out.println(user.getEmail());

        // Test Equipment
        Equipment equipment = new Equipment("Projector");

        System.out.println("\n=== Equipment Test ===");
        System.out.println(equipment.getName());

        // Test Classroom
        Classroom classroom = new Classroom(
                "Room A", 30, true
        );

        classroom.addEquipment(equipment);

        System.out.println("\n=== Classroom Test ===");
        System.out.println(classroom.getName());
        System.out.println(classroom.getCapacity());
        System.out.println(classroom.isAccessible());

        classroom.getEquipment().forEach(
                item -> System.out.println(item.getName())
        );

        // Test Booking
        Booking booking = new Booking(
                customer,
                user,
                classroom,
                LocalDate.of(2026, 12, 10),
                LocalTime.of(9, 0),
                LocalTime.of(12, 0),
                "Training session"
        );

        System.out.println("\n=== Booking Test ===");
        System.out.println(booking.getCustomer().getName());
        System.out.println(booking.getClassroom().getName());
        System.out.println(booking.getBookingDate());
        System.out.println(booking.getStartTime());
        System.out.println(booking.getEndTime());
        System.out.println(booking.getComments());
    }
}