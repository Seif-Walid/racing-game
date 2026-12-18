package com.racing.extras;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;

public class RecordsBoard extends VBox {
    private static final String[] VEHICLES = { "Sports Car", "Truck", "Bike" };
    private static final int[] LAP_COUNTS = { 1, 3, 5 };

    private final LapRecords records;
    private final GridPane grid = new GridPane();

    public RecordsBoard(LapRecords records) {
        this.records = records;
        grid.setHgap(24);
        grid.setVgap(4);
        grid.setAlignment(Pos.CENTER);
        setAlignment(Pos.CENTER);
        getChildren().add(grid);
        refresh();
    }

    public void refresh() {
        grid.getChildren().clear();
        int row = 0;
        grid.add(heading("Best lap"), 0, row++);
        for (String v : VEHICLES) {
            Double t = records.getBestLap(v);
            grid.add(text(v), 0, row);
            grid.add(text(t == null ? "none yet" : String.format("%.1f s", t)), 1, row++);
        }
        grid.add(heading("Best race"), 0, row++);
        for (int laps : LAP_COUNTS) {
            Double t = records.getBestRaceTime(laps);
            grid.add(text(laps + (laps == 1 ? " lap" : " laps")), 0, row);
            grid.add(text(t == null ? "none yet"
                : String.format("%.1f s (%s)", t, records.getBestRaceVehicle(laps))), 1, row++);
        }
    }

    private Label heading(String s) {
        Label l = new Label(s);
        l.setFont(Font.font("System", FontWeight.BOLD, 15));
        l.setTextFill(Color.web("#f5d742"));
        return l;
    }

    private Label text(String s) {
        Label l = new Label(s);
        l.setFont(Font.font("System", 14));
        l.setTextFill(Color.WHITE);
        return l;
    }
}
