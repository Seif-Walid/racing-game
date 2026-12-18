package com.racing.track;

import com.racing.vehicle.Vehicle;

public class Obstacle extends TrackObject {
    private static final double RESPAWN_SECONDS = 4;

    public Obstacle(double x, double y) {
        this("cone", x, y);
    }

    public Obstacle(String kind, double[] point) {
        this(kind, point[0], point[1]);
    }

    public Obstacle(String kind, double x, double y) {
        super(kind, x, y, sizeOf(kind));
    }

    private static double sizeOf(String kind) {
        switch (kind) {
            case "rock":
                return 36;
            case "barrel":
                return 30;
            default:
                return 26;
        }
    }

    @Override
    public void apply(Vehicle car) {
        car.hitObstacle();
        deactivate(RESPAWN_SECONDS);
    }
}
