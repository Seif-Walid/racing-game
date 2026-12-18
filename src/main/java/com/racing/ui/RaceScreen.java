package com.racing.ui;

import com.racing.track.Track;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class RaceScreen extends StackPane {

    public static final double WIDTH = 1000;
    public static final double HEIGHT = 650;
    private static final double ARC = Track.CORNER_RADIUS * 2;

    private final ImageLoader images;
    private final Canvas canvas;
    private final GraphicsContext gc;

    // HUD labels (Player 1, Timer, Player 2)
    private final Label p1NameLabel = new Label("P1: Sports Car");
    private final Label p1LapLabel = new Label("Lap 1/3");
    private final Label p1SpeedLabel = new Label("0 km/h");

    private final Label timerLabel = new Label("00:00.0");

    private final Label p2NameLabel = new Label("P2: Truck");
    private final Label p2LapLabel = new Label("Lap 1/3");
    private final Label p2SpeedLabel = new Label("0 km/h");

    // 3-2-1-GO Countdown overlay
    private final Label countdownLabel = new Label("");

    // Winner popup overlay
    private final VBox winnerOverlay = new VBox(16);
    private final Label winnerTitleLabel = new Label("Winner!");
    private final Label winnerTimeLabel = new Label("Total Time: 00:00.0");

    public RaceScreen(ImageLoader images, Runnable onRestart, Runnable onBackToMenu) {
        this.images = images;
        this.canvas = new Canvas(WIDTH, HEIGHT);
        this.gc = canvas.getGraphicsContext2D();

        BorderPane hudLayer = buildHUD();
        buildCountdownOverlay();
        buildWinnerOverlay(onRestart, onBackToMenu);

        getChildren().addAll(canvas, hudLayer, countdownLabel, winnerOverlay);
    }

    // ==================== 1. DRAWING METHODS (Called every frame) ====================

    /** Draws grass background, oval track, and checkered start/finish line. */
    public void drawTrack() {
        // Tile grass across the canvas
        double tile = 128;
        for (double x = 0; x < WIDTH; x += tile) {
            for (double y = 0; y < HEIGHT; y += tile) {
                gc.drawImage(images.grass, x, y, tile, tile);
            }
        }

        // Track outer border (curb)
        gc.setStroke(Color.WHITE);
        gc.setLineWidth(118);
        gc.strokeRoundRect(Track.CENTER_X, Track.CENTER_Y, Track.CENTER_W, Track.CENTER_H, ARC, ARC);

        // Asphalt road
        gc.setStroke(Color.web("#3a3f47"));
        gc.setLineWidth(Track.ROAD_WIDTH);
        gc.strokeRoundRect(Track.CENTER_X, Track.CENTER_Y, Track.CENTER_W, Track.CENTER_H, ARC, ARC);

        // Dashed center line
        gc.setStroke(Color.web("#f5d742"));
        gc.setLineWidth(3);
        gc.setLineDashes(16, 14);
        gc.strokeRoundRect(Track.CENTER_X, Track.CENTER_Y, Track.CENTER_W, Track.CENTER_H, ARC, ARC);
        gc.setLineDashes(null);

        // Checkered Start / Finish line on bottom straightaway
        drawFinishLine(490, Track.CENTER_Y + Track.CENTER_H - Track.ROAD_WIDTH / 2, Track.ROAD_WIDTH);

        // Arrows on the bottom straight show which way to drive
        gc.setFill(Color.web("#ffffff", 0.55));
        for (double ax : new double[] {300, 780}) {
            double ay = Track.CENTER_Y + Track.CENTER_H;
            gc.fillPolygon(new double[] {ax - 14, ax + 14, ax - 14}, new double[] {ay - 12, ay, ay + 12}, 3);
        }

        // Decorative trees in the middle grass
        gc.drawImage(images.tree, 330, 260, 75, 75);
        gc.drawImage(images.tree, 580, 280, 75, 75);
    }

    private void drawFinishLine(double x, double topY, double roadHeight) {
        double sq = 13.25;
        int rows = (int) Math.round(roadHeight / sq);
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < 2; c++) {
                gc.setFill((r + c) % 2 == 0 ? Color.WHITE : Color.BLACK);
                gc.fillRect(x + c * sq, topY + r * sq, sq, sq);
            }
        }
    }

    /** Draws an obstacle (cone, rock, barrel), boost, or oil spill centered at (x, y), keeping the picture's shape. */
    public void drawTrackObject(String type, double x, double y, double size) {
        drawTrackObject(type, x, y, size, 0);
    }

    /** Same as above, turned by angleDegrees (used to point boost arrows the way the cars drive). */
    public void drawTrackObject(String type, double x, double y, double size, double angleDegrees) {
        Image img = images.getObjectImage(type);
        double w = size;
        double h = size;
        if (img.getWidth() > img.getHeight()) {
            h = size * img.getHeight() / img.getWidth();
        } else {
            w = size * img.getWidth() / img.getHeight();
        }
        gc.save();
        gc.translate(x, y);
        gc.rotate(angleDegrees);
        gc.drawImage(img, -w / 2, -h / 2, w, h);
        gc.restore();
    }

    /**
     * Draws a vehicle rotated to face its driving angle.
     * Note: Kenney sprites face UP by default, so +90 aligns angle=0 to facing RIGHT.
     */
    public void drawVehicle(String vehicleType, int playerNumber, double x, double y, double angleDegrees) {
        drawVehicle(vehicleType, playerNumber, x, y, angleDegrees, false, false);
    }

    /** Same as above, with a blue glow while boosting and a dark ring while sliding on oil. */
    public void drawVehicle(String vehicleType, int playerNumber, double x, double y, double angleDegrees,
                            boolean boosting, boolean sliding) {
        Image img = images.getVehicleImage(vehicleType, playerNumber);
        boolean isBike = vehicleType.toLowerCase().contains("bike");
        double w = isBike ? 22 : 28;
        double h = isBike ? 48 : 50;

        if (boosting) {
            gc.setFill(Color.web("#3ad6ff", 0.35));
            gc.fillOval(x - 30, y - 30, 60, 60);
        }
        if (sliding) {
            gc.setStroke(Color.web("#000000", 0.5));
            gc.setLineWidth(3);
            gc.strokeOval(x - 26, y - 26, 52, 52);
        }

        gc.save();
        gc.translate(x, y);
        gc.rotate(angleDegrees + 90);
        gc.drawImage(img, -w / 2, -h / 2, w, h);
        gc.restore();
    }

    // ==================== 2. HUD, COUNTDOWN & WINNER POPUP ====================

    public void updateHUD(String p1Vehicle, int p1Lap, double p1Speed,
                          String p2Vehicle, int p2Lap, double p2Speed,
                          int totalLaps, double elapsedSeconds) {
        p1NameLabel.setText("P1: " + p1Vehicle);
        p1LapLabel.setText("Lap " + p1Lap + "/" + totalLaps);
        p1SpeedLabel.setText(Math.round(p1Speed) + " km/h");

        p2NameLabel.setText("P2: " + p2Vehicle);
        p2LapLabel.setText("Lap " + p2Lap + "/" + totalLaps);
        p2SpeedLabel.setText(Math.round(p2Speed) + " km/h");

        timerLabel.setText(formatTime(elapsedSeconds));
    }

    public void showCountdown(String text) {
        countdownLabel.setText(text);
        countdownLabel.setVisible(text != null && !text.isEmpty());
    }

    public void showWinner(String winnerName, double totalTimeSeconds) {
        winnerTitleLabel.setText(winnerName + " Wins!");
        winnerTimeLabel.setText("Total Time: " + formatTime(totalTimeSeconds));
        winnerOverlay.setVisible(true);
    }

    public boolean isWinnerShown() {
        return winnerOverlay.isVisible();
    }

    public void hideWinner() {
        winnerOverlay.setVisible(false);
    }

    private String formatTime(double seconds) {
        int mins = (int) (seconds / 60);
        double secs = seconds % 60;
        return String.format("%02d:%04.1f", mins, secs);
    }

    // ==================== 3. UI LAYOUT BUILDERS ====================

    private BorderPane buildHUD() {
        VBox p1Box = createPlayerCard(p1NameLabel, p1LapLabel, p1SpeedLabel, "#e74c3c");
        VBox p2Box = createPlayerCard(p2NameLabel, p2LapLabel, p2SpeedLabel, "#3498db");

        timerLabel.setFont(Font.font("System", FontWeight.BOLD, 24));
        timerLabel.setTextFill(Color.WHITE);
        timerLabel.setStyle("-fx-background-color: rgba(0,0,0,0.75); -fx-padding: 8 18; -fx-background-radius: 10;");

        Region leftSpacer = new Region();
        Region rightSpacer = new Region();
        HBox.setHgrow(leftSpacer, Priority.ALWAYS);
        HBox.setHgrow(rightSpacer, Priority.ALWAYS);

        HBox topBar = new HBox(10, p1Box, leftSpacer, timerLabel, rightSpacer, p2Box);
        topBar.setAlignment(Pos.TOP_CENTER);
        topBar.setPadding(new Insets(12));

        BorderPane hud = new BorderPane();
        hud.setTop(topBar);
        hud.setMouseTransparent(true);
        return hud;
    }

    private VBox createPlayerCard(Label name, Label lap, Label speed, String accentColor) {
        name.setFont(Font.font("System", FontWeight.BOLD, 14));
        name.setTextFill(Color.WHITE);
        lap.setFont(Font.font("System", FontWeight.BOLD, 16));
        lap.setTextFill(Color.web("#f5d742"));
        speed.setFont(Font.font("System", FontWeight.NORMAL, 13));
        speed.setTextFill(Color.LIGHTGRAY);

        VBox box = new VBox(2, name, lap, speed);
        box.setPadding(new Insets(8, 14, 8, 14));
        box.setStyle("-fx-background-color: rgba(0,0,0,0.75); -fx-background-radius: 10; "
                + "-fx-border-color: " + accentColor + "; -fx-border-width: 2; -fx-border-radius: 10;");
        return box;
    }

    private void buildCountdownOverlay() {
        countdownLabel.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 96));
        countdownLabel.setTextFill(Color.web("#f5d742"));
        countdownLabel.setStyle("-fx-effect: dropshadow(gaussian, black, 15, 0.7, 0, 0);");
        countdownLabel.setMouseTransparent(true);
        countdownLabel.setVisible(false);
    }

    private void buildWinnerOverlay(Runnable onRestart, Runnable onBackToMenu) {
        winnerTitleLabel.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 34));
        winnerTitleLabel.setTextFill(Color.web("#f5d742"));

        winnerTimeLabel.setFont(Font.font("System", FontWeight.BOLD, 20));
        winnerTimeLabel.setTextFill(Color.WHITE);

        Button restartBtn = new Button("Restart Race");
        restartBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; -fx-font-size: 16; -fx-font-weight: bold; -fx-padding: 10 24; -fx-background-radius: 8;");
        restartBtn.setOnAction(e -> {
            hideWinner();
            if (onRestart != null) onRestart.run();
        });

        Button menuBtn = new Button("Back to Menu");
        menuBtn.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-font-size: 16; -fx-font-weight: bold; -fx-padding: 10 24; -fx-background-radius: 8;");
        menuBtn.setOnAction(e -> {
            hideWinner();
            if (onBackToMenu != null) onBackToMenu.run();
        });

        HBox buttons = new HBox(16, restartBtn, menuBtn);

        Label hint = new Label("or press R to restart, Esc for the menu");
        hint.setTextFill(Color.LIGHTGRAY);
        buttons.setAlignment(Pos.CENTER);

        winnerOverlay.getChildren().addAll(winnerTitleLabel, winnerTimeLabel, buttons, hint);
        winnerOverlay.setAlignment(Pos.CENTER);
        winnerOverlay.setMaxSize(540, 260);
        winnerOverlay.setPadding(new Insets(30));
        winnerOverlay.setStyle("-fx-background-color: rgba(20, 24, 30, 0.92); -fx-background-radius: 16; "
                + "-fx-border-color: #f5d742; -fx-border-width: 3; -fx-border-radius: 16;");
        winnerOverlay.setVisible(false);
    }
}