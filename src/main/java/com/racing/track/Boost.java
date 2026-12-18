package com.racing.track;

import com.racing.vehicle.Vehicle;

public class Boost extends TrackObject {
    private final double angle;

    public Boost(double x, double y) {
        this(x, y, 90);
    }

    public Boost(double[] point, double angle) {
        this(point[0], point[1], angle);
    }

    public Boost(double x, double y, double angle) {
        super("boost", x, y, 46);
        this.angle = angle;
    }

    @Override
    public double getAngle() {
        return angle;
    }

    @Override
    public void apply(Vehicle car) {
        car.boost(1.5);
    }
}
