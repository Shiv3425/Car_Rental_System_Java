package com.rental.dao;

import com.rental.db.Database;
import com.rental.model.Booking;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class BookingDAO {

    public void addBooking(Booking booking) {
        String sql = "INSERT INTO bookings(customer_id, vehicle_id, booking_date, expected_return_date, status) VALUES(?,?,?,?,?)";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, booking.getCustomerId());
            pstmt.setInt(2, booking.getVehicleId());
            pstmt.setDate(3, Date.valueOf(booking.getBookingDate()));
            pstmt.setDate(4, Date.valueOf(booking.getExpectedReturnDate())); // Corresponds to new constructor
            pstmt.setString(5, booking.getStatus());
            pstmt.executeUpdate();

            new VehicleDAO().updateVehicleStatus(booking.getVehicleId(), "Rented");
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    public List<Booking> getActiveBookings() {
        List<Booking> bookings = new ArrayList<>();
        String sql = "SELECT id, customer_id, vehicle_id, booking_date, expected_return_date FROM bookings WHERE status = 'Active'";
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                // THIS IS THE LINE THAT WAS CAUSING THE ERROR. THIS IS THE CORRECTED VERSION.
                bookings.add(new Booking(
                    rs.getInt("id"),
                    rs.getInt("customer_id"),
                    rs.getInt("vehicle_id"),
                    rs.getDate("booking_date").toString(),
                    rs.getDate("expected_return_date").toString(), // New field is now included
                    null, // for return_date
                    0,    // for total_cost
                    "Active" // for status
                ));
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return bookings;
    }

    public void completeBooking(int bookingId, String returnDate, double totalCost) {
        String bookingSql = "UPDATE bookings SET return_date = ?, total_cost = ?, status = 'Completed' WHERE id = ?";
        int vehicleId = getVehicleIdFromBooking(bookingId);

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(bookingSql)) {
            pstmt.setDate(1, Date.valueOf(returnDate));
            pstmt.setDouble(2, totalCost);
            pstmt.setInt(3, bookingId);
            pstmt.executeUpdate();
            
            if (vehicleId != -1) {
                new VehicleDAO().updateVehicleStatus(vehicleId, "Available");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
    }

    private int getVehicleIdFromBooking(int bookingId) {
        String sql = "SELECT vehicle_id FROM bookings WHERE id = ?";
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, bookingId);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt("vehicle_id");
            }
        } catch (SQLException e) {
            System.out.println(e.getMessage());
        }
        return -1;
    }
}