/**
 * Exercise 3: Generic Resource Pool Manager (Advanced Level)
 * 
 * PROBLEM STATEMENT:
 * Create a generic ResourcePool singleton that can manage any type of resource:
 * 1. Generic implementation that works with any resource type
 * 2. Configurable pool size with dynamic resizing
 * 3. Resource lifecycle management (creation, validation, cleanup)
 * 4. Pool monitoring with detailed statistics
 * 5. Timeout handling for resource acquisition
 * 6. Health checking and automatic resource replacement
 * 7. Thread-safe operations with high concurrency support
 * 
 * REQUIREMENTS:
 * - Use Enum Singleton for ultimate thread safety
 * - Generic implementation: ResourcePool<T>
 * - Resource factory interface for resource creation
 * - Resource validator interface for health checking
 * - Blocking queue for resource storage with timeout support
 * - Comprehensive statistics and monitoring
 * - Automatic resource cleanup and replacement
 * - Graceful shutdown with resource cleanup
 * 
 * LEARNING OBJECTIVES:
 * - Master Enum Singleton pattern
 * - Implement generic design with type safety
 * - Handle complex resource lifecycle management
 * - Practice advanced concurrency patterns
 * - Learn timeout and error handling strategies
 * 
 * HINTS:
 * - Use BlockingQueue.poll(timeout) for timed resource acquisition
 * - ScheduledExecutorService for periodic health checks
 * - WeakReference or tracking for resource monitoring
 * - Factory and Strategy patterns for resource management
 * - Consider resource wrapper with metadata
 * 
 * EXPECTED OUTPUT:
 * - Demonstrate pool with different resource types
 * - Show timeout behavior when pool is exhausted
 * - Display health checking and resource replacement
 * - Prove thread safety under high concurrency
 * - Show graceful degradation under stress
 */

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.*;

public class ResourcePoolManager {
    
    // Resource factory interface
    public interface ResourceFactory<T> {
        T createResource() throws Exception;
        void destroyResource(T resource);
        boolean validateResource(T resource);
    }
    
    // Resource wrapper with metadata
    public static class PooledResource<T> {
        private final T resource;
        private final long creationTime;
        private volatile long lastUsedTime;
        private volatile long useCount;
        private volatile boolean isHealthy;
        
        public PooledResource(T resource) {
            this.resource = resource;
            this.creationTime = System.currentTimeMillis();
            this.lastUsedTime = creationTime;
            this.useCount = 0;
            this.isHealthy = true;
        }
        
        public T getResource() {
            this.lastUsedTime = System.currentTimeMillis();
            this.useCount++;
            return resource;
        }
        
        // Getters
        public long getCreationTime() { return creationTime; }
        public long getLastUsedTime() { return lastUsedTime; }
        public long getUseCount() { return useCount; }
        public boolean isHealthy() { return isHealthy; }
        public void setHealthy(boolean healthy) { this.isHealthy = healthy; }
        public long getAge() { return System.currentTimeMillis() - creationTime; }
        public long getIdleTime() { return System.currentTimeMillis() - lastUsedTime; }
    }
    
    // Pool statistics
    public static class PoolStatistics {
        private final int poolSize;
        private final int availableResources;
        private final int totalResourcesCreated;
        private final int totalResourcesDestroyed;
        private final long totalAcquisitions;
        private final long totalReleases;
        private final long totalTimeouts;
        private final long totalHealthCheckFailures;
        private final double averageAcquisitionTime;
        
        public PoolStatistics(int poolSize, int availableResources, int totalResourcesCreated,
                            int totalResourcesDestroyed, long totalAcquisitions, long totalReleases,
                            long totalTimeouts, long totalHealthCheckFailures, double averageAcquisitionTime) {
            this.poolSize = poolSize;
            this.availableResources = availableResources;
            this.totalResourcesCreated = totalResourcesCreated;
            this.totalResourcesDestroyed = totalResourcesDestroyed;
            this.totalAcquisitions = totalAcquisitions;
            this.totalReleases = totalReleases;
            this.totalTimeouts = totalTimeouts;
            this.totalHealthCheckFailures = totalHealthCheckFailures;
            this.averageAcquisitionTime = averageAcquisitionTime;
        }
        
