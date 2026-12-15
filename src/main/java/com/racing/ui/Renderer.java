package com.racing.ui;

import com.racing.race.Race;
import com.racing.track.Boost;
import com.racing.track.Obstacle;
import com.racing.track.Track;
import com.racing.track.TrackObject;
import com.racing.vehicle.Vehicle;
import javafx.geometry.Rectangle2D;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class Renderer {
    private static final Color[] CAR_COLORS = { Color.RED, Color.BLUE };

    public void draw(GraphicsContext g, Track track, Vehicle[] cars, Race race) {
        drawTrack(g, track);
        for (int i = 0; i < cars.length; i++) {
            drawCar(g, cars[i], CAR_COLORS[i]);
        }
        drawHud(g, cars, race);
    }

    private void drawTrack(GraphicsContext g, Track track) {
        g.setFill(Color.GRAY);
        g.fillRect(0, 0, 1000, 700);
        g.setFill(Color.FORESTGREEN);
        for (Rectangle2D wall : track.getWalls()) {
            fill(g, wall);
        }
        g.setFill(Color.WHITE);
        fill(g, track.getFinishLine());
        for (TrackObject object : track.getObjects()) {
            if (object.isActive()) {
                g.setFill(colorOf(object));
                fill(g, object.getBounds());
            }
        }
    }

    private void fill(GraphicsContext g, Rectangle2D r) {
        g.fillRect(r.getMinX(), r.getMinY(), r.getWidth(), r.getHeight());
    }

    private Color colorOf(TrackObject object) {
        if (object instanceof Obstacle) {
            return Color.ORANGE;
        }
        if (object instanceof Boost) {
            return Color.CYAN;
        }
        return Color.BLACK;
    }

    private void drawCar(GraphicsContext g, Vehicle car, Color color) {
        g.save();
        g.translate(car.getX(), car.getY());
        g.rotate(Math.toDegrees(car.getAngle()));
        g.setFill(color);
        g.fillRect(-15, -10, 30, 20);
        g.setFill(Color.YELLOW);
        g.fillRect(10, -8, 5, 16);
        g.restore();
    }

    private void drawHud(GraphicsContext g, Vehicle[] cars, Race race) {
        g.setFill(Color.WHITE);
        g.setFont(Font.font("SansSerif", FontWeight.BOLD, 16));
        for (int i = 0; i < cars.length; i++) {
            String text = "P" + (i + 1) + " " + cars[i].getName()
                + "  Lap " + race.getLap(i) + "/" + race.getLaps()
                + "  Speed " + (int) Math.abs(cars[i].getSpeed());
            g.fillText(text, 270, 240 + i * 25);
        }
        g.fillText(String.format("Time %.1f", race.getTime()), 270, 300);
        g.setFont(Font.font("SansSerif", FontWeight.BOLD, 40));
        if (race.getCountdown() > 0) {
            g.fillText(String.valueOf((int) Math.ceil(race.getCountdown())), 480, 370);
        } else if (race.isFinished()) {
            g.fillText("Player " + (race.getWinner() + 1) + " wins!", 370, 370);
            g.setFont(Font.font("SansSerif", FontWeight.BOLD, 16));
            g.fillText("Press R to restart", 420, 410);
        }
    }
}
