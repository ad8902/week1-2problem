import java.util.*;

class VideoData {
    String videoId;
    String content;

    VideoData(String videoId, String content) {
        this.videoId = videoId;
        this.content = content;
    }
}

class MultiLevelCache {

    private LinkedHashMap<String, VideoData> l1Cache;
    private Map<String, String> l2Cache; // videoId → simulated SSD path
    private Map<String, VideoData> database; // L3

    private Map<String, Integer> accessCount;

    private int l1Capacity;
    private int l2Capacity;
    private int promoteThreshold;

    private int l1Hits, l2Hits, l3Hits;
    private int l1Access, l2Access, l3Access;

    public MultiLevelCache(int l1Capacity, int l2Capacity, int promoteThreshold) {
        this.l1Capacity = l1Capacity;
        this.l2Capacity = l2Capacity;
        this.promoteThreshold = promoteThreshold;

        l1Cache = new LinkedHashMap<>(l1Capacity, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<String, VideoData> eldest) {
                return size() > l1Capacity;
            }
        };

        l2Cache = new LinkedHashMap<>(l2Capacity, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<String, String> eldest) {
                return size() > l2Capacity;
            }
        };

        database = new HashMap<>();
        accessCount = new HashMap<>();

        l1Hits = l2Hits = l3Hits = 0;
        l1Access = l2Access = l3Access = 0;
    }

    public void addToDatabase(VideoData video) {
        database.put(video.videoId, video);
    }

    public VideoData getVideo(String videoId) {
        // L1 check
        l1Access++;
        if (l1Cache.containsKey(videoId)) {
            l1Hits++;
            return l1Cache.get(videoId);
        }

        // L2 check
        l2Access++;
        if (l2Cache.containsKey(videoId)) {
            l2Hits++;
            accessCount.put(videoId, accessCount.getOrDefault(videoId, 0) + 1);
            if (accessCount.get(videoId) >= promoteThreshold) {
                // promote to L1
                l1Cache.put(videoId, database.get(videoId));
            }
            return database.get(videoId); // simulate reading from SSD
        }

        // L3 check (database)
        l3Access++;
        if (database.containsKey(videoId)) {
            l3Hits++;
            accessCount.put(videoId, 1);
            // Add to L2 if space allows
            if (l2Cache.size() >= l2Capacity) {
                Iterator<String> it = l2Cache.keySet().iterator();
                if (it.hasNext()) it.next();
                it.remove();
            }
            l2Cache.put(videoId, "SSD_PATH/" + videoId); // simulate SSD
            return database.get(videoId);
        }

        return null; // video not found
    }

    public void invalidateVideo(String videoId) {
        l1Cache.remove(videoId);
        l2Cache.remove(videoId);
        database.remove(videoId);
        accessCount.remove(videoId);
    }

    public void getStatistics() {
        double l1HitRate = l1Access == 0 ? 0 : l1Hits * 100.0 / l1Access;
        double l2HitRate = l2Access == 0 ? 0 : l2Hits * 100.0 / l2Access;
        double l3HitRate = l3Access == 0 ? 0 : l3Hits * 100.0 / l3Access;

        double overallAccess = l1Access + l2Access + l3Access;
        double overallHits = l1Hits + l2Hits + l3Hits;
        double overallHitRate = overallAccess == 0 ? 0 : overallHits * 100.0 / overallAccess;

        System.out.printf("L1: Hit Rate %.2f%%\n", l1HitRate);
        System.out.printf("L2: Hit Rate %.2f%%\n", l2HitRate);
        System.out.printf("L3: Hit Rate %.2f%%\n", l3HitRate);
        System.out.printf("Overall: Hit Rate %.2f%%\n", overallHitRate);
    }
}

public class Q10 {

    public static void main(String[] args) {

        MultiLevelCache cache = new MultiLevelCache(3, 5, 2);

        // Populate database
        for (int i = 1; i <= 10; i++) {
            cache.addToDatabase(new VideoData("video_" + i, "Content of video " + i));
        }

        // Simulate requests
        cache.getVideo("video_1"); // L3 → L2
        cache.getVideo("video_2"); // L3 → L2
        cache.getVideo("video_1"); // L2 → promote L1
        cache.getVideo("video_1"); // L1 hit
        cache.getVideo("video_3"); // L3 → L2
        cache.getVideo("video_1"); // L1 hit
        cache.getVideo("video_2"); // L2 promote L1
        cache.getVideo("video_4"); // L3 → L2

        cache.getStatistics();
    }
}