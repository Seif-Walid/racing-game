package com.racing.extras;

import com.racing.race.RaceState;

public class LapTracker {
    private final LapRecords records;
    private RaceState race;
    private final int[] lapsSeen = new int[2];
    private final double[] lapStart = new double[2];
    private final double[] lastLap = new double[2];
    private boolean raceSaved;
    private boolean raceRecord;

    public LapTracker(LapRecords records) {
        this.records = records;
    }

    public void start(RaceState race) {
        this.race = race;
        lapsSeen[0] = 0;
        lapsSeen[1] = 0;
        lapStart[0] = 0;
        lapStart[1] = 0;
        lastLap[0] = 0;
        lastLap[1] = 0;
        raceSaved = false;
        raceRecord = false;
    }

    public String update() {
        String message = null;
        for (int player = 0; player < 2; player++) {
            int done = race.getLapsDone(player);
            if (done > lapsSeen[player]) {
                lapsSeen[player] = done;
                double lap = race.getTime() - lapStart[player];
                lapStart[player] = race.getTime();
                lastLap[player] = lap;
                String vehicle = race.getVehicle(player).getName();
                if (records.submitLap(vehicle, lap)) {
                    message = String.format("New best lap for the %s: %.1f s (Player %d)", vehicle, lap, player + 1);
                } else if (done == race.getTotalLaps() - 1 && !race.isFinished()) {
                    message = "Final lap for Player " + (player + 1) + "!";
                }
            }
        }
        if (race.isFinished() && !raceSaved) {
            raceSaved = true;
            int w = race.getWinner();
            raceRecord = records.submitRace(race.getTotalLaps(), race.getVehicle(w).getName(), race.getTime());
        }
        return message;
    }

    public double getLastLap(int player) {
        return lastLap[player];
    }

    public boolean isRaceRecord() {
        return raceRecord;
    }
}
