package com.racing.track;

import java.util.List;
import javafx.geometry.Rectangle2D;

public class Track {
    private final List<Rectangle2D> walls = List.of(new Rectangle2D(250, 200, 500, 300));
    private final Rectangle2D finishLine = new Rectangle2D(495, 0, 10, 200);
    private final List<Rectangle2D> checkpoints = List.of(
        new Rectangle2D(750, 345, 250, 10),
        new Rectangle2D(495, 500, 10, 200),
        new Rectangle2D(0, 345, 250, 10)
    );
    private final List<TrackObject> objects = List.of(
        new Obstacle(650, 60),
        new Boost(850, 420),
        new OilSpill(350, 580)
    );
    private final double[][] starts = { { 450, 70 }, { 450, 140 } };

    public List<Rectangle2D> getWalls() {
        return walls;
    }

    public Rectangle2D getFinishLine() {
        return finishLine;
    }

    public List<Rectangle2D> getCheckpoints() {
        return checkpoints;
    }

    public List<TrackObject> getObjects() {
        return objects;
    }

    public double getStartX(int player) {
        return starts[player][0];
    }

    public double getStartY(int player) {
        return starts[player][1];
    }
}
