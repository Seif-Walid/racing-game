package com.racing.extras;

import javafx.animation.FadeTransition;
import javafx.animation.ScaleTransition;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

public class PauseMenu extends VBox {
    private final RecordsBoard board;

    public PauseMenu(LapRecords records, Runnable onResume, Runnable onRestart, Runnable onMenu) {
        super(14);
        board = new RecordsBoard(records);

        Label title = new Label("PAUSED");
        title.setFont(Font.font("System", FontWeight.EXTRA_BOLD, 40));
        title.setTextFill(Color.web("#f5d742"));

        HBox buttons = new HBox(12,
            button("Resume", "#2ecc71", onResume),
            button("Restart", "#7f8c8d", onRestart),
            button("Menu", "#3498db", onMenu));
        buttons.setAlignment(Pos.CENTER);

        Label keys = new Label("Player 1: W A S D     Player 2: Arrow keys");
        keys.setTextFill(Color.web("#9fb3c8"));
        Label hint = new Label("Press P or Esc to keep racing");
        hint.setTextFill(Color.LIGHTGRAY);

        getChildren().addAll(title, buttons, board, keys, hint);
        setAlignment(Pos.CENTER);
        setMaxSize(460, 400);
        setPadding(new Insets(26));
        setStyle("-fx-background-color: rgba(20, 24, 30, 0.94); -fx-background-radius: 16; "
            + "-fx-border-color: #f5d742; -fx-border-width: 3; -fx-border-radius: 16;");
        setVisible(false);
    }

    private Button button(String text, String color, Runnable action) {
        Button b = new Button(text);
        b.setStyle("-fx-background-color: " + color + "; -fx-text-fill: white; -fx-font-size: 15; "
            + "-fx-font-weight: bold; -fx-padding: 8 20; -fx-background-radius: 8;");
        b.setFocusTraversable(false);
        b.setOnAction(e -> action.run());
        return b;
    }

    public void open() {
        board.refresh();
        setVisible(true);
        FadeTransition fade = new FadeTransition(Duration.seconds(0.18), this);
        fade.setFromValue(0);
        fade.setToValue(1);
        ScaleTransition grow = new ScaleTransition(Duration.seconds(0.18), this);
        grow.setFromX(0.9);
        grow.setFromY(0.9);
        grow.setToX(1);
        grow.setToY(1);
        fade.play();
        grow.play();
    }

    public void close() {
        setVisible(false);
    }

    public boolean isOpen() {
        return isVisible();
    }
}
