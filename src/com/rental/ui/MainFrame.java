package com.rental.ui;

import java.awt.*;
import javax.swing.*;

public class MainFrame extends JFrame {

    public MainFrame() {
        setTitle("Vehicle Rental Management System");
        // Increased size for better layout
        setSize(950, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        // Add tabs for each management module
        tabbedPane.addTab("Customers", new CustomerManagementPanel());
        tabbedPane.addTab("Vehicles", new VehicleManagementPanel());
        tabbedPane.addTab("New Booking", new BookingPanel());
        tabbedPane.addTab("Return & Billing", new ReturnPanel());
        // Replaced old "Reports" with the new "Billing History"
        tabbedPane.addTab("Billing History", new BillingHistoryPanel());
        
        add(tabbedPane, BorderLayout.CENTER);
    }
}