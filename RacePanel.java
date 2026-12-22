import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;

// The drawing canvas - overrides paintComponent to draw the track, cars, and info
class RacePanel extends JPanel {

    ArrayList<Car> cars;

    // Constructor receives the list of cars so we can draw each one
    RacePanel(ArrayList<Car> cars) {
        this.cars = cars;
        setBackground(new Color(20, 20, 20)); // dark background
    }

    // Swing calls this automatically whenever repaint() is requested
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g); // clears the old frame before drawing the new one
        int w = getWidth();

        g.setFont(new Font("Arial", Font.PLAIN, 13));

        // One-line strategy hint on the dark background above the first lane
        g.setColor(new Color(190, 190, 190));
        g.drawString("SOFT = fast but wears quickly, HARD = slow but lasts. Box when wear gets high.", 5, 15);

        // White finish line on the right side of the panel
        g.setColor(Color.WHITE);
        g.fillRect(w - 50, 0, 4, getHeight());
        g.drawString("FINISH", w - 72, 14);

        // Draw each car's lane strip, car circle, and status text
        for (int i = 0; i < cars.size(); i++) {
            Car c = cars.get(i);
            int top = c.laneY; // top y of this car's lane strip

            // Dark grey lane background
            g.setColor(new Color(55, 55, 55));
            g.fillRect(0, top, w, 80);

            // Coloured filled circle = the car
            g.setColor(c.color);
            g.fillOval(c.x, top + 15, 40, 30);
            g.setColor(Color.BLACK);
            g.drawOval(c.x, top + 15, 40, 30); // outline for clarity

            // Pick the right status badge
            String status = "";
            if      (c.inPit)        status = "  [IN PIT]";
            else if (c.waitingForPit) status = "  [WAITING FOR PIT]";
            else if (c.boxRequested)  status = "  [BOX THIS LAP]";

            // One line of info per car at the bottom of the lane strip
            g.setColor(Color.WHITE);
            String info = c.name
                + "   Lap " + c.laps + "/8"
                + "   Tyre: " + c.tyre
                + "   Wear: " + (int)(c.wear * 100) + "%"
                + status;
            g.drawString(info, 5, top + 68);
        }

        // If the race has ended, show a winner banner in the middle
        if (Car.raceOver && !Car.winner.isEmpty()) {
            g.setColor(new Color(30, 30, 30));
            g.fillRect(w / 2 - 155, getHeight() / 2 - 22, 310, 44);
            g.setColor(new Color(255, 215, 0)); // gold
            g.setFont(new Font("Arial", Font.BOLD, 20));
            g.drawString("WINNER: " + Car.winner, w / 2 - 110, getHeight() / 2 + 8);
        }
    }
}
