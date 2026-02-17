/**
 * Exercise 5: Distributed Lock Manager (Master Level)
 * 
 * PROBLEM STATEMENT:
 * Create a sophisticated Distributed Lock Manager singleton that:
 * 1. Manages distributed locks across multiple nodes/processes
 * 2. Supports different lock types (exclusive, shared, read-write)
 * 3. Implements lock timeout and automatic release
 * 4. Provides deadlock detection and prevention
 * 5. Supports lock upgrade/downgrade operations
 * 6. Includes comprehensive monitoring and diagnostics
 * 7. Handles node failures and lock recovery
 * 8. Provides lock fairness and starvation prevention
 * 
 * REQUIREMENTS:
 * - Use Enum Singleton for thread safety and serialization safety
 * - Support multiple lock types with different semantics
 * - Implement timeout-based lock acquisition
 * - Deadlock detection using wait-for graph
 * - Lock upgrade/downgrade with proper validation
 * - Comprehensive lock statistics and monitoring
 * - Automatic cleanup of expired locks
 * - Fair lock acquisition to prevent starvation
 * - Graceful handling of lock holder failures
 * 
 * LEARNING OBJECTIVES:
 * - Master complex concurrent programming patterns
 * - Implement distributed systems concepts
 * - Practice advanced synchronization techniques
 * - Learn deadlock detection algorithms
 * - Understand lock fairness and starvation issues
 * 
 * HINTS:
 * - Use ReentrantReadWriteLock for internal synchronization
 * - Implement wait-for graph for deadlock detection
 * - Use ScheduledExecutorService for timeout handling
 * - Consider using condition variables for lock waiting
 * - Implement lock leasing with heartbeat mechanism
 * - Use priority queues for fair lock acquisition
 * 
 * EXPECTED OUTPUT:
 * - Demonstrate different lock types and operations
 * - Show deadlock detection and prevention
 * - Display lock upgrade/downgrade scenarios
 * - Prove fairness in lock acquisition
 * - Show automatic cleanup and recovery
 * - Display comprehensive lock statistics
 */

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.*;
import java.time.LocalDateTime;
import java.time.Duration;

public enum DistributedLockManager {
    INSTANCE;
    
    // Lock types
    public enum LockType {
        EXCLUSIVE,    // Only one holder allowed
        SHARED,       // Multiple readers allowed
        READ_WRITE    // Separate read and write locks
    }
    
    // Lock modes
    public enum LockMode {
        READ, WRITE, EXCLUSIVE
    }
    
    // Lock request
    public static class LockRequest {
        private final String lockName;
        private final String holderId;
        private final LockMode mode;
        private final long timeoutMs;
        private final LocalDateTime requestTime;
        private final int priority;
        
        public LockRequest(String lockName, String holderId, LockMode mode, 
                          long timeoutMs, int priority) {
            this.lockName = lockName;
            this.holderId = holderId;
            this.mode = mode;
            this.timeoutMs = timeoutMs;
            this.requestTime = LocalDateTime.now();
            this.priority = priority;
        }
        
        // Getters
        public String getLockName() { return lockName; }
        public String getHolderId() { return holderId; }
        public LockMode getMode() { return mode; }
        public long getTimeoutMs() { return timeoutMs; }
        public LocalDateTime getRequestTime() { return requestTime; }
        public int getPriority() { return priority; }
        
        public boolean isExpired() {
            return Duration.between(requestTime, LocalDateTime.now()).toMillis() > timeoutMs;
        }
    }
    
    // Lock holder information
    public static class LockHolder {
        private final String holderId;
        private final LockMode mode;
        private final LocalDateTime acquiredTime;
        private final long leaseTimeMs;
        private volatile LocalDateTime lastHeartbeat;
        private final AtomicInteger reentrantCount;
        
        public LockHolder(String holderId, LockMode mode, long leaseTimeMs) {
            this.holderId = holderId;
            this.mode = mode;
            this.acquiredTime = LocalDateTime.now();
            this.leaseTimeMs = leaseTimeMs;
            this.lastHeartbeat = LocalDateTime.now();
            this.reentrantCount = new AtomicInteger(1);
        }
        
