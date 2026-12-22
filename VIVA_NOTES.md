# F1 Race Strategy Simulator – Viva Notes

---

## File-by-File Walkthrough

### Tyre.java
**What it does:** Defines the three tyre types as an `enum`. Each constant carries two data values: `speed` (pixels per frame) and `wearPerLap` (how much wear is added each lap).

**Key points to explain:**
- An `enum` is a special class whose instances are fixed named constants.
- `SOFT(6, 0.25)` calls the enum constructor with `speed=6` and `wearPerLap=0.25`.
- The wear rates were tuned so a SOFT car that **never pits** loses to one that **pits once**: SOFT degrades so fast (0.25/lap) it hits 100 % wear by lap 4-5 and crawls at 1 px/frame, while a mid-race pit gives fresh tyres and a clear time advantage.
- Because speed and wear are stored directly on the constant, any code can write `Tyre.SOFT.speed` instead of a separate lookup table.

---

### BoxNotAllowedException.java
**What it does:** A user-defined exception that is thrown when a pit-box request is impossible (race not started, or car already heading to pit).

**Key points to explain:**
- It `extends Exception`, which makes it a *checked* exception — the compiler forces callers to handle it with `try/catch`.
- `super(msg)` passes the message to `Exception`'s constructor so `ex.getMessage()` works normally.
- Having a named exception is clearer than returning `false` or printing a log line — the calling code *must* acknowledge the problem.

---

### PitLane.java
**What it does:** A single object shared by all Car threads. Its one method, `pitStop()`, simulates a tyre change.

**Key points to explain:**
- The `synchronized` keyword places a lock on the `PitLane` *instance*. Only one thread may execute `pitStop()` at a time.
- When Car A is inside `pitStop()`, Car B calling `pitStop()` on the *same object* blocks at the method entry.  
  This is exactly why the second car shows **WAITING FOR PIT** on screen.
- `Thread.sleep(2000)` is inside a `try/catch` because `InterruptedException` is a checked exception — the compiler requires it to be handled.

---

### Car.java
**What it does:** Each `Car` is a thread. When `start()` is called, Java runs `run()` in a new OS thread, so all three cars move simultaneously.

**Walk through `run()`:**
1. Loop while `laps < 5` and the race isn't over.
2. Compute effective speed: `tyre.speed * (1 − wear × 0.8)`. As wear rises toward 1.0, speed drops to **20 % of base** (very slow by design — forces strategy).
3. Advance `x` by that speed each frame.
4. When `x` reaches the finish line, increment `laps` and add wear.
5. If the player requested a pit stop, set `waitingForPit = true` (shown on screen), then call `pitLane.pitStop(this)` — which may block.
6. Sleep 30 ms so the animation runs at ~33 fps.

**`declareWinner` is `static synchronized`:** When the first car reaches lap 8 it calls `declareWinner(this)`. The lock means only the first caller sets `raceOver = true` and writes `winner`. Every subsequent caller sees `raceOver` already `true` and does nothing — no double winner possible.

**`generation` / `myGeneration`:** A `static int generation` on `Car` starts at 0. When "New Race" is clicked, `newRace()` increments it. Each `Car` stores `myGeneration = generation` at creation. The `run()` while-loop checks `myGeneration == Car.generation`; as soon as the counter advances, all old threads see the mismatch and exit within one iteration (at most 30 ms). This avoids the problem of old threads polluting the new race.

**`requestBox` throws `BoxNotAllowedException`:** Demonstrates user-defined exceptions in a realistic scenario.

---

### RacePanel.java
**What it does:** A `JPanel` subclass that overrides `paintComponent` to draw the race track, finish line, car circles, and info text.

**Key points to explain:**
- `extends JPanel` + `@Override paintComponent(Graphics g)` — this is *method overriding*. Swing calls our version instead of the default one.
- `super.paintComponent(g)` must be the first line; it fills the background colour and clears the previous frame. Without it, old frames leave ghost images.
- Car threads call `panel.repaint()`. `repaint()` is thread-safe — it *schedules* a call to `paintComponent` on the Event Dispatch Thread (EDT). It never calls `paintComponent` directly.
- The status badges (`[IN PIT]`, `[WAITING FOR PIT]`, `[BOX THIS LAP]`) are determined by reading three `boolean` flags on each `Car`.
- A one-line hint ("SOFT = fast but wears quickly…") is drawn at y=15 on the dark panel background above the first lane, using a light grey colour so it's readable but not distracting.

---

### Main.java
**What it does:** Creates the `JFrame`, places `RacePanel` in the centre, adds five buttons, handles pit-stop dialogs, saves/reads the results file.

**Anonymous inner classes for buttons:**
```java
startBtn.addActionListener(new ActionListener() {
    public void actionPerformed(ActionEvent e) { ... }
});
```
`ActionListener` is an interface. `new ActionListener() { ... }` creates a nameless class that implements it right here. This is an *anonymous inner class*.

**`makeBoxBtn(final int idx)` private helper:** The box-button creation was extracted into its own method so the constructor stays short. `idx` is `final` because it is captured by the anonymous `ActionListener` inside the helper — Java requires captured local variables to be effectively final.

**`newRace()` and the "New Race" button:** Increments `Car.generation` (which signals all running car threads to exit), resets all static flags, creates a new `PitLane` instance, clears the `ArrayList`, and adds three fresh `Car` objects. Because `RacePanel` holds a reference to the same `ArrayList` object, the panel instantly sees the new cars on the next repaint — no need to recreate the panel.

**`startMonitor()` captures generation:** The monitor thread captures `myGen = Car.generation` at the moment it is started. If "New Race" is clicked before the race finishes, `Car.generation` advances and the orphaned monitor sees `generation != myGen`, stops polling, and does **not** call `showWinner()` — preventing a stale dialog or double file write.

**`FileOutputStream(file, true)` — append mode:** The second argument `true` means: "open the file and position the write pointer at the end." Each race result is added after the previous ones. Without `true`, every run would overwrite the file.

**`FileInputStream` for History:** Reads the file as raw bytes into a `byte[]`, then converts to `String` for display.

**`startMonitor()` thread:** A plain anonymous `Thread` subclass polls `Car.raceOver` every 100 ms. When the race ends it uses `SwingUtilities.invokeLater` to run `showWinner()` on the EDT (Swing components must only be touched from the EDT).

---

## ~20 Likely Viva Questions

**Q1. What is an `enum` and why use it here instead of `int` constants?**  
An `enum` is a type whose only values are the named constants you declare. It is safer than integers because you cannot pass an invalid value, and each constant can store extra data (speed, wearPerLap) directly.

**Q2. Why does `Car` use `extends Thread` instead of `implements Runnable`?**  
Both work. `extends Thread` lets you call `start()` on the `Car` object directly. `implements Runnable` is preferred in real code because Java has single inheritance, but `extends Thread` is simpler to explain.

**Q3. What is the difference between `start()` and `run()`?**  
`run()` executes the method in the *calling* thread — no new thread is created.  
`start()` creates a new OS thread and that thread calls `run()` for you. Always call `start()` when you want parallel execution.

**Q4. What does `synchronized` do in `pitStop()`?**  
It places a lock on the `PitLane` object. Only one thread may be inside the method at a time. If Car B calls `pitStop()` while Car A is inside, Car B blocks at the entry until Car A's call returns.

**Q5. What would happen if `pitStop()` were NOT `synchronized`?**  
Two cars could be serviced simultaneously. Both would set each other's `tyre` and reset each other's `wear`, causing incorrect state. You could also see the "IN PIT" badge appear for two cars at once with no waiting.

**Q6. What would happen if `declareWinner()` were NOT `synchronized`?**  
Two car threads could both check `raceOver == false` at the same instant, both pass the `if`, and both set `winner` — producing two or more "winner" dialogs and two entries in the results file.

**Q7. What is a user-defined exception and why create one here?**  
A class that `extends Exception` (or `RuntimeException`). We create `BoxNotAllowedException` to give a *specific, descriptive* error for an invalid pit request. The compiler forces callers to handle it with `try/catch`.

**Q8. What does `super(msg)` do in `BoxNotAllowedException`?**  
It calls the constructor of the parent class `Exception`, passing `msg` as the message. This is why `ex.getMessage()` returns the correct string.

**Q9. Why is `Thread.sleep()` inside a `try/catch`?**  
`Thread.sleep()` declares `throws InterruptedException`. Java forces you to handle any checked exception. The catch block restores the interrupted flag so the JVM can handle the interruption correctly.

**Q10. What is `InterruptedException`?**  
An exception thrown when a sleeping or waiting thread is interrupted by another thread calling `thread.interrupt()`. It wakes the sleeping thread early.

**Q11. How does `FileOutputStream` append mode work?**  
`new FileOutputStream("race_results.txt", true)` — the second argument `true` opens the file at its end. Each `write()` adds bytes after the existing content. Without `true`, the file is truncated (overwritten) every time.

