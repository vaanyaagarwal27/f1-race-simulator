# F1 Race Strategy Simulator

A desktop race-strategy game built with **Java** and **Swing** in which three cars race at the same time, each running on its own thread. You play the team strategist: decide **when** each car pits and **which tyre** it gets. Tyres wear every lap, worn tyres make the car slower, and only one car can use the pit lane at a time.

Built as the **Alternate Assessment Tool (AAT) mini-project** for **Object Oriented Java Programming (26CS3PCOOP)**, BMS College of Engineering, Department of CSE, 2026–2027.

![Race start](screenshots/race-start.png)

---

## Features
- **Three cars racing at once:** Hamilton, Verstappen and Leclerc each run on a separate `Thread` and move independently across their own lane. The first car to finish **8 laps** wins.
- **Tyre strategy:** Three compounds, `SOFT`, `MEDIUM` and `HARD`, each with its own speed and wear rate, defined in an `enum`. Each car starts on a different compound.
- **Tyre wear that matters:** Wear builds up after every lap and slows the car down. On fully worn tyres a car runs at only about **20%** of its normal speed.
- **Pit stops you control:** Press **Box Car 1 / 2 / 3**, choose a new tyre, and the car pits at the end of its current lap. Each stop takes **2 seconds**, fits fresh tyres and resets wear to 0%.
- **Single synchronized pit lane:** `pitStop()` is `synchronized`, so if two cars pit together the second one shows **[WAITING FOR PIT]** until the lane is free.
- **Live status on screen:** Every car shows its lap, tyre, wear % and pit status (`[BOX THIS LAP]`, `[WAITING FOR PIT]`, `[IN PIT]`).
- **Rule checking with a custom exception:** Boxing a car before the race starts, or one that is already heading to the pit, throws `BoxNotAllowedException` and shows the message in a dialog.
- **Race history saved to a file:** Each result (winner, starting tyre, pit stops) is appended to `race_results.txt` with `FileOutputStream` and read back with `FileInputStream` from the **History** button.
- **New Race:** Resets all cars so you can race again without restarting the program.

---

## How the Strategy Works

| Tyre | Speed (pixels per frame) | Wear added per lap | Laps until fully worn |
|---|---|---|---|
| `SOFT` | 6 | 25% | 4 |
| `MEDIUM` | 5 | 15% | about 7 |
| `HARD` | 4 | 8% | 12+ |

Speed on track is reduced by wear:

```text
speed = tyreSpeed × (1 − wear × 0.8)      (never below 1)
```

So a SOFT car is at 6 px/frame on fresh tyres, about 3 px/frame at 50% wear, and crawling at 1 px/frame at 100% wear.

**The trade-off:** a pit stop costs 2 seconds, but staying out on worn tyres costs far more over the following laps.

**Best strategy:** always choose **SOFT** and **pit every 2 laps**. At 50% wear a soft-tyre car is running at half speed, which costs more time than a 2-second stop.

Example: to make **Verstappen** win, leave Hamilton alone and box Verstappen onto SOFT when his counter shows **Lap 1/8**, **Lap 3/8** and **Lap 5/8**.

![Box this lap](screenshots/box-this-lap.png)

---

## Architecture Overview
The project has six small classes in the default package. Each class has one job:

```text
f1-race-simulator/
  Main.java                     Window (JFrame), cars, buttons, New Race, saving and reading history
  Car.java                      Car extends Thread: movement, laps, tyre wear, pit request, winner
  Tyre.java                     enum SOFT / MEDIUM / HARD with speed and wearPerLap
  PitLane.java                  synchronized pitStop(): one car in the pit lane at a time
  RacePanel.java                RacePanel extends JPanel: draws lanes, cars, status text, winner banner
  BoxNotAllowedException.java   User-defined checked exception for invalid pit requests
  VIVA_NOTES.md                 File-by-file walkthrough and practice viva questions
  screenshots/                  Images used in this README
```

