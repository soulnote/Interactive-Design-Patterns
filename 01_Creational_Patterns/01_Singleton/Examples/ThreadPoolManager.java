/**
 * Example 5: Thread Pool Manager
 * 
 * Real-world scenario: Managing thread pools in a high-throughput application server.
 * Single thread pool manager ensures optimal resource utilization, prevents thread
 * proliferation, and provides centralized monitoring and control.
 * 
 * This example demonstrates:
 * - Enum Singleton for ultimate thread safety
 * - Multiple specialized thread pools
 * - Dynamic thread pool sizing
 * - Task prioritization and scheduling
 * - Comprehensive monitoring and metrics
 * - Graceful shutdown handling
 */

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;
import java.util.*;

public enum ThreadPoolManager {
    INSTANCE;
    
    // Thread pool types for different workloads
    public enum PoolType {
        CPU_INTENSIVE("CPU-Intensive", Runtime.getRuntime().availableProcessors()),
        IO_INTENSIVE("IO-Intensive", Runtime.getRuntime().availableProcessors() * 2),
        BACKGROUND("Background", 2),
        SCHEDULED("Scheduled", 1),
        PRIORITY("Priority", Runtime.getRuntime().availableProcessors());
        
        private final String name;
        private final int defaultSize;
        
        PoolType(String name, int defaultSize) {
            this.name = name;
            this.defaultSize = defaultSize;
        }
        
        public String getName() { return name; }
        public int getDefaultSize() { return defaultSize; }
    }
    
    // Task priority levels
    public enum Priority {
        LOW(1), NORMAL(5), HIGH(8), CRITICAL(10);
        
        private final int value;
        Priority(int value) { this.value = value; }
        public int getValue() { return value; }
    }
    
    // Prioritized task wrapper
    public static class PriorityTask implements Runnable, Comparable<PriorityTask> {
        private final Runnable task;
        private final Priority priority;
        private final long submissionTime;
        private final String taskId;
        
        public PriorityTask(Runnable task, Priority priority, String taskId) {
            this.task = task;
            this.priority = priority;
            this.submissionTime = System.currentTimeMillis();
            this.taskId = taskId != null ? taskId : "Task-" + System.nanoTime();
        }
        
        @Override
        public void run() {
            long startTime = System.currentTimeMillis();
            try {
                task.run();
            } finally {
                long executionTime = System.currentTimeMillis() - startTime;
                long waitTime = startTime - submissionTime;
                System.out.printf("Task %s [%s] completed: wait=%dms, execution=%dms%n",
                    taskId, priority, waitTime, executionTime);
            }
        }
        
        @Override
        public int compareTo(PriorityTask other) {
            // Higher priority first, then FIFO for same priority
            int priorityCompare = Integer.compare(other.priority.getValue(), this.priority.getValue());
            return priorityCompare != 0 ? priorityCompare : 
                   Long.compare(this.submissionTime, other.submissionTime);
        }
        
        public Priority getPriority() { return priority; }
        public String getTaskId() { return taskId; }
    }
    
    // Thread pool statistics
    public static class PoolStats {
        private final String poolName;
        private final int corePoolSize;
        private final int maximumPoolSize;
        private final int activeCount;
        private final long completedTaskCount;
        private final long taskCount;
        private final int queueSize;
        private final boolean isShutdown;
        private final boolean isTerminated;
        
        public PoolStats(String poolName, ThreadPoolExecutor executor) {
            this.poolName = poolName;
            this.corePoolSize = executor.getCorePoolSize();
            this.maximumPoolSize = executor.getMaximumPoolSize();
            this.activeCount = executor.getActiveCount();
            this.completedTaskCount = executor.getCompletedTaskCount();
            this.taskCount = executor.getTaskCount();
            this.queueSize = executor.getQueue().size();
            this.isShutdown = executor.isShutdown();
            this.isTerminated = executor.isTerminated();
        }
        
        @Override
        public String toString() {
            return String.format(
                "%s: core=%d, max=%d, active=%d, completed=%d, queued=%d, shutdown=%s",
                poolName, corePoolSize, maximumPoolSize, activeCount, 
                completedTaskCount, queueSize, isShutdown
            );
        }
        
