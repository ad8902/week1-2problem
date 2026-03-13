import java.util.*;
import java.util.concurrent.*;

class PageViewEvent {
    String url;
    String userId;
    String source;

    PageViewEvent(String url, String userId, String source) {
        this.url = url;
        this.userId = userId;
        this.source = source;
    }
}

class AnalyticsDashboard {

    private ConcurrentHashMap<String, Integer> pageViews;
    private ConcurrentHashMap<String, Set<String>> uniqueVisitors;
    private ConcurrentHashMap<String, Integer> trafficSources;

    private ScheduledExecutorService scheduler;

    public AnalyticsDashboard() {
        pageViews = new ConcurrentHashMap<>();
        uniqueVisitors = new ConcurrentHashMap<>();
        trafficSources = new ConcurrentHashMap<>();

        scheduler = Executors.newSingleThreadScheduledExecutor();
        scheduler.scheduleAtFixedRate(this::printDashboard, 5, 5, TimeUnit.SECONDS);
    }

    public void processEvent(PageViewEvent event) {
        pageViews.merge(event.url, 1, Integer::sum);
        uniqueVisitors.computeIfAbsent(event.url, k -> ConcurrentHashMap.newKeySet()).add(event.userId);
        trafficSources.merge(event.source, 1, Integer::sum);
    }

    private void printDashboard() {
        System.out.println("=== Real-Time Dashboard ===");

        PriorityQueue<Map.Entry<String, Integer>> topPages = new PriorityQueue<>(
                Map.Entry.comparingByValue()
        );

        for (Map.Entry<String, Integer> entry : pageViews.entrySet()) {
            topPages.offer(entry);
            if (topPages.size() > 10) topPages.poll();
        }

        List<Map.Entry<String, Integer>> topList = new ArrayList<>();
        while (!topPages.isEmpty()) topList.add(topPages.poll());
        Collections.reverse(topList);

        System.out.println("Top Pages:");
        for (Map.Entry<String, Integer> entry : topList) {
            String url = entry.getKey();
            int views = entry.getValue();
            int unique = uniqueVisitors.getOrDefault(url, Collections.emptySet()).size();
            System.out.printf("%s - %d views (%d unique)\n", url, views, unique);
        }

        System.out.println("\nTraffic Sources:");
        for (Map.Entry<String, Integer> entry : trafficSources.entrySet()) {
            System.out.printf("%s - %d visits\n", entry.getKey(), entry.getValue());
        }

        System.out.println("===========================\n");
    }

    public void shutdown() {
        scheduler.shutdown();
    }
}

public class Q5 {

    public static void main(String[] args) throws InterruptedException {

        AnalyticsDashboard dashboard = new AnalyticsDashboard();

        dashboard.processEvent(new PageViewEvent("/article/breaking-news", "user_123", "google"));
        dashboard.processEvent(new PageViewEvent("/article/breaking-news", "user_456", "facebook"));
        dashboard.processEvent(new PageViewEvent("/sports/championship", "user_789", "direct"));
        dashboard.processEvent(new PageViewEvent("/article/breaking-news", "user_123", "google"));

        for (int i = 0; i < 20; i++) {
            dashboard.processEvent(new PageViewEvent("/tech/latest", "user_" + i, "google"));
        }

        Thread.sleep(15000);  // wait to allow dashboard updates to print

        dashboard.shutdown();  // stop the scheduler gracefully
    }
}