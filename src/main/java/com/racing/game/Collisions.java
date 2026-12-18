package com.racing.game;

import com.racing.track.Track;
import com.racing.track.TrackObject;
import com.racing.vehicle.Vehicle;
import javafx.geometry.Rectangle2D;

public class Collisions {
    public static void move(Vehicle car, Track track, double dt, double width, double height) {
        double oldX = car.getX();
        double oldY = car.getY();
        car.update(dt);
        if (isOutside(car, width, height) || hitsWall(car, track)) {
            car.setPosition(oldX, oldY);
            car.stop();
        }
        car.setOffRoad(!track.isOnRoad(car.getBounds()));
        touchObjects(car, track);
    }

    private static boolean isOutside(Vehicle car, double width, double height) {
        return !new Rectangle2D(0, 0, width, height).contains(car.getBounds());
    }

    private static boolean hitsWall(Vehicle car, Track track) {
        for (Rectangle2D wall : track.getWalls()) {
            if (wall.intersects(car.getBounds())) {
                return true;
            }
        }
        return false;
    }

    private static void touchObjects(Vehicle car, Track track) {
        for (TrackObject object : track.getObjects()) {
            if (object.isActive() && object.getBounds().intersects(car.getBounds())) {
                object.apply(car);
            }
        }
    }
}