        // Getters
        public String getPoolName() { return poolName; }
        public int getCorePoolSize() { return corePoolSize; }
        public int getMaximumPoolSize() { return maximumPoolSize; }
        public int getActiveCount() { return activeCount; }
        public long getCompletedTaskCount() { return completedTaskCount; }
        public long getTaskCount() { return taskCount; }
        public int getQueueSize() { return queueSize; }
        public boolean isShutdown() { return isShutdown; }
        public boolean isTerminated() { return isTerminated; }
    }
    
    // Thread pools storage
    private final Map<PoolType, ThreadPoolExecutor> threadPools;
    private final ScheduledExecutorService scheduledExecutor;
    private final ThreadPoolExecutor priorityExecutor;
    
    // Monitoring and statistics
    private final AtomicLong totalTasksSubmitted;
    private final AtomicLong totalTasksCompleted;
    private final Map<PoolType, AtomicLong> taskCountByPool;
    
    // Configuration and control
    private final ReentrantLock configLock;
    private volatile boolean isShuttingDown;
    
    // Constructor (called only once due to enum nature)
    ThreadPoolManager() {
        this.threadPools = new ConcurrentHashMap<>();
        this.taskCountByPool = new ConcurrentHashMap<>();
        this.totalTasksSubmitted = new AtomicLong(0);
        this.totalTasksCompleted = new AtomicLong(0);
        this.configLock = new ReentrantLock();
        this.isShuttingDown = false;
        
        // Initialize thread pools
        initializeThreadPools();
        
        // Initialize scheduled executor
        this.scheduledExecutor = Executors.newScheduledThreadPool(2, 
            createThreadFactory("Scheduled"));
        
        // Initialize priority executor with custom queue
        this.priorityExecutor = new ThreadPoolExecutor(
            PoolType.PRIORITY.getDefaultSize(),
            PoolType.PRIORITY.getDefaultSize() * 2,
            60L, TimeUnit.SECONDS,
            new PriorityBlockingQueue<>(),
            createThreadFactory("Priority")
        );
        
        // Start monitoring
        startMonitoring();
        
        System.out.println("ThreadPoolManager initialized with " + threadPools.size() + " pools");
    }
    
    // Initialize standard thread pools
    private void initializeThreadPools() {
        for (PoolType poolType : PoolType.values()) {
            if (poolType == PoolType.SCHEDULED || poolType == PoolType.PRIORITY) {
                continue; // These are handled separately
            }
            
            ThreadPoolExecutor executor = createThreadPool(poolType);
            threadPools.put(poolType, executor);
            taskCountByPool.put(poolType, new AtomicLong(0));
        }
    }
    
    // Create thread pool for specific type
    private ThreadPoolExecutor createThreadPool(PoolType poolType) {
        int coreSize = poolType.getDefaultSize();
        int maxSize = poolType == PoolType.IO_INTENSIVE ? coreSize * 2 : coreSize;
        
        BlockingQueue<Runnable> queue = poolType == PoolType.BACKGROUND ?
            new LinkedBlockingQueue<>() : // Unbounded for background tasks
            new ArrayBlockingQueue<>(1000); // Bounded for others
        
        ThreadFactory threadFactory = createThreadFactory(poolType.getName());
        
        ThreadPoolExecutor executor = new ThreadPoolExecutor(
            coreSize, maxSize, 60L, TimeUnit.SECONDS, queue, threadFactory,
            new ThreadPoolExecutor.CallerRunsPolicy() // Backpressure handling
        );
        
        // Allow core threads to timeout for background pool
        if (poolType == PoolType.BACKGROUND) {
            executor.allowCoreThreadTimeOut(true);
        }
        
        return executor;
    }
    
    // Create custom thread factory
    private ThreadFactory createThreadFactory(String poolName) {
        return new ThreadFactory() {
            private final AtomicLong threadNumber = new AtomicLong(1);
            
            @Override
            public Thread newThread(Runnable r) {
                Thread t = new Thread(r, poolName + "-" + threadNumber.getAndIncrement());
                t.setDaemon(false);
                t.setPriority(Thread.NORM_PRIORITY);
                
                // Add completion tracking
                return new Thread(() -> {
                    try {
                        r.run();
                    } finally {
                        totalTasksCompleted.incrementAndGet();
                    }
                }, t.getName());
            }
        };
    }
    
