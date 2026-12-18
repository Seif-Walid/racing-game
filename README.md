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

Press P or Esc to pause. After the race ends press R to restart or Esc to go back to the menu.

## Structure

All code is in `src/main/java/com/racing`.

| Package        | Owner    | What it does                                   |
|----------------|----------|------------------------------------------------|
| `game`     | Seif     | Game loop, keyboard controls, collisions       |
| `vehicle`  | Marc     | Vehicle base class, Sports Car, Truck, Bike    |
| `track`    | Mohammed | Track layout, checkpoints, obstacles, boosts   |
| `race`     | Yusuf    | Laps, checkpoints order, timer, countdown, winner |
| `ui`       | Habiba   | Drawing the race, HUD, menus and screens       |
| `extras`   | Jana     | Lap records, pause menu, record banner         |

Each package already has a simple working version so the game runs from day one.
Owners replace it with the full version but keep the public methods other parts use.

## How the parts connect

`Main` opens the `MenuScreen`. Pressing Start Race calls `game.startRace(car1, car2, laps)`, which switches to the `RaceScreen`.

Every frame `Game`:

1. Updates the `RaceState` (countdown, timer, laps) and the `Track` (hidden obstacles come back).
2. If cars can drive, `Controls` passes each player's keys to their `Vehicle`.
3. `Collisions` moves the car, keeps it on screen, slows it on the grass, and lets any touched `TrackObject` apply its effect.
4. `LapTracker` saves best laps and race times and shows them on the `RecordBanner`.
5. `TrackPainter` draws the track, `RaceScreen` draws the objects, cars and HUD, and `Effects` adds skid marks, boost flames and dust.

## Methods each part offers

- `Vehicle`: `create`, `setControls`, `update`, `hitObstacle`, `boost`, `slowDown`, `disableSteering`, `setOffRoad`, `stop`, `reset`, `setPosition`, `getBounds`, `getName`, `getX`, `getY`, `getAngle`, `getSpeed`, `isDrifting`, `isBraking`, `isBoosting`, `isOffRoad`, `isSteeringDisabled`
- `Track`: `getCenterLine`, `isOnRoad`, `getWalls`, `getFinishLine`, `getCheckpoints`, `getObjects`, `getStartX`, `getStartY`, `getStartAngle`, `update`, `reset`
- `TrackObject`: `getBounds`, `getKind`, `getCenterX`, `getCenterY`, `getSize`, `getAngle`, `isActive`, `apply`
- `RaceState`: `setup`, `restart`, `update`, `canDrive`, `isFinished`, `getWinner`, `getCountdownText`, `getTime`, `getFinishTime`, `getCurrentLap`, `getLapsDone`, `getTotalLaps`, `getPosition`
- `RaceScreen`: `drawTrackObject`, `drawVehicle`, `updateHUD`, `showCountdown`, `showWinner`, `hideWinner`
- `LapTracker` / `LapRecords`: `start`, `update`, `isRaceRecord`, `getBestLap`, `getBestRaceTime`

## Rules

- Work on your own branch, never directly on `main`.
- Only change your own package. Need something new from another part? Ask its owner.
- Push small updates often, then send them to Seif to review and merge.
