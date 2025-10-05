package com.rental.ui;

import com.rental.dao.BookingDAO;
import com.rental.dao.InvoiceDAO;
import com.rental.dao.VehicleDAO;
import com.rental.model.Booking;
import com.rental.model.Invoice;
import com.rental.model.Vehicle;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReturnPanel extends JPanel {
    private final BookingDAO bookingDAO;
    private final VehicleDAO vehicleDAO;
    private final InvoiceDAO invoiceDAO;

    private static final double LATE_FEE_PER_DAY = 500.00; // Late fee of ₹500 per day
    private static final double TAX_RATE = 0.18; // 18% GST

    private JComboBox<String> activeBookingsComboBox;
    private Map<Integer, Booking> activeBookingsMap;
    private Map<Integer, Vehicle> vehicleMap;
    private JLabel detailsLabel;
    private JButton processReturnButton;

    public ReturnPanel() {
        this.bookingDAO = new BookingDAO();
        this.vehicleDAO = new VehicleDAO();
        this.invoiceDAO = new InvoiceDAO();

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createTitledBorder("Process Vehicle Return & Billing"));

        JPanel selectionPanel = new JPanel(new FlowLayout());
        selectionPanel.add(new JLabel("Select Active Booking:"));
        activeBookingsComboBox = new JComboBox<>();
        JButton refreshButton = new JButton("Refresh");
        selectionPanel.add(activeBookingsComboBox);
        selectionPanel.add(refreshButton);

        detailsLabel = new JLabel("Select a booking to generate a bill.", SwingConstants.CENTER);
        detailsLabel.setFont(new Font("Monospaced", Font.PLAIN, 14));

        processReturnButton = new JButton("Process Return and Finalize Bill");

        add(selectionPanel, BorderLayout.NORTH);
        add(detailsLabel, BorderLayout.CENTER);
        add(processReturnButton, BorderLayout.SOUTH);

        loadActiveBookings();

        activeBookingsComboBox.addActionListener(e -> displayBookingDetails());
        processReturnButton.addActionListener(e -> processReturn());
        refreshButton.addActionListener(e -> loadActiveBookings());
    }

    private void loadActiveBookings() {
        activeBookingsComboBox.removeAllItems();
        activeBookingsMap = new HashMap<>();
        vehicleMap = new HashMap<>();

        List<Booking> bookings = bookingDAO.getActiveBookings();
        List<Vehicle> vehicles = vehicleDAO.getAllVehicles();

        vehicles.forEach(v -> vehicleMap.put(v.getId(), v));

        for (Booking b : bookings) {
            activeBookingsMap.put(b.getId(), b);
            Vehicle v = vehicleMap.get(b.getVehicleId());
            String item = "Booking #" + b.getId() + " - " + (v != null ? v.toString() : "Unknown Vehicle");
            activeBookingsComboBox.addItem(item);
        }
        displayBookingDetails(); // Update details for the first item
    }

    private void displayBookingDetails() {
        Booking booking = getSelectedBooking();
        if (booking == null) {
            detailsLabel.setText("No active bookings available.");
            return;
        }

        Vehicle vehicle = vehicleMap.get(booking.getVehicleId());
        if (vehicle == null) return;

        LocalDate bookingDate = LocalDate.parse(booking.getBookingDate());
        LocalDate returnDate = LocalDate.now();
        long daysRented = Math.max(1, ChronoUnit.DAYS.between(bookingDate, returnDate));

        // --- New Detailed Billing Logic ---
        double baseCost = daysRented * vehicle.getPricePerDay();
        // Simple late fee logic: Let's assume user enters how many days late it is.
        // For simplicity here, we'll ask the user.
        String lateDaysStr = JOptionPane.showInputDialog(this, "Enter number of days late (0 if on time):", "Late Fee Calculation", JOptionPane.QUESTION_MESSAGE);
        int lateDays = 0;
        try {
            if (lateDaysStr != null) {
                lateDays = Integer.parseInt(lateDaysStr);
            }
        } catch(NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Invalid number. Assuming 0 days late.", "Warning", JOptionPane.WARNING_MESSAGE);
        }
        
        double lateFee = lateDays * LATE_FEE_PER_DAY;
        double subTotal = baseCost + lateFee;
        double taxes = subTotal * TAX_RATE;
        double totalAmount = subTotal + taxes;

        String details = String.format(
            "<html><pre>" +
            "--- BILLING DETAILS ---<br>" +
            "Booking ID:     %d<br>" +
            "Vehicle:        %s %s<br>" +
            "Booking Date:   %s<br>" +
            "Return Date:    %s<br><br>" +
            "Days Rented:    %d<br>" +
            "Base Cost:      ₹ %.2f<br>" +
            "Late Fee (%d days): ₹ %.2f<br>" +
            "Subtotal:       ₹ %.2f<br>" +
            "GST (18%%):       ₹ %.2f<br>" +
            "---------------------------<br>" +
            "<b>TOTAL AMOUNT:   ₹ %.2f</b>" +
            "</pre></html>",
            booking.getId(), vehicle.getBrand(), vehicle.getModel(),
            booking.getBookingDate(), returnDate.toString(), daysRented,
            baseCost, lateDays, lateFee, subTotal, taxes, totalAmount
        );
        detailsLabel.setText(details);
    }

    private void processReturn() {
        Booking booking = getSelectedBooking();
        if (booking == null) {
            JOptionPane.showMessageDialog(this, "Please select a booking to process.", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        Vehicle vehicle = vehicleMap.get(booking.getVehicleId());

        LocalDate bookingDate = LocalDate.parse(booking.getBookingDate());
        LocalDate returnDate = LocalDate.now();
        long daysRented = Math.max(1, ChronoUnit.DAYS.between(bookingDate, returnDate));

        double baseCost = daysRented * vehicle.getPricePerDay();
        String lateDaysStr = JOptionPane.showInputDialog(this, "Confirm number of days late (0 if on time):", "Confirm Late Fee", JOptionPane.QUESTION_MESSAGE);
        int lateDays = 0;
        try {
            if (lateDaysStr != null) {
                lateDays = Integer.parseInt(lateDaysStr);
            }
        } catch(NumberFormatException e) {
            lateDays = 0;
        }
        
        double lateFee = lateDays * LATE_FEE_PER_DAY;
        double subTotal = baseCost + lateFee;
        double taxes = subTotal * TAX_RATE;
        double totalAmount = subTotal + taxes;
        
        int confirmation = JOptionPane.showConfirmDialog(this, "Confirm payment of ₹" + String.format("%.2f", totalAmount) + "?", "Confirm Payment", JOptionPane.YES_NO_OPTION);

        if (confirmation == JOptionPane.YES_OPTION) {
            // 1. Create and save the invoice
            Invoice invoice = new Invoice(0, booking.getId(), returnDate, baseCost, lateFee, taxes, totalAmount, "Paid");
            invoiceDAO.addInvoice(invoice);

            // 2. Update the original booking record
            bookingDAO.completeBooking(booking.getId(), returnDate.toString(), totalAmount);

            JOptionPane.showMessageDialog(this, "Return processed and invoice generated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

            // 3. Display detailed receipt
            showReceipt(booking, vehicle, invoice, daysRented);
            
            loadActiveBookings();
        }
    }

    private void showReceipt(Booking booking, Vehicle vehicle, Invoice invoice, long daysRented) {
        String receiptText = String.format(
            "*** RENTAL RECEIPT & INVOICE ***\n\n" +
            "Invoice ID: %d\n" +
            "Booking ID: %d\n" +
            "Invoice Date: %s\n\n" +
            "--- Vehicle Details ---\n" +
            "Vehicle: %s %s\n" +
            "Rented from %s to %s (%d days)\n\n" +
            "--- Billing Summary ---\n" +
            "Base Rental Cost:   ₹ %.2f\n" +
            "Late Fee:           ₹ %.2f\n" +
            "Taxes (GST @18%%):    ₹ %.2f\n" +
            "-----------------------------------\n" +
            "TOTAL AMOUNT PAID:  ₹ %.2f\n\n" +
            "Status: %s\n\n" +
            "Thank you for your business!",
            invoice.getId(), booking.getId(), invoice.getInvoiceDate(),
            vehicle.getBrand(), vehicle.getModel(),
            booking.getBookingDate(), invoice.getInvoiceDate(), daysRented,
            invoice.getBaseRentalCost(), invoice.getLateFee(), invoice.getTaxes(),
            invoice.getTotalAmount(), invoice.getPaymentStatus()
        );
        JTextArea textArea = new JTextArea(receiptText);
        textArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        textArea.setEditable(false);
        JScrollPane scrollPane = new JScrollPane(textArea);
        scrollPane.setPreferredSize(new Dimension(450, 400));
        JOptionPane.showMessageDialog(this, scrollPane, "Printable Receipt", JOptionPane.INFORMATION_MESSAGE);
    }
    
    private Booking getSelectedBooking() {
        int selectedIndex = activeBookingsComboBox.getSelectedIndex();
        if (selectedIndex == -1) return null;
        String selectedItem = (String) activeBookingsComboBox.getSelectedItem();
        int bookingId = Integer.parseInt(selectedItem.split(" ")[1].substring(1));
        return activeBookingsMap.get(bookingId);
    }
}