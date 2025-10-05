package com.rental.ui;

import com.rental.dao.VehicleDAO;
import com.rental.model.Car;
import com.rental.model.Bike;
import com.rental.model.Vehicle;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class VehicleManagementPanel extends JPanel {
    private final VehicleDAO vehicleDAO;
    private final JTable vehicleTable;
    private final DefaultTableModel tableModel;

    private final JComboBox<String> typeCombo = new JComboBox<>(new String[]{"Car", "Bike"});
    private final JTextField brandField = new JTextField(20);
    private final JTextField modelField = new JTextField(20);
    private final JTextField priceField = new JTextField(10);
    private int selectedVehicleId = -1;

    public VehicleManagementPanel() {
        this.vehicleDAO = new VehicleDAO();
        setLayout(new BorderLayout());

        // Table setup
        String[] columnNames = {"ID", "Type", "Brand", "Model", "Price/Day", "Status"};
        tableModel = new DefaultTableModel(columnNames, 0);
        vehicleTable = new JTable(tableModel);
        loadVehicles();

        add(new JScrollPane(vehicleTable), BorderLayout.CENTER);
        
        // Form Panel
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Manage Vehicle"));
        formPanel.add(new JLabel("Type:"));
        formPanel.add(typeCombo);
        formPanel.add(new JLabel("Brand:"));
        formPanel.add(brandField);
        formPanel.add(new JLabel("Model:"));
        formPanel.add(modelField);
        formPanel.add(new JLabel("Price per Day:"));
        formPanel.add(priceField);

        // Button Panel
        JPanel buttonPanel = new JPanel();
        JButton addButton = new JButton("Add Vehicle");
        JButton deleteButton = new JButton("Delete Vehicle");

        buttonPanel.add(addButton);
        buttonPanel.add(deleteButton);
        
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(formPanel, BorderLayout.CENTER);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(southPanel, BorderLayout.SOUTH);
        
        // Listeners
        addButton.addActionListener(e -> addVehicle());
        deleteButton.addActionListener(e -> deleteVehicle());

        vehicleTable.getSelectionModel().addListSelectionListener(event -> {
            if (vehicleTable.getSelectedRow() != -1) {
                selectedVehicleId = (int) tableModel.getValueAt(vehicleTable.getSelectedRow(), 0);
            }
        });
    }

    private void loadVehicles() {
        tableModel.setRowCount(0);
        List<Vehicle> vehicles = vehicleDAO.getAllVehicles();
        for (Vehicle v : vehicles) {
            tableModel.addRow(new Object[]{v.getId(), v.getType(), v.getBrand(), v.getModel(), v.getPricePerDay(), v.getStatus()});
        }
    }

    private void addVehicle() {
        String type = (String) typeCombo.getSelectedItem();
        String brand = brandField.getText();
        String model = modelField.getText();
        double price;
        try {
            price = Double.parseDouble(priceField.getText());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Please enter a valid price.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Vehicle vehicle;
        if ("Car".equals(type)) {
            vehicle = new Car(0, brand, model, price, "Available");
        } else {
            vehicle = new Bike(0, brand, model, price, "Available");
        }
        
        vehicleDAO.addVehicle(vehicle);
        loadVehicles();
        clearForm();
        JOptionPane.showMessageDialog(this, "Vehicle added successfully!");
    }
    
    private void deleteVehicle() {
        if (selectedVehicleId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a vehicle to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this vehicle?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if (confirmation == JOptionPane.YES_OPTION) {
            vehicleDAO.deleteVehicle(selectedVehicleId);
            loadVehicles();
            clearForm();
            JOptionPane.showMessageDialog(this, "Vehicle deleted successfully!");
        }
    }
    
    private void clearForm() {
        brandField.setText("");
        modelField.setText("");
        priceField.setText("");
        vehicleTable.clearSelection();
        selectedVehicleId = -1;
    }
}
