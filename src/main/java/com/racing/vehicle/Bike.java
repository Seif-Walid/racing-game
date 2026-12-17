
package com.racing.vehicle;

public class Bike extends Vehicle {

    public Bike() {
        super("Bike", 250, 120, 4.0);
    }

    @Override
    public void hitObstacle() {
        setSpeed(getSpeed() * 0.3);
    }
}
