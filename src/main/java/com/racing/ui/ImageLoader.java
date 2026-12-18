package com.racing.ui;

import java.io.InputStream;
import java.util.Objects;
import javafx.scene.image.Image;

public class ImageLoader {

    public final Image sportsCarP1;
    public final Image sportsCarP2;
    public final Image truckP1;
    public final Image truckP2;
    public final Image bikeP1;
    public final Image bikeP2;

    public final Image cone;
    public final Image rock;
    public final Image barrel;
    public final Image boost;
    public final Image oil;
    public final Image barrier;
    public final Image grass;
    public final Image tree;

    public ImageLoader() {
        sportsCarP1 = load("sports_car_p1.png");
        sportsCarP2 = load("sports_car_p2.png");
        truckP1 = load("truck_p1.png");
        truckP2 = load("truck_p2.png");
        bikeP1 = load("bike_p1.png");
        bikeP2 = load("bike_p2.png");

        cone = load("cone.png");
        rock = load("rock.png");
        barrel = load("barrel.png");
        boost = load("boost.png");
        oil = load("oil.png");
        barrier = load("barrier_red_race.png");
        grass = load("land_grass04.png");
        tree = load("tree_small.png");
    }

    private Image load(String fileName) {
        String path = "/images/" + fileName;
        InputStream stream = Objects.requireNonNull(
            getClass().getResourceAsStream(path),
            "Could not find image: " + path
        );
        return new Image(stream);
    }

    public Image getVehicleImage(String type, int playerNumber) {
        String t = type.toLowerCase();
        if (t.contains("truck")) {
            return playerNumber == 1 ? truckP1 : truckP2;
        } else if (t.contains("bike")) {
            return playerNumber == 1 ? bikeP1 : bikeP2;
        }
        return playerNumber == 1 ? sportsCarP1 : sportsCarP2;
    }

    public Image getObjectImage(String type) {
        switch (type.toLowerCase()) {
            case "rock":
                return rock;
            case "barrel":
                return barrel;
            case "boost":
                return boost;
            case "oil":
                return oil;
            case "barrier":
                return barrier;
            default:
                return cone;
        }
    }
}
