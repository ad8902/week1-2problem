import java.util.*;
import java.time.*;

class Transaction {
    int id;
    double amount;
    String merchant;
    String account;
    LocalDateTime time;

    Transaction(int id, double amount, String merchant, String account, LocalDateTime time) {
        this.id = id;
        this.amount = amount;
        this.merchant = merchant;
        this.account = account;
        this.time = time;
    }
}

class FraudDetector {

    private List<Transaction> transactions;

    public FraudDetector(List<Transaction> transactions) {
        this.transactions = transactions;
    }

    // Classic Two-Sum
    public List<int[]> findTwoSum(double target) {
        Map<Double, Transaction> map = new HashMap<>();
        List<int[]> result = new ArrayList<>();
        for (Transaction t : transactions) {
            double complement = target - t.amount;
            if (map.containsKey(complement)) {
                result.add(new int[]{map.get(complement).id, t.id});
            }
            map.put(t.amount, t);
        }
        return result;
    }

    // Two-Sum within time window (minutes)
    public List<int[]> findTwoSumInWindow(double target, int minutes) {
        List<int[]> result = new ArrayList<>();
        Map<Double, List<Transaction>> map = new HashMap<>();
        for (Transaction t : transactions) {
            map.computeIfAbsent(t.amount, k -> new ArrayList<>()).add(t);
        }

        for (Transaction t : transactions) {
            double complement = target - t.amount;
            if (map.containsKey(complement)) {
                for (Transaction c : map.get(complement)) {
                    if (c.id != t.id &&
                            Math.abs(Duration.between(t.time, c.time).toMinutes()) <= minutes) {
                        result.add(new int[]{t.id, c.id});
                    }
                }
            }
        }
        return result;
    }

    // K-Sum
    public List<List<Integer>> findKSum(int k, double target) {
        List<List<Integer>> result = new ArrayList<>();
        transactions.sort(Comparator.comparingDouble(t -> t.amount));
        kSumHelper(0, k, target, new ArrayList<>(), result);
        return result;
    }

    private void kSumHelper(int start, int k, double target, List<Integer> path, List<List<Integer>> result) {
        if (k == 2) {
            int left = start, right = transactions.size() - 1;
            while (left < right) {
                double sum = transactions.get(left).amount + transactions.get(right).amount;
                if (Math.abs(sum - target) < 1e-6) {
                    List<Integer> pair = new ArrayList<>(path);
                    pair.add(transactions.get(left).id);
                    pair.add(transactions.get(right).id);
                    result.add(pair);
                    left++;
                    right--;
                } else if (sum < target) left++;
                else right--;
            }
        } else {
            for (int i = start; i < transactions.size() - k + 1; i++) {
                List<Integer> newPath = new ArrayList<>(path);
                newPath.add(transactions.get(i).id);
                kSumHelper(i + 1, k - 1, target - transactions.get(i).amount, newPath, result);
            }
        }
    }

    // Detect duplicates: same amount & merchant, different accounts
    public List<Map<String, Object>> detectDuplicates() {
        Map<String, Map<String, Set<String>>> map = new HashMap<>();
        for (Transaction t : transactions) {
            map.computeIfAbsent(t.merchant, k -> new HashMap<>())
                    .computeIfAbsent(String.valueOf(t.amount), k -> new HashSet<>())
                    .add(t.account);
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (String merchant : map.keySet()) {
            for (String amount : map.get(merchant).keySet()) {
                Set<String> accounts = map.get(merchant).get(amount);
                if (accounts.size() > 1) {
                    Map<String, Object> entry = new HashMap<>();
                    entry.put("merchant", merchant);
                    entry.put("amount", Double.parseDouble(amount));
                    entry.put("accounts", new ArrayList<>(accounts));
                    result.add(entry);
                }
            }
        }
        return result;
    }
}

public class Q9 {

    public static void main(String[] args) {

        List<Transaction> txns = Arrays.asList(
                new Transaction(1, 500, "Store A", "acc1", LocalDateTime.of(2026, 3, 13, 10, 0)),
                new Transaction(2, 300, "Store B", "acc2", LocalDateTime.of(2026, 3, 13, 10, 15)),
                new Transaction(3, 200, "Store C", "acc3", LocalDateTime.of(2026, 3, 13, 10, 30)),
                new Transaction(4, 500, "Store A", "acc2", LocalDateTime.of(2026, 3, 13, 11, 0))
        );

        FraudDetector detector = new FraudDetector(txns);

        System.out.println("Classic Two-Sum for 500:");
        for (int[] pair : detector.findTwoSum(500)) {
            System.out.println(Arrays.toString(pair));
        }

        System.out.println("\nTwo-Sum within 60 min for 500:");
        for (int[] pair : detector.findTwoSumInWindow(500, 60)) {
            System.out.println(Arrays.toString(pair));
        }

        System.out.println("\nK-Sum (k=3, target=1000):");
        for (List<Integer> group : detector.findKSum(3, 1000)) {
            System.out.println(group);
        }

        System.out.println("\nDuplicate detection:");
        for (Map<String, Object> dup : detector.detectDuplicates()) {
            System.out.println(dup);
        }
    }
}