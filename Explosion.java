import java.awt.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Explosion {
    private List<Particle> particles = new ArrayList<>();
    private boolean finished = false;
    private int life = 0;
    private static final int MAX_LIFE = 40;

    public Explosion(int cx, int cy) {
        Random rnd = new Random();
        for (int i = 0; i < 30; i++) {
            double angle = rnd.nextDouble() * 2 * Math.PI;
            double speed = 1 + rnd.nextDouble() * 5;
            Color c = new Color(
                200 + rnd.nextInt(55),
                rnd.nextInt(120),
                0
            );
            particles.add(new Particle(cx, cy,
                (float)(Math.cos(angle) * speed),
                (float)(Math.sin(angle) * speed),
                c, 4 + rnd.nextInt(6)));
        }
    }

    public void update() {
        life++;
        particles.forEach(Particle::update);
        if (life > MAX_LIFE) finished = true;
    }

    public void draw(Graphics2D g2) {
        float alpha = 1f - (float) life / MAX_LIFE;
        for (Particle p : particles) {
            AlphaComposite ac = AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha);
            g2.setComposite(ac);
            g2.setColor(p.color);
            g2.fillOval((int) p.x, (int) p.y, p.size, p.size);
        }
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));
    }

    public boolean isFinished() { return finished; }

    private static class Particle {
        float x, y, vx, vy;
        Color color;
        int size;
        Particle(int x, int y, float vx, float vy, Color c, int size) {
            this.x = x; this.y = y;
            this.vx = vx; this.vy = vy;
            this.color = c; this.size = size;
        }
        void update() {
            x += vx; y += vy;
            vy += 0.2f; // gravity
            vx *= 0.95f;
        }
    }
}
