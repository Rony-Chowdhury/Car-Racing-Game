import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.awt.geom.*;

public class LoginFrame extends JFrame {
    private AuthManager authManager = new AuthManager();
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JLabel statusLabel;
    private boolean isLoginMode = true;

    // Colors
    private static final Color BG_TOP       = new Color(10, 10, 30);
    private static final Color BG_BOT       = new Color(20, 20, 60);
    private static final Color CARD_BG      = new Color(25, 25, 55, 220);
    private static final Color ACCENT       = new Color(0, 220, 255);
    private static final Color ACCENT2      = new Color(255, 80, 120);
    private static final Color FIELD_BG     = new Color(15, 15, 40);
    private static final Color FIELD_BORDER = new Color(0, 180, 220, 150);
    private static final Color TEXT_COLOR   = new Color(210, 230, 255);
    private static final Color MUTED        = new Color(120, 140, 180);

    public LoginFrame() {
        setTitle("Car Racing Game – Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(480, 560);
        setLocationRelativeTo(null);
        setResizable(false);
        setContentPane(buildUI());
    }

    /* ── Main panel ──────────────────────────────────────────────── */
    private JPanel buildUI() {
        JPanel root = new JPanel(new GridBagLayout()) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(0, 0, BG_TOP, 0, getHeight(), BG_BOT);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
                drawStars(g2);
                drawRoad(g2);
            }
        };

