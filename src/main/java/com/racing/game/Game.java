package com.racing.game;

import com.racing.race.Race;
import com.racing.track.Track;
import com.racing.ui.Renderer;
import com.racing.vehicle.SportsCar;
import com.racing.vehicle.Truck;
import com.racing.vehicle.Vehicle;
import javafx.animation.AnimationTimer;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.Pane;

public class Game {
    public static final double WIDTH = 1000;
    public static final double HEIGHT = 700;

    private final Canvas canvas = new Canvas(WIDTH, HEIGHT);
    private final Scene scene = new Scene(new Pane(canvas));
    private final Controls controls = new Controls(scene);
    private final Renderer renderer = new Renderer();
    private Track track;
    private Vehicle[] cars;
    private Race race;

    private final AnimationTimer timer = new AnimationTimer() {
        private long last;

        @Override
        public void handle(long now) {
            if (last > 0) {
                update(Math.min((now - last) / 1e9, 0.05));
            }
            last = now;
            renderer.draw(canvas.getGraphicsContext2D(), track, cars, race);
        }
    };

    public Scene getScene() {
        return scene;
    }

    public void start() {
        newRace();
        timer.start();
    }

    public void newRace() {
        startRace(new SportsCar(), new Truck(), 3);
    }

    public void startRace(Vehicle car1, Vehicle car2, int laps) {
        track = new Track();
        cars = new Vehicle[] { car1, car2 };
        for (int i = 0; i < cars.length; i++) {
            cars[i].setPosition(track.getStartX(i), track.getStartY(i));
        }
        race = new Race(cars, track, laps);
    }

    private void update(double dt) {
        if (race.isFinished() && controls.isPressed(KeyCode.R)) {
            newRace();
        }
        race.update(dt);
        if (!race.canMove()) {
            return;
        }
        for (int i = 0; i < cars.length; i++) {
            controls.drive(cars[i], i);
            Collisions.move(cars[i], track, dt, WIDTH, HEIGHT);
        }
    }
}
