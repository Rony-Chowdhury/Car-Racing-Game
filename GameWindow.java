import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class GameWindow extends JFrame {
    private GamePanel gamePanel;
    private String username;
    private AuthManager authManager;

    public GameWindow(String username, AuthManager authManager) {
        this.username   = username;
        this.authManager = authManager;

        setTitle("🏎️ Car Racing Game – " + username);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setResizable(false);

        // Menu bar
        JMenuBar menuBar = new JMenuBar();
        menuBar.setBackground(new Color(15, 15, 40));
        menuBar.setBorder(BorderFactory.createEmptyBorder());

        JMenu menu = new JMenu("Menu");
        menu.setForeground(new Color(0, 220, 255));
        menu.setFont(new Font("Arial", Font.BOLD, 13));

        JMenuItem logoutItem = new JMenuItem("Logout");
        logoutItem.setBackground(new Color(25, 25, 55));
        logoutItem.setForeground(new Color(210, 230, 255));
        logoutItem.addActionListener(e -> {
            authManager.logout();
            dispose();
            LoginFrame lf = new LoginFrame();
            lf.setVisible(true);
        });

        JMenuItem highscoreItem = new JMenuItem("View Highscores");
        highscoreItem.setBackground(new Color(25, 25, 55));
        highscoreItem.setForeground(new Color(210, 230, 255));
        highscoreItem.addActionListener(e -> showHighscores());

        menu.add(highscoreItem);
        menu.addSeparator();
        menu.add(logoutItem);
        menuBar.add(menu);
        setJMenuBar(menuBar);

        gamePanel = new GamePanel(username);
        add(gamePanel);
        pack();
        setLocationRelativeTo(null);
        gamePanel.startGame();
    }

    private void showHighscores() {
        ScoreManager sm = new ScoreManager();
        java.util.Map<String, Integer> scores = sm.getAllScores();
        if (scores.isEmpty()) {
            JOptionPane.showMessageDialog(this, "No scores yet!", "Highscores", JOptionPane.INFORMATION_MESSAGE);
            return;
        }
        StringBuilder sb = new StringBuilder("<html><body style='font-family:monospace;'><b>🏆 TOP SCORES</b><br><br>");
        scores.entrySet().stream()
            .sorted((a,b) -> b.getValue() - a.getValue())
            .limit(10)
            .forEach(e -> sb.append(String.format("%-15s %5d<br>", e.getKey(), e.getValue())));
        sb.append("</body></html>");
        JOptionPane.showMessageDialog(this, sb.toString(), "Highscores", JOptionPane.INFORMATION_MESSAGE);
    }
}