    // Task submission methods
    public Future<?> submit(PoolType poolType, Runnable task) {
        validateNotShutdown();
        ThreadPoolExecutor executor = getExecutor(poolType);
        
        totalTasksSubmitted.incrementAndGet();
        taskCountByPool.get(poolType).incrementAndGet();
        
        return executor.submit(task);
    }
    
    public <T> Future<T> submit(PoolType poolType, Callable<T> task) {
        validateNotShutdown();
        ThreadPoolExecutor executor = getExecutor(poolType);
        
        totalTasksSubmitted.incrementAndGet();
        taskCountByPool.get(poolType).incrementAndGet();
        
        return executor.submit(task);
    }
    
    // Priority task submission
    public Future<?> submitPriority(Runnable task, Priority priority) {
        return submitPriority(task, priority, null);
    }
    
    public Future<?> submitPriority(Runnable task, Priority priority, String taskId) {
        validateNotShutdown();
        
        PriorityTask priorityTask = new PriorityTask(task, priority, taskId);
        totalTasksSubmitted.incrementAndGet();
        
        return priorityExecutor.submit(priorityTask);
    }
    
    // Scheduled task submission
    public ScheduledFuture<?> schedule(Runnable task, long delay, TimeUnit unit) {
        validateNotShutdown();
        totalTasksSubmitted.incrementAndGet();
        return scheduledExecutor.schedule(task, delay, unit);
    }
    
    public ScheduledFuture<?> scheduleAtFixedRate(Runnable task, long initialDelay, 
                                                  long period, TimeUnit unit) {
        validateNotShutdown();
        totalTasksSubmitted.incrementAndGet();
        return scheduledExecutor.scheduleAtFixedRate(task, initialDelay, period, unit);
    }
    
    public ScheduledFuture<?> scheduleWithFixedDelay(Runnable task, long initialDelay, 
                                                     long delay, TimeUnit unit) {
        validateNotShutdown();
        totalTasksSubmitted.incrementAndGet();
        return scheduledExecutor.scheduleWithFixedDelay(task, initialDelay, delay, unit);
    }
    
    // Dynamic pool sizing
    public void adjustPoolSize(PoolType poolType, int newCoreSize, int newMaxSize) {
        configLock.lock();
        try {
            ThreadPoolExecutor executor = getExecutor(poolType);
            executor.setCorePoolSize(newCoreSize);
            executor.setMaximumPoolSize(newMaxSize);
            
            System.out.printf("Adjusted %s pool: core=%d, max=%d%n", 
                poolType.getName(), newCoreSize, newMaxSize);
        } finally {
            configLock.unlock();
        }
    }
    
    // Get executor for pool type
    private ThreadPoolExecutor getExecutor(PoolType poolType) {
        if (poolType == PoolType.PRIORITY) {
            return priorityExecutor;
        }
        
        ThreadPoolExecutor executor = threadPools.get(poolType);
        if (executor == null) {
            throw new IllegalArgumentException("Unknown pool type: " + poolType);
        }
        return executor;
    }
    
    // Validation
    private void validateNotShutdown() {
        if (isShuttingDown) {
            throw new RejectedExecutionException("ThreadPoolManager is shutting down");
        }
    }
    
    // Monitoring and statistics
    private void startMonitoring() {
        scheduledExecutor.scheduleWithFixedDelay(() -> {
            if (!isShuttingDown) {
                logPoolStatistics();
            }
        }, 30, 30, TimeUnit.SECONDS);
    }
    
    private void logPoolStatistics() {
        System.out.println("\n=== Thread Pool Statistics ===");
        System.out.printf("Total tasks: submitted=%d, completed=%d%n",
            totalTasksSubmitted.get(), totalTasksCompleted.get());
        
        for (PoolType poolType : PoolType.values()) {
            if (poolType == PoolType.SCHEDULED) continue;
            
            ThreadPoolExecutor executor = poolType == PoolType.PRIORITY ? 
                priorityExecutor : threadPools.get(poolType);
            
            if (executor != null) {
                PoolStats stats = new PoolStats(poolType.getName(), executor);
                System.out.println(stats);
            }
        }
        
        // Scheduled executor stats
        if (scheduledExecutor instanceof ScheduledThreadPoolExecutor) {
            ScheduledThreadPoolExecutor stpe = (ScheduledThreadPoolExecutor) scheduledExecutor;
            System.out.printf("Scheduled: active=%d, completed=%d, queued=%d%n",
                stpe.getActiveCount(), stpe.getCompletedTaskCount(), stpe.getQueue().size());
        }
    }
    
