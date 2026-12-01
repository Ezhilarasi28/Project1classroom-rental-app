package lexicon.se;

import lexicon.se.config.DatabaseConnection; // Uses my database connection class
import java.sql.Connection; // Used to connect to MySQL
import java.sql.SQLException; // Used to handle database errors

public class Main{
    public static void main(String[] args) {
        System.out.println("Welcome to Classroom Rental App!");
        try (Connection connection = DatabaseConnection.getConnection()){ //opens the connection is working
            System.out.println("Database connection successfully!");
        }catch (SQLException e){ //catches errors if the connection fails
            System.out.println("Database connection failed!");
            System.out.println(e.getMessage());
        }
    }

}
