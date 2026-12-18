package com.racing.game;

import com.racing.vehicle.Vehicle;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;

public class Effects {
    private static final int MAX_MARKS = 600;
    private static final double MARK_LIFE = 4;

    private final List<double[]> marks = new ArrayList<>();
    private final List<double[]> particles = new ArrayList<>();
    private final Random random = new Random();

    public void clear() {
        marks.clear();
        particles.clear();
    }

    public void update(Vehicle[] cars, double dt) {
        for (Vehicle car : cars) {
            if (car.isDrifting() || car.isBraking()) {
                addMarks(car);
            }
            if (car.isBoosting()) {
                addParticle(car, Color.ORANGE, 0.35);
            }
            if (car.isOffRoad() && Math.abs(car.getSpeed()) > 40) {
                addParticle(car, Color.BURLYWOOD, 0.5);
            }
        }
        age(marks, dt);
        age(particles, dt);
        for (double[] p : particles) {
            p[0] += p[2] * dt;
            p[1] += p[3] * dt;
        }
        while (marks.size() > MAX_MARKS) {
            marks.remove(0);
        }
    }

    public void drawBelow(GraphicsContext g) {
        for (double[] m : marks) {
            g.setFill(Color.color(0.08, 0.08, 0.08, 0.45 * m[4] / MARK_LIFE));
            g.fillOval(m[0] - 2.5, m[1] - 2.5, 5, 5);
        }
    }

    public void drawAbove(GraphicsContext g) {
        for (double[] p : particles) {
            Color c = p[6] == 0 ? Color.ORANGE : Color.BURLYWOOD;
            double alpha = Math.max(0, p[4] / p[5]);
            g.setFill(Color.color(c.getRed(), c.getGreen(), c.getBlue(), 0.7 * alpha));
            double r = 3 + 5 * (1 - alpha);
            g.fillOval(p[0] - r, p[1] - r, r * 2, r * 2);
        }
    }

    private void addMarks(Vehicle car) {
        double cos = Math.cos(car.getAngle());
        double sin = Math.sin(car.getAngle());
        for (int side = -1; side <= 1; side += 2) {
            double x = car.getX() - cos * 12 - sin * side * 8;
            double y = car.getY() - sin * 12 + cos * side * 8;
            marks.add(new double[] { x, y, 0, 0, MARK_LIFE });
        }
    }

    private void addParticle(Vehicle car, Color color, double life) {
        double back = car.getAngle() + Math.PI + (random.nextDouble() - 0.5) * 0.8;
        double x = car.getX() + Math.cos(car.getAngle()) * -16;
        double y = car.getY() + Math.sin(car.getAngle()) * -16;
        double speed = 40 + random.nextDouble() * 60;
        particles.add(new double[] { x, y, Math.cos(back) * speed, Math.sin(back) * speed, life, life,
            color == Color.ORANGE ? 0 : 1 });
    }

    private static void age(List<double[]> list, double dt) {
        Iterator<double[]> it = list.iterator();
        while (it.hasNext()) {
            double[] item = it.next();
            item[4] -= dt;
            if (item[4] <= 0) {
                it.remove();
            }
        }
    }
}
