import java.util.*;

class TrieNode {
    Map<Character, TrieNode> children;
    boolean isEnd;
    String query;
    int frequency;

    TrieNode() {
        children = new HashMap<>();
        isEnd = false;
        query = null;
        frequency = 0;
    }
}

class AutocompleteSystem {

    private TrieNode root;

    public AutocompleteSystem() {
        root = new TrieNode();
    }

    public void insertQuery(String query, int freq) {
        TrieNode node = root;
        for (char c : query.toCharArray()) {
            node = node.children.computeIfAbsent(c, k -> new TrieNode());
        }
        node.isEnd = true;
        node.query = query;
        node.frequency += freq;
    }

    public void updateFrequency(String query) {
        insertQuery(query, 1);
    }

    public List<String> search(String prefix) {
        TrieNode node = root;
        for (char c : prefix.toCharArray()) {
            node = node.children.get(c);
            if (node == null) return Collections.emptyList();
        }

        PriorityQueue<TrieNode> heap = new PriorityQueue<>(
                Comparator.comparingInt(a -> a.frequency)
        );

        dfs(node, heap);

        List<String> result = new ArrayList<>();
        while (!heap.isEmpty()) result.add(heap.poll().query);
        Collections.reverse(result);
        return result;
    }

    private void dfs(TrieNode node, PriorityQueue<TrieNode> heap) {
        if (node.isEnd) {
            heap.offer(node);
            if (heap.size() > 10) heap.poll();
        }
        for (TrieNode child : node.children.values()) {
            dfs(child, heap);
        }
    }

    // Optional: Suggest corrections for typos (basic edit distance check)
    public List<String> suggestCorrections(String prefix, int maxDistance) {
        List<String> results = new ArrayList<>();
        traverseAndCheck(root, "", prefix, maxDistance, results);
        return results;
    }

    private void traverseAndCheck(TrieNode node, String current, String target, int maxDist, List<String> results) {
        if (node.isEnd && editDistance(current, target) <= maxDist) {
            results.add(current);
        }
        for (Map.Entry<Character, TrieNode> entry : node.children.entrySet()) {
            traverseAndCheck(entry.getValue(), current + entry.getKey(), target, maxDist, results);
        }
    }

    private int editDistance(String a, String b) {
        int[][] dp = new int[a.length()+1][b.length()+1];
        for (int i=0;i<=a.length();i++) dp[i][0]=i;
        for (int j=0;j<=b.length();j++) dp[0][j]=j;
        for (int i=1;i<=a.length();i++){
            for (int j=1;j<=b.length();j++){
                if (a.charAt(i-1)==b.charAt(j-1)) dp[i][j]=dp[i-1][j-1];
                else dp[i][j]=1+Math.min(dp[i-1][j-1],Math.min(dp[i-1][j],dp[i][j-1]));
            }
        }
        return dp[a.length()][b.length()];
    }
}

public class Q7 {

    public static void main(String[] args) {

        AutocompleteSystem system = new AutocompleteSystem();

        system.insertQuery("java tutorial", 1234567);
        system.insertQuery("javascript", 987654);
        system.insertQuery("java download", 456789);
        system.insertQuery("java 21 features", 1000);

        System.out.println("Autocomplete for 'jav':");
        List<String> suggestions = system.search("jav");
        for (String s : suggestions) {
            System.out.println(s);
        }

        System.out.println("\nUpdating frequency for 'java 21 features'");
        system.updateFrequency("java 21 features");
        system.updateFrequency("java 21 features");

        suggestions = system.search("jav");
        for (String s : suggestions) {
            System.out.println(s);
        }

        System.out.println("\nTypo suggestions for 'jvscript':");
        List<String> corrections = system.suggestCorrections("jvscript", 2);
        for (String c : corrections) {
            System.out.println(c);
        }
    }
}