**Q12. How do you read a whole file with `FileInputStream`?**  
Create a `byte[]` of size `file.length()`, call `fis.read(data)`, then convert with `new String(data)`. All bytes of the file are loaded into memory at once.

**Q13. What is `paintComponent(Graphics g)` and why do we override it?**  
`paintComponent` is the method Swing calls to draw a `JPanel`. We override it to draw the track, cars, and text instead of the default blank panel. The `Graphics` object is a drawing context (like a pen on a canvas).

**Q14. Why must `super.paintComponent(g)` be called first?**  
The parent's implementation clears the panel to its background colour. Without it, every frame is drawn on top of the previous frame, leaving ghost trails of the moving cars.

**Q15. What does `repaint()` do?**  
`repaint()` is thread-safe. Car threads call it to *request* that Swing schedule a call to `paintComponent` on the Event Dispatch Thread. It doesn't draw immediately; it marks the component as "needs repainting."

**Q16. What is an anonymous inner class? Give an example.**  
A class with no name, defined and instantiated in one expression:
```java
new ActionListener() {
    public void actionPerformed(ActionEvent e) { ... }
}
```
It implements `ActionListener` without needing a separate named class file.

**Q17. Why is `final int idx = i` needed in the box-button loop?**  
Variables referenced inside an anonymous inner class must be effectively final (they cannot be reassigned). `i` changes each iteration, so we copy it into `idx` which never changes after assignment.

**Q18. What is `SwingUtilities.invokeLater()` and why is it used?**  
It schedules a `Runnable` to run on the Event Dispatch Thread (EDT). Swing components must only be read/modified from the EDT. When a background thread detects the race is over, it uses `invokeLater` to safely show the winner dialog.

**Q19. Where is inheritance used in this project? Where is method overriding?**  
Inheritance: `Car extends Thread`, `RacePanel extends JPanel`, `BoxNotAllowedException extends Exception`.  
Overriding: `Car.run()` overrides `Thread.run()`, `RacePanel.paintComponent()` overrides `JPanel.paintComponent()`.

**Q20. What is `static` in Java? Give two examples from this project.**  
`static` members belong to the *class*, not to any individual object. All instances share one copy.  
Examples: `Car.raceOver` (one flag for the whole race, not per car), `Car.declareWinner()` (one method that sets the shared winner, not tied to one car object).

**Q22. How does the "New Race" button work without restarting the app? What is the generation counter?**  
`newRace()` increments `Car.generation`. Every car thread's `run()` loop checks `myGeneration == Car.generation` on each iteration; as soon as the counter advances, old threads fail that check and exit (within at most 30 ms, the duration of one `Thread.sleep(30)`). The method then resets all shared flags, creates a new `PitLane`, and fills the shared `ArrayList` with fresh `Car` objects. Since `RacePanel` holds a reference to the same `ArrayList`, the next repaint automatically shows the reset cars. Without the generation counter, an old thread might keep running into the new race, corrupting lap counts.

**Q23. Why create a new `PitLane` on each New Race instead of reusing the old one?**  
If a car was blocked waiting for the pit-lane lock when "New Race" was clicked, it still holds a reference to the old `PitLane`. Creating a fresh `PitLane` for the new race means new cars use a different lock — the old blocked thread (if any) eventually gets the old lock, services itself on the old object, then exits when it sees the generation mismatch. The two races never share a lock.

**Q21. How did you tune the numbers so strategy matters? Walk us through the maths.**  
The wear multiplier is 0.8, so at 100 % wear: `speed × (1 − 0.8) = speed × 0.2` — only 20 % of base speed.  
SOFT wearPerLap = 0.25, so after 4 laps wear = 1.0 and speed = 1 px/frame.  
SOFT no-pit (5 laps) ≈ 133 + 200 + 267 + 400 + 800 = **1800 frames ≈ 54 s**.  
SOFT with one pit at lap 3 → fresh SOFT ≈ 133 + 200 + 267 + (pit 67) + 133 + 200 = **1000 frames ≈ 30 s**.  
The 24-second gap makes the strategy choice clearly visible even in a short demo.

**Bonus Q. What is `ArrayList<Car>` and why use it over `Car[]`?**  
`ArrayList` is a resizable array from `java.util`. Unlike a plain array, it doesn't need a fixed size at creation and provides `add()`, `get()`, and `size()`. We use it because the number of cars could change, and it integrates cleanly with for-each loops.