    // Get current statistics
    public Map<PoolType, PoolStats> getAllStats() {
        Map<PoolType, PoolStats> stats = new HashMap<>();
        
        for (PoolType poolType : PoolType.values()) {
            if (poolType == PoolType.SCHEDULED) continue;
            
            ThreadPoolExecutor executor = poolType == PoolType.PRIORITY ? 
                priorityExecutor : threadPools.get(poolType);
            
            if (executor != null) {
                stats.put(poolType, new PoolStats(poolType.getName(), executor));
            }
        }
        
        return stats;
    }
    
    public void printDetailedStats() {
        System.out.println("\n=== Detailed Thread Pool Statistics ===");
        System.out.printf("Overall: submitted=%d, completed=%d, success_rate=%.2f%%%n",
            totalTasksSubmitted.get(), totalTasksCompleted.get(),
            totalTasksSubmitted.get() > 0 ? 
                (double) totalTasksCompleted.get() / totalTasksSubmitted.get() * 100 : 0);
        
        System.out.println("\nTasks by pool type:");
        for (Map.Entry<PoolType, AtomicLong> entry : taskCountByPool.entrySet()) {
            System.out.printf("  %s: %d tasks%n", 
                entry.getKey().getName(), entry.getValue().get());
        }
        
        System.out.println("\nPool details:");
        getAllStats().forEach((poolType, stats) -> System.out.println("  " + stats));
    }
    
    // Health check
    public boolean isHealthy() {
        for (ThreadPoolExecutor executor : threadPools.values()) {
            if (executor.isShutdown() || executor.isTerminated()) {
                return false;
            }
        }
        return !scheduledExecutor.isShutdown() && !priorityExecutor.isShutdown();
    }
    
    // Graceful shutdown
    public void shutdown() {
        configLock.lock();
        try {
            if (isShuttingDown) return;
            
            isShuttingDown = true;
            System.out.println("Initiating ThreadPoolManager shutdown...");
            
            // Shutdown all pools
            threadPools.values().forEach(ExecutorService::shutdown);
            scheduledExecutor.shutdown();
            priorityExecutor.shutdown();
            
            // Wait for termination
            boolean allTerminated = true;
            for (ThreadPoolExecutor executor : threadPools.values()) {
                try {
                    if (!executor.awaitTermination(10, TimeUnit.SECONDS)) {
                        executor.shutdownNow();
                        allTerminated = false;
                    }
                } catch (InterruptedException e) {
                    executor.shutdownNow();
                    Thread.currentThread().interrupt();
                    allTerminated = false;
                }
            }
            
            // Shutdown scheduled and priority executors
            try {
                if (!scheduledExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                    scheduledExecutor.shutdownNow();
                }
                if (!priorityExecutor.awaitTermination(5, TimeUnit.SECONDS)) {
                    priorityExecutor.shutdownNow();
                }
            } catch (InterruptedException e) {
                scheduledExecutor.shutdownNow();
                priorityExecutor.shutdownNow();
                Thread.currentThread().interrupt();
            }
            
            System.out.println("ThreadPoolManager shutdown " + 
                (allTerminated ? "completed successfully" : "completed with force termination"));
            
        } finally {
            configLock.unlock();
        }
    }
    
