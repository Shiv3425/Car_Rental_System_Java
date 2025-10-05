package com.rental.model;

/**
 * Represents a Bike, extending the Vehicle class.
 * Demonstrates Inheritance.
 */
public class Bike extends Vehicle {

    public Bike(int id, String brand, String model, double pricePerDay, String status) {
        super(id, brand, model, pricePerDay, status);
    }

    @Override
    public String getType() {
        return "Bike";
    }
}
