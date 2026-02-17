/**
 * Solution 5: Cache Strategy
 */

interface CacheStrategy {
    String get(String key);
    void put(String key, String value);
}

class LRUCache implements CacheStrategy {
    private java.util.LinkedHashMap<String, String> cache = new java.util.LinkedHashMap<>(16, 0.75f, true) {
        protected boolean removeEldestEntry(java.util.Map.Entry eldest) {
            return size() > 3;
        }
    };
    
    @Override
    public String get(String key) { return cache.get(key); }
    @Override
    public void put(String key, String value) { cache.put(key, value); }
}

class FIFOCache implements CacheStrategy {
    private java.util.Queue<String> queue = new java.util.LinkedList<>();
    private java.util.Map<String, String> map = new java.util.HashMap<>();
    private int limit = 3;
    
    @Override
    public String get(String key) { return map.get(key); }
    @Override
    public void put(String key, String value) {
        if (map.size() >= limit && !map.containsKey(key)) {
            String old = queue.poll();
            map.remove(old);
        }
        queue.offer(key);
        map.put(key, value);
    }
}

class CacheManager {
    private CacheStrategy strategy;
    public void setStrategy(CacheStrategy s) { strategy = s; }
    public String get(String key) { return strategy.get(key); }
    public void put(String key, String val) { strategy.put(key, val); }
}

public class Solution5_CacheStrategy {
    public static void main(String[] args) {
        CacheManager cm = new CacheManager();
        cm.setStrategy(new LRUCache());
        cm.put("a", "1"); cm.put("b", "2"); cm.put("c", "3"); cm.put("d", "4");
        System.out.println("LRU: " + cm.get("a"));
        
        cm.setStrategy(new FIFOCache());
        cm.put("a", "1"); cm.put("b", "2"); cm.put("c", "3"); cm.put("d", "4");
        System.out.println("FIFO: " + cm.get("a"));
    }
}
