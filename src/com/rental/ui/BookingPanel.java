package com.rental.ui;

import com.rental.dao.BookingDAO;
import com.rental.dao.CustomerDAO;
import com.rental.dao.VehicleDAO;
import com.rental.model.Booking;
import com.rental.model.Customer;
import com.rental.model.Vehicle;
import java.awt.*;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;
import javax.swing.*;

public class BookingPanel extends JPanel {
    private final CustomerDAO customerDAO;
    private final VehicleDAO vehicleDAO;
    private final BookingDAO bookingDAO;
    private JComboBox<String> customerComboBox;
    private JComboBox<String> vehicleComboBox;
    private JSpinner rentalDaysSpinner; // For rental duration
    private Map<String, Integer> customerMap;
    private Map<String, Integer> vehicleMap;

    public BookingPanel() {
        this.customerDAO = new CustomerDAO();
        this.vehicleDAO = new VehicleDAO();
        this.bookingDAO = new BookingDAO();
        setLayout(new GridBagLayout());
        setBorder(BorderFactory.createTitledBorder("Create New Booking"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;

        add(new JLabel("Select Customer:"), gbc);
        gbc.gridx = 1;
        customerComboBox = new JComboBox<>();
        add(customerComboBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        add(new JLabel("Select Available Vehicle:"), gbc);
        gbc.gridx = 1;
        vehicleComboBox = new JComboBox<>();
        add(vehicleComboBox, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        add(new JLabel("Number of Rental Days:"), gbc); // Label for spinner
        gbc.gridx = 1;
        rentalDaysSpinner = new JSpinner(new SpinnerNumberModel(1, 1, 365, 1)); // Spinner for number input
        add(rentalDaysSpinner, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton createBookingButton = new JButton("Create Booking");
        add(createBookingButton, gbc);
        
        JButton refreshButton = new JButton("Refresh Lists");
        gbc.gridy = 4;
        add(refreshButton, gbc);

        loadCustomers();
        loadAvailableVehicles();

        createBookingButton.addActionListener(e -> createBooking());
        refreshButton.addActionListener(e -> {
            loadCustomers();
            loadAvailableVehicles();
        });
    }

    private void loadCustomers() {
        customerComboBox.removeAllItems();
        customerMap = new HashMap<>();
        for (Customer c : customerDAO.getAllCustomers()) {
            String item = c.getName() + " (" + c.getPhone() + ")";
            customerMap.put(item, c.getId());
            customerComboBox.addItem(item);
        }
    }

    private void loadAvailableVehicles() {
        vehicleComboBox.removeAllItems();
        vehicleMap = new HashMap<>();
        // Make sure you have a getAvailableVehicles() method in your VehicleDAO
        for (Vehicle v : vehicleDAO.getAllVehicles()) {
            if ("Available".equalsIgnoreCase(v.getStatus())) {
                String item = v.toString();
                vehicleMap.put(item, v.getId());
                vehicleComboBox.addItem(item);
            }
        }
    }

    private void createBooking() {
        String selectedCustomer = (String) customerComboBox.getSelectedItem();
        String selectedVehicle = (String) vehicleComboBox.getSelectedItem();
        int rentalDays = (int) rentalDaysSpinner.getValue();

        if (selectedCustomer == null || selectedVehicle == null) {
            JOptionPane.showMessageDialog(this, "Please select a customer and a vehicle.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        int customerId = customerMap.get(selectedCustomer);
        int vehicleId = vehicleMap.get(selectedVehicle);
        
        LocalDate bookingDate = LocalDate.now();
        LocalDate expectedReturnDate = bookingDate.plusDays(rentalDays);

        // THIS IS THE LINE THAT WAS CAUSING THE ERROR. THIS IS THE CORRECTED VERSION.
        Booking newBooking = new Booking(0, customerId, vehicleId, bookingDate.toString(), expectedReturnDate.toString(), null, 0.0, "Active");
        bookingDAO.addBooking(newBooking);

        JOptionPane.showMessageDialog(this, "Booking created successfully for " + rentalDays + " days!", "Success", JOptionPane.INFORMATION_MESSAGE);
        loadAvailableVehicles(); // Refresh list to show vehicle is now rented
    }
}