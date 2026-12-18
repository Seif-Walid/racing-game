package com.racing.vehicle;

import javafx.geometry.Rectangle2D;

public abstract class Vehicle {
    private static final double SIZE = 24;

    private final String name;
    private final double topSpeed;
    private final double acceleration;
    private final double handling;
    private final double grip;

    private double x;
    private double y;
    private double angle;
    private double vx;
    private double vy;
    private double spin;

    private double boostTime;
    private double noSteerTime;
    private boolean offRoad;

    private boolean up;
    private boolean down;
    private boolean left;
    private boolean right;

    public Vehicle(String name, double topSpeed, double acceleration, double handling) {
        this(name, topSpeed, acceleration, handling, 8);
    }

    public Vehicle(String name, double topSpeed, double acceleration, double handling, double grip) {
        this.name = name;
        this.topSpeed = topSpeed;
        this.acceleration = acceleration;
        this.handling = handling;
        this.grip = grip;
    }

    public void setControls(boolean up, boolean down, boolean left, boolean right) {
        this.up = up;
        this.down = down;
        this.left = left;
        this.right = right;
    }

    public void update(double dt) {
        double forward = getSpeed();
        double side = getSideSpeed();
        double maxSpeed = getMaxSpeed();

        if (up) {
            double push = boostTime > 0 ? acceleration * 2 : acceleration;
            double room = Math.max(0, 1 - forward / maxSpeed);
            forward += push * (0.3 + 0.7 * room) * dt;
        } else if (down) {
            forward -= (forward > 0 ? Math.max(acceleration * 2.2, 320) : acceleration * 0.7) * dt;
        } else {
            forward *= Math.pow(offRoad ? 0.96 : 0.988, dt * 60);
            if (Math.abs(forward) < 2) {
                forward = 0;
            }
        }
        if (forward > maxSpeed) {
            forward = Math.max(maxSpeed, forward - acceleration * (offRoad ? 4 : 1.5) * dt);
        }
        forward = Math.max(-topSpeed * 0.4, forward);

        int steer = (right ? 1 : 0) - (left ? 1 : 0);
        double hold = grip;
        if (offRoad) {
            hold = grip * 0.6;
        }
        if (steer != 0 && forward > topSpeed * 0.55) {
            hold *= 0.75;
        }
        if (noSteerTime > 0) {
            hold = 1.2;
        }
        side *= Math.exp(-hold * dt);
        if (Math.abs(side) > 0) {
            forward -= Math.abs(side) * 0.15 * dt;
        }

        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        vx = cos * forward - sin * side;
        vy = sin * forward + cos * side;

        if (noSteerTime <= 0 && steer != 0) {
            double turnGrip = Math.min(1, Math.abs(forward) / (topSpeed * 0.25));
            if ((up || down) && turnGrip < 0.4) {
                turnGrip = 0.4;
            }
            double direction = forward < 0 || (forward == 0 && down) ? -1 : 1;
            double fast = 1 - 0.2 * Math.min(1, Math.abs(forward) / topSpeed);
            angle += steer * handling * turnGrip * fast * direction * dt;
        }
        angle += spin * dt;
        spin *= Math.exp(-3 * dt);

        boostTime = Math.max(0, boostTime - dt);
        noSteerTime = Math.max(0, noSteerTime - dt);

        x += vx * dt;
        y += vy * dt;
    }

    public void hitObstacle() {
        slowDown(0.5);
    }

    public void boost(double seconds) {
        boostTime = Math.max(boostTime, seconds);
    }

    public void slowDown(double factor) {
        factor = Math.max(0, Math.min(1, factor));
        vx *= factor;
        vy *= factor;
    }

    public void disableSteering(double seconds) {
        noSteerTime = Math.max(noSteerTime, seconds);
    }

    public void spin(double amount) {
        spin += amount;
    }

    public void stop() {
        vx = 0;
        vy = 0;
    }

    public void setPosition(double x, double y) {
        this.x = x;
        this.y = y;
    }

    public void setAngle(double angle) {
        this.angle = angle;
    }

    public void setOffRoad(boolean offRoad) {
        this.offRoad = offRoad;
    }

    public void reset(double x, double y, double angle) {
        this.x = x;
        this.y = y;
        this.angle = angle;
        vx = 0;
        vy = 0;
        spin = 0;
        boostTime = 0;
        noSteerTime = 0;
        offRoad = false;
        up = false;
        down = false;
        left = false;
        right = false;
    }

    public Rectangle2D getBounds() {
        return new Rectangle2D(x - SIZE / 2, y - SIZE / 2, SIZE, SIZE);
    }

    public String getName() {
        return name;
    }

    public double getTopSpeed() {
        return topSpeed;
    }

    public double getAcceleration() {
        return acceleration;
    }

    public double getHandling() {
        return handling;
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
        return vx * Math.cos(angle) + vy * Math.sin(angle);
    }

    public double getSideSpeed() {
        return -vx * Math.sin(angle) + vy * Math.cos(angle);
    }

    public double getVelocityX() {
        return vx;
    }

    public double getVelocityY() {
        return vy;
    }

    public boolean isDrifting() {
        return Math.abs(getSideSpeed()) > 45 && Math.hypot(vx, vy) > 90;
    }

    public boolean isBraking() {
        return down && getSpeed() > topSpeed * 0.4;
    }

    public boolean isOffRoad() {
        return offRoad;
    }

    public boolean isBoosting() {
        return boostTime > 0;
    }

    public boolean isSteeringDisabled() {
        return noSteerTime > 0;
    }

    private double getMaxSpeed() {
        double max = boostTime > 0 ? topSpeed * 1.5 : topSpeed;
        return offRoad ? max * 0.35 : max;
    }

    protected void setSpeed(double speed) {
        double now = getSpeed();
        if (Math.abs(now) < 1) {
            vx = Math.cos(angle) * speed;
            vy = Math.sin(angle) * speed;
        } else {
            slowDown(Math.abs(speed / now));
        }
    }

    public static Vehicle create(String name) {
        switch (name) {
            case "Truck":
                return new Truck();
            case "Bike":
                return new Bike();
            default:
                return new SportsCar();
        }
    }
}
