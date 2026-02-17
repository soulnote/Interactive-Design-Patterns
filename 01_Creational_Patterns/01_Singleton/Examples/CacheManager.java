/**
 * Example 4: Cache Manager
 * 
 * Real-world scenario: High-performance caching system for a web application.
 * Single cache manager ensures consistent caching strategy, memory management,
 * and provides advanced features like TTL, LRU eviction, and cache statistics.
 * 
 * This example demonstrates:
 * - Thread-safe Singleton with initialization-on-demand
 * - Generic cache implementation with type safety
 * - LRU (Least Recently Used) eviction policy
 * - TTL (Time To Live) support
 * - Cache statistics and monitoring
 * - Memory management and cleanup
 */

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.*;

public class CacheManager {
    
    // Cache entry wrapper with metadata
    private static class CacheEntry<T> {
        private final T value;
        private final long creationTime;
        private final long ttlMillis;
        private volatile long lastAccessTime;
        private volatile long accessCount;
        
        public CacheEntry(T value, long ttlMillis) {
            this.value = value;
            this.creationTime = System.currentTimeMillis();
            this.ttlMillis = ttlMillis;
            this.lastAccessTime = creationTime;
            this.accessCount = 0;
        }
        
        public T getValue() {
            this.lastAccessTime = System.currentTimeMillis();
            this.accessCount++;
            return value;
        }
        
        public boolean isExpired() {
            if (ttlMillis <= 0) return false; // No expiration
            return (System.currentTimeMillis() - creationTime) > ttlMillis;
        }
        
        public long getLastAccessTime() { return lastAccessTime; }
        public long getAccessCount() { return accessCount; }
        public long getAge() { return System.currentTimeMillis() - creationTime; }
    }
    
    // Cache statistics
    public static class CacheStats {
        private final long hits;
        private final long misses;
        private final long evictions;
        private final long expirations;
        private final int currentSize;
        private final int maxSize;
        private final double hitRatio;
        
        public CacheStats(long hits, long misses, long evictions, long expirations, 
                         int currentSize, int maxSize) {
            this.hits = hits;
            this.misses = misses;
            this.evictions = evictions;
            this.expirations = expirations;
            this.currentSize = currentSize;
            this.maxSize = maxSize;
            this.hitRatio = (hits + misses) > 0 ? (double) hits / (hits + misses) : 0.0;
        }
        
        // Getters
        public long getHits() { return hits; }
        public long getMisses() { return misses; }
        public long getEvictions() { return evictions; }
        public long getExpirations() { return expirations; }
        public int getCurrentSize() { return currentSize; }
        public int getMaxSize() { return maxSize; }
        public double getHitRatio() { return hitRatio; }
        
        @Override
        public String toString() {
            return String.format(
                "CacheStats{hits=%d, misses=%d, hitRatio=%.2f%%, evictions=%d, " +
                "expirations=%d, size=%d/%d}",
                hits, misses, hitRatio * 100, evictions, expirations, currentSize, maxSize
            );
        }
    }
    
    // Singleton instance
    private static volatile CacheManager instance;
    
    // Cache storage and metadata
    private final ConcurrentHashMap<String, CacheEntry<?>> cache;
    private final ConcurrentLinkedQueue<String> accessOrder; // For LRU tracking
    private final ReentrantReadWriteLock lock;
    
    // Configuration
    private final int maxSize;
    private final long defaultTtlMillis;
    
    // Statistics
    private final AtomicLong hits;
    private final AtomicLong misses;
    private final AtomicLong evictions;
    private final AtomicLong expirations;
    
    // Background cleanup
    private final ScheduledExecutorService cleanupExecutor;
    
