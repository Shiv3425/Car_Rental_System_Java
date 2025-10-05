package com.rental.main;

import javax.swing.SwingUtilities;
import com.rental.db.Database;
import com.rental.ui.MainFrame;

/**
 * Main class to launch the Vehicle Rental Management System.
 */
public class Main {
    public static void main(String[] args) {
        // Initialize the database and create tables if they don't exist.
        Database.initialize();

        // Launch the main GUI application.
        SwingUtilities.invokeLater(() -> {
            MainFrame mainFrame = new MainFrame();
            mainFrame.setVisible(true);
        });
    }
}
