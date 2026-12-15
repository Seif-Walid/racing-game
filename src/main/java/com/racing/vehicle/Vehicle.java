package com.racing.vehicle;

import javafx.geometry.Rectangle2D;

public abstract class Vehicle {
    private static final double SIZE = 30;

    private final String name;
    private final double topSpeed;
    private final double acceleration;
    private final double handling;
    private double x;
    private double y;
    private double angle;
    private double speed;
    private double boostTime;
    private double noSteerTime;
    private boolean up;
    private boolean down;
    private boolean left;
    private boolean right;

    protected Vehicle(String name, double topSpeed, double acceleration, double handling) {
        this.name = name;
        this.topSpeed = topSpeed;
        this.acceleration = acceleration;
        this.handling = handling;
    }

    public void setControls(boolean up, boolean down, boolean left, boolean right) {
        this.up = up;
        this.down = down;
        this.left = left;
        this.right = right;
    }

    public void update(double dt) {
        if (up) {
            speed += acceleration * dt;
        } else if (down) {
            speed -= acceleration * dt;
        } else {
            speed *= 0.98;
        }
        double maxSpeed = boostTime > 0 ? topSpeed * 1.5 : topSpeed;
        speed = Math.max(-topSpeed / 2, Math.min(maxSpeed, speed));
        if (noSteerTime <= 0) {
            if (left) {
                angle -= handling * dt;
            }
            if (right) {
                angle += handling * dt;
            }
        }
        boostTime -= dt;
        noSteerTime -= dt;
        x += Math.cos(angle) * speed * dt;
        y += Math.sin(angle) * speed * dt;
    }

    public void hitObstacle() {
        speed *= 0.5;
    }

    public void boost(double seconds) {
        boostTime = seconds;
    }

    public void disableSteering(double seconds) {
        noSteerTime = seconds;
    }

    public void stop() {
        speed = 0;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public Rectangle2D getBounds() {
        return new Rectangle2D(x - SIZE / 2, y - SIZE / 2, SIZE, SIZE);
    }

    public String getName() {
        return name;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getAngle() {
        return angle;
    }

    public double getSpeed() {
        return speed;
    }

    protected void setSpeed(double speed) {
        this.speed = speed;
    }
}
