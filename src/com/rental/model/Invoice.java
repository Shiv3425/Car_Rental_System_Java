package com.rental.model;

import java.time.LocalDate;

public class Invoice {
    private int id;
    private int bookingId;
    private LocalDate invoiceDate;
    private double baseRentalCost;
    private double lateFee;
    private double taxes;
    private double totalAmount;
    private String paymentStatus;

    public Invoice(int id, int bookingId, LocalDate invoiceDate, double baseRentalCost, double lateFee, double taxes, double totalAmount, String paymentStatus) {
        this.id = id;
        this.bookingId = bookingId;
        this.invoiceDate = invoiceDate;
        this.baseRentalCost = baseRentalCost;
        this.lateFee = lateFee;
        this.taxes = taxes;
        this.totalAmount = totalAmount;
        this.paymentStatus = paymentStatus;
    }

    // --- Getters and Setters ---
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getBookingId() { return bookingId; }
    public void setBookingId(int bookingId) { this.bookingId = bookingId; }
    public LocalDate getInvoiceDate() { return invoiceDate; }
    public void setInvoiceDate(LocalDate invoiceDate) { this.invoiceDate = invoiceDate; }
    public double getBaseRentalCost() { return baseRentalCost; }
    public void setBaseRentalCost(double baseRentalCost) { this.baseRentalCost = baseRentalCost; }
    public double getLateFee() { return lateFee; }
    public void setLateFee(double lateFee) { this.lateFee = lateFee; }
    public double getTaxes() { return taxes; }
    public void setTaxes(double taxes) { this.taxes = taxes; }
    public double getTotalAmount() { return totalAmount; }
    public void setTotalAmount(double totalAmount) { this.totalAmount = totalAmount; }
    public String getPaymentStatus() { return paymentStatus; }
    public void setPaymentStatus(String paymentStatus) { this.paymentStatus = paymentStatus; }
}