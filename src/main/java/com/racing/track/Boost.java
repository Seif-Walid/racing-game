package com.racing.track;

import com.racing.vehicle.Vehicle;

public class Boost extends TrackObject {
    public Boost(double x, double y) {
        super(x, y, 40);
    }

    @Override
    public void apply(Vehicle car) {
        car.boost(2);
    }
}
