package com.racing.game;

import com.racing.vehicle.Vehicle;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import javafx.scene.Scene;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;

public class Controls {
    private static final KeyCode[][] KEYS = {
        { KeyCode.W, KeyCode.S, KeyCode.A, KeyCode.D },
        { KeyCode.UP, KeyCode.DOWN, KeyCode.LEFT, KeyCode.RIGHT }
    };

    private final Set<KeyCode> pressed = new HashSet<>();
    private final Map<KeyCode, Runnable> actions = new EnumMap<>(KeyCode.class);

    public Controls(Scene scene) {
        // Filters see the keys before buttons on the screens can use them.
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (pressed.add(e.getCode()) && actions.containsKey(e.getCode())) {
                actions.get(e.getCode()).run();
            }
            if (isDrivingKey(e.getCode())) {
                e.consume();
            }
        });
        scene.addEventFilter(KeyEvent.KEY_RELEASED, e -> pressed.remove(e.getCode()));
    }

    public void onPress(KeyCode key, Runnable action) {
        actions.put(key, action);
    }

    public boolean isPressed(KeyCode key) {
        return pressed.contains(key);
    }

    public void clear() {
        pressed.clear();
    }

    public void drive(Vehicle car, int player) {
        KeyCode[] keys = KEYS[player];
        car.setControls(isPressed(keys[0]), isPressed(keys[1]), isPressed(keys[2]), isPressed(keys[3]));
    }

    private static boolean isDrivingKey(KeyCode code) {
        for (KeyCode[] keys : KEYS) {
            for (KeyCode key : keys) {
                if (key == code) {
                    return true;
                }
            }
        }
        return false;
    }
}
