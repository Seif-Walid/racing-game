package com.racing.race;

import com.racing.track.Track;
import com.racing.vehicle.Vehicle;
import java.util.List;
import javafx.geometry.Rectangle2D;

public class RaceState {
    private static final double COUNTDOWN_SECONDS = 3;
    private static final int LIGHTS = 5;

    private Vehicle[] cars = new Vehicle[2];
    private Track track;
    private int[] laps = new int[2];
    private int[] nextCheckpoint = new int[2];
    private boolean[] onFinishLine = new boolean[2];
    private double[] lapStart = new double[2];
    private double[] lastLap = new double[2];
    private double[] bestLap = new double[2];
    private double[] finishTime = new double[2];
    private int totalLaps;
    private double time;
    private int winner = -1;
    private boolean started = false;

    public void setup(Vehicle first, Vehicle second, Track track, int totalLaps) {
        cars[0] = first;
        cars[1] = second;
        this.track = track;
        this.totalLaps = totalLaps;
        laps = new int[2];
        nextCheckpoint = new int[2];
        onFinishLine = new boolean[2];
        lapStart = new double[2];
        lastLap = new double[2];
        bestLap = new double[2];
        finishTime = new double[2];
        time = -COUNTDOWN_SECONDS;
        winner = -1;
        started = false;
    }

    public void startCountdown() {
        started = true;
    }

    public void restart() {
        setup(cars[0], cars[1], track, totalLaps);
        startCountdown();
    }

    public void update(double dt) {
        if (!started || winner != -1) {
            return;
        }
        time += dt;
        if (!canDrive()) {
            return;
        }
        for (int player = 0; player < cars.length; player++) {
            checkProgress(player);
            if (winner != -1) {
                return;
            }
        }
    }

    private void checkProgress(int player) {
        Rectangle2D car = cars[player].getBounds();
        List<Rectangle2D> checkpoints = track.getCheckpoints();
        int next = nextCheckpoint[player];
        if (next < checkpoints.size() && car.intersects(checkpoints.get(next))) {
            checkpointPassed(player, next);
        }
        boolean onLine = car.intersects(track.getFinishLine());
        if (onLine && !onFinishLine[player]) {
            finishLineCrossed(player);
        }
        onFinishLine[player] = onLine;
    }

    public boolean canDrive() {
        return started && time >= 0 && winner == -1;
    }

    public void checkpointPassed(int player, int checkpoint) {
        if (canDrive() && checkpoint == nextCheckpoint[player]) {
            nextCheckpoint[player]++;
        }
    }

    public void finishLineCrossed(int player) {
        if (!canDrive() || nextCheckpoint[player] < track.getCheckpoints().size()) {
            return;
        }
        laps[player]++;
        nextCheckpoint[player] = 0;
        lastLap[player] = time - lapStart[player];
        if (bestLap[player] == 0 || lastLap[player] < bestLap[player]) {
            bestLap[player] = lastLap[player];
        }
        lapStart[player] = time;
        if (laps[player] == totalLaps) {
            finishTime[player] = time;
            winner = player;
        }
    }

    public String getCountdownText() {
        if (!started) {
            return "";
        }
        if (time < 0) {
            return String.valueOf((int) Math.ceil(-time));
        }
        if (time < 1 && winner == -1) {
            return "GO!";
        }
        return "";
    }

    public int getLightsOn() {
        if (!started || time >= 0) {
            return 0;
        }
        double done = time + COUNTDOWN_SECONDS;
        return Math.min(LIGHTS, (int) (done / (COUNTDOWN_SECONDS / LIGHTS)) + 1);
    }

    public boolean isGreenLight() {
        return started && time >= 0 && time < 1 && winner == -1;
    }

    public String getFormattedTime() {
        return format(Math.max(time, 0));
    }

    public static String format(double seconds) {
        return String.format("%02d:%04.1f", (int) (seconds / 60), seconds % 60);
    }

    public double getTime() {
        return Math.max(time, 0);
    }

    public double getLapTime(int player) {
        return Math.max(0, time - lapStart[player]);
    }

    public double getLastLap(int player) {
        return lastLap[player];
    }

    public double getBestLap(int player) {
        return bestLap[player];
    }

    public double getFinishTime(int player) {
        return finishTime[player];
    }

    public boolean isFinalLap(int player) {
        return laps[player] == totalLaps - 1;
    }

    public double getProgress(int player) {
        List<double[]> line = track.getCenterLine();
        int n = line.size();
        int here = track.nearestPoint(cars[player].getX(), cars[player].getY());
        int done = (here - track.getFinishPoint() + n) % n;
        if (nextCheckpoint[player] == 0 && done > n * 0.75) {
            done -= n;
        }
        return laps[player] * n + done;
    }

    public int getPosition(int player) {
        int other = 1 - player;
        if (winner != -1) {
            return winner == player ? 1 : 2;
        }
        return getProgress(player) >= getProgress(other) ? 1 : 2;
    }

    public int getCurrentLap(int player) {
        return Math.min(laps[player] + 1, totalLaps);
    }

    public int getLapsDone(int player) {
        return laps[player];
    }

    public int getTotalLaps() {
        return totalLaps;
    }

    public int getNextCheckpoint(int player) {
        return nextCheckpoint[player];
    }

    public Vehicle getVehicle(int player) {
        return cars[player];
    }

    public int getWinner() {
        return winner;
    }

    public boolean isFinished() {
        return winner != -1;
    }
}
