package com.rental.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.JOptionPane;

/**
 * Manages the connection to the PostgreSQL database and initializes tables.
 * This version includes robust error handling to prevent crashes.
 */
public class Database {

    private static final String DB_URL = "jdbc:postgresql://localhost:5432/rental_system";
    private static final String USER = "postgres"; // Your PostgreSQL username
    private static final String PASSWORD = "123456789"; // Your PostgreSQL password

    /**
     * Establishes a connection to the database.
     * Includes a manual driver check.
     * @return A Connection object, or null if connection fails.
     */
    public static Connection getConnection() {
        Connection conn = null;
        try {
            // STEP 1: Manually load the driver class.
            // This is the most reliable way to ensure the driver is loaded.
            Class.forName("org.postgresql.Driver");

            // STEP 2: Try to get the connection.
            conn = DriverManager.getConnection(DB_URL, USER, PASSWORD);

        } catch (ClassNotFoundException e) {
            // This error means the postgresql.jar file is NOT on the classpath.
            System.err.println("CRITICAL ERROR: PostgreSQL JDBC driver not found.");
            System.err.println("Please ensure the JAR file is added to your project's build path/classpath.");
            showErrorDialog("Database Driver Not Found", "The PostgreSQL JDBC driver JAR was not found.\nPlease add it to your project's build path.");
        } catch (SQLException e) {
            // This error means the connection details are wrong or the server is not running.
            System.err.println("Error connecting to the PostgreSQL database: " + e.getMessage());
            showErrorDialog("Database Connection Failed", "Could not connect to the database.\nPlease check your connection settings and ensure the PostgreSQL server is running.");
        }
        return conn;
    }

    /**
     * Initializes the database tables. This method is now safer and will not
     * throw a NullPointerException if the connection fails.
     */
    public static void initialize() {
        // The try-with-resources statement will handle the null connection gracefully.
        try (Connection conn = getConnection()) {
            
            // If the connection is null, getConnection() already showed an error.
            // We must stop here to prevent a crash.
            if (conn == null) {
                System.err.println("Database connection is null. Halting initialization.");
                return; 
            }

            Statement stmt = conn.createStatement();
            
            String createCustomersTable = "CREATE TABLE IF NOT EXISTS customers (id SERIAL PRIMARY KEY, name VARCHAR(255) NOT NULL, phone VARCHAR(50) NOT NULL UNIQUE, email VARCHAR(255));";
            String createVehiclesTable = "CREATE TABLE IF NOT EXISTS vehicles (id SERIAL PRIMARY KEY, type VARCHAR(50) NOT NULL, model VARCHAR(255) NOT NULL, brand VARCHAR(255) NOT NULL, price_per_day NUMERIC(10, 2) NOT NULL, status VARCHAR(50) NOT NULL DEFAULT 'Available');";
            String createBookingsTable = "CREATE TABLE IF NOT EXISTS bookings (id SERIAL PRIMARY KEY, customer_id INTEGER NOT NULL, vehicle_id INTEGER NOT NULL, booking_date DATE NOT NULL, return_date DATE, total_cost NUMERIC(10, 2), status VARCHAR(50) NOT NULL, FOREIGN KEY (customer_id) REFERENCES customers(id), FOREIGN KEY (vehicle_id) REFERENCES vehicles(id));";
            String createPaymentsTable = "CREATE TABLE IF NOT EXISTS payments (id SERIAL PRIMARY KEY, booking_id INTEGER NOT NULL, amount NUMERIC(10, 2) NOT NULL, payment_date DATE NOT NULL, FOREIGN KEY (booking_id) REFERENCES bookings(id));";

            stmt.execute(createCustomersTable);
            stmt.execute(createVehiclesTable);
            stmt.execute(createBookingsTable);
            stmt.execute(createPaymentsTable);

            System.out.println("PostgreSQL database and tables checked/initialized successfully.");

        } catch (SQLException e) {
            System.err.println("Error initializing database tables: " + e.getMessage());
        }
    }
    
    /**
     * Helper method to show errors in a GUI dialog box.
     */
    private static void showErrorDialog(String title, String message) {
        JOptionPane.showMessageDialog(null, message, title, JOptionPane.ERROR_MESSAGE);
    }
}

