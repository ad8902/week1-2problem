import java.util.*;

class PlagiarismDetector {

    private Map<String, Set<String>> nGramIndex;
    private int n;

    public PlagiarismDetector(int n) {
        this.n = n;
        nGramIndex = new HashMap<>();
    }

    private List<String> generateNGrams(String text) {
        String[] words = text.split("\\s+");
        List<String> ngrams = new ArrayList<>();

        for (int i = 0; i <= words.length - n; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < n; j++) {
                sb.append(words[i + j]).append(" ");
            }
            ngrams.add(sb.toString().trim());
        }
        return ngrams;
    }

    public void indexDocument(String docId, String text) {
        List<String> ngrams = generateNGrams(text);

        for (String ng : ngrams) {
            nGramIndex.computeIfAbsent(ng, k -> new HashSet<>()).add(docId);
        }
    }

    public Map<String, Integer> analyzeDocument(String docId, String text) {
        List<String> ngrams = generateNGrams(text);
        Map<String, Integer> matchCount = new HashMap<>();

        for (String ng : ngrams) {
            Set<String> docs = nGramIndex.getOrDefault(ng, Collections.emptySet());
            for (String d : docs) {
                if (!d.equals(docId)) {
                    matchCount.put(d, matchCount.getOrDefault(d, 0) + 1);
                }
            }
        }

        return matchCount;
    }

    public void printSimilarityReport(String docId, String text) {
        Map<String, Integer> matches = analyzeDocument(docId, text);
        int totalNGrams = generateNGrams(text).size();

        for (Map.Entry<String, Integer> entry : matches.entrySet()) {
            double similarity = (entry.getValue() * 100.0) / totalNGrams;
            System.out.printf("Matched with %s → %d n-grams → Similarity: %.2f%%\n",
                    entry.getKey(), entry.getValue(), similarity);
        }
    }
}

public class Q4 {

    public static void main(String[] args) {

        PlagiarismDetector detector = new PlagiarismDetector(5);

        String doc1 = "This is a simple example document for testing plagiarism detection system functionality.";
        String doc2 = "This example document is a simple test to check plagiarism detection in system functionality.";
        String doc3 = "Completely different content with no overlap should show low similarity in detection.";

        detector.indexDocument("essay_001", doc1);
        detector.indexDocument("essay_002", doc2);
        detector.indexDocument("essay_003", doc3);

        System.out.println("Analyzing new document similar to essay_002:");
        String newDoc = "This is a simple test example to check the plagiarism detection system functionality.";
        detector.printSimilarityReport("essay_004", newDoc);
    }
}