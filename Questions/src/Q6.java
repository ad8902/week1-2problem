import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

class TokenBucket {

    private final long maxTokens;
    private final long refillRatePerSecond;
    private AtomicLong tokens;
    private long lastRefillTimestamp;

    public TokenBucket(long maxTokens, long refillRatePerHour) {
        this.maxTokens = maxTokens;
        this.refillRatePerSecond = refillRatePerHour / 3600; // tokens per second
        this.tokens = new AtomicLong(maxTokens);
        this.lastRefillTimestamp = System.currentTimeMillis();
    }

    private synchronized void refill() {
        long now = System.currentTimeMillis();
        long elapsedSeconds = (now - lastRefillTimestamp) / 1000;
        if (elapsedSeconds > 0) {
            long refillTokens = elapsedSeconds * refillRatePerSecond;
            long newTokens = Math.min(maxTokens, tokens.get() + refillTokens);
            tokens.set(newTokens);
            lastRefillTimestamp = now;
        }
    }

    public synchronized boolean allowRequest() {
        refill();
        if (tokens.get() > 0) {
            tokens.decrementAndGet();
            return true;
        }
        return false;
    }

    public synchronized long getRemainingTokens() {
        refill();
        return tokens.get();
    }

    public long getMaxTokens() {
        return maxTokens;
    }
}

class RateLimiter {

    private ConcurrentHashMap<String, TokenBucket> clientBuckets;
    private long maxRequestsPerHour;

    public RateLimiter(long maxRequestsPerHour) {
        this.maxRequestsPerHour = maxRequestsPerHour;
        clientBuckets = new ConcurrentHashMap<>();
    }

    public String checkRateLimit(String clientId) {
        TokenBucket bucket = clientBuckets.computeIfAbsent(clientId, k -> new TokenBucket(maxRequestsPerHour, maxRequestsPerHour));

        if (bucket.allowRequest()) {
            return "Allowed (" + bucket.getRemainingTokens() + " requests remaining)";
        } else {
            long waitSeconds = 3600 - ((System.currentTimeMillis() / 1000) % 3600);
            return "Denied (0 requests remaining, retry after " + waitSeconds + "s)";
        }
    }

    public String getRateLimitStatus(String clientId) {
        TokenBucket bucket = clientBuckets.computeIfAbsent(clientId, k -> new TokenBucket(maxRequestsPerHour, maxRequestsPerHour));
        long used = bucket.getMaxTokens() - bucket.getRemainingTokens();
        long reset = (System.currentTimeMillis() / 1000) + 3600;
        return "{used: " + used + ", limit: " + bucket.getMaxTokens() + ", reset: " + reset + "}";
    }
}

public class Q6 {

    public static void main(String[] args) throws InterruptedException {

        RateLimiter limiter = new RateLimiter(1000);

        String clientId = "abc123";

        System.out.println(limiter.checkRateLimit(clientId));
        System.out.println(limiter.checkRateLimit(clientId));
        System.out.println(limiter.checkRateLimit(clientId));

        System.out.println(limiter.getRateLimitStatus(clientId));

        // simulate hitting limit
        for (int i = 0; i < 1000; i++) {
            limiter.checkRateLimit(clientId);
        }

        System.out.println(limiter.checkRateLimit(clientId));
        System.out.println(limiter.getRateLimitStatus(clientId));
    }
}