        public void updateHeartbeat() {
            this.lastHeartbeat = LocalDateTime.now();
        }
        
        public boolean isExpired() {
            return Duration.between(lastHeartbeat, LocalDateTime.now()).toMillis() > leaseTimeMs;
        }
        
        public int incrementReentrant() { return reentrantCount.incrementAndGet(); }
        public int decrementReentrant() { return reentrantCount.decrementAndGet(); }
        
        // Getters
        public String getHolderId() { return holderId; }
        public LockMode getMode() { return mode; }
        public LocalDateTime getAcquiredTime() { return acquiredTime; }
        public long getLeaseTimeMs() { return leaseTimeMs; }
        public LocalDateTime getLastHeartbeat() { return lastHeartbeat; }
        public int getReentrantCount() { return reentrantCount.get(); }
        public long getHoldDuration() { 
            return Duration.between(acquiredTime, LocalDateTime.now()).toMillis(); 
        }
    }
    
    // Distributed lock
    public static class DistributedLock {
        private final String lockName;
        private final LockType lockType;
        private final Map<String, LockHolder> holders;
        private final PriorityQueue<LockRequest> waitingQueue;
        private final ReentrantReadWriteLock internalLock;
        private final Condition lockAvailable;
        
        // Statistics
        private final AtomicLong totalAcquisitions;
        private final AtomicLong totalReleases;
        private final AtomicLong totalTimeouts;
        private final AtomicLong totalUpgrades;
        private final AtomicLong totalDowngrades;
        
        public DistributedLock(String lockName, LockType lockType) {
            this.lockName = lockName;
            this.lockType = lockType;
            this.holders = new ConcurrentHashMap<>();
            this.waitingQueue = new PriorityQueue<>((a, b) -> {
                // Higher priority first, then FIFO
                int priorityCompare = Integer.compare(b.getPriority(), a.getPriority());
                return priorityCompare != 0 ? priorityCompare : 
                       a.getRequestTime().compareTo(b.getRequestTime());
            });
            this.internalLock = new ReentrantReadWriteLock(true); // Fair lock
            this.lockAvailable = internalLock.writeLock().newCondition();
            
            // Initialize statistics
            this.totalAcquisitions = new AtomicLong(0);
            this.totalReleases = new AtomicLong(0);
            this.totalTimeouts = new AtomicLong(0);
            this.totalUpgrades = new AtomicLong(0);
            this.totalDowngrades = new AtomicLong(0);
        }
        
        // TODO: Implement lock acquisition logic
        public boolean tryAcquire(LockRequest request) throws InterruptedException {
            // Implement lock acquisition with timeout
            // Handle different lock modes and types
            // Check for deadlocks
            // Update statistics
            return false; // Placeholder
        }
        
        // TODO: Implement lock release logic
        public boolean release(String holderId) {
            // Release lock held by specific holder
            // Handle reentrant locks
            // Notify waiting threads
            // Update statistics
            return false; // Placeholder
        }
        
        // TODO: Implement lock upgrade logic
        public boolean upgrade(String holderId, LockMode newMode) {
            // Upgrade lock from current mode to new mode
            // Validate upgrade path (READ -> WRITE, SHARED -> EXCLUSIVE)
            // Handle conflicts with other holders
            return false; // Placeholder
        }
        
        // TODO: Implement lock downgrade logic
        public boolean downgrade(String holderId, LockMode newMode) {
            // Downgrade lock from current mode to new mode
            // Validate downgrade path (WRITE -> READ, EXCLUSIVE -> SHARED)
            // Allow waiting threads to proceed if possible
            return false; // Placeholder
        }
        
        // TODO: Implement compatibility check
        private boolean isCompatible(LockMode requestMode, Collection<LockHolder> currentHolders) {
            // Check if request mode is compatible with current holders
            // READ-READ: compatible
            // READ-WRITE: not compatible
            // WRITE-anything: not compatible
            // EXCLUSIVE-anything: not compatible
            return false; // Placeholder
        }
        
