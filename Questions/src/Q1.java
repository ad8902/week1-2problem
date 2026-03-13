import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

class UsernameService {

    private ConcurrentHashMap<String, Integer> usernameToUserId;
    private ConcurrentHashMap<String, Integer> usernameAttempts;

    public UsernameService() {
        usernameToUserId = new ConcurrentHashMap<>();
        usernameAttempts = new ConcurrentHashMap<>();
    }

    public boolean registerUser(String username, int userId) {
        if (usernameToUserId.containsKey(username)) {
            return false;
        }
        usernameToUserId.put(username, userId);
        return true;
    }

    public boolean checkAvailability(String username) {
        usernameAttempts.put(
                username,
                usernameAttempts.getOrDefault(username, 0) + 1
        );
        return !usernameToUserId.containsKey(username);
    }

    public List<String> suggestAlternatives(String username) {

        List<String> suggestions = new ArrayList<>();

        for (int i = 1; i <= 5; i++) {
            String candidate = username + i;
            if (!usernameToUserId.containsKey(candidate)) {
                suggestions.add(candidate);
            }
        }

        if (username.contains("_")) {
            String modified = username.replace("_", ".");
            if (!usernameToUserId.containsKey(modified)) {
                suggestions.add(modified);
            }
        }

        Random random = new Random();

        while (suggestions.size() < 10) {
            int num = random.nextInt(1000);
            String candidate = username + num;

            if (!usernameToUserId.containsKey(candidate)) {
                suggestions.add(candidate);
            }
        }

        return suggestions;
    }

    public String getMostAttempted() {

        String result = "";
        int maxAttempts = 0;

        for (Map.Entry<String, Integer> entry : usernameAttempts.entrySet()) {
            if (entry.getValue() > maxAttempts) {
                maxAttempts = entry.getValue();
                result = entry.getKey();
            }
        }

        return result + " (" + maxAttempts + " attempts)";
    }

    public void printUsers() {
        for (Map.Entry<String, Integer> entry : usernameToUserId.entrySet()) {
            System.out.println(entry.getKey() + " -> " + entry.getValue());
        }
    }
}

public class Q1 {

    public static void main(String[] args) {

        UsernameService service = new UsernameService();

        service.registerUser("john_doe", 101);
        service.registerUser("admin", 102);
        service.registerUser("alex", 103);
        service.registerUser("emma", 104);

        service.printUsers();

        System.out.println();

        System.out.println(service.checkAvailability("john_doe"));
        System.out.println(service.checkAvailability("jane_smith"));
        System.out.println(service.checkAvailability("admin"));
        System.out.println(service.checkAvailability("admin"));
        System.out.println(service.checkAvailability("admin"));

        System.out.println();

        List<String> suggestions = service.suggestAlternatives("john_doe");

        for (String s : suggestions) {
            System.out.println(s);
        }

        System.out.println();

        System.out.println(service.getMostAttempted());
    }
}
