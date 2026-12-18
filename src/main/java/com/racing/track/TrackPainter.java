package com.racing.track;

import java.util.List;
import java.util.Random;
import javafx.scene.SnapshotParameters;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.shape.StrokeLineCap;
import javafx.scene.shape.StrokeLineJoin;

public class TrackPainter {
    private final Track track;
    private final double width;
    private final double height;
    private Image picture;

    public TrackPainter(Track track, double width, double height) {
        this.track = track;
        this.width = width;
        this.height = height;
    }

    public void paint(GraphicsContext gc) {
        if (picture == null) {
            Canvas canvas = new Canvas(width + 40, height + 40);
            GraphicsContext g = canvas.getGraphicsContext2D();
            g.translate(20, 20);
            paintGround(g);
            paintRoad(g);
            paintStart(g);
            paintScenery(g);
            picture = canvas.snapshot(new SnapshotParameters(), null);
        }
        gc.drawImage(picture, -20, -20);
    }

    public void paintObjectBase(GraphicsContext gc, TrackObject object, double time) {
        double x = object.getCenterX();
        double y = object.getCenterY();
        double s = object.getSize();
        if (object.getKind().equals("boost")) {
            double glow = 0.25 + 0.2 * Math.sin(time * 6);
            gc.setFill(Color.web("#2fd6ff", glow));
            gc.fillOval(x - s * 0.75, y - s * 0.75, s * 1.5, s * 1.5);
        } else if (object.getKind().equals("oil")) {
            gc.setFill(Color.web("#000000", 0.35));
            gc.fillOval(x - s * 0.65, y - s * 0.45, s * 1.3, s * 0.9);
        } else {
            gc.setFill(Color.web("#000000", 0.3));
            gc.fillOval(x - s / 2 + 4, y - s / 2 + 6, s, s);
        }
    }

    private void paintGround(GraphicsContext g) {
        g.setFill(Color.web("#3f8f3a"));
        g.fillRect(-20, -20, width + 40, height + 40);
        g.setFill(Color.web("#479c41"));
        for (double x = -height; x < width + 40; x += 64) {
            g.fillPolygon(new double[] { x, x + 32, x + 32 + height + 40, x + height + 40 },
                new double[] { -20, -20, height + 20, height + 20 }, 4);
        }
        Random random = new Random(7);
        for (int i = 0; i < 900; i++) {
            double x = random.nextDouble() * width;
            double y = random.nextDouble() * height;
            g.setFill(random.nextBoolean() ? Color.web("#2f7a2d", 0.5) : Color.web("#6cbf5a", 0.45));
            g.fillOval(x, y, 3, 2);
        }
    }

    private void paintRoad(GraphicsContext g) {
        double road = Track.ROAD_WIDTH;
        g.setLineJoin(StrokeLineJoin.ROUND);
        g.setLineCap(StrokeLineCap.ROUND);

        g.setStroke(Color.web("#000000", 0.18));
        g.setLineWidth(road + 34);
        strokeTrack(g, 0, 6);

        g.setStroke(Color.web("#d9c38f"));
        g.setLineWidth(road + 30);
        strokeTrack(g, 0, 0);

        g.setStroke(Color.web("#e23b3b"));
        g.setLineWidth(road + 16);
        strokeTrack(g, 0, 0);
        g.setStroke(Color.WHITE);
        g.setLineDashes(12, 12);
        g.setLineCap(StrokeLineCap.BUTT);
        strokeTrack(g, 0, 0);
        g.setLineDashes(null);
        g.setLineCap(StrokeLineCap.ROUND);

        g.setStroke(Color.web("#45484f"));
        g.setLineWidth(road);
        strokeTrack(g, 0, 0);

        Random random = new Random(3);
        List<double[]> line = track.getCenterLine();
        for (int i = 0; i < 1800; i++) {
            double[] p = line.get(random.nextInt(line.size()));
            double a = random.nextDouble() * Math.PI * 2;
            double r = random.nextDouble() * (road / 2 - 4);
            g.setFill(random.nextBoolean() ? Color.web("#55585f", 0.6) : Color.web("#3a3c42", 0.6));
            g.fillOval(p[0] + Math.cos(a) * r, p[1] + Math.sin(a) * r, 2, 2);
        }

        g.setStroke(Color.web("#ffffff", 0.85));
        g.setLineWidth(road - 6);
        strokeTrack(g, 0, 0);
        g.setStroke(Color.web("#45484f"));
        g.setLineWidth(road - 10);
        strokeTrack(g, 0, 0);

        g.setStroke(Color.web("#ffffff", 0.25));
        g.setLineWidth(2);
        g.setLineDashes(18, 22);
        strokeTrack(g, 0, 0);
        g.setLineDashes(null);
    }

