package com.racing.vehicle;

public class Bike extends Vehicle {

    public Bike() {
        super("Bike", 265, 190, 3.8, 18);
    }

    @Override
    public void hitObstacle() {
        setSpeed(getSpeed() * 0.25);
        spin(-2.5);
    }
}
