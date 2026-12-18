package com.racing.game;

import com.racing.extras.LapRecords;
import com.racing.extras.LapTracker;
import com.racing.extras.PauseMenu;
import com.racing.extras.RecordBanner;
import com.racing.race.RaceState;
import com.racing.track.Track;
import com.racing.track.TrackObject;
import com.racing.track.TrackPainter;
import com.racing.ui.ImageLoader;
import com.racing.ui.MenuScreen;
import com.racing.ui.RaceScreen;
import com.racing.vehicle.Vehicle;
import javafx.animation.AnimationTimer;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;

public class Game {
    public static final double WIDTH = RaceScreen.WIDTH;
    public static final double HEIGHT = RaceScreen.HEIGHT;
    private static final double KMH_PER_PIXEL = 0.8;

    private final ImageLoader images = new ImageLoader();
    private final LapRecords records = new LapRecords(LapRecords.defaultFile());
    private final LapTracker lapTracker = new LapTracker(records);
    private final RaceState race = new RaceState();
    private final Track track = new Track();
    private final TrackPainter trackPainter = new TrackPainter(track, WIDTH, HEIGHT);
    private final Effects effects = new Effects();

    private final MenuScreen menu = new MenuScreen(images, this::startRace);
    private final RaceScreen raceScreen = new RaceScreen(images, this::restart, this::showMenu);
    private final PauseMenu pauseMenu = new PauseMenu(records, this::resume, this::restart, this::showMenu);
    private final RecordBanner banner = new RecordBanner();
    private final StackPane raceLayer = new StackPane(raceScreen, pauseMenu, banner);
    private final Scene scene = new Scene(menu, WIDTH, HEIGHT);
    private final Controls controls = new Controls(scene);
    private final GraphicsContext gc = findCanvas(raceScreen).getGraphicsContext2D();

    private Vehicle[] cars;
    private boolean racing;

    private final AnimationTimer timer = new AnimationTimer() {
        private long last;

        @Override
        public void handle(long now) {
            if (last > 0 && racing) {
                update(Math.min((now - last) / 1e9, 0.05));
                draw();
            }
            last = now;
        }
    };

    public Game() {
        controls.onPress(KeyCode.P, this::togglePause);
        controls.onPress(KeyCode.ESCAPE, this::escape);
        controls.onPress(KeyCode.R, () -> {
            if (racing && race.isFinished()) {
                restart();
            }
        });
    }

    public Scene getScene() {
        return scene;
    }

    public void start() {
        timer.start();
    }

    public void startRace(String vehicle1, String vehicle2, int laps) {
        startRace(Vehicle.create(vehicle1), Vehicle.create(vehicle2), laps);
    }

    public void startRace(Vehicle car1, Vehicle car2, int laps) {
        cars = new Vehicle[] { car1, car2 };
        race.setup(car1, car2, track, laps);
        restart();
        scene.setRoot(raceLayer);
    }

    private void restart() {
        track.reset();
        for (int i = 0; i < cars.length; i++) {
            cars[i].reset(track.getStartX(i), track.getStartY(i), track.getStartAngle(i));
        }
        race.restart();
        lapTracker.start(race);
        effects.clear();
        controls.clear();
        raceScreen.hideWinner();
        pauseMenu.close();
        racing = true;
    }

    private void showMenu() {
        racing = false;
        pauseMenu.close();
        raceScreen.hideWinner();
        controls.clear();
        scene.setRoot(menu);
    }

    private void resume() {
        pauseMenu.close();
    }

    private void togglePause() {
        if (!racing || race.isFinished()) {
            return;
        }
        if (pauseMenu.isOpen()) {
            pauseMenu.close();
        } else {
            pauseMenu.open();
        }
    }

    private void escape() {
        if (!racing) {
            return;
        }
        if (race.isFinished()) {
            showMenu();
        } else {
            togglePause();
        }
    }

    private void update(double dt) {
        if (pauseMenu.isOpen()) {
            return;
        }
        race.update(dt);
        track.update(dt);
        for (int i = 0; i < cars.length; i++) {
            if (race.canDrive()) {
                controls.drive(cars[i], i);
            } else {
                cars[i].setControls(false, false, false, false);
            }
            Collisions.move(cars[i], track, dt, WIDTH, HEIGHT);
        }
        effects.update(cars, dt);

        String message = lapTracker.update();
        if (message != null) {
            banner.show(message);
        }
        if (race.isFinished() && !raceScreen.isWinnerShown()) {
            int w = race.getWinner();
            String name = "Player " + (w + 1) + " (" + cars[w].getName() + ")";
            raceScreen.showWinner(name, race.getFinishTime(w));
            if (lapTracker.isRaceRecord()) {
                banner.show("New race record for " + race.getTotalLaps() + " laps!");
            }
        }
    }

    private void draw() {
        trackPainter.paint(gc);
        for (TrackObject object : track.getObjects()) {
            if (object.isActive()) {
                trackPainter.paintObjectBase(gc, object, race.getTime());
                raceScreen.drawTrackObject(object.getKind(), object.getCenterX(), object.getCenterY(),
                    object.getSize(), object.getAngle());
            }
        }
        effects.drawBelow(gc);
        for (int i = 0; i < cars.length; i++) {
            Vehicle car = cars[i];
            raceScreen.drawVehicle(car.getName(), i + 1, car.getX(), car.getY(), Math.toDegrees(car.getAngle()),
                car.isBoosting(), car.isSteeringDisabled());
        }
        effects.drawAbove(gc);
        raceScreen.updateHUD(
            cars[0].getName(), race.getCurrentLap(0), Math.abs(cars[0].getSpeed()) * KMH_PER_PIXEL,
            cars[1].getName(), race.getCurrentLap(1), Math.abs(cars[1].getSpeed()) * KMH_PER_PIXEL,
            race.getTotalLaps(), race.getTime());
        raceScreen.showCountdown(race.getCountdownText());
    }

    private static Canvas findCanvas(RaceScreen screen) {
        for (Node node : screen.getChildren()) {
            if (node instanceof Canvas) {
                return (Canvas) node;
            }
        }
        throw new IllegalStateException("RaceScreen has no canvas");
    }
}
