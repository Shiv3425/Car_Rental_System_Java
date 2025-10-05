package com.rental.ui;

import com.rental.dao.InvoiceDAO;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class BillingHistoryPanel extends JPanel {
    private final InvoiceDAO invoiceDAO;
    private JTable reportTable;
    private DefaultTableModel tableModel;

    public BillingHistoryPanel() {
        this.invoiceDAO = new InvoiceDAO();
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createTitledBorder("Billing and Invoice History"));
        
        String[] columnNames = {"Invoice ID", "Customer", "Vehicle", "Invoice Date", "Base Cost (₹)", "Late Fee (₹)", "Taxes (₹)", "Total (₹)"};
        tableModel = new DefaultTableModel(columnNames, 0);
        reportTable = new JTable(tableModel);
        
        add(new JScrollPane(reportTable), BorderLayout.CENTER);
        
        JButton refreshButton = new JButton("Refresh History");
        add(refreshButton, BorderLayout.SOUTH);
        
        refreshButton.addActionListener(e -> loadBillingHistory());
        
        loadBillingHistory();
    }
    
    private void loadBillingHistory() {
        tableModel.setRowCount(0); // Clear table
        List<String[]> reportData = invoiceDAO.getBillingHistory();
        for (String[] row : reportData) {
            tableModel.addRow(row);
        }
    }
}