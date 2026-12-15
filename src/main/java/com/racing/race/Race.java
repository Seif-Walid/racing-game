package com.racing.race;

import com.racing.track.Track;
import com.racing.vehicle.Vehicle;
import java.util.List;
import javafx.geometry.Rectangle2D;

public class Race {
    private final Vehicle[] cars;
    private final Track track;
    private final int laps;
    private final int[] lapsDone;
    private final int[] nextCheckpoint;
    private double countdown = 3;
    private double time;
    private int winner = -1;

    public Race(Vehicle[] cars, Track track, int laps) {
        this.cars = cars;
        this.track = track;
        this.laps = laps;
        lapsDone = new int[cars.length];
        nextCheckpoint = new int[cars.length];
    }

    public void update(double dt) {
        if (countdown > 0) {
            countdown -= dt;
            return;
        }
        if (isFinished()) {
            return;
        }
        time += dt;
        for (int i = 0; i < cars.length; i++) {
            checkProgress(i);
        }
    }

    private void checkProgress(int player) {
        Rectangle2D car = cars[player].getBounds();
        List<Rectangle2D> checkpoints = track.getCheckpoints();
        if (nextCheckpoint[player] < checkpoints.size()) {
            if (car.intersects(checkpoints.get(nextCheckpoint[player]))) {
                nextCheckpoint[player]++;
            }
        } else if (car.intersects(track.getFinishLine())) {
            lapsDone[player]++;
            nextCheckpoint[player] = 0;
            if (lapsDone[player] == laps) {
                winner = player;
            }
        }
    }

    public boolean canMove() {
        return countdown <= 0 && !isFinished();
    }

    public boolean isFinished() {
        return winner >= 0;
    }

    public int getWinner() {
        return winner;
    }

    public double getCountdown() {
        return countdown;
    }

    public double getTime() {
        return time;
    }

    public int getLap(int player) {
        return Math.min(lapsDone[player] + 1, laps);
    }

    public int getLaps() {
        return laps;
    }
}
