package com.rental.dao;

import com.rental.db.Database;
import com.rental.model.Invoice;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDAO {

    public void addInvoice(Invoice invoice) {
        String sql = "INSERT INTO invoices(booking_id, invoice_date, base_rental_cost, late_fee, taxes, total_amount, payment_status) VALUES(?,?,?,?,?,?,?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, invoice.getBookingId());
            pstmt.setDate(2, Date.valueOf(invoice.getInvoiceDate()));
            pstmt.setDouble(3, invoice.getBaseRentalCost());
            pstmt.setDouble(4, invoice.getLateFee());
            pstmt.setDouble(5, invoice.getTaxes());
            pstmt.setDouble(6, invoice.getTotalAmount());
            pstmt.setString(7, invoice.getPaymentStatus());
            pstmt.executeUpdate();
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public List<String[]> getBillingHistory() {
        List<String[]> history = new ArrayList<>();
        String sql = "SELECT i.id, c.name, v.brand || ' ' || v.model as vehicle, i.invoice_date, " +
                     "i.base_rental_cost, i.late_fee, i.taxes, i.total_amount " +
                     "FROM invoices i " +
                     "JOIN bookings b ON i.booking_id = b.id " +
                     "JOIN customers c ON b.customer_id = c.id " +
                     "JOIN vehicles v ON b.vehicle_id = v.id " +
                     "ORDER BY i.invoice_date DESC";

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while(rs.next()) {
                history.add(new String[]{
                    String.valueOf(rs.getInt("id")),
                    rs.getString("name"),
                    rs.getString("vehicle"),
                    rs.getDate("invoice_date").toString(),
                    String.format("%.2f", rs.getDouble("base_rental_cost")),
                    String.format("%.2f", rs.getDouble("late_fee")),
                    String.format("%.2f", rs.getDouble("taxes")),
                    String.format("%.2f", rs.getDouble("total_amount"))
                });
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return history;
    }
}