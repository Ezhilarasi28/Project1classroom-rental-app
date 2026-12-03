package lexicon.se.manualtest;

import lexicon.se.application.InputHelper;

import java.util.Scanner;
import java.time.LocalDate;
import java.time.LocalTime;

public class InputHelperManualTest {

    public static void main(String[] args) {

        try (Scanner scanner = new Scanner(System.in)) {

            InputHelper input = new InputHelper(scanner);

            // TC01: Read text
            System.out.println("\n=== TC01: Read Text ===");

            String name = input.readString(
                    "Enter classroom name: ");

            System.out.println("Classroom name: " + name);


            // TC02: Read integer
            System.out.println("\n=== TC02: Read Integer ===");

            int capacity = input.readInt(
                    "Enter classroom capacity: ");

            System.out.println("Capacity: " + capacity);


            // TC03: Read date
            System.out.println("\n=== TC03: Read Date ===");

            LocalDate date = input.readDate(
                    "Enter booking date (YYYY-MM-DD): ");

            System.out.println("Booking date: " + date);


            // TC04: Read time
            System.out.println("\n=== TC04: Read Time ===");

            LocalTime time = input.readTime(
                    "Enter start time (HH:mm): ");

            System.out.println("Start time: " + time);


            // TC05: Read yes or no
            System.out.println("\n=== TC05: Read Yes Or No ===");

            boolean accessible = input.readYesNo(
                    "Accessible classroom (yes/no): ");

            System.out.println("Accessible: " + accessible);

            System.out.println("\n=== Testing Completed ===");
        }
    }
}