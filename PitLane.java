// Represents the single pit lane - only one car can be serviced at a time
class PitLane {

    // synchronized: only one car thread may run this method at a time.
    // If Car A is pitting and Car B calls pitStop(), Car B waits at the door
    // until Car A's method returns and releases the lock.
    synchronized void pitStop(Car c) {
        c.waitingForPit = false; // lock acquired - car is now actively being serviced
        c.inPit = true;
        try {
            Thread.sleep(2000);  // simulate a 2-second tyre change
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt(); // restore interrupt flag
        }
        c.tyre = c.newTyre; // fit the tyre the player chose
        c.wear = 0;         // brand new tyres: wear resets to zero
        c.inPit = false;
    }
}
