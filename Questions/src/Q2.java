import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

class ProductInventory {

    private ConcurrentHashMap<String, Integer> stockMap;
    private ConcurrentHashMap<String, LinkedList<Integer>> waitingList;

    public ProductInventory() {
        stockMap = new ConcurrentHashMap<>();
        waitingList = new ConcurrentHashMap<>();
    }

    public void addProduct(String productId, int stock) {
        stockMap.put(productId, stock);
        waitingList.put(productId, new LinkedList<>());
    }

    public String checkStock(String productId) {
        int stock = stockMap.getOrDefault(productId, 0);
        return stock + " units available";
    }

    public synchronized String purchaseItem(String productId, int userId) {

        int stock = stockMap.getOrDefault(productId, 0);

        if (stock > 0) {
            stockMap.put(productId, stock - 1);
            return "Success, " + (stock - 1) + " units remaining";
        }

        LinkedList<Integer> queue = waitingList.get(productId);
        queue.add(userId);

        return "Added to waiting list, position #" + queue.size();
    }

    public void printWaitingList(String productId) {
        LinkedList<Integer> queue = waitingList.get(productId);
        for (Integer user : queue) {
            System.out.println(user);
        }
    }
}

public class Q2 {

    public static void main(String[] args) {

        ProductInventory inventory = new ProductInventory();

        inventory.addProduct("IPHONE15_256GB", 100);

        System.out.println(inventory.checkStock("IPHONE15_256GB"));

        System.out.println(inventory.purchaseItem("IPHONE15_256GB", 12345));
        System.out.println(inventory.purchaseItem("IPHONE15_256GB", 67890));

        for (int i = 0; i < 100; i++) {
            inventory.purchaseItem("IPHONE15_256GB", 1000 + i);
        }

        System.out.println(inventory.purchaseItem("IPHONE15_256GB", 99999));

        inventory.printWaitingList("IPHONE15_256GB");
    }
}