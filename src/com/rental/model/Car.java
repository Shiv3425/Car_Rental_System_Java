package com.rental.model;

/**
 * Represents a Car, extending the Vehicle class.
 * Demonstrates Inheritance.
 */
public class Car extends Vehicle {

    public Car(int id, String brand, String model, double pricePerDay, String status) {
        super(id, brand, model, pricePerDay, status);
    }

    @Override
    public String getType() {
        return "Car";
    }
}
