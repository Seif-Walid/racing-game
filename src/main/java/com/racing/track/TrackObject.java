package com.racing.track;

import com.racing.vehicle.Vehicle;
import javafx.geometry.Rectangle2D;

public abstract class TrackObject {
    private final Rectangle2D bounds;
    private boolean active = true;

    protected TrackObject(double x, double y, double size) {
        bounds = new Rectangle2D(x, y, size, size);
    }

    public Rectangle2D getBounds() {
        return bounds;
    }

    public boolean isActive() {
        return active;
    }

    protected void deactivate() {
        active = false;
    }

    public abstract void apply(Vehicle car);
}
