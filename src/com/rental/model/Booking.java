package com.rental.model;

/**
 * Represents a single booking record in the system.
 * This class holds all data related to a vehicle rental transaction.
 */
public class Booking {
    private int id;
    private int customerId;
    private int vehicleId;
    private String bookingDate;
    private String expectedReturnDate; // The date the vehicle is due back
    private String returnDate;         // The actual date the vehicle was returned
    private double totalCost;
    private String status;             // e.g., "Active", "Completed"

    /**
     * Full constructor to create a Booking object with all details.
     *
     * @param id The unique ID of the booking.
     * @param customerId The ID of the customer who made the booking.
     * @param vehicleId The ID of the vehicle that was booked.
     * @param bookingDate The date the rental period started.
     * @param expectedReturnDate The date the vehicle was expected to be returned.
     * @param returnDate The actual date the vehicle was returned (can be null for active bookings).
     * @param totalCost The final calculated cost of the rental.
     * @param status The current status of the booking ("Active" or "Completed").
     */
    public Booking(int id, int customerId, int vehicleId, String bookingDate, String expectedReturnDate, String returnDate, double totalCost, String status) {
        this.id = id;
        this.customerId = customerId;
        this.vehicleId = vehicleId;
        this.bookingDate = bookingDate;
        this.expectedReturnDate = expectedReturnDate;
        this.returnDate = returnDate;
        this.totalCost = totalCost;
        this.status = status;
    }

    // --- Standard Getters and Setters for all fields ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getVehicleId() {
        return vehicleId;
    }

    public void setVehicleId(int vehicleId) {
        this.vehicleId = vehicleId;
    }

    public String getBookingDate() {
        return bookingDate;
    }

    public void setBookingDate(String bookingDate) {
        this.bookingDate = bookingDate;
    }

    public String getExpectedReturnDate() {
        return expectedReturnDate;
    }

    public void setExpectedReturnDate(String expectedReturnDate) {
        this.expectedReturnDate = expectedReturnDate;
    }

    public String getReturnDate() {
        return returnDate;
    }

    public void setReturnDate(String returnDate) {
        this.returnDate = returnDate;
    }

    public double getTotalCost() {
        return totalCost;
    }

    public void setTotalCost(double totalCost) {
        this.totalCost = totalCost;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }
}