    private void strokeTrack(GraphicsContext g, double dx, double dy) {
        List<double[]> line = track.getCenterLine();
        g.beginPath();
        g.moveTo(line.get(0)[0] + dx, line.get(0)[1] + dy);
        for (int i = 1; i < line.size(); i++) {
            g.lineTo(line.get(i)[0] + dx, line.get(i)[1] + dy);
        }
        g.closePath();
        g.stroke();
    }

    private void paintStart(GraphicsContext g) {
        double top = 565 - Track.ROAD_WIDTH / 2 + 5;
        double size = (Track.ROAD_WIDTH - 10) / 8;
        for (int r = 0; r < 8; r++) {
            for (int c = 0; c < 3; c++) {
                g.setFill((r + c) % 2 == 0 ? Color.WHITE : Color.web("#111111"));
                g.fillRect(Track.FINISH_X + c * size, top + r * size, size, size);
            }
        }
        g.setStroke(Color.WHITE);
        g.setLineWidth(2);
        for (int i = 0; i < 2; i++) {
            double x = track.getStartX(i);
            double y = track.getStartY(i);
            g.strokeLine(x + 18, y - 16, x + 18, y + 16);
            g.strokeLine(x + 18, y - 16, x + 6, y - 16);
            g.strokeLine(x + 18, y + 16, x + 6, y + 16);
        }
        g.setFill(Color.web("#ffffff", 0.8));
        g.fillText("1", track.getStartX(0) - 4, track.getStartY(0) - 20);
        g.fillText("2", track.getStartX(1) - 4, track.getStartY(1) + 30);

        g.setFill(Color.web("#000000", 0.25));
        g.fillRect(Track.FINISH_X + 4, top - 16, 18, Track.ROAD_WIDTH + 22);
        g.setFill(Color.web("#2b2e35"));
        g.fillRect(Track.FINISH_X, top - 22, 18, 10);
        g.fillRect(Track.FINISH_X, top + Track.ROAD_WIDTH - 4, 18, 10);
    }

    private void paintScenery(GraphicsContext g) {
        paintStand(g, 250, 615, 460, 26);
        paintStand(g, 950, 150, 30, 230);
        paintTyres(g, 14, 580, 2, 4);
        paintTyres(g, 960, 560, 2, 3);
        paintTyres(g, 430, 320, 2, 3);
        paintTyres(g, 790, 200, 3, 2);
        double[][] trees = { { 480, 250 }, { 560, 300 }, { 520, 400 }, { 610, 450 }, { 430, 450 }, { 230, 220 },
            { 800, 70 }, { 880, 90 }, { 40, 120 }, { 30, 330 }, { 210, 380 }, { 820, 420 } };
        for (double[] t : trees) {
            paintTree(g, t[0], t[1]);
        }
    }

    private void paintStand(GraphicsContext g, double x, double y, double w, double h) {
        g.setFill(Color.web("#000000", 0.25));
        g.fillRect(x + 4, y + 4, w, h);
        g.setFill(Color.web("#5a6270"));
        g.fillRect(x, y, w, h);
        Random random = new Random((long) (x * 31 + y));
        Color[] shirts = { Color.web("#e23b3b"), Color.web("#f5d742"), Color.web("#3a8dde"), Color.WHITE, Color.web("#f28c28") };
        for (double cx = x + 5; cx < x + w - 3; cx += 7) {
            for (double cy = y + 5; cy < y + h - 3; cy += 7) {
                g.setFill(shirts[random.nextInt(shirts.length)]);
                g.fillOval(cx - 2, cy - 2, 4, 4);
            }
        }
    }

    private void paintTyres(GraphicsContext g, double x, double y, int cols, int rows) {
        for (int c = 0; c < cols; c++) {
            for (int r = 0; r < rows; r++) {
                double cx = x + c * 12;
                double cy = y + r * 12;
                g.setFill(Color.web("#1b1b1b"));
                g.fillOval(cx - 6, cy - 6, 12, 12);
                g.setFill((c + r) % 2 == 0 ? Color.web("#e23b3b") : Color.WHITE);
                g.fillOval(cx - 2.5, cy - 2.5, 5, 5);
            }
        }
    }

    private void paintTree(GraphicsContext g, double x, double y) {
        g.setFill(Color.web("#000000", 0.25));
        g.fillOval(x - 15, y - 9, 34, 30);
        g.setFill(Color.web("#1f5e24"));
        g.fillOval(x - 17, y - 17, 34, 34);
        g.setFill(Color.web("#2e7d32"));
        g.fillOval(x - 13, y - 15, 24, 24);
        g.setFill(Color.web("#5fae4f", 0.7));
        g.fillOval(x - 8, y - 11, 10, 10);
    }
}
