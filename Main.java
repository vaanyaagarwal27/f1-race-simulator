import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.io.*;

// Application entry point and main window (JFrame)
public class Main extends JFrame {

    static ArrayList<Car> cars      = new ArrayList<Car>();
    static RacePanel      racePanel;

    // Java program entry point
    public static void main(String[] args) {
        // Always build Swing UIs on the Event Dispatch Thread
        SwingUtilities.invokeLater(new Runnable() {
            public void run() { new Main(); }
        });
    }

    // Constructor: build the window, create cars, wire up buttons
    Main() {
        setTitle("F1 Race Strategy Simulator");
        setSize(900, 430);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        cars.add(new Car("Hamilton",   Color.RED,    30,  Tyre.SOFT));
        cars.add(new Car("Verstappen", Color.BLUE,   120, Tyre.MEDIUM));
        cars.add(new Car("Leclerc",    Color.YELLOW, 210, Tyre.HARD));

        racePanel = new RacePanel(cars);
        Car.panel = racePanel;
        add(racePanel, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel();

        JButton startBtn = new JButton("Start");
        startBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                if (!Car.raceRunning && !Car.raceOver) {
                    Car.raceRunning = true;
                    for (Car c : cars) c.start(); // each car runs in its own thread
                    startMonitor();
                }
            }
        });
        btnPanel.add(startBtn);

        // makeBoxBtn() builds each button; final idx is captured by the anonymous class
        for (int i = 0; i < 3; i++) btnPanel.add(makeBoxBtn(i));

        JButton newRaceBtn = new JButton("New Race");
        newRaceBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { newRace(); }
        });
        btnPanel.add(newRaceBtn);

        JButton histBtn = new JButton("History");
        histBtn.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) { showHistory(); }
        });
        btnPanel.add(histBtn);

        add(btnPanel, BorderLayout.SOUTH);
        setVisible(true);
    }

    // Creates a "Box Car N" button that asks for a tyre and calls requestBox()
    private static JButton makeBoxBtn(final int idx) {
        JButton b = new JButton("Box Car " + (idx + 1));
        b.addActionListener(new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                String[] opts = {"SOFT", "MEDIUM", "HARD"};
                int ch = JOptionPane.showOptionDialog(null,
                    "New tyre for " + cars.get(idx).name, "Pit Stop",
                    JOptionPane.DEFAULT_OPTION, JOptionPane.QUESTION_MESSAGE,
                    null, opts, opts[0]);
                if (ch >= 0) try {
                    cars.get(idx).requestBox(Tyre.values()[ch]);
                } catch (BoxNotAllowedException ex) {
                    JOptionPane.showMessageDialog(null, ex.getMessage());
                }
            }
        });
        return b;
    }

    // Resets all cars so the race can be run again without relaunching
    static void newRace() {
        Car.generation++;    // old threads check myGeneration == Car.generation and exit
        Car.raceOver    = false;
        Car.raceRunning = false;
        Car.winner      = "";
        Car.pitLane     = new PitLane(); // fresh lock - no stale blocked threads carry over
        cars.clear();
        cars.add(new Car("Hamilton",   Color.RED,    30,  Tyre.SOFT));
        cars.add(new Car("Verstappen", Color.BLUE,   120, Tyre.MEDIUM));
        cars.add(new Car("Leclerc",    Color.YELLOW, 210, Tyre.HARD));
        racePanel.repaint();
    }

    // Polls every 100 ms until the race ends, then shows the winner dialog on EDT
    static void startMonitor() {
        final int myGen = Car.generation; // capture which race this monitor belongs to
        new Thread() {
            public void run() {
                while (!Car.raceOver && Car.generation == myGen) {
                    try { Thread.sleep(100); } catch (InterruptedException e) {}
                }
                // Only fire if OUR race ended, not a New Race reset
                if (Car.raceOver && Car.generation == myGen) {
                    SwingUtilities.invokeLater(new Runnable() {
                        public void run() { showWinner(); }
                    });
                }
            }
        }.start();
    }

    // Shows winner dialog and appends result to race_results.txt (append mode)
    static void showWinner() {
        Car winCar = null;
        for (Car c : cars) if (c.name.equals(Car.winner)) { winCar = c; break; }
        if (winCar == null) return;

        JOptionPane.showMessageDialog(null, Car.winner + " wins the race!");
        String line = "Winner: " + winCar.name
                    + " | Starting tyre: " + winCar.startingTyre
                    + " | Pit stops: "     + winCar.pitStops + "\n";
        try {
            FileOutputStream fos = new FileOutputStream("race_results.txt", true);
            fos.write(line.getBytes());
            fos.close();
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Could not save result: " + ex.getMessage());
        }
    }

    // Reads race_results.txt with FileInputStream and shows all past results
    static void showHistory() {
        File f = new File("race_results.txt");
        if (!f.exists()) { JOptionPane.showMessageDialog(null, "No races yet."); return; }
        try {
            FileInputStream fis  = new FileInputStream(f);
            byte[]          data = new byte[(int) f.length()];
            fis.read(data);
            fis.close();
            JOptionPane.showMessageDialog(null, new String(data));
        } catch (IOException ex) {
            JOptionPane.showMessageDialog(null, "Error reading history: " + ex.getMessage());
        }
    }
}
