package com.racing.track;

import com.racing.vehicle.Vehicle;

public class Obstacle extends TrackObject {
    public Obstacle(double x, double y) {
        super(x, y, 30);
    }

    @Override
    public void apply(Vehicle car) {
        car.hitObstacle();
        deactivate();
    }
}
