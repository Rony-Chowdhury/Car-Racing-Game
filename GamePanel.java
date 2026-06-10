import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

public class GamePanel extends JPanel implements ActionListener, KeyListener {

    public static final int WIDTH  = 480;
    public static final int HEIGHT = 600;

    private enum State { PLAYING, PAUSED, GAME_OVER }

    private Timer gameTimer;
    private Road road;
    private PlayerCar player;
    private List<EnemyCar> enemies    = new ArrayList<>();
    private List<Explosion> explosions = new ArrayList<>();
    private SoundManager sound;
    private ScoreManager scoreManager;
    private String username;

    private State state = State.PLAYING;
    private int score;
    private int highScore;
    private int speed      = 5;
    private int spawnTimer = 0;
    private int spawnDelay = 60;
    private Random rnd     = new Random();

    private int[] laneXPositions;
    private boolean[] laneAvailable;

    private int speedFlash = 0;

    public GamePanel(String username) {
        this.username     = username;
        this.sound        = new SoundManager();
        this.scoreManager = new ScoreManager();
        this.highScore    = scoreManager.getHighScore(username);

        setPreferredSize(new Dimension(WIDTH, HEIGHT));
        setBackground(Color.BLACK);
        setFocusable(true);
        addKeyListener(this);

        road            = new Road(WIDTH, HEIGHT);
        laneXPositions  = road.getLaneXPositions(40);
        laneAvailable   = new boolean[laneXPositions.length];
        player          = new PlayerCar(laneXPositions);

        gameTimer = new Timer(1000 / 60, this); // 60 FPS
    }

    public void startGame() {
        resetGame();
        gameTimer.start();
        requestFocusInWindow();
    }

    private void resetGame() {
        score      = 0;
        speed      = 5;
        spawnTimer = 0;
        spawnDelay = 60;
        state      = State.PLAYING;
        enemies.clear();
        explosions.clear();
        road    = new Road(WIDTH, HEIGHT);
        laneXPositions = road.getLaneXPositions(40);
        player  = new PlayerCar(laneXPositions);
    }

    public void actionPerformed(ActionEvent e) {
        if (state == State.PLAYING) {
            update();
        }
        repaint();
    }

    private void update() {
        road.update(speed);
        player.update(speed); // no vertical movement but keeps interface clean

        spawnTimer++;
        if (spawnTimer >= spawnDelay) {
            spawnEnemy();
            spawnTimer = 0;
            spawnDelay = Math.max(25, spawnDelay - 1);
        }

        Iterator<EnemyCar> it = enemies.iterator();
        while (it.hasNext()) {
            EnemyCar ec = it.next();
            ec.update(speed);
            // Scored when enemy passes player
            if (!ec.scored && ec.y > player.y + player.height) {
                ec.scored = true;
                score++;
                sound.playScore();
                if (score % 10 == 0) {
                    speed++;
                    spawnDelay = Math.max(20, spawnDelay - 3);
                    speedFlash = 40;
                    sound.playSpeedUp();
                }
                if (score > highScore) {
                    highScore = score;
                }
            }
            if (ec.isOffScreen(HEIGHT)) {
                it.remove();
                continue;
            }
            if (ec.getBounds().intersects(player.getBounds())) {
                triggerCollision(ec);
                return;
            }
        }

        explosions.removeIf(ex -> { ex.update(); return ex.isFinished(); });

        if (speedFlash > 0) speedFlash--;

        if (rnd.nextInt(30) == 0) sound.playEngine();
    }

    private void spawnEnemy() {
        for (int i = 0; i < laneAvailable.length; i++) {
            laneAvailable[i] = true;
        }
        for (EnemyCar ec : enemies) {
            if (ec.y < 120) {
                for (int i = 0; i < laneXPositions.length; i++) {
                    if (Math.abs(ec.x - laneXPositions[i]) < 50) {
                        laneAvailable[i] = false;
                    }
                }
            }
        }
        List<Integer> free = new ArrayList<>();
        for (int i = 0; i < laneAvailable.length; i++) {
            if (laneAvailable[i]) free.add(i);
        }
        if (free.isEmpty()) return;
        int lane = free.get(rnd.nextInt(free.size()));
        enemies.add(new EnemyCar(laneXPositions[lane], -80));
    }

    private void triggerCollision(EnemyCar ec) {
        explosions.add(new Explosion(player.x + player.width / 2, player.y + player.height / 2));
        explosions.add(new Explosion(ec.x + ec.width / 2, ec.y + ec.height / 2));
        sound.playCollision();
        scoreManager.saveScore(username, score);
        highScore = scoreManager.getHighScore(username);
        state = State.GAME_OVER;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        road.draw(g2);

        if (state != State.GAME_OVER || !explosions.isEmpty()) {
            for (EnemyCar ec : enemies) ec.draw(g2);
            if (state != State.GAME_OVER) player.draw(g2);
        }
        for (Explosion ex : explosions) ex.draw(g2);

        drawHUD(g2);

        if (speedFlash > 0) drawSpeedFlash(g2);
        if (state == State.PAUSED)   drawPauseOverlay(g2);
        if (state == State.GAME_OVER) drawGameOverOverlay(g2);
    }

    private void drawHUD(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 160));
        g2.fillRoundRect(8, 8, 190, 70, 12, 12);

        g2.setFont(new Font("Arial Black", Font.BOLD, 13));
        g2.setColor(new Color(0, 220, 255));
        g2.drawString("SCORE: " + score, 18, 30);

        g2.setColor(new Color(255, 215, 0));
        g2.drawString("BEST:  " + highScore, 18, 50);

        g2.setColor(new Color(255, 160, 60));
        g2.drawString("SPEED: " + speed, 18, 70);

        g2.setFont(new Font("Arial", Font.ITALIC, 11));
        g2.setColor(new Color(180, 200, 255, 180));
        String userLabel = "Player: " + username;
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(userLabel, WIDTH - fm.stringWidth(userLabel) - 10, 22);

        g2.setFont(new Font("Arial", Font.PLAIN, 10));
        g2.setColor(new Color(120, 140, 180, 140));
        g2.drawString("← → Move  |  SPACE Pause", 105, HEIGHT - 10);
    }

    private void drawSpeedFlash(Graphics2D g2) {
        float alpha = (float) speedFlash / 40f * 0.4f;
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));
        g2.setColor(new Color(255, 200, 0));
        g2.fillRect(0, 0, WIDTH, HEIGHT);
        g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 1f));

        g2.setFont(new Font("Arial Black", Font.BOLD, 22));
        g2.setColor(Color.WHITE);
        String msg = "SPEED UP!";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(msg, (WIDTH - fm.stringWidth(msg)) / 2, HEIGHT / 2 - 20);
    }

    private void drawPauseOverlay(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 160));
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        g2.setFont(new Font("Arial Black", Font.BOLD, 36));
        g2.setColor(new Color(0, 220, 255));
        String p = "PAUSED";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(p, (WIDTH - fm.stringWidth(p)) / 2, HEIGHT / 2 - 20);

        g2.setFont(new Font("Arial", Font.PLAIN, 16));
        g2.setColor(Color.WHITE);
        String sub = "Press SPACE to resume";
        fm = g2.getFontMetrics();
        g2.drawString(sub, (WIDTH - fm.stringWidth(sub)) / 2, HEIGHT / 2 + 20);
    }

    private void drawGameOverOverlay(Graphics2D g2) {
        g2.setColor(new Color(0, 0, 0, 190));
        g2.fillRect(0, 0, WIDTH, HEIGHT);

        int cx = WIDTH / 2 - 160, cy = HEIGHT / 2 - 130;
        g2.setColor(new Color(20, 20, 50, 230));
        g2.fillRoundRect(cx, cy, 320, 260, 20, 20);
        g2.setStroke(new BasicStroke(2f));
        GradientPaint border = new GradientPaint(cx, cy, new Color(255, 80, 80), cx + 320, cy + 260, new Color(255, 180, 0));
        g2.setPaint(border);
        g2.drawRoundRect(cx, cy, 320, 260, 20, 20);
        g2.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        g2.setColor(Color.WHITE);
        g2.drawString("💥", WIDTH / 2 - 22, cy + 55);

        g2.setFont(new Font("Arial Black", Font.BOLD, 32));
        g2.setColor(new Color(255, 80, 80));
        String go = "GAME OVER";
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(go, (WIDTH - fm.stringWidth(go)) / 2, cy + 100);


        g2.setFont(new Font("Arial", Font.BOLD, 16));
        g2.setColor(new Color(0, 220, 255));
        String sc = "Score: " + score;
        fm = g2.getFontMetrics();
        g2.drawString(sc, (WIDTH - fm.stringWidth(sc)) / 2, cy + 135);

        g2.setColor(new Color(255, 215, 0));
        String hs = "Best: " + highScore;
        fm = g2.getFontMetrics();
        g2.drawString(hs, (WIDTH - fm.stringWidth(hs)) / 2, cy + 160);


        g2.setFont(new Font("Arial", Font.PLAIN, 14));
        g2.setColor(Color.WHITE);
        String r = "Press R to Restart";
        fm = g2.getFontMetrics();
        g2.drawString(r, (WIDTH - fm.stringWidth(r)) / 2, cy + 200);

        g2.setColor(new Color(150, 180, 220));
        String esc = "Press ESC for Menu";
        fm = g2.getFontMetrics();
        g2.drawString(esc, (WIDTH - fm.stringWidth(esc)) / 2, cy + 228);
    }

    @Override
    public void keyPressed(KeyEvent e) {
        int key = e.getKeyCode();
        if (state == State.PLAYING) {
            if (key == KeyEvent.VK_LEFT)  player.moveLeft();
            if (key == KeyEvent.VK_RIGHT) player.moveRight();
            if (key == KeyEvent.VK_SPACE) state = State.PAUSED;
        } else if (state == State.PAUSED) {
            if (key == KeyEvent.VK_SPACE) state = State.PLAYING;
        } else if (state == State.GAME_OVER) {
            if (key == KeyEvent.VK_R) resetGame();
            if (key == KeyEvent.VK_ESCAPE) {
                gameTimer.stop();
                sound.shutdown();
                JFrame frame = (JFrame) SwingUtilities.getWindowAncestor(this);
                frame.dispose();
                SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
            }
        }
    }

    @Override public void keyReleased(KeyEvent e) {}
    @Override public void keyTyped(KeyEvent e)    {}
}
