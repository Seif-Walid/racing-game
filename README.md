# Racing Game

Two-player racing game in Java (JavaFX). Programming II project.

## Run

Open the folder in NetBeans (it is a Maven project) and press Run, or from a terminal:

```bash
mvn javafx:run
```

## Controls

| Player | Gas | Brake / Reverse | Left | Right |
|--------|-----|-----------------|------|-------|
| 1      | W   | S               | A    | D     |
| 2      | Up  | Down            | Left | Right |

Press R after the race ends to restart.

## Structure

All code is in `src/main/java/com/racing`.

| Package        | Owner    | What it does                                   |
|----------------|----------|------------------------------------------------|
| `game`     | Seif     | Game loop, keyboard controls, collisions       |
| `vehicle`  | Marc     | Vehicle base class, Sports Car, Truck, Bike    |
| `track`    | Mohammed | Track layout, checkpoints, obstacles, boosts   |
| `race`     | Yusuf    | Laps, checkpoints order, timer, countdown, winner |
| `ui`       | Habiba   | Drawing the race, HUD, menus and screens       |

Each package already has a simple working version so the game runs from day one.
Owners replace it with the full version but keep the public methods other parts use.

## How the parts connect

Every frame `Game`:

1. Updates the `Race` (countdown, timer, laps).
2. If cars can move, `Controls` passes each player's keys to their `Vehicle`.
3. `Collisions` moves the car, blocks walls and screen edges, and lets any touched `TrackObject` apply its effect.
4. `Renderer` draws everything.

Screens can start a race with `game.startRace(car1, car2, laps)`.

## Methods each part offers

- `Vehicle`: `setControls`, `update`, `hitObstacle`, `boost`, `disableSteering`, `stop`, `setPosition`, `getBounds`, `getName`, `getX`, `getY`, `getAngle`, `getSpeed`
- `Track`: `getWalls`, `getFinishLine`, `getCheckpoints`, `getObjects`, `getStartX`, `getStartY`
- `TrackObject`: `getBounds`, `isActive`, `apply`
- `Race`: `update`, `canMove`, `isFinished`, `getWinner`, `getCountdown`, `getTime`, `getLap`, `getLaps`

## Rules

- Work on your own branch, never directly on `main`.
- Only change your own package. Need something new from another part? Ask its owner.
- Push small updates often, then send them to Seif to review and merge.
