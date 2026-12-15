public class RaceState {
    private Vehicle[] cars = new Vehicle[2];
    private int[] laps = new int[2];
    private int[] nextCheckpoint = new int[2];
    private int totalLaps, checkpointCount;
    private long time;
    private int winner = -1;
    private boolean started = false;

    public void setup(Vehicle first, Vehicle second, int totalLaps, int checkpointCount) {
        cars[0] = first;
        cars[1] = second;
        this.totalLaps = totalLaps;
        this.checkpointCount = checkpointCount;
        laps = new int[2];
        nextCheckpoint = new int[2];
        time = -3000;
        winner = -1;
        started = false;
    }

    public void startCountdown() {
        started = true;
    }

    public void restart() {
        setup(cars[0], cars[1], totalLaps, checkpointCount);
        startCountdown();
    }

    public void update(long deltaMs) {
        if (started && winner == -1) {
            time += deltaMs;
        }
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
        if (!canDrive() || nextCheckpoint[player] < checkpointCount) return;
        laps[player]++;
        nextCheckpoint[player] = 0;
        if (laps[player] == totalLaps) winner = player;
    }

    public String getCountdownText() {
        if (!started) return "";
        if (time < 0) return String.valueOf((-time + 999) / 1000);
        if (time < 1000 && winner == -1) return "GO!";
        return "";
    }

    public String getFormattedTime() {
        long t = Math.max(time, 0);
        return String.format("%02d:%02d", t / 60000, t / 1000 % 60);
    }

    public int getCurrentLap(int player) { return Math.min(laps[player] + 1, totalLaps); }
    public int getTotalLaps() { return totalLaps; }
    public int getNextCheckpoint(int player) { return nextCheckpoint[player]; }
    public Vehicle getVehicle(int player) { return cars[player]; }
    public int getWinner() { return winner; }
}