        // TODO: Implement cleanup of expired holders
        public void cleanupExpiredHolders() {
            // Remove holders whose lease has expired
            // Notify waiting threads
        }
        
        // Getters and statistics
        public String getLockName() { return lockName; }
        public LockType getLockType() { return lockType; }
        public int getHolderCount() { return holders.size(); }
        public int getWaitingCount() { return waitingQueue.size(); }
        public long getTotalAcquisitions() { return totalAcquisitions.get(); }
        public long getTotalReleases() { return totalReleases.get(); }
        public long getTotalTimeouts() { return totalTimeouts.get(); }
        public long getTotalUpgrades() { return totalUpgrades.get(); }
        public long getTotalDowngrades() { return totalDowngrades.get(); }
        
        public Set<String> getCurrentHolders() {
            return new HashSet<>(holders.keySet());
        }
        
        public List<LockRequest> getWaitingRequests() {
            internalLock.readLock().lock();
            try {
                return new ArrayList<>(waitingQueue);
            } finally {
                internalLock.readLock().unlock();
            }
        }
    }
    
    // Deadlock detector
    public static class DeadlockDetector {
        private final Map<String, Set<String>> waitForGraph;
        
        public DeadlockDetector() {
            this.waitForGraph = new ConcurrentHashMap<>();
        }
        
        // TODO: Implement deadlock detection
        public boolean wouldCauseDeadlock(String requester, Set<String> currentHolders) {
            // Build wait-for graph
            // Detect cycles using DFS
            // Return true if adding this edge would create a cycle
            return false; // Placeholder
        }
        
        // TODO: Implement cycle detection
        private boolean hasCycle(String start, Set<String> visited, Set<String> recursionStack) {
            // DFS-based cycle detection
            return false; // Placeholder
        }
        
        public void addWaitEdge(String waiter, String holder) {
            waitForGraph.computeIfAbsent(waiter, k -> ConcurrentHashMap.newKeySet()).add(holder);
        }
        
        public void removeWaitEdge(String waiter, String holder) {
            Set<String> waitingFor = waitForGraph.get(waiter);
            if (waitingFor != null) {
                waitingFor.remove(holder);
                if (waitingFor.isEmpty()) {
                    waitForGraph.remove(waiter);
                }
            }
        }
        
        public void removeAllEdges(String node) {
            waitForGraph.remove(node);
            waitForGraph.values().forEach(set -> set.remove(node));
        }
    }
    
    // Lock statistics
    public static class LockStatistics {
        private final String lockName;
        private final LockType lockType;
        private final int currentHolders;
        private final int waitingRequests;
        private final long totalAcquisitions;
        private final long totalReleases;
        private final long totalTimeouts;
        private final long totalUpgrades;
        private final long totalDowngrades;
        private final double averageHoldTime;
        private final double averageWaitTime;
        
        public LockStatistics(String lockName, LockType lockType, int currentHolders,
                            int waitingRequests, long totalAcquisitions, long totalReleases,
                            long totalTimeouts, long totalUpgrades, long totalDowngrades,
                            double averageHoldTime, double averageWaitTime) {
            this.lockName = lockName;
            this.lockType = lockType;
            this.currentHolders = currentHolders;
            this.waitingRequests = waitingRequests;
            this.totalAcquisitions = totalAcquisitions;
            this.totalReleases = totalReleases;
            this.totalTimeouts = totalTimeouts;
            this.totalUpgrades = totalUpgrades;
            this.totalDowngrades = totalDowngrades;
            this.averageHoldTime = averageHoldTime;
            this.averageWaitTime = averageWaitTime;
        }
        
        @Override
        public String toString() {
            return String.format(
                "LockStats{name='%s', type=%s, holders=%d, waiting=%d, " +
                "acquisitions=%d, releases=%d, timeouts=%d, upgrades=%d, downgrades=%d, " +
                "avgHoldTime=%.2fms, avgWaitTime=%.2fms}",
                lockName, lockType, currentHolders, waitingRequests,
                totalAcquisitions, totalReleases, totalTimeouts, totalUpgrades, totalDowngrades,
                averageHoldTime, averageWaitTime
            );
        }
        