```text
            Main (JFrame)
        /        |         \
   Buttons     Cars       RacePanel
      |      (threads)  <- repaint()
      | requestBox()
      v          |
     Car --------+--> Tyre (speed and wear)
                 +--> PitLane.pitStop()  (synchronized)
                 +--> declareWinner() --> race_results.txt
```

---

## Java Concepts Used

| Concept (syllabus unit) | Where it's used |
|---|---|
| Classes, objects, constructors, `this` (Unit 1) | `Car`, `Tyre`, `PitLane`, `RacePanel` constructors |
| `static` members (Unit 1) | Shared race state in `Car`: `raceOver`, `raceRunning`, `winner`, `pitLane` |
| Inheritance and `super` (Unit 2) | `Car extends Thread`, `RacePanel extends JPanel`, `Main extends JFrame`, `BoxNotAllowedException extends Exception` |
| Method overriding (Unit 2) | `run()` in `Car`, `paintComponent()` in `RacePanel` |
| Interfaces (Unit 2) | `ActionListener` and `Runnable` implemented with anonymous inner classes |
| Exception handling, user-defined exceptions (Unit 3) | `BoxNotAllowedException` with `throw` and `throws`; `try`/`catch` for `InterruptedException` and `IOException` |
| String handling (Unit 3) | Building the status line and the result line saved to the file |
| Multithreading, `synchronized` (Unit 4) | Each car is a thread; `synchronized pitStop()` and `static synchronized declareWinner()` |
| File I/O (Unit 4) | `FileOutputStream` (append mode) and `FileInputStream` for `race_results.txt` |
| Enumerations (Unit 4) | `enum Tyre` with fields and a constructor |
| Collections and generics (Unit 5) | `ArrayList<Car>` holds the cars |

---

## Setup & Run Steps

### Prerequisites
- **JDK 17 or later.** Check with `java -version`. If it's missing, install Temurin from [adoptium.net](https://adoptium.net) (Windows/Mac) or run `brew install openjdk` (Mac).
- No external libraries, no Maven or Gradle.

### Build & Run
1. Clone the repository:
   ```bash
   git clone https://github.com/vaanyaagarwal27/f1-race-simulator.git
   cd f1-race-simulator
   ```
2. Compile into an `out` folder, so the `.class` files stay separate from the code:
   ```bash
   javac -d out *.java
   ```
3. Run the app:
   ```bash
   java -cp out Main
   ```

On Windows, open the project folder in File Explorer, type `cmd` in the address bar, press Enter, and run the same two commands.

---

## User Guide (Quick Overview)
1. **Start:** Starts all three car threads.
2. **Box Car 1 / 2 / 3:** Choose `SOFT`, `MEDIUM` or `HARD`. The car shows **[BOX THIS LAP]** and pits when it next crosses the finish line.
3. **Watch the pit lane:** If two cars arrive together, one shows **[IN PIT]** and the other **[WAITING FOR PIT]**. That's the synchronized lock at work.
4. **Winner:** The first car to finish 8 laps gets a gold **WINNER** banner and a popup, and the result is saved.
5. **History:** Shows every saved result from `race_results.txt`.
6. **New Race:** Resets everything for another race.

![Pit stop](screenshots/pit-stop.png)

![Race winner](screenshots/race-winner.png)

---

## Limitations & Future Work
- **Simplified track:** Cars race in straight lanes instead of a real circuit, and there are no overtaking rules or lap times.
- **Only you make decisions:** Cars don't pit unless you box them, and there are no computer-controlled strategists.
- **File storage only:** Results go to a plain text file, not a database.
- **Future work:** a database for results (JDBC), a drawn circuit, more cars with AI strategies, weather such as rain needing different tyres, a safety car, lap timing, a sorted live leaderboard, and pause/speed controls.

---

## Team
| Name | USN |
|---|---|
| Vaanya Agarwal | 1BF25CS291 |
| Vaishnavi Sendilraj | 1BF25CS292 |
| U Nikhila Sai | 1BF25CS288 |
| Vidya Rohit | 1BF25CS296 |

**Faculty in charge:** Pradeep Sadanand, Assistant Professor, Department of CSE, BMS College of Engineering