        JPanel card = buildCard();
        root.add(card);
        return root;
    }

    private void drawStars(Graphics2D g2) {
        g2.setColor(new Color(255, 255, 255, 60));
        int[][] stars = {
            {40,30},{120,80},{200,20},{300,60},{400,40},{60,120},{340,100},
            {440,150},{80,200},{250,170},{380,220},{150,250},{420,280}
        };
        for (int[] s : stars) {
            g2.fillOval(s[0], s[1], 2, 2);
        }
    }

    private void drawRoad(Graphics2D g2) {
        g2.setColor(new Color(255, 255, 255, 15));
        g2.setStroke(new BasicStroke(3, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER, 10, new float[]{20, 20}, 0));
        g2.drawLine(240, 480, 200, 560);
        g2.drawLine(240, 480, 280, 560);
    }

    /* ── Card ────────────────────────────────────────────────────── */
    private JPanel buildCard() {
        JPanel card = new JPanel() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(CARD_BG);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 30, 30);
                // Glow border
                g2.setStroke(new BasicStroke(2f));
                GradientPaint border = new GradientPaint(0, 0, ACCENT, getWidth(), getHeight(), ACCENT2);
                g2.setPaint(border);
                g2.drawRoundRect(1, 1, getWidth()-2, getHeight()-2, 30, 30);
            }
        };
        card.setOpaque(false);
        card.setPreferredSize(new Dimension(380, 460));
        card.setLayout(new BoxLayout(card, BoxLayout.Y_AXIS));
        card.setBorder(new EmptyBorder(30, 40, 30, 40));

        // Title icon
        JLabel icon = new JLabel("🏎️", SwingConstants.CENTER);
        icon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 48));
        icon.setAlignmentX(CENTER_ALIGNMENT);

        // Game title
        JLabel title = new JLabel("CAR RACING", SwingConstants.CENTER);
        title.setFont(new Font("Arial Black", Font.BOLD, 22));
        title.setForeground(ACCENT);
        title.setAlignmentX(CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("Fast. Furious. Fun.", SwingConstants.CENTER);
        subtitle.setFont(new Font("SansSerif", Font.ITALIC, 12));
        subtitle.setForeground(MUTED);
        subtitle.setAlignmentX(CENTER_ALIGNMENT);

        // Mode toggle label
        JLabel modeLabel = new JLabel("LOGIN", SwingConstants.CENTER);
        modeLabel.setFont(new Font("Arial", Font.BOLD, 15));
        modeLabel.setForeground(TEXT_COLOR);
        modeLabel.setAlignmentX(CENTER_ALIGNMENT);

        // Fields
        usernameField  = createStyledTextField("Username");
        passwordField  = createStyledPasswordField("Password");

        // Buttons
        JButton actionBtn = createGlowButton("LOGIN", ACCENT, new Color(0, 180, 220));
        JButton toggleBtn = createTextButton("Don't have an account? Register");

        statusLabel = new JLabel(" ", SwingConstants.CENTER);
        statusLabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        statusLabel.setForeground(ACCENT2);
        statusLabel.setAlignmentX(CENTER_ALIGNMENT);

        // Action
        actionBtn.addActionListener(e -> {
            String user = usernameField.getText().trim();
            String pass = new String(passwordField.getPassword()).trim();
            if (isLoginMode) {
                if (authManager.login(user, pass)) {
                    openGame(user);
                } else {
                    showStatus("❌ Invalid username or password!", ACCENT2);
                }
            } else {
                if (authManager.register(user, pass)) {
                    showStatus("✅ Registered! Please log in.", new Color(80, 220, 120));
                    switchMode(modeLabel, actionBtn, toggleBtn);
                } else {
                    showStatus("❌ Username exists or fields empty!", ACCENT2);
                }
            }
        });

        toggleBtn.addActionListener(e -> switchMode(modeLabel, actionBtn, toggleBtn));

        // Layout
        card.add(icon);
        card.add(Box.createVerticalStrut(4));
        card.add(title);
        card.add(Box.createVerticalStrut(2));
        card.add(subtitle);
        card.add(Box.createVerticalStrut(18));
        card.add(modeLabel);
        card.add(Box.createVerticalStrut(14));
        card.add(usernameField);
        card.add(Box.createVerticalStrut(10));
        card.add(passwordField);
        card.add(Box.createVerticalStrut(20));
        card.add(actionBtn);
        card.add(Box.createVerticalStrut(8));
        card.add(toggleBtn);
        card.add(Box.createVerticalStrut(10));
        card.add(statusLabel);

        return card;
    }

    /* ── Helpers ─────────────────────────────────────────────────── */
    private void switchMode(JLabel modeLabel, JButton actionBtn, JButton toggleBtn) {
        isLoginMode = !isLoginMode;
        if (isLoginMode) {
            modeLabel.setText("LOGIN");
            actionBtn.setText("LOGIN");
            toggleBtn.setText("Don't have an account? Register");
        } else {
            modeLabel.setText("REGISTER");
            actionBtn.setText("REGISTER");
            toggleBtn.setText("Already have an account? Login");
        }
        showStatus(" ", TEXT_COLOR);
    }

    private void showStatus(String msg, Color color) {
        statusLabel.setText(msg);
        statusLabel.setForeground(color);
    }

    private void openGame(String username) {
        dispose();
        GameWindow gw = new GameWindow(username, authManager);
        gw.setVisible(true);
    }

    /* ── Styled Components ───────────────────────────────────────── */
    private JTextField createStyledTextField(String placeholder) {
        JTextField f = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(FIELD_BG);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 14, 14);
                super.paintComponent(g);
                if (getText().isEmpty() && !isFocusOwner()) {
                    g2.setColor(MUTED);
                    g2.setFont(new Font("SansSerif", Font.ITALIC, 13));
                    g2.drawString(placeholder, 12, getHeight()/2 + 5);
                }
            }
            @Override protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setStroke(new BasicStroke(1.5f));
                g2.setColor(isFocusOwner() ? ACCENT : FIELD_BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 14, 14);
            }
        };
        styleField(f);
        return f;
    }

    private JPasswordField createStyledPasswordField(String placeholder) {
        JPasswordField f = new JPasswordField() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(FIELD_BG);
                g2.fillRoundRect(0, 0, getWidth()-1, getHeight()-1, 14, 14);
                super.paintComponent(g);
                if (getPassword().length == 0 && !isFocusOwner()) {
                    g2.setColor(MUTED);
                    g2.setFont(new Font("SansSerif", Font.ITALIC, 13));
                    g2.drawString(placeholder, 12, getHeight()/2 + 5);
                }
            }
            @Override protected void paintBorder(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setStroke(new BasicStroke(1.5f));
                g2.setColor(isFocusOwner() ? ACCENT : FIELD_BORDER);
                g2.drawRoundRect(0, 0, getWidth()-1, getHeight()-1, 14, 14);
            }
        };
        styleField(f);
        return f;
    }

    private void styleField(JTextField f) {
        f.setOpaque(false);
        f.setBackground(new Color(0,0,0,0));
        f.setForeground(TEXT_COLOR);
        f.setCaretColor(ACCENT);
        f.setFont(new Font("SansSerif", Font.PLAIN, 14));
        f.setBorder(new EmptyBorder(10, 14, 10, 14));
        f.setPreferredSize(new Dimension(300, 44));
        f.setMaximumSize(new Dimension(Integer.MAX_VALUE, 44));
        f.setAlignmentX(CENTER_ALIGNMENT);
    }

    private JButton createGlowButton(String text, Color c1, Color c2) {
        JButton btn = new JButton(text) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                boolean hover = getModel().isRollover();
                GradientPaint gp = new GradientPaint(0, 0, hover ? c2 : c1, getWidth(), getHeight(), hover ? c1 : c2);
                g2.setPaint(gp);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(Color.WHITE);
                g2.setFont(new Font("Arial Black", Font.BOLD, 14));
                FontMetrics fm = g2.getFontMetrics();
                int x = (getWidth() - fm.stringWidth(getText())) / 2;
                int y = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), x, y);
            }
            @Override protected void paintBorder(Graphics g) {}
        };
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(300, 46));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 46));
        btn.setAlignmentX(CENTER_ALIGNMENT);
        return btn;
    }

    private JButton createTextButton(String text) {
        JButton btn = new JButton(text);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setForeground(MUTED);
        btn.setFont(new Font("SansSerif", Font.PLAIN, 12));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setAlignmentX(CENTER_ALIGNMENT);
        btn.addMouseListener(new MouseAdapter() {
            public void mouseEntered(MouseEvent e) { btn.setForeground(ACCENT); }
            public void mouseExited (MouseEvent e) { btn.setForeground(MUTED);  }
        });
        return btn;
    }
}