    // Private constructor
    private CacheManager() {
        this.maxSize = 1000; // Default max size
        this.defaultTtlMillis = TimeUnit.HOURS.toMillis(1); // 1 hour default TTL
        this.cache = new ConcurrentHashMap<>();
        this.accessOrder = new ConcurrentLinkedQueue<>();
        this.lock = new ReentrantReadWriteLock();
        
        // Initialize statistics
        this.hits = new AtomicLong(0);
        this.misses = new AtomicLong(0);
        this.evictions = new AtomicLong(0);
        this.expirations = new AtomicLong(0);
        
        // Start background cleanup
        this.cleanupExecutor = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "CacheCleanup");
            t.setDaemon(true);
            return t;
        });
        
        startBackgroundCleanup();
        System.out.println("CacheManager initialized with maxSize=" + maxSize + 
                          ", defaultTTL=" + defaultTtlMillis + "ms");
    }
    
    // Singleton access with double-checked locking
    public static CacheManager getInstance() {
        if (instance == null) {
            synchronized (CacheManager.class) {
                if (instance == null) {
                    instance = new CacheManager();
                }
            }
        }
        return instance;
    }
    
    // Put methods
    public <T> void put(String key, T value) {
        put(key, value, defaultTtlMillis);
    }
    
    public <T> void put(String key, T value, long ttlMillis) {
        if (key == null || value == null) {
            throw new IllegalArgumentException("Key and value cannot be null");
        }
        
        lock.writeLock().lock();
        try {
            // Remove old entry if exists
            CacheEntry<?> oldEntry = cache.remove(key);
            if (oldEntry != null) {
                accessOrder.remove(key);
            }
            
            // Check if we need to evict entries
            if (cache.size() >= maxSize) {
                evictLeastRecentlyUsed();
            }
            
            // Add new entry
            CacheEntry<T> newEntry = new CacheEntry<>(value, ttlMillis);
            cache.put(key, newEntry);
            accessOrder.offer(key);
            
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    // Get methods
    @SuppressWarnings("unchecked")
    public <T> T get(String key) {
        if (key == null) return null;
        
        lock.readLock().lock();
        try {
            CacheEntry<?> entry = cache.get(key);
            
            if (entry == null) {
                misses.incrementAndGet();
                return null;
            }
            
            if (entry.isExpired()) {
                // Remove expired entry
                lock.readLock().unlock();
                lock.writeLock().lock();
                try {
                    cache.remove(key);
                    accessOrder.remove(key);
                    expirations.incrementAndGet();
                    misses.incrementAndGet();
                    return null;
                } finally {
                    lock.readLock().lock();
                    lock.writeLock().unlock();
                }
            }
            
            hits.incrementAndGet();
            updateAccessOrder(key);
            return (T) entry.getValue();
            
        } finally {
            lock.readLock().unlock();
        }
    }
    
    public <T> T get(String key, Class<T> type) {
        T value = get(key);
        if (value != null && type.isInstance(value)) {
            return value;
        }
        return null;
    }
    
    // Update access order for LRU
    private void updateAccessOrder(String key) {
        // Move to end of queue (most recently used)
        accessOrder.remove(key);
        accessOrder.offer(key);
    }
    
    // Evict least recently used entry
    private void evictLeastRecentlyUsed() {
        String lruKey = accessOrder.poll();
        if (lruKey != null) {
            cache.remove(lruKey);
            evictions.incrementAndGet();
            System.out.println("Evicted LRU entry: " + lruKey);
        }
    }
    
    // Remove methods
    public boolean remove(String key) {
        if (key == null) return false;
        
        lock.writeLock().lock();
        try {
            CacheEntry<?> removed = cache.remove(key);
            if (removed != null) {
                accessOrder.remove(key);
                return true;
            }
            return false;
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    // Check if key exists and is not expired
    public boolean containsKey(String key) {
        if (key == null) return false;
        
        lock.readLock().lock();
        try {
            CacheEntry<?> entry = cache.get(key);
            return entry != null && !entry.isExpired();
        } finally {
            lock.readLock().unlock();
        }
    }
    
    // Get cache size
    public int size() {
        return cache.size();
    }
    
    // Clear cache
    public void clear() {
        lock.writeLock().lock();
        try {
            cache.clear();
            accessOrder.clear();
            System.out.println("Cache cleared");
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    // Get all keys
    public Set<String> keySet() {
        return new HashSet<>(cache.keySet());
    }
    
    // Background cleanup of expired entries
    private void startBackgroundCleanup() {
        cleanupExecutor.scheduleWithFixedDelay(() -> {
            cleanupExpiredEntries();
        }, 1, 1, TimeUnit.MINUTES);
    }
    
    private void cleanupExpiredEntries() {
        lock.writeLock().lock();
        try {
            List<String> expiredKeys = new ArrayList<>();
            
            for (Map.Entry<String, CacheEntry<?>> entry : cache.entrySet()) {
                if (entry.getValue().isExpired()) {
                    expiredKeys.add(entry.getKey());
                }
            }
            
            for (String key : expiredKeys) {
                cache.remove(key);
                accessOrder.remove(key);
                expirations.incrementAndGet();
            }
            
            if (!expiredKeys.isEmpty()) {
                System.out.println("Cleaned up " + expiredKeys.size() + " expired entries");
            }
            
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    // Statistics
    public CacheStats getStats() {
        return new CacheStats(
            hits.get(),
            misses.get(),
            evictions.get(),
            expirations.get(),
            cache.size(),
            maxSize
        );
    }
    
    public void printStats() {
        System.out.println("=== Cache Statistics ===");
        System.out.println(getStats());
    }
    
    // Advanced operations
    public <T> T getOrCompute(String key, java.util.function.Supplier<T> supplier) {
        return getOrCompute(key, supplier, defaultTtlMillis);
    }
    
    public <T> T getOrCompute(String key, java.util.function.Supplier<T> supplier, long ttlMillis) {
        T value = get(key);
        if (value != null) {
            return value;
        }
        
        // Compute value and cache it
        T computedValue = supplier.get();
        if (computedValue != null) {
            put(key, computedValue, ttlMillis);
        }
        return computedValue;
    }
    
    // Bulk operations
    public <T> Map<String, T> getAll(Collection<String> keys) {
        Map<String, T> result = new HashMap<>();
        for (String key : keys) {
            T value = get(key);
            if (value != null) {
                result.put(key, value);
            }
        }
        return result;
    }
    
    public <T> void putAll(Map<String, T> entries) {
        putAll(entries, defaultTtlMillis);
    }
    
    public <T> void putAll(Map<String, T> entries, long ttlMillis) {
        for (Map.Entry<String, T> entry : entries.entrySet()) {
            put(entry.getKey(), entry.getValue(), ttlMillis);
        }
    }
    
    // Cache warming
    public void warmUp(Map<String, ?> warmupData) {
        System.out.println("Warming up cache with " + warmupData.size() + " entries");
        putAll(warmupData);
    }
    
    // Shutdown
    public void shutdown() {
        cleanupExecutor.shutdown();
        try {
            if (!cleanupExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                cleanupExecutor.shutdownNow();
            }
        } catch (InterruptedException e) {
            cleanupExecutor.shutdownNow();
            Thread.currentThread().interrupt();
        }
        clear();
        System.out.println("CacheManager shutdown complete");
    }
    
    // Demonstration
    public static void main(String[] args) throws InterruptedException {
        CacheManager cache = CacheManager.getInstance();
        
        // Verify singleton behavior
        CacheManager cache2 = CacheManager.getInstance();
        System.out.println("Same instance? " + (cache == cache2));
        
        // Demonstrate basic operations
        System.out.println("\n=== Basic Cache Operations ===");
        cache.put("user:1", "John Doe");
        cache.put("user:2", "Jane Smith", TimeUnit.SECONDS.toMillis(5)); // 5 second TTL
        cache.put("config:timeout", 30000);
        
        System.out.println("user:1 = " + cache.get("user:1"));
        System.out.println("user:2 = " + cache.get("user:2"));
        System.out.println("config:timeout = " + cache.get("config:timeout", Integer.class));
        
        // Demonstrate TTL expiration
        System.out.println("\n=== TTL Expiration Demo ===");
        System.out.println("Waiting 6 seconds for user:2 to expire...");
        Thread.sleep(6000);
        System.out.println("user:2 after expiration = " + cache.get("user:2"));
        
        // Demonstrate LRU eviction
        System.out.println("\n=== LRU Eviction Demo ===");
        // Fill cache to trigger eviction (assuming small max size for demo)
        for (int i = 0; i < 15; i++) {
            cache.put("item:" + i, "Value " + i);
        }
        
        // Demonstrate getOrCompute
        System.out.println("\n=== Get or Compute Demo ===");
        String expensiveValue = cache.getOrCompute("expensive:calculation", () -> {
            System.out.println("Computing expensive value...");
            try {
                Thread.sleep(1000); // Simulate expensive computation
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            return "Computed Result: " + System.currentTimeMillis();
        });
        System.out.println("First call result: " + expensiveValue);
        
        // Second call should return cached value
        String cachedValue = cache.getOrCompute("expensive:calculation", () -> {
            System.out.println("This should not be printed - value is cached");
            return "Should not compute";
        });
        System.out.println("Second call result: " + cachedValue);
        
        // Demonstrate bulk operations
        System.out.println("\n=== Bulk Operations Demo ===");
        Map<String, String> bulkData = new HashMap<>();
        bulkData.put("bulk:1", "Bulk Value 1");
        bulkData.put("bulk:2", "Bulk Value 2");
        bulkData.put("bulk:3", "Bulk Value 3");
        cache.putAll(bulkData);
        
        Map<String, String> retrieved = cache.getAll(Arrays.asList("bulk:1", "bulk:2", "bulk:3"));
        System.out.println("Bulk retrieved: " + retrieved);
        
        // Demonstrate concurrent access
        System.out.println("\n=== Concurrent Access Demo ===");
        simulateConcurrentAccess(cache);
        
        // Print final statistics
        cache.printStats();
        
        // Cleanup
        cache.shutdown();
    }
    
    private static void simulateConcurrentAccess(CacheManager cache) {
        int numThreads = 10;
        int operationsPerThread = 100;
        
        Thread[] threads = new Thread[numThreads];
        
        for (int i = 0; i < numThreads; i++) {
            final int threadId = i;
            threads[i] = new Thread(() -> {
                Random random = new Random();
                
                for (int j = 0; j < operationsPerThread; j++) {
                    String key = "thread:" + threadId + ":item:" + (j % 20);
                    
                    if (random.nextBoolean()) {
                        // Write operation
                        cache.put(key, "Value from thread " + threadId + " iteration " + j);
                    } else {
                        // Read operation
                        String value = cache.get(key);
                        if (value != null && j % 50 == 0) {
                            System.out.println("Thread " + threadId + " read: " + key + " = " + value);
                        }
                    }
                    
                    // Small delay to simulate real work
                    try {
                        Thread.sleep(1);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }, "CacheWorker-" + i);
        }
        
        // Start all threads
        for (Thread thread : threads) {
            thread.start();
        }
        
        // Wait for completion
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        System.out.println("Concurrent access test completed");
    }
}

/*
 * Key Learning Points:
 * 
 * 1. Advanced Singleton Implementation:
 *    - Double-checked locking with volatile
 *    - Lazy initialization with thread safety
 *    - Resource management with cleanup
 * 
 * 2. Generic Cache Design:
 *    - Type-safe cache operations
 *    - Flexible TTL support
 *    - LRU eviction policy
 *    - Comprehensive statistics tracking
 * 
 * 3. Thread Safety Mechanisms:
 *    - ReentrantReadWriteLock for read/write separation
 *    - ConcurrentHashMap for thread-safe storage
 *    - AtomicLong for lock-free counters
 *    - Proper synchronization for complex operations
 * 
 * 4. Performance Optimizations:
 *    - Read-write locks for better concurrent read performance
 *    - Background cleanup to avoid blocking operations
 *    - Efficient LRU tracking with queue
 *    - Bulk operations for better throughput
 * 
 * 5. Enterprise Features:
 *    - Cache warming for better startup performance
 *    - Comprehensive monitoring and statistics
 *    - Configurable TTL and size limits
 *    - Graceful shutdown and resource cleanup
 * 
 * 6. Real-world Applications:
 *    - Web application response caching
 *    - Database query result caching
 *    - Computed value caching
 *    - Session data caching
 * 
 * 7. Design Patterns Integration:
 *    - Singleton for global cache access
 *    - Strategy pattern for eviction policies
 *    - Observer pattern potential for cache events
 *    - Template method for cache operations
 */