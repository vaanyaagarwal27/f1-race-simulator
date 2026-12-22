// Defines the three F1 tyre compounds, each with its own speed and wear rate
enum Tyre {
    SOFT(6, 0.25), MEDIUM(5, 0.15), HARD(4, 0.08);

    final int speed;         // pixels the car moves per animation frame
    final double wearPerLap; // wear added to the car after each completed lap

    // Enum constructor - called once automatically for each constant above
    Tyre(int speed, double wearPerLap) {
        this.speed = speed;
        this.wearPerLap = wearPerLap;
    }
}
