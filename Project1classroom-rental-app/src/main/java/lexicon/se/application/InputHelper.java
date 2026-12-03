package lexicon.se.application;

import java.util.Scanner;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;

// Reads and validates console input
public class InputHelper {

    private final Scanner scanner;

    public InputHelper(Scanner scanner) {
        this.scanner = scanner;
    }

    // Read text input
    public String readString(String message) {
        System.out.print(message);
        return scanner.nextLine().trim();
    }

    // Read integer input
    public int readInt(String message) {

        while (true) {
            try {
                return Integer.parseInt(readString(message));

            } catch (NumberFormatException e) {
                System.out.println(
                        "Invalid input. Please enter a number."
                );
            }
        }
    }

    // Read date input
    public LocalDate readDate(String message) {

        while (true) {
            try {
                return LocalDate.parse(readString(message));

            } catch (DateTimeParseException e) {
                System.out.println(
                        "Invalid date. Use YYYY-MM-DD."
                );
            }
        }
    }

    // Read time input
    public LocalTime readTime(String message) {

        while (true) {
            try {
                return LocalTime.parse(readString(message));

            } catch (DateTimeParseException e) {
                System.out.println(
                        "Invalid time. Use HH:mm."
                );
            }
        }
    }

    // Read yes or no input
    public boolean readYesNo(String message) {

        while (true) {

            String input = readString(message);

            if (input.equalsIgnoreCase("yes")
                    || input.equalsIgnoreCase("y")) {
                return true;
            }

            if (input.equalsIgnoreCase("no")
                    || input.equalsIgnoreCase("n")) {
                return false;
            }

            System.out.println("Please enter yes or no.");
        }
    }
}
