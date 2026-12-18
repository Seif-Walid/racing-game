package com.racing.vehicle;

public class SportsCar extends Vehicle {

    public SportsCar() {
        super("Sports Car", 300, 170, 3.0, 14);
    }

    @Override
    public void hitObstacle() {
        setSpeed(getSpeed() * 0.45);
        disableSteering(0.5);
        spin(4);
    }
}
