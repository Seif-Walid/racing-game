package com.racing.track;

import com.racing.vehicle.Vehicle;

public class OilSpill extends TrackObject {
    public OilSpill(double x, double y) {
        super("oil", x, y, 46);
    }

    public OilSpill(double[] point) {
        this(point[0], point[1]);
    }

    @Override
    public void apply(Vehicle car) {
        car.disableSteering(0.8);
        car.slowDown(0.99);
    }
}