        // Getters
        public String getLockName() { return lockName; }
        public LockType getLockType() { return lockType; }
        public int getCurrentHolders() { return currentHolders; }
        public int getWaitingRequests() { return waitingRequests; }
        public long getTotalAcquisitions() { return totalAcquisitions; }
        public long getTotalReleases() { return totalReleases; }
        public long getTotalTimeouts() { return totalTimeouts; }
        public long getTotalUpgrades() { return totalUpgrades; }
        public long getTotalDowngrades() { return totalDowngrades; }
        public double getAverageHoldTime() { return averageHoldTime; }
        public double getAverageWaitTime() { return averageWaitTime; }
    }
    
    // TODO: Implement the main DistributedLockManager fields and methods
    //
    // Your implementation should include:
    // 1. ConcurrentHashMap<String, DistributedLock> for lock storage
    // 2. DeadlockDetector for deadlock prevention
    // 3. ScheduledExecutorService for cleanup and heartbeat monitoring
    // 4. Global statistics tracking
    // 5. Methods: createLock(), acquireLock(), releaseLock(), upgradeLock(), 
    //    downgradeLock(), heartbeat(), getLockStatistics(), shutdown()
    
    // STARTER CODE (Remove this comment and implement):
    /*
    private final ConcurrentHashMap<String, DistributedLock> locks;
    private final DeadlockDetector deadlockDetector;
    private final ScheduledExecutorService maintenanceExecutor;
    
    // Global statistics
    private final AtomicLong totalLocksCreated;
    private final AtomicLong totalDeadlocksDetected;
    private final AtomicLong totalExpiredLocks;
    
    // Configuration
    private final long defaultLeaseTimeMs;
    private final long cleanupIntervalMs;
    private volatile boolean isShutdown;
    
    DistributedLockManager() {
        // Initialize all components
        // Start maintenance tasks
    }
    
    public DistributedLock createLock(String lockName, LockType lockType) {
        // Create new distributed lock
        // Add to locks map
        // Update statistics
    }
    
    public boolean acquireLock(String lockName, String holderId, LockMode mode, 
                              long timeoutMs, int priority) throws InterruptedException {
        // Acquire lock with specified parameters
        // Handle deadlock detection
        // Update statistics
    }
    
    public boolean releaseLock(String lockName, String holderId) {
        // Release lock held by specific holder
        // Clean up if no more holders
        // Update statistics
    }
    
    public boolean upgradeLock(String lockName, String holderId, LockMode newMode) {
        // Upgrade existing lock
        // Validate upgrade path
        // Handle conflicts
    }
    
    public boolean downgradeLock(String lockName, String holderId, LockMode newMode) {
        // Downgrade existing lock
        // Allow waiting threads to proceed
        // Update statistics
    }
    
    public void heartbeat(String lockName, String holderId) {
        // Update heartbeat for lock holder
        // Extend lease time
    }
    
    public LockStatistics getLockStatistics(String lockName) {
        // Calculate and return lock statistics
    }
    
    public Map<String, LockStatistics> getAllLockStatistics() {
        // Get statistics for all locks
    }
    
    public void shutdown() {
        // Graceful shutdown with cleanup
    }
    
    private void startMaintenanceTasks() {
        // Start periodic cleanup and monitoring
    }
    
    private void cleanupExpiredLocks() {
        // Clean up expired lock holders
        // Remove empty locks
    }
    
    private void detectAndResolveDeadlocks() {
        // Detect deadlocks and resolve them
        // Abort lowest priority transactions
    }
    */
    
    // Test method - DO NOT MODIFY
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Distributed Lock Manager Exercise ===");
        
        DistributedLockManager manager = DistributedLockManager.INSTANCE;
        
        // Create different types of locks
        System.out.println("\n=== Creating Locks ===");
        manager.createLock("resource1", LockType.EXCLUSIVE);
        manager.createLock("resource2", LockType.SHARED);
        manager.createLock("resource3", LockType.READ_WRITE);
        
