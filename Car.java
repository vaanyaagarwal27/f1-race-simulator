import java.awt.Color;

// Car extends Thread so each car runs simultaneously in its own thread
class Car extends Thread {

    // Per-car fields
    String name;
    Color  color;
    int    laneY;        // y-coordinate of this car's lane on the panel
    int    x, laps, pitStops;
    Tyre   tyre, newTyre, startingTyre;
    double wear;         // 0.0 (fresh) to 1.0 (completely worn)
    boolean boxRequested; // player has asked for a pit stop this lap
    boolean inPit;        // car is currently being serviced in the pit
    boolean waitingForPit;// car is queued at pit entry, waiting for the lock
    int     myGeneration; // which race this Car belongs to

    // Static fields shared by all Car instances (and by PitLane, Main, etc.)
    static boolean    raceOver    = false;
    static boolean    raceRunning = false;
    static String     winner      = "";
    static int        generation  = 0;   // incremented on New Race; old threads exit when theirs differs
    static RacePanel  panel;
    static PitLane    pitLane     = new PitLane();

    // Initialise all fields for one car
    Car(String name, Color color, int laneY, Tyre tyre) {
        this.name         = name;
        this.color        = color;
        this.laneY        = laneY;
        this.tyre         = tyre;
        this.newTyre      = tyre;
        this.startingTyre = tyre; // remember original tyre for the results file
        x = 0; laps = 0; wear = 0; pitStops = 0;
        myGeneration = generation; // lock this thread to the current race
    }

    // This is what the car's thread executes when start() is called
    public void run() {
        while (laps < 8 && !raceOver && myGeneration == Car.generation) {
            if (!inPit && !waitingForPit) {
                // At 100% wear speed drops to 20% of base (multiplier 0.8 is aggressive by design)
                int speed = (int)(tyre.speed * (1 - wear * 0.8));
                if (speed < 1) speed = 1;
                x += speed;

                // Car has crossed the finish line - lap complete
                if (x >= panel.getWidth() - 50) {
                    x = 0;
                    laps++;
                    wear = Math.min(1.0, wear + tyre.wearPerLap);

                    if (laps >= 8) {
                        declareWinner(this);
                        break; // exit loop; this car has finished
                    }

                    // If the player pressed a Box button, go to the pit lane now
                    if (boxRequested) {
                        pitStops++;
                        waitingForPit = true;      // flag: show "WAITING" on screen
                        pitLane.pitStop(this);     // may block if another car is inside
                        waitingForPit = false;
                        boxRequested  = false;
                    }
                }
            }
            panel.repaint();
            try { Thread.sleep(30); } catch (InterruptedException e) {}
        }
        panel.repaint(); // final paint so the finished car's state is shown
    }

    // synchronized ensures only the FIRST car to reach 8 laps declares victory
    static synchronized void declareWinner(Car c) {
        if (!raceOver) {
            raceOver = true;
            winner   = c.name;
        }
    }

    // Player presses a Box button; throws if the request cannot be accepted
    void requestBox(Tyre newTyre) throws BoxNotAllowedException {
        if (!raceRunning)
            throw new BoxNotAllowedException("Race has not started yet!");
        if (inPit || waitingForPit || boxRequested)
            throw new BoxNotAllowedException(name + " is already heading to the pit!");
        this.newTyre  = newTyre;
        boxRequested  = true;
    }
}
