package com.racing;

import com.racing.game.Game;
import javafx.application.Application;
import javafx.stage.Stage;

public class Main extends Application {
    @Override
    public void start(Stage stage) {
        Game game = new Game();
        stage.setScene(game.getScene());
        stage.setTitle("Racing Game");
        stage.setResizable(false);
        stage.show();
        game.start();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