    // Demonstration
    public static void main(String[] args) throws InterruptedException {
        ThreadPoolManager manager = ThreadPoolManager.INSTANCE;
        
        // Verify singleton behavior (enum singletons are always the same)
        ThreadPoolManager manager2 = ThreadPoolManager.INSTANCE;
        System.out.println("Same instance? " + (manager == manager2));
        
        // Demonstrate different pool types
        System.out.println("\n=== Submitting tasks to different pools ===");
        
        // CPU intensive tasks
        for (int i = 0; i < 5; i++) {
            final int taskId = i;
            manager.submit(PoolType.CPU_INTENSIVE, () -> {
                System.out.println("CPU task " + taskId + " starting on " + 
                    Thread.currentThread().getName());
                
                // Simulate CPU intensive work
                long sum = 0;
                for (int j = 0; j < 1000000; j++) {
                    sum += j;
                }
                
                System.out.println("CPU task " + taskId + " completed, sum=" + sum);
            });
        }
        
        // IO intensive tasks
        for (int i = 0; i < 8; i++) {
            final int taskId = i;
            manager.submit(PoolType.IO_INTENSIVE, () -> {
                System.out.println("IO task " + taskId + " starting on " + 
                    Thread.currentThread().getName());
                
                try {
                    // Simulate IO wait
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                
                System.out.println("IO task " + taskId + " completed");
            });
        }
        
        // Background tasks
        for (int i = 0; i < 3; i++) {
            final int taskId = i;
            manager.submit(PoolType.BACKGROUND, () -> {
                System.out.println("Background task " + taskId + " running on " + 
                    Thread.currentThread().getName());
                
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        
        // Priority tasks
        System.out.println("\n=== Priority Tasks Demo ===");
        manager.submitPriority(() -> System.out.println("LOW priority task"), 
            Priority.LOW, "low-task-1");
        manager.submitPriority(() -> System.out.println("CRITICAL priority task"), 
            Priority.CRITICAL, "critical-task-1");
        manager.submitPriority(() -> System.out.println("NORMAL priority task"), 
            Priority.NORMAL, "normal-task-1");
        manager.submitPriority(() -> System.out.println("HIGH priority task"), 
            Priority.HIGH, "high-task-1");
        
        // Scheduled tasks
        System.out.println("\n=== Scheduled Tasks Demo ===");
        manager.schedule(() -> System.out.println("Delayed task executed"), 2, TimeUnit.SECONDS);
        
        ScheduledFuture<?> periodicTask = manager.scheduleAtFixedRate(
            () -> System.out.println("Periodic task: " + new Date()), 
            1, 3, TimeUnit.SECONDS);
        
        // Let tasks run for a while
        Thread.sleep(5000);
        
        // Cancel periodic task
        periodicTask.cancel(false);
        
        // Dynamic pool adjustment demo
        System.out.println("\n=== Dynamic Pool Adjustment Demo ===");
        manager.adjustPoolSize(PoolType.CPU_INTENSIVE, 8, 16);
        
        // Submit more tasks to see the effect
        for (int i = 0; i < 10; i++) {
            final int taskId = i;
            manager.submit(PoolType.CPU_INTENSIVE, () -> {
                System.out.println("Additional CPU task " + taskId + " on " + 
                    Thread.currentThread().getName());
                try {
                    Thread.sleep(200);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
        }
        
        // Wait for tasks to complete
        Thread.sleep(3000);
        
        // Print final statistics
        manager.printDetailedStats();
        
        // Health check
        System.out.println("\nSystem healthy: " + manager.isHealthy());
        
        // Shutdown
        manager.shutdown();
    }
}

/*
 * Key Learning Points:
 * 
 * 1. Enum Singleton Advantages:
 *    - Ultimate thread safety (JVM guarantees)
 *    - Serialization safe
 *    - Reflection proof
 *    - Simple and clean implementation
 * 
 * 2. Thread Pool Management:
 *    - Different pools for different workload types
 *    - Dynamic sizing based on system load
 *    - Priority-based task execution
 *    - Scheduled task support
 * 
 * 3. Enterprise Features:
 *    - Comprehensive monitoring and statistics
 *    - Graceful shutdown with timeout
 *    - Health checking capabilities
 *    - Backpressure handling with CallerRunsPolicy
 * 
 * 4. Performance Optimizations:
 *    - Appropriate queue types for different workloads
 *    - Core thread timeout for background tasks
 *    - Priority queue for task prioritization
 *    - Lock-free statistics with AtomicLong
 * 
 * 5. Resource Management:
 *    - Bounded queues to prevent memory issues
 *    - Thread factory customization
 *    - Proper cleanup and resource release
 *    - Configuration locking for thread safety
 * 
 * 6. Real-world Applications:
 *    - Web server request processing
 *    - Batch job processing
 *    - Background task execution
 *    - Scheduled maintenance tasks
 * 
 * 7. Monitoring and Observability:
 *    - Detailed statistics collection
 *    - Pool health monitoring
 *    - Task completion tracking
 *    - Performance metrics
 * 
 * 8. Singleton Benefits in Thread Management:
 *    - Centralized thread pool control
 *    - Consistent resource allocation
 *    - Global monitoring and statistics
 *    - Simplified configuration management
 */