package com.racing.track;

import com.racing.vehicle.Vehicle;

public class OilSpill extends TrackObject {
    public OilSpill(double x, double y) {
        super(x, y, 50);
    }

    @Override
    public void apply(Vehicle car) {
        car.disableSteering(1);
    }
}
