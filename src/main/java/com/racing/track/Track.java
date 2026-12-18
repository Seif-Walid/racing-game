package com.racing.track;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Rectangle2D;

public class Track {
    public static final double CENTER_X = 140;
    public static final double CENTER_Y = 120;
    public static final double CENTER_W = 720;
    public static final double CENTER_H = 430;
    public static final double CORNER_RADIUS = 110;
    public static final double ROAD_WIDTH = 86;
    public static final double FINISH_X = 470;

    private static final double HALF = ROAD_WIDTH / 2;
    private static final int STEPS = 20;
    private static final double[][] CORNERS = {
        { 260, 565 }, { 520, 565 }, { 760, 565 }, { 880, 530 }, { 915, 440 }, { 870, 360 },
        { 760, 335 }, { 690, 280 }, { 710, 195 }, { 665, 130 }, { 560, 125 }, { 440, 105 },
        { 300, 105 }, { 190, 150 }, { 110, 250 }, { 125, 315 }, { 255, 310 }, { 350, 365 },
        { 315, 440 }, { 180, 448 }, { 95, 505 }, { 150, 565 }
    };

    private final List<double[]> centerLine = new ArrayList<>();
    private final Rectangle2D finishLine = new Rectangle2D(FINISH_X, 565 - HALF, 26, ROAD_WIDTH);
    private final List<Rectangle2D> checkpoints = new ArrayList<>();
    private final List<TrackObject> objects = new ArrayList<>();
    private final double[][] starts = { { 425, 545 }, { 375, 585 } };

    public Track() {
        int n = CORNERS.length;
        for (int i = 0; i < n; i++) {
            double[] p0 = CORNERS[(i + n - 1) % n];
            double[] p1 = CORNERS[i];
            double[] p2 = CORNERS[(i + 1) % n];
            double[] p3 = CORNERS[(i + 2) % n];
            for (int k = 0; k < STEPS; k++) {
                double t = (double) k / STEPS;
                centerLine.add(new double[] { curve(p0[0], p1[0], p2[0], p3[0], t), curve(p0[1], p1[1], p2[1], p3[1], t) });
            }
        }
        for (int corner = 2; corner < CORNERS.length; corner++) {
            double[] p = centerLine.get(corner * STEPS);
            checkpoints.add(new Rectangle2D(p[0] - HALF, p[1] - HALF, ROAD_WIDTH, ROAD_WIDTH));
        }
        objects.add(new Boost(650, 565));
        objects.add(new OilSpill(pointAt(196, 14)));
        objects.add(new Obstacle("cone", pointAt(124, -22)));
        objects.add(new Obstacle("cone", pointAt(128, 20)));
        objects.add(new Obstacle("barrel", pointAt(166, -22)));
        objects.add(new Boost(pointAt(236, 0), 270));
        objects.add(new Obstacle("rock", pointAt(286, -24)));
        objects.add(new OilSpill(pointAt(252, -12)));
        objects.add(new Obstacle("barrel", pointAt(352, 22)));
        objects.add(new Obstacle("cone", pointAt(412, -20)));
    }

    private static double curve(double a, double b, double c, double d, double t) {
        double t2 = t * t;
        double t3 = t2 * t;
        return 0.5 * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t2 + (3 * b - a - 3 * c + d) * t3);
    }

    private double[] pointAt(int index, double sideOffset) {
        double[] p = centerLine.get(index % centerLine.size());
        double[] q = centerLine.get((index + 1) % centerLine.size());
        double dx = q[0] - p[0];
        double dy = q[1] - p[1];
        double len = Math.hypot(dx, dy);
        return new double[] { p[0] - dy / len * sideOffset, p[1] + dx / len * sideOffset };
    }

    public List<double[]> getCenterLine() {
        return centerLine;
    }

    public List<Rectangle2D> getWalls() {
        return List.of();
    }

    public boolean isOnRoad(Rectangle2D box) {
        double inset = 3;
        double[] xs = { box.getMinX() + inset, box.getMaxX() - inset };
        double[] ys = { box.getMinY() + inset, box.getMaxY() - inset };
        for (double x : xs) {
            for (double y : ys) {
                if (!isOnRoad(x, y)) {
                    return false;
                }
            }
        }
        return true;
    }

    public boolean isOnRoad(double x, double y) {
        return distanceFromCenter(x, y) <= HALF;
    }

    public double distanceFromCenter(double x, double y) {
        double best = Double.MAX_VALUE;
        int n = centerLine.size();
        for (int i = 0; i < n; i++) {
            double[] a = centerLine.get(i);
            double[] b = centerLine.get((i + 1) % n);
            best = Math.min(best, distanceToSegment(x, y, a[0], a[1], b[0], b[1]));
        }
        return best;
    }

    private static double distanceToSegment(double px, double py, double ax, double ay, double bx, double by) {
        double dx = bx - ax;
        double dy = by - ay;
        double t = ((px - ax) * dx + (py - ay) * dy) / (dx * dx + dy * dy);
        t = Math.max(0, Math.min(1, t));
        return Math.hypot(px - (ax + t * dx), py - (ay + t * dy));
    }

    public int nearestPoint(double x, double y) {
        int best = 0;
        double bestDistance = Double.MAX_VALUE;
        for (int i = 0; i < centerLine.size(); i++) {
            double[] p = centerLine.get(i);
            double d = (p[0] - x) * (p[0] - x) + (p[1] - y) * (p[1] - y);
            if (d < bestDistance) {
                bestDistance = d;
                best = i;
            }
        }
        return best;
    }

    public int getFinishPoint() {
        return nearestPoint(FINISH_X + 13, 565);
    }

    public void update(double dt) {
        for (TrackObject object : objects) {
            object.update(dt);
        }
    }

    public void reset() {
        for (TrackObject object : objects) {
            object.reset();
        }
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

    public double getStartAngle(int player) {
        return 0;
    }
}
