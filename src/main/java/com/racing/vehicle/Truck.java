package com.racing.vehicle;

public class Truck extends Vehicle {

    public Truck() {
        super("Truck", 230, 110, 2.4, 16);
    }

    @Override
    public void hitObstacle() {
        setSpeed(getSpeed() * 0.85);
    }
}
