import java.util.*;

class DNSEntry {
    String domain;
    String ipAddress;
    long expiryTime;

    DNSEntry(String domain, String ipAddress, long ttl) {
        this.domain = domain;
        this.ipAddress = ipAddress;
        this.expiryTime = System.currentTimeMillis() + ttl * 1000;
    }

    boolean isExpired() {
        return System.currentTimeMillis() > expiryTime;
    }
}

class DNSCache {

    private final int capacity;
    private LinkedHashMap<String, DNSEntry> cache;
    private int hits = 0;
    private int misses = 0;

    public DNSCache(int capacity) {

        this.capacity = capacity;

        cache = new LinkedHashMap<String, DNSEntry>(capacity, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<String, DNSEntry> eldest) {
                return size() > DNSCache.this.capacity;
            }
        };
    }

    public synchronized String resolve(String domain) {

        long start = System.nanoTime();

        if (cache.containsKey(domain)) {

            DNSEntry entry = cache.get(domain);

            if (!entry.isExpired()) {
                hits++;
                long end = System.nanoTime();
                System.out.println("Cache HIT → " + entry.ipAddress + " (" + (end - start) / 1000000.0 + " ms)");
                return entry.ipAddress;
            }

            cache.remove(domain);
        }

        misses++;

        String ip = queryUpstreamDNS(domain);
        DNSEntry entry = new DNSEntry(domain, ip, 300);
        cache.put(domain, entry);

        long end = System.nanoTime();
        System.out.println("Cache MISS → Query upstream → " + ip + " (" + (end - start) / 1000000.0 + " ms)");

        return ip;
    }

    private String queryUpstreamDNS(String domain) {

        Random rand = new Random();
        return "172.217.14." + rand.nextInt(255);
    }

    public void getCacheStats() {

        int total = hits + misses;
        double hitRate = total == 0 ? 0 : (hits * 100.0 / total);

        System.out.println("Hits: " + hits);
        System.out.println("Misses: " + misses);
        System.out.println("Hit Rate: " + hitRate + "%");
    }
}

public class Q3 {

    public static void main(String[] args) throws Exception {

        DNSCache cache = new DNSCache(5);

        cache.resolve("google.com");
        cache.resolve("google.com");
        cache.resolve("openai.com");
        cache.resolve("google.com");
        cache.resolve("github.com");

        Thread.sleep(2000);

        cache.resolve("google.com");

        cache.getCacheStats();
    }
}