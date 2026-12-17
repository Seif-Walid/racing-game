
package com.racing.vehicle;

public class Truck extends Vehicle {

    public Truck() {
        super("Truck", 200, 80, 2.0);
    }

    @Override
    public void hitObstacle() {
        setSpeed(getSpeed() * 0.9);
    }
}
