package com.racing.game;

import com.racing.vehicle.Vehicle;
import java.util.HashSet;
import java.util.Set;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;

public class Controls {
    private static final KeyCode[][] KEYS = {
        { KeyCode.W, KeyCode.S, KeyCode.A, KeyCode.D },
        { KeyCode.UP, KeyCode.DOWN, KeyCode.LEFT, KeyCode.RIGHT }
    };

    private final Set<KeyCode> pressed = new HashSet<>();

    public Controls(Scene scene) {
        scene.setOnKeyPressed(e -> pressed.add(e.getCode()));
        scene.setOnKeyReleased(e -> pressed.remove(e.getCode()));
    }

    public boolean isPressed(KeyCode key) {
        return pressed.contains(key);
    }

    public void drive(Vehicle car, int player) {
        KeyCode[] keys = KEYS[player];
        car.setControls(isPressed(keys[0]), isPressed(keys[1]), isPressed(keys[2]), isPressed(keys[3]));
    }
}