        @Override
        public String toString() {
            return String.format(
                "PoolStats{size=%d, available=%d, created=%d, destroyed=%d, " +
                "acquisitions=%d, releases=%d, timeouts=%d, healthFailures=%d, avgAcqTime=%.2fms}",
                poolSize, availableResources, totalResourcesCreated, totalResourcesDestroyed,
                totalAcquisitions, totalReleases, totalTimeouts, totalHealthCheckFailures, averageAcquisitionTime
            );
        }
        
        // Getters for all fields
        public int getPoolSize() { return poolSize; }
        public int getAvailableResources() { return availableResources; }
        public int getTotalResourcesCreated() { return totalResourcesCreated; }
        public int getTotalResourcesDestroyed() { return totalResourcesDestroyed; }
        public long getTotalAcquisitions() { return totalAcquisitions; }
        public long getTotalReleases() { return totalReleases; }
        public long getTotalTimeouts() { return totalTimeouts; }
        public long getTotalHealthCheckFailures() { return totalHealthCheckFailures; }
        public double getAverageAcquisitionTime() { return averageAcquisitionTime; }
    }
    
    // Generic Resource Pool implementation
    public static class ResourcePool<T> {
        
        // TODO: Implement the generic ResourcePool class here
        //
        // Your implementation should include:
        // 1. BlockingQueue<PooledResource<T>> for resource storage
        // 2. ResourceFactory<T> for resource lifecycle management
        // 3. Configuration: maxPoolSize, minPoolSize, maxIdleTime, healthCheckInterval
        // 4. Statistics tracking with AtomicLong counters
        // 5. ScheduledExecutorService for health checks and cleanup
        // 6. Methods: acquireResource(), releaseResource(), getStatistics(), shutdown()
        // 7. Automatic resource creation and cleanup
        // 8. Health checking with resource replacement
        
        // STARTER CODE (Remove this comment and implement):
        /*
        private final BlockingQueue<PooledResource<T>> availableResources;
        private final ResourceFactory<T> resourceFactory;
        private final int maxPoolSize;
        private final int minPoolSize;
        private final long maxIdleTimeMs;
        private final long healthCheckIntervalMs;
        
        // Statistics
        private final AtomicInteger totalResourcesCreated;
        private final AtomicInteger totalResourcesDestroyed;
        private final AtomicLong totalAcquisitions;
        private final AtomicLong totalReleases;
        private final AtomicLong totalTimeouts;
        private final AtomicLong totalHealthCheckFailures;
        private final AtomicLong totalAcquisitionTime;
        
        // Background tasks
        private final ScheduledExecutorService maintenanceExecutor;
        private volatile boolean isShutdown;
        
        public ResourcePool(ResourceFactory<T> factory, int minSize, int maxSize) {
            // Initialize all fields
            // Start background maintenance tasks
            // Create initial pool of resources
        }
        
        public T acquireResource(long timeoutMs) throws InterruptedException, TimeoutException {
            // Acquire resource with timeout
            // Update statistics
            // Handle resource creation if pool is empty
        }
        
        public void releaseResource(T resource) {
            // Return resource to pool
            // Update statistics
            // Validate resource before returning to pool
        }
        
        public PoolStatistics getStatistics() {
            // Calculate and return current statistics
        }
        
        public void shutdown() {
            // Graceful shutdown with resource cleanup
        }
        
        private void startMaintenanceTasks() {
            // Start health checking and cleanup tasks
        }
        
        private void performHealthCheck() {
            // Check resource health and replace unhealthy ones
        }
        
        private void cleanupIdleResources() {
            // Remove resources that have been idle too long
        }
        
        private PooledResource<T> createNewResource() {
            // Create new resource using factory
        }
        */
        
    }
    
    // Singleton enum for ResourcePoolManager
    public enum ResourcePoolManager {
        INSTANCE;
        
        // TODO: Implement the ResourcePoolManager singleton here
        //
        // Your implementation should include:
        // 1. Map to store different resource pools by name
        // 2. Methods to create, get, and remove resource pools
        // 3. Global statistics across all pools
        // 4. Shutdown method for all pools
        
