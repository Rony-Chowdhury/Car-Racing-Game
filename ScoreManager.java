import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class ScoreManager {
    private static final String SCORE_FILE = "highscores.dat";
    private Map<String, Integer> scores = new HashMap<>();

    public ScoreManager() {
        load();
    }

    public void saveScore(String username, int score) {
        int best = scores.getOrDefault(username, 0);
        if (score > best) {
            scores.put(username, score);
            persist();
        }
    }

    public int getHighScore(String username) {
        return scores.getOrDefault(username, 0);
    }

    public Map<String, Integer> getAllScores() {
        return new HashMap<>(scores);
    }

    @SuppressWarnings("unchecked")
    private void load() {
        File f = new File(SCORE_FILE);
        if (!f.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(f))) {
            scores = (Map<String, Integer>) ois.readObject();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void persist() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(SCORE_FILE))) {
            oos.writeObject(scores);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
