package com.racing.extras;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class LapRecords {
    private final Path file;
    private final Map<String, Double> bestLaps = new LinkedHashMap<>();
    private final Map<Integer, Double> bestRaceTimes = new LinkedHashMap<>();
    private final Map<Integer, String> bestRaceVehicles = new LinkedHashMap<>();

    public LapRecords(Path file) {
        this.file = file;
        load();
    }

    public static Path defaultFile() {
        return Paths.get(System.getProperty("user.home"), ".racing-game-records.txt");
    }

    public boolean submitLap(String vehicle, double seconds) {
        Double best = bestLaps.get(vehicle);
        if (best == null || seconds < best) {
            bestLaps.put(vehicle, seconds);
            save();
            return true;
        }
        return false;
    }

    public boolean submitRace(int laps, String vehicle, double seconds) {
        Double best = bestRaceTimes.get(laps);
        if (best == null || seconds < best) {
            bestRaceTimes.put(laps, seconds);
            bestRaceVehicles.put(laps, vehicle);
            save();
            return true;
        }
        return false;
    }

    public Double getBestLap(String vehicle) {
        return bestLaps.get(vehicle);
    }

    public Double getBestRaceTime(int laps) {
        return bestRaceTimes.get(laps);
    }

    public String getBestRaceVehicle(int laps) {
        return bestRaceVehicles.get(laps);
    }

    private void load() {
        try {
            if (!Files.exists(file)) {
                return;
            }
            for (String line : Files.readAllLines(file)) {
                String[] parts = line.split(";");
                if (parts.length == 3 && parts[0].equals("lap")) {
                    bestLaps.put(parts[1], Double.parseDouble(parts[2]));
                } else if (parts.length == 4 && parts[0].equals("race")) {
                    int laps = Integer.parseInt(parts[1]);
                    bestRaceVehicles.put(laps, parts[2]);
                    bestRaceTimes.put(laps, Double.parseDouble(parts[3]));
                }
            }
        } catch (IOException | RuntimeException e) {
            bestLaps.clear();
            bestRaceTimes.clear();
            bestRaceVehicles.clear();
        }
    }

    private void save() {
        List<String> lines = new ArrayList<>();
        for (Map.Entry<String, Double> e : bestLaps.entrySet()) {
            lines.add("lap;" + e.getKey() + ";" + String.format(java.util.Locale.ROOT, "%.2f", e.getValue()));
        }
        for (Map.Entry<Integer, Double> e : bestRaceTimes.entrySet()) {
            lines.add("race;" + e.getKey() + ";" + bestRaceVehicles.get(e.getKey()) + ";"
                + String.format(java.util.Locale.ROOT, "%.2f", e.getValue()));
        }
        try {
            Files.write(file, lines);
        } catch (IOException e) {
        }
    }
}
