import java.sql.*;

public class DatabaseHelper {
    private static final String URL = "jdbc:mysql://localhost:3306/";
    private static final String DB_NAME = "easy_travels";
    private static final String USER = "root"; 
    private static final String PASS = "root123"; // Ensure this matches your MySQL password

    public static Connection getConnection() throws SQLException {
        try {
            // This line is CRITICAL for the "No suitable driver" error
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL Driver not found! Check your .jar file.");
        }
        return DriverManager.getConnection(URL + DB_NAME, USER, PASS);
    }

    public static void initDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
                 Statement stmt = conn.createStatement()) {
                
                stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DB_NAME);
                stmt.executeUpdate("USE " + DB_NAME);

                stmt.executeUpdate("CREATE TABLE IF NOT EXISTS users (" +
                        "email VARCHAR(100) PRIMARY KEY, name VARCHAR(100), " +
                        "phone VARCHAR(15), password VARCHAR(100), gender VARCHAR(20))");

                stmt.executeUpdate("CREATE TABLE IF NOT EXISTS user_packages (" +
                        "id INT AUTO_INCREMENT PRIMARY KEY, user_email VARCHAR(100), " +
                        "package_details TEXT, total_bill DOUBLE, " +
                        "FOREIGN KEY (user_email) REFERENCES users(email))");

                System.out.println("Database Initialized Successfully.");
            }
        } catch (Exception e) {
            System.out.println("Database Error: Check connection or password.");
            e.printStackTrace();
        }
    }
}