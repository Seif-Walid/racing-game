
package com.racing.vehicle;

public class SportsCar extends Vehicle {

    public SportsCar() {
        super("Sports Car", 300, 150, 3.0);
    }

    @Override
    public void hitObstacle() {
        setSpeed(getSpeed() * 0.5);
        disableSteering(0.5);
    }
}
