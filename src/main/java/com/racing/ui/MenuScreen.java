package com.racing.ui;

import com.racing.vehicle.Vehicle;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class MenuScreen extends BorderPane {

    @FunctionalInterface
    public interface OnStartRace {
        void start(String p1Vehicle, String p2Vehicle, int laps);
    }

    private final ImageLoader images;
    private String p1Choice = "Sports Car";
    private String p2Choice = "Truck";
    private int selectedLaps = 3;

    public MenuScreen(ImageLoader images, OnStartRace onStartRace) {
        this.images = images;
        setStyle("-fx-background-color: linear-gradient(to bottom, #1a1f2b, #283142);");
        setPadding(new Insets(24));

        // Title
        Label title = new Label("RACING GAME");
        title.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 42));
        title.setTextFill(Color.web("#f5d742"));
        Label subtitle = new Label("Choose your vehicles and lap count");
        subtitle.setFont(Font.font("System", 15));
        subtitle.setTextFill(Color.LIGHTGRAY);

        VBox header = new VBox(4, title, subtitle);
        header.setAlignment(Pos.CENTER);
        header.setPadding(new Insets(0, 0, 18, 0));
        setTop(header);

        // Two player vehicle cards side by side
        VBox p1Card = buildPlayerPanel(1, "#e74c3c", p1Choice);
        VBox p2Card = buildPlayerPanel(2, "#3498db", p2Choice);
        HBox playersRow = new HBox(30, p1Card, p2Card);
        playersRow.setAlignment(Pos.CENTER);
        setCenter(playersRow);

        // Bottom: Lap selector + Start Race button
        VBox bottomBox = buildBottomControls(onStartRace);
        setBottom(bottomBox);
    }

    private VBox buildPlayerPanel(int playerNum, String accentColor, String defaultVehicle) {
        Label playerTitle = new Label("PLAYER " + playerNum);
        playerTitle.setFont(Font.font("System", FontWeight.BOLD, 22));
        playerTitle.setTextFill(Color.web(accentColor));

        ImageView preview = new ImageView();
        preview.setFitWidth(90);
        preview.setFitHeight(105);
        preview.setPreserveRatio(true);

        StackPane previewBox = new StackPane(preview);
        previewBox.setPrefSize(130, 120);
        previewBox.setStyle("-fx-background-color: rgba(255,255,255,0.08); -fx-background-radius: 12;");

        Label noteLabel = new Label();
        noteLabel.setTextFill(Color.LIGHTGRAY);
        noteLabel.setFont(Font.font("System", 12));

        ProgressBar speedBar = createStatBar("#e74c3c");
        ProgressBar accelBar = createStatBar("#f39c12");
        ProgressBar handlingBar = createStatBar("#2ecc71");

        VBox statsBox = new VBox(6,
                statRow("Top Speed", speedBar),
                statRow("Acceleration", accelBar),
                statRow("Handling", handlingBar),
                noteLabel
        );
        statsBox.setAlignment(Pos.CENTER_LEFT);
        statsBox.setPadding(new Insets(8, 0, 4, 0));

        // Vehicle choice buttons
        ToggleGroup group = new ToggleGroup();
        String[] types = {"Sports Car", "Truck", "Bike"};
        HBox buttonsRow = new HBox(8);
        buttonsRow.setAlignment(Pos.CENTER);

        Runnable updateCard = () -> {
            String chosen = (playerNum == 1) ? p1Choice : p2Choice;
            preview.setImage(images.getVehicleImage(chosen, playerNum));
            // Bars come from the real vehicle stats, so they always match how the car drives.
            Vehicle v = Vehicle.create(chosen);
            speedBar.setProgress(v.getTopSpeed() / 300.0);
            accelBar.setProgress(v.getAcceleration() / 200.0);
            handlingBar.setProgress(v.getHandling() / 4.0);
            switch (chosen) {
                case "Sports Car" -> noteLabel.setText("Fastest, but spins out when it hits something");
                case "Truck" -> noteLabel.setText("Slow and heavy, barely slowed by obstacles");
                case "Bike" -> noteLabel.setText("Best handling, but obstacles hurt it most");
                default -> noteLabel.setText("");
            }
        };

        for (String type : types) {
            ToggleButton btn = new ToggleButton(type);
            btn.setToggleGroup(group);
            btn.setPrefWidth(105);
            btn.setFont(Font.font("System", FontWeight.BOLD, 13));
            if (type.equals(defaultVehicle)) {
                btn.setSelected(true);
            }
            btn.selectedProperty().addListener((obs, oldVal, isSelected) -> {
                if (isSelected) {
                    if (playerNum == 1) p1Choice = type;
                    else p2Choice = type;
                    updateCard.run();
                }
                styleToggle(btn, isSelected, accentColor);
            });
            styleToggle(btn, btn.isSelected(), accentColor);
            buttonsRow.getChildren().add(btn);
        }

        // Prevent unselecting all buttons
        group.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == null) oldToggle.setSelected(true);
        });

        updateCard.run();

        VBox card = new VBox(12, playerTitle, previewBox, buttonsRow, statsBox);
        card.setAlignment(Pos.CENTER);
        card.setPrefWidth(365);
        card.setPadding(new Insets(20));
        card.setStyle("-fx-background-color: rgba(0,0,0,0.45); -fx-background-radius: 16; "
                + "-fx-border-color: " + accentColor + "; -fx-border-width: 2; -fx-border-radius: 16;");
        return card;
    }

    private VBox buildBottomControls(OnStartRace onStartRace) {
        Label lapsTitle = new Label("LAPS:");
        lapsTitle.setFont(Font.font("System", FontWeight.BOLD, 16));
        lapsTitle.setTextFill(Color.WHITE);

        ToggleGroup lapGroup = new ToggleGroup();
        HBox lapRow = new HBox(10, lapsTitle);
        lapRow.setAlignment(Pos.CENTER);

        for (int lapOption : new int[]{1, 3, 5}) {
            ToggleButton btn = new ToggleButton(lapOption + (lapOption == 1 ? " Lap" : " Laps"));
            btn.setToggleGroup(lapGroup);
            btn.setPrefWidth(90);
            btn.setFont(Font.font("System", FontWeight.BOLD, 14));
            if (lapOption == selectedLaps) btn.setSelected(true);

            btn.selectedProperty().addListener((obs, oldVal, isSelected) -> {
                if (isSelected) selectedLaps = lapOption;
                styleToggle(btn, isSelected, "#f5d742");
            });
            styleToggle(btn, btn.isSelected(), "#f5d742");
            lapRow.getChildren().add(btn);
        }

        lapGroup.selectedToggleProperty().addListener((obs, oldToggle, newToggle) -> {
            if (newToggle == null) oldToggle.setSelected(true);
        });

        Button startBtn = new Button("START RACE");
        startBtn.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 20));
        startBtn.setPrefWidth(260);
        startBtn.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white; "
                + "-fx-padding: 12 30; -fx-background-radius: 12; -fx-cursor: hand;");
        startBtn.setOnAction(e -> {
            if (onStartRace != null) {
                onStartRace.start(p1Choice, p2Choice, selectedLaps);
            }
        });

        Label keys = new Label("Player 1: W A S D     Player 2: Arrow keys     Esc: back to menu");
        keys.setTextFill(Color.LIGHTGRAY);
        keys.setFont(Font.font("System", 13));

        VBox bottom = new VBox(14, lapRow, startBtn, keys);
        bottom.setAlignment(Pos.CENTER);
        bottom.setPadding(new Insets(20, 0, 4, 0));
        return bottom;
    }

    private ProgressBar createStatBar(String color) {
        ProgressBar bar = new ProgressBar(0.5);
        bar.setPrefWidth(190);
        bar.setPrefHeight(12);
        bar.setStyle("-fx-accent: " + color + ";");
        return bar;
    }

    private HBox statRow(String labelText, ProgressBar bar) {
        Label lbl = new Label(labelText);
        lbl.setTextFill(Color.WHITE);
        lbl.setPrefWidth(100);
        lbl.setFont(Font.font("System", FontWeight.BOLD, 13));
        HBox row = new HBox(10, lbl, bar);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private void styleToggle(ToggleButton btn, boolean selected, String color) {
        if (selected) {
            btn.setStyle("-fx-background-color: " + color + "; -fx-text-fill: #111; "
                    + "-fx-background-radius: 8; -fx-padding: 7 10; -fx-cursor: hand;");
        } else {
            btn.setStyle("-fx-background-color: #3a4457; -fx-text-fill: white; "
                    + "-fx-background-radius: 8; -fx-padding: 7 10; -fx-cursor: hand;");
        }
    }
}
