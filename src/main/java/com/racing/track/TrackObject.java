package com.racing.track;

import com.racing.vehicle.Vehicle;
import javafx.geometry.Rectangle2D;

public abstract class TrackObject {
    private final Rectangle2D bounds;
    private final String kind;
    private boolean active = true;
    private double hiddenTime;

    protected TrackObject(String kind, double x, double y, double size) {
        this.kind = kind;
        bounds = new Rectangle2D(x - size / 2, y - size / 2, size, size);
    }

    public Rectangle2D getBounds() {
        return bounds;
    }

    public String getKind() {
        return kind;
    }

    public double getCenterX() {
        return bounds.getMinX() + bounds.getWidth() / 2;
    }

    public double getCenterY() {
        return bounds.getMinY() + bounds.getHeight() / 2;
    }

    public double getAngle() {
        return 0;
    }

    public double getSize() {
        return bounds.getWidth();
    }

    public boolean isActive() {
        return active;
    }

    protected void deactivate(double seconds) {
        active = false;
        hiddenTime = seconds;
    }

    public void update(double dt) {
        if (!active) {
            hiddenTime -= dt;
            if (hiddenTime <= 0) {
                active = true;
            }
        }
    }

    public void reset() {
        active = true;
        hiddenTime = 0;
    }

    public abstract void apply(Vehicle car);
}
