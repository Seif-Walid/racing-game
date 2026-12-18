package com.racing.extras;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.TranslateTransition;
import javafx.animation.ParallelTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.util.Duration;

public class RecordBanner extends Label {
    private final SequentialTransition animation;

    public RecordBanner() {
        setFont(Font.font("System", FontWeight.BOLD, 16));
        setTextFill(Color.web("#f5d742"));
        setStyle("-fx-background-color: rgba(0,0,0,0.8); -fx-padding: 8 18; -fx-background-radius: 10; "
            + "-fx-border-color: #f5d742; -fx-border-width: 2; -fx-border-radius: 10;");
        setMouseTransparent(true);
        setVisible(false);
        StackPane.setAlignment(this, Pos.BOTTOM_CENTER);
        StackPane.setMargin(this, new javafx.geometry.Insets(0, 0, 24, 0));
        FadeTransition fadeIn = new FadeTransition(Duration.seconds(0.25), this);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);
        TranslateTransition rise = new TranslateTransition(Duration.seconds(0.25), this);
        rise.setFromY(30);
        rise.setToY(0);
        FadeTransition fadeOut = new FadeTransition(Duration.seconds(0.5), this);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        animation = new SequentialTransition(new ParallelTransition(fadeIn, rise),
            new PauseTransition(Duration.seconds(2.2)), fadeOut);
        animation.setOnFinished(e -> setVisible(false));
    }

    public void show(String message) {
        setText(message);
        setVisible(true);
        animation.playFromStart();
    }
}
