# F1 Race Strategy Simulator

A Java Swing desktop app where three F1 cars race for 5 laps.  
You choose when each car pits and which tyre to fit.

## Requirements
- Java 8 or later (`java -version` to check)
- No external libraries needed

## How to compile
Open a terminal in the project folder and run:
```
javac *.java
```

## How to run
```
java Main
```

## How to play
1. Click **Start** – all three cars begin racing simultaneously.
2. Watch the wear percentage rise for each car.
3. Click **Box Car 1 / 2 / 3** → pick a tyre compound → the car pits at the end of the current lap.
4. If two cars pit at the same time, the second one waits outside until the first is done (the screen shows **WAITING FOR PIT**).
5. The first car to complete 5 laps wins. The result is saved to `race_results.txt`.
6. Click **History** at any time to see all past race results.

## Files
| File | Role |
|---|---|
| `Tyre.java` | Enum for SOFT / MEDIUM / HARD tyres |
| `BoxNotAllowedException.java` | Custom exception for invalid pit requests |
| `PitLane.java` | Synchronized pit-stop service |
| `Car.java` | Thread subclass – one per car |
| `RacePanel.java` | JPanel subclass – draws the race |
| `Main.java` | JFrame, buttons, file I/O |
