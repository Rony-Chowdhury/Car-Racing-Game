import java.awt.*;

public class PlayerCar {
    public int x, y;
    public int width  = 40;
    public int height = 70;
    private int lane;
    private int[] laneXPositions;

    public PlayerCar(int[] laneXPositions) {
        this.laneXPositions = laneXPositions;
        this.lane = 1; // start in middle lane
        this.x    = laneXPositions[lane];
        this.y    = 450;
    }

    public void update(int speed) { /* player stays vertically fixed */ }

    public void moveLeft() {
        if (lane > 0) {
            lane--;
            x = laneXPositions[lane];
        }
    }

    public void moveRight() {
        if (lane < laneXPositions.length - 1) {
            lane++;
            x = laneXPositions[lane];
        }
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public void draw(Graphics2D g2) {
        // Car body
        g2.setColor(new Color(0, 200, 255));
        g2.fillRoundRect(x, y, width, height, 10, 10);

        // Roof
        g2.setColor(new Color(0, 140, 200));
        g2.fillRoundRect(x + 6, y + 15, width - 12, 30, 6, 6);

        // Windshield
        g2.setColor(new Color(180, 240, 255, 200));
        g2.fillRoundRect(x + 8, y + 17, width - 16, 12, 4, 4);

        // Wheels
        g2.setColor(Color.DARK_GRAY);
        g2.fillRoundRect(x - 6,         y + 8,          10, 18, 4, 4);
        g2.fillRoundRect(x + width - 4, y + 8,          10, 18, 4, 4);
        g2.fillRoundRect(x - 6,         y + height - 26, 10, 18, 4, 4);
        g2.fillRoundRect(x + width - 4, y + height - 26, 10, 18, 4, 4);

        // Wheel rims
        g2.setColor(new Color(180, 180, 180));
        g2.fillOval(x - 4,          y + 11,          6, 12);
        g2.fillOval(x + width - 2,  y + 11,          6, 12);
        g2.fillOval(x - 4,          y + height - 23, 6, 12);
        g2.fillOval(x + width - 2,  y + height - 23, 6, 12);

        // Headlights glow
        g2.setColor(new Color(255, 255, 180, 200));
        g2.fillOval(x + 4,          y + height - 12, 10, 8);
        g2.fillOval(x + width - 14, y + height - 12, 10, 8);

        // Exhaust
        g2.setColor(new Color(100, 100, 100));
        g2.fillRect(x + 8,          y + height,     6, 4);
        g2.fillRect(x + width - 14, y + height,     6, 4);
    }

    public int getLane() { return lane; }
}
