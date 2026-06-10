import java.io.*;
import java.util.HashMap;
import java.util.Map;

public class AuthManager {
    private static final String USER_FILE = "users.dat";
    private Map<String, String> users = new HashMap<>();
    private String loggedInUser = null;

    public AuthManager() {
        loadUsers();
    }

    public boolean register(String username, String password) {
        if (username.isEmpty() || password.isEmpty()) return false;
        if (users.containsKey(username)) return false;
        users.put(username, password);
        saveUsers();
        return true;
    }

    public boolean login(String username, String password) {
        if (users.containsKey(username) && users.get(username).equals(password)) {
            loggedInUser = username;
            return true;
        }
        return false;
    }

    public String getLoggedInUser() {
        return loggedInUser;
    }

    public void logout() {
        loggedInUser = null;
    }

    private void saveUsers() {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(USER_FILE))) {
            oos.writeObject(users);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @SuppressWarnings("unchecked")
    private void loadUsers() {
        File file = new File(USER_FILE);
        if (!file.exists()) return;
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(file))) {
            users = (Map<String, String>) ois.readObject();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