        // STARTER CODE (Remove this comment and implement):
        /*
        private final ConcurrentHashMap<String, ResourcePool<?>> pools;
        
        ResourcePoolManager() {
            this.pools = new ConcurrentHashMap<>();
        }
        
        public <T> ResourcePool<T> createPool(String name, ResourceFactory<T> factory, 
                                            int minSize, int maxSize) {
            // Create and register a new resource pool
        }
        
        @SuppressWarnings("unchecked")
        public <T> ResourcePool<T> getPool(String name) {
            // Get existing pool by name
        }
        
        public void removePool(String name) {
            // Remove and shutdown a pool
        }
        
        public Map<String, PoolStatistics> getAllPoolStatistics() {
            // Get statistics for all pools
        }
        
        public void shutdownAllPools() {
            // Shutdown all pools
        }
        */
    }
    
    // Example resource implementations for testing
    public static class DatabaseConnection {
        private final String connectionId;
        private boolean isConnected;
        
        public DatabaseConnection(String id) {
            this.connectionId = id;
            this.isConnected = true;
            System.out.println("Created database connection: " + id);
        }
        
        public void executeQuery(String query) {
            if (!isConnected) throw new IllegalStateException("Connection is closed");
            System.out.println("Executing query on " + connectionId + ": " + query);
        }
        
        public void close() {
            isConnected = false;
            System.out.println("Closed database connection: " + connectionId);
        }
        
        public boolean isValid() {
            return isConnected;
        }
        
        public String getConnectionId() { return connectionId; }
    }
    
    public static class HttpClient {
        private final String clientId;
        private boolean isActive;
        
        public HttpClient(String id) {
            this.clientId = id;
            this.isActive = true;
            System.out.println("Created HTTP client: " + id);
        }
        
        public String makeRequest(String url) {
            if (!isActive) throw new IllegalStateException("Client is inactive");
            return "Response from " + url + " via " + clientId;
        }
        
        public void shutdown() {
            isActive = false;
            System.out.println("Shutdown HTTP client: " + clientId);
        }
        
        public boolean isHealthy() {
            return isActive;
        }
        
        public String getClientId() { return clientId; }
    }
    
