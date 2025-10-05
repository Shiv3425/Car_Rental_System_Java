package com.rental.model;

/**
 * Abstract base class representing a generic vehicle.
 * Demonstrates Abstraction and Encapsulation.
 */
public abstract class Vehicle {
    private int id;
    private String brand;
    private String model;
    private double pricePerDay;
    private String status; // "Available" or "Rented"

    public Vehicle(int id, String brand, String model, double pricePerDay, String status) {
        this.id = id;
        this.brand = brand;
        this.model = model;
        this.pricePerDay = pricePerDay;
        this.status = status;
    }

    // Abstract method to be implemented by subclasses
    public abstract String getType();

    // Getters and Setters (Encapsulation)
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }

    public double getPricePerDay() {
        return pricePerDay;
    }

    public void setPricePerDay(double pricePerDay) {
        this.pricePerDay = pricePerDay;
    }
    
    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return brand + " " + model + " (" + getType() + ")";
    }
}