        // Test exclusive lock
        System.out.println("\n=== Exclusive Lock Test ===");
        boolean acquired1 = manager.acquireLock("resource1", "holder1", LockMode.EXCLUSIVE, 5000, 5);
        System.out.println("Holder1 acquired exclusive lock: " + acquired1);
        
        boolean acquired2 = manager.acquireLock("resource1", "holder2", LockMode.EXCLUSIVE, 1000, 5);
        System.out.println("Holder2 acquired exclusive lock (should timeout): " + acquired2);
        
        manager.releaseLock("resource1", "holder1");
        System.out.println("Holder1 released exclusive lock");
        
        // Test shared lock
        System.out.println("\n=== Shared Lock Test ===");
        boolean shared1 = manager.acquireLock("resource2", "reader1", LockMode.READ, 5000, 5);
        boolean shared2 = manager.acquireLock("resource2", "reader2", LockMode.READ, 5000, 5);
        System.out.println("Reader1 acquired shared lock: " + shared1);
        System.out.println("Reader2 acquired shared lock: " + shared2);
        
        boolean writer1 = manager.acquireLock("resource2", "writer1", LockMode.WRITE, 1000, 5);
        System.out.println("Writer1 acquired write lock (should timeout): " + writer1);
        
        manager.releaseLock("resource2", "reader1");
        manager.releaseLock("resource2", "reader2");
        System.out.println("Released shared locks");
        
        // Test lock upgrade/downgrade
        System.out.println("\n=== Lock Upgrade/Downgrade Test ===");
        boolean readLock = manager.acquireLock("resource3", "upgrader", LockMode.READ, 5000, 5);
        System.out.println("Acquired read lock: " + readLock);
        
        boolean upgraded = manager.upgradeLock("resource3", "upgrader", LockMode.WRITE);
        System.out.println("Upgraded to write lock: " + upgraded);
        
        boolean downgraded = manager.downgradeLock("resource3", "upgrader", LockMode.READ);
        System.out.println("Downgraded to read lock: " + downgraded);
        
        manager.releaseLock("resource3", "upgrader");
        
        // Test deadlock detection
        System.out.println("\n=== Deadlock Detection Test ===");
        ExecutorService executor = Executors.newFixedThreadPool(2);
        
        CountDownLatch latch = new CountDownLatch(2);
        