    // Test method - DO NOT MODIFY
    public static void main(String[] args) throws Exception {
        System.out.println("=== Resource Pool Manager Exercise ===");
        
        ResourcePoolManager manager = ResourcePoolManager.INSTANCE;
        
        // Test singleton behavior
        ResourcePoolManager manager2 = ResourcePoolManager.INSTANCE;
        System.out.println("Same instance? " + (manager == manager2));
        
        // Create database connection pool
        System.out.println("\n=== Creating Database Connection Pool ===");
        ResourceFactory<DatabaseConnection> dbFactory = new ResourceFactory<DatabaseConnection>() {
            private final AtomicInteger counter = new AtomicInteger(0);
            
            @Override
            public DatabaseConnection createResource() {
                return new DatabaseConnection("DB-" + counter.incrementAndGet());
            }
            
            @Override
            public void destroyResource(DatabaseConnection resource) {
                resource.close();
            }
            
            @Override
            public boolean validateResource(DatabaseConnection resource) {
                return resource.isValid();
            }
        };
        
        ResourcePool<DatabaseConnection> dbPool = manager.createPool("database", dbFactory, 2, 5);
        
        // Create HTTP client pool
        System.out.println("\n=== Creating HTTP Client Pool ===");
        ResourceFactory<HttpClient> httpFactory = new ResourceFactory<HttpClient>() {
            private final AtomicInteger counter = new AtomicInteger(0);
            
            @Override
            public HttpClient createResource() {
                return new HttpClient("HTTP-" + counter.incrementAndGet());
            }
            
            @Override
            public void destroyResource(HttpClient resource) {
                resource.shutdown();
            }
            
            @Override
            public boolean validateResource(HttpClient resource) {
                return resource.isHealthy();
            }
        };
        
        ResourcePool<HttpClient> httpPool = manager.createPool("http", httpFactory, 1, 3);
        
        // Test basic resource operations
        System.out.println("\n=== Basic Resource Operations ===");
        DatabaseConnection conn1 = dbPool.acquireResource(1000);
        conn1.executeQuery("SELECT * FROM users");
        dbPool.releaseResource(conn1);
        
        HttpClient client1 = httpPool.acquireResource(1000);
        System.out.println(client1.makeRequest("https://api.example.com/data"));
        httpPool.releaseResource(client1);
        
        // Test concurrent access
        System.out.println("\n=== Concurrent Access Test ===");
        ExecutorService testExecutor = Executors.newFixedThreadPool(10);
        
        for (int i = 0; i < 20; i++) {
            final int taskId = i;
            testExecutor.submit(() -> {
                try {
                    DatabaseConnection conn = dbPool.acquireResource(2000);
                    conn.executeQuery("SELECT * FROM table WHERE id = " + taskId);
                    Thread.sleep(100); // Simulate work
                    dbPool.releaseResource(conn);
                } catch (Exception e) {
                    System.err.println("Task " + taskId + " failed: " + e.getMessage());
                }
            });
        }
        
        // Test timeout behavior
        System.out.println("\n=== Timeout Test ===");
        List<DatabaseConnection> heldConnections = new ArrayList<>();
        
        // Acquire all available connections
        for (int i = 0; i < 5; i++) {
            try {
                DatabaseConnection conn = dbPool.acquireResource(100);
                heldConnections.add(conn);
                System.out.println("Acquired connection " + (i + 1));
            } catch (TimeoutException e) {
                System.out.println("Timeout acquiring connection " + (i + 1));
                break;
            }
        }
        
        // Try to acquire one more (should timeout)
        try {
            DatabaseConnection conn = dbPool.acquireResource(500);
            System.out.println("Unexpected: acquired connection when pool should be exhausted");
        } catch (TimeoutException e) {
            System.out.println("Expected timeout when pool exhausted");
        }
        
        // Release held connections
        for (DatabaseConnection conn : heldConnections) {
            dbPool.releaseResource(conn);
        }
        
        // Wait for concurrent tasks to complete
        testExecutor.shutdown();
        testExecutor.awaitTermination(10, TimeUnit.SECONDS);
        
        // Test statistics
        System.out.println("\n=== Pool Statistics ===");
        Map<String, PoolStatistics> allStats = manager.getAllPoolStatistics();
        for (Map.Entry<String, PoolStatistics> entry : allStats.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }
        
        // Test health checking (simulate unhealthy resource)
        System.out.println("\n=== Health Check Test ===");
        DatabaseConnection conn = dbPool.acquireResource(1000);
        conn.close(); // Make it unhealthy
        dbPool.releaseResource(conn); // Should be detected as unhealthy and replaced
        
        // Wait for health check to run
        Thread.sleep(2000);
        
        // Final statistics
        System.out.println("\n=== Final Statistics ===");
        allStats = manager.getAllPoolStatistics();
        for (Map.Entry<String, PoolStatistics> entry : allStats.entrySet()) {
            System.out.println(entry.getKey() + ": " + entry.getValue());
        }
        
        // Cleanup
        manager.shutdownAllPools();
        System.out.println("\nAll pools shutdown complete");
    }
}

/*
 * EVALUATION CRITERIA:
 * 
 * 1. Correctness (40 points):
 *    - Proper Enum Singleton implementation
 *    - Generic resource pool works with different types
 *    - Resource lifecycle management (create, validate, destroy)
 *    - Timeout handling works correctly
 *    - Statistics are accurate
 * 
 * 2. Thread Safety (25 points):
 *    - Concurrent resource acquisition/release
 *    - Thread-safe statistics updates
 *    - No race conditions in pool management
 *    - Proper synchronization for health checks
 * 
 * 3. Resource Management (20 points):
 *    - Proper resource cleanup on shutdown
 *    - Health checking and resource replacement
 *    - Idle resource cleanup
 *    - No resource leaks
 * 
 * 4. Design Quality (15 points):
 *    - Clean generic design
 *    - Proper separation of concerns
 *    - Good error handling and recovery
 *    - Extensible architecture
 * 
 * COMMON MISTAKES TO AVOID:
 * - Not handling generic types properly
 * - Resource leaks in error conditions
 * - Incorrect timeout implementation
 * - Race conditions in statistics
 * - Not cleaning up background threads
 * - Improper health check implementation
 * 
 * BONUS CHALLENGES (Optional):
 * 1. Add resource pool warming on startup
 * 2. Implement different eviction policies (LRU, LFU)
 * 3. Add JMX monitoring support
 * 4. Implement resource pool clustering
 * 5. Add circuit breaker pattern for resource creation failures
 */