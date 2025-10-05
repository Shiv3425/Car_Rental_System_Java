package com.rental.ui;

import com.rental.dao.CustomerDAO;
import com.rental.model.Customer;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class CustomerManagementPanel extends JPanel {
    private final CustomerDAO customerDAO;
    private final JTable customerTable;
    private final DefaultTableModel tableModel;

    private final JTextField nameField = new JTextField(20);
    private final JTextField phoneField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private int selectedCustomerId = -1;

    public CustomerManagementPanel() {
        this.customerDAO = new CustomerDAO();
        setLayout(new BorderLayout());

        // Table setup
        String[] columnNames = {"ID", "Name", "Phone", "Email"};
        tableModel = new DefaultTableModel(columnNames, 0);
        customerTable = new JTable(tableModel);
        loadCustomers();

        add(new JScrollPane(customerTable), BorderLayout.CENTER);
        
        // Form panel
        JPanel formPanel = new JPanel(new GridLayout(0, 2, 10, 10));
        formPanel.setBorder(BorderFactory.createTitledBorder("Manage Customer"));
        formPanel.add(new JLabel("Name:"));
        formPanel.add(nameField);
        formPanel.add(new JLabel("Phone:"));
        formPanel.add(phoneField);
        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);

        // Button panel
        JPanel buttonPanel = new JPanel();
        JButton addButton = new JButton("Add");
        JButton updateButton = new JButton("Update");
        JButton deleteButton = new JButton("Delete");
        JButton clearButton = new JButton("Clear");
        
        buttonPanel.add(addButton);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(clearButton);
        
        JPanel southPanel = new JPanel(new BorderLayout());
        southPanel.add(formPanel, BorderLayout.CENTER);
        southPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(southPanel, BorderLayout.SOUTH);
        
        // Event listeners
        addButton.addActionListener(e -> addCustomer());
        updateButton.addActionListener(e -> updateCustomer());
        deleteButton.addActionListener(e -> deleteCustomer());
        clearButton.addActionListener(e -> clearForm());

        customerTable.getSelectionModel().addListSelectionListener(event -> {
            if (customerTable.getSelectedRow() != -1) {
                int row = customerTable.getSelectedRow();
                selectedCustomerId = (int) tableModel.getValueAt(row, 0);
                nameField.setText((String) tableModel.getValueAt(row, 1));
                phoneField.setText((String) tableModel.getValueAt(row, 2));
                emailField.setText((String) tableModel.getValueAt(row, 3));
            }
        });
    }

    private void loadCustomers() {
        tableModel.setRowCount(0); // Clear existing data
        List<Customer> customers = customerDAO.getAllCustomers();
        for (Customer customer : customers) {
            tableModel.addRow(new Object[]{customer.getId(), customer.getName(), customer.getPhone(), customer.getEmail()});
        }
    }

    private void addCustomer() {
        String name = nameField.getText();
        String phone = phoneField.getText();
        String email = emailField.getText();
        if (name.isEmpty() || phone.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name and Phone are required.", "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        customerDAO.addCustomer(new Customer(0, name, phone, email));
        loadCustomers();
        clearForm();
        JOptionPane.showMessageDialog(this, "Customer added successfully!");
    }
    
    private void updateCustomer() {
        if (selectedCustomerId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer to update.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        String name = nameField.getText();
        String phone = phoneField.getText();
        String email = emailField.getText();
        customerDAO.updateCustomer(new Customer(selectedCustomerId, name, phone, email));
        loadCustomers();
        clearForm();
        JOptionPane.showMessageDialog(this, "Customer updated successfully!");
    }

    private void deleteCustomer() {
        if (selectedCustomerId == -1) {
            JOptionPane.showMessageDialog(this, "Please select a customer to delete.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        int confirmation = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this customer?", "Confirm Deletion", JOptionPane.YES_NO_OPTION);
        if (confirmation == JOptionPane.YES_OPTION) {
            customerDAO.deleteCustomer(selectedCustomerId);
            loadCustomers();
            clearForm();
            JOptionPane.showMessageDialog(this, "Customer deleted successfully!");
        }
    }
    
    private void clearForm() {
        selectedCustomerId = -1;
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        customerTable.clearSelection();
    }
}