        // Thread 1: acquire resource1, then resource2
        executor.submit(() -> {
            try {
                manager.acquireLock("resource1", "thread1", LockMode.EXCLUSIVE, 10000, 5);
                System.out.println("Thread1 acquired resource1");
                latch.countDown();
                latch.await(); // Wait for thread2 to acquire resource2
                
                boolean acquired = manager.acquireLock("resource2", "thread1", LockMode.EXCLUSIVE, 2000, 5);
                System.out.println("Thread1 acquired resource2: " + acquired + " (should detect deadlock)");
                
                manager.releaseLock("resource1", "thread1");
                if (acquired) manager.releaseLock("resource2", "thread1");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        
        // Thread 2: acquire resource2, then resource1
        executor.submit(() -> {
            try {
                manager.acquireLock("resource2", "thread2", LockMode.EXCLUSIVE, 10000, 5);
                System.out.println("Thread2 acquired resource2");
                latch.countDown();
                latch.await(); // Wait for thread1 to acquire resource1
                
                boolean acquired = manager.acquireLock("resource1", "thread2", LockMode.EXCLUSIVE, 2000, 5);
                System.out.println("Thread2 acquired resource1: " + acquired + " (should detect deadlock)");
                
                manager.releaseLock("resource2", "thread2");
                if (acquired) manager.releaseLock("resource1", "thread2");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        
        executor.shutdown();
        executor.awaitTermination(15, TimeUnit.SECONDS);
        
        // Test fairness and priority
        System.out.println("\n=== Fairness and Priority Test ===");
        manager.acquireLock("resource1", "holder", LockMode.EXCLUSIVE, 10000, 5);
        
        ExecutorService fairnessTest = Executors.newFixedThreadPool(5);
        CountDownLatch fairnessLatch = new CountDownLatch(5);
        
        // Submit requests with different priorities
        for (int i = 1; i <= 5; i++) {
            final int priority = i;
            final String requesterId = "requester" + i;
            fairnessTest.submit(() -> {
                try {
                    System.out.println(requesterId + " requesting lock with priority " + priority);
                    boolean acquired = manager.acquireLock("resource1", requesterId, 
                                                          LockMode.EXCLUSIVE, 15000, priority);
                    if (acquired) {
                        System.out.println(requesterId + " acquired lock (priority " + priority + ")");
                        Thread.sleep(500); // Hold lock briefly
                        manager.releaseLock("resource1", requesterId);
                        System.out.println(requesterId + " released lock");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } finally {
                    fairnessLatch.countDown();
                }
            });
        }
        
        // Release the initial lock after a delay to start the queue processing
        Thread.sleep(1000);
        manager.releaseLock("resource1", "holder");
        System.out.println("Initial holder released lock - queue processing should start");
        
        fairnessLatch.await(20, TimeUnit.SECONDS);
        fairnessTest.shutdown();
        
        // Test heartbeat and lease expiration
        System.out.println("\n=== Heartbeat and Lease Test ===");
        manager.acquireLock("resource1", "heartbeat_holder", LockMode.EXCLUSIVE, 5000, 5);
        System.out.println("Acquired lock with 5 second lease");
        
        // Send heartbeats for a while
        for (int i = 0; i < 3; i++) {
            Thread.sleep(2000);
            manager.heartbeat("resource1", "heartbeat_holder");
            System.out.println("Sent heartbeat " + (i + 1));
        }
        
        // Stop sending heartbeats and wait for expiration
        System.out.println("Stopped sending heartbeats - lock should expire");
        Thread.sleep(6000);
        
        // Try to acquire the same lock (should succeed if expired)
        boolean acquiredAfterExpiry = manager.acquireLock("resource1", "new_holder", 
                                                         LockMode.EXCLUSIVE, 1000, 5);
        System.out.println("New holder acquired expired lock: " + acquiredAfterExpiry);
        if (acquiredAfterExpiry) {
            manager.releaseLock("resource1", "new_holder");
        }
        
        // Display final statistics
        System.out.println("\n=== Final Statistics ===");
        Map<String, LockStatistics> allStats = manager.getAllLockStatistics();
        for (LockStatistics stats : allStats.values()) {
            System.out.println(stats);
        }
        
        // Shutdown
        manager.shutdown();
        System.out.println("\nDistributed Lock Manager shutdown complete");
    }
}

/*
 * EVALUATION CRITERIA:
 * 
 * 1. Correctness (40 points):
 *    - Proper Enum Singleton implementation
 *    - Correct lock semantics for different types and modes
 *    - Accurate deadlock detection and prevention
 *    - Proper lock upgrade/downgrade validation
 *    - Correct timeout and lease handling
 * 
 * 2. Concurrency (25 points):
 *    - Thread-safe lock operations
 *    - Proper synchronization without race conditions
 *    - Fair lock acquisition with priority support
 *    - Correct handling of concurrent requests
 * 
 * 3. Advanced Features (25 points):
 *    - Deadlock detection using wait-for graph
 *    - Lock upgrade/downgrade functionality
 *    - Heartbeat mechanism and lease management
 *    - Comprehensive statistics and monitoring
 * 
 * 4. Code Quality (10 points):
 *    - Clean, maintainable code structure
 *    - Proper error handling and edge cases
 *    - Good separation of concerns
 *    - Efficient algorithms and data structures
 * 
 * COMMON MISTAKES TO AVOID:
 * - Incorrect lock compatibility matrix
 * - Race conditions in lock state changes
 * - Improper deadlock detection algorithm
 * - Memory leaks in waiting queues
 * - Incorrect upgrade/downgrade validation
 * - Not handling lease expiration properly
 * - Starvation in lock acquisition
 * 
 * BONUS CHALLENGES (Optional):
 * 1. Add distributed consensus for multi-node deployment
 * 2. Implement lock migration between nodes
 * 3. Add performance benchmarking and optimization
 * 4. Implement lock debugging and visualization tools
 * 5. Add support for conditional locks and predicates
 */