package lexicon.se.config;

import java.sql.Connection; // Used to connect Java to MySQL
import java.sql.DriverManager; // Used to open the database connection
import java.sql.SQLException; // Used to handle database errors

public class DatabaseConnection {

    private static final String URL =
            "jdbc:mysql://localhost:3306/classroom_booking_db"; // My database address

    private static final String USER =
            System.getenv("DB_USER"); // Reads my MySQL username

    private static final String PASSWORD =
            System.getenv("DB_PASSWORD"); // Avoids storing my password in the code

    public static Connection getConnection()
            throws SQLException { // Allows the calling method to handle database errors

        return DriverManager.getConnection(
                URL, USER, PASSWORD); // Opens and returns the database connection
    }
}