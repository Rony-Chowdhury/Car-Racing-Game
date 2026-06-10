import java.awt.*;
import java.util.Random;

public class EnemyCar {
    public int x, y;
    public int width  = 40;
    public int height = 70;
    public boolean scored = false;
    private Color bodyColor;
    private Color roofColor;
    private static final Color[] COLORS = {
        new Color(220, 50, 50),
        new Color(50, 200, 80),
        new Color(220, 160, 30),
        new Color(180, 50, 220),
        new Color(220, 100, 50),
        new Color(50, 180, 220)
    };

    public EnemyCar(int x, int y) {
        this.x = x;
        this.y = y;
        Random rnd = new Random();
        bodyColor = COLORS[rnd.nextInt(COLORS.length)];
        roofColor = bodyColor.darker();
    }

    public void update(int speed) {
        y += speed;
    }

    public boolean isOffScreen(int panelHeight) {
        return y > panelHeight;
    }

    public Rectangle getBounds() {
        return new Rectangle(x, y, width, height);
    }

    public void draw(Graphics2D g2) {
        // Body
        g2.setColor(bodyColor);
        g2.fillRoundRect(x, y, width, height, 10, 10);

        // Roof
        g2.setColor(roofColor);
        g2.fillRoundRect(x + 6, y + 25, width - 12, 28, 6, 6);

        // Windshield (front = bottom since coming toward player)
        g2.setColor(new Color(180, 240, 255, 180));
        g2.fillRoundRect(x + 8, y + 26, width - 16, 12, 4, 4);

        // Rear window
        g2.setColor(new Color(150, 200, 230, 150));
        g2.fillRoundRect(x + 8, y + 8, width - 16, 10, 4, 4);

        // Wheels
        g2.setColor(Color.DARK_GRAY);
        g2.fillRoundRect(x - 6,         y + 8,           10, 18, 4, 4);
        g2.fillRoundRect(x + width - 4, y + 8,           10, 18, 4, 4);
        g2.fillRoundRect(x - 6,         y + height - 26, 10, 18, 4, 4);
        g2.fillRoundRect(x + width - 4, y + height - 26, 10, 18, 4, 4);

        // Wheel rims
        g2.setColor(new Color(200, 200, 200));
        g2.fillOval(x - 4,         y + 11,           6, 12);
        g2.fillOval(x + width - 2, y + 11,           6, 12);
        g2.fillOval(x - 4,         y + height - 23,  6, 12);
        g2.fillOval(x + width - 2, y + height - 23,  6, 12);

        // Headlights (top = front for enemy)
        g2.setColor(new Color(255, 60, 60, 200));
        g2.fillOval(x + 4,          y + 4, 10, 7);
        g2.fillOval(x + width - 14, y + 4, 10, 7);
    }
}
