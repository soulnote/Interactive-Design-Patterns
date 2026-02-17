/**
 * Example 1: Database Connection Manager
 * 
 * Real-world scenario: Managing database connections in an enterprise application.
 * Only one connection manager should exist to avoid connection pool conflicts.
 * 
 * This example demonstrates:
 * - Bill Pugh Singleton implementation
 * - Connection pooling simulation
 * - Thread-safe operations
 * - Resource management
 */

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

public class DatabaseConnectionManager {
    
    // Simulated database connection class
    public static class DatabaseConnection {
        private final int connectionId;
        private boolean inUse;
        
        public DatabaseConnection(int id) {
            this.connectionId = id;
            this.inUse = false;
        }
        
        public int getConnectionId() { return connectionId; }
        public boolean isInUse() { return inUse; }
        public void setInUse(boolean inUse) { this.inUse = inUse; }
        
        public void executeQuery(String query) {
            System.out.println("Connection " + connectionId + " executing: " + query);
            // Simulate query execution time
            try {
                Thread.sleep(100);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
    }
    
    // Connection pool
    private final BlockingQueue<DatabaseConnection> connectionPool;
    private final AtomicInteger totalConnections;
    private final int maxConnections;
    
    // Private constructor
    private DatabaseConnectionManager() {
        this.maxConnections = 10;
        this.connectionPool = new LinkedBlockingQueue<>();
        this.totalConnections = new AtomicInteger(0);
        initializeConnectionPool();
    }
    
    // Bill Pugh Singleton implementation
    private static class SingletonHelper {
        private static final DatabaseConnectionManager INSTANCE = new DatabaseConnectionManager();
    }
    
    public static DatabaseConnectionManager getInstance() {
        return SingletonHelper.INSTANCE;
    }
    
    // Initialize connection pool
    private void initializeConnectionPool() {
        for (int i = 1; i <= maxConnections; i++) {
            connectionPool.offer(new DatabaseConnection(i));
            totalConnections.incrementAndGet();
        }
        System.out.println("Database Connection Pool initialized with " + maxConnections + " connections");
    }
    
    // Get connection from pool
    public DatabaseConnection getConnection() throws InterruptedException {
        DatabaseConnection connection = connectionPool.take(); // Blocks if no connection available
        connection.setInUse(true);
        System.out.println("Connection " + connection.getConnectionId() + " acquired. " +
                          "Available connections: " + connectionPool.size());
        return connection;
    }
    
    // Return connection to pool
    public void releaseConnection(DatabaseConnection connection) {
        if (connection != null && connection.isInUse()) {
            connection.setInUse(false);
            connectionPool.offer(connection);
            System.out.println("Connection " + connection.getConnectionId() + " released. " +
                              "Available connections: " + connectionPool.size());
        }
    }
    
    // Get pool statistics
    public void printPoolStats() {
        System.out.println("=== Connection Pool Statistics ===");
        System.out.println("Total connections: " + totalConnections.get());
        System.out.println("Available connections: " + connectionPool.size());
        System.out.println("Connections in use: " + (totalConnections.get() - connectionPool.size()));
    }
    
    // Cleanup resources
    public void shutdown() {
        System.out.println("Shutting down Database Connection Manager...");
        connectionPool.clear();
        totalConnections.set(0);
    }
    
    // Demonstration
    public static void main(String[] args) {
        // Get singleton instance
        DatabaseConnectionManager manager = DatabaseConnectionManager.getInstance();
        
        // Verify singleton behavior
        DatabaseConnectionManager manager2 = DatabaseConnectionManager.getInstance();
        System.out.println("Same instance? " + (manager == manager2));
        
        // Simulate multiple threads using connections
        Runnable task = () -> {
            try {
                String threadName = Thread.currentThread().getName();
                DatabaseConnection conn = manager.getConnection();
                
                // Simulate database operations
                conn.executeQuery("SELECT * FROM users WHERE thread = '" + threadName + "'");
                conn.executeQuery("UPDATE users SET last_access = NOW() WHERE thread = '" + threadName + "'");
                
                // Simulate processing time
                Thread.sleep(200);
                
                manager.releaseConnection(conn);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                System.err.println("Thread interrupted: " + e.getMessage());
            }
        };
        
        // Create multiple threads
        Thread[] threads = new Thread[15]; // More threads than connections to test pooling
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(task, "Thread-" + (i + 1));
            threads[i].start();
        }
        
        // Wait for all threads to complete
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        // Print final statistics
        manager.printPoolStats();
        manager.shutdown();
    }
}

/*
 * Key Learning Points:
 * 
 * 1. Bill Pugh Singleton Implementation:
 *    - Thread-safe without synchronization overhead
 *    - Lazy initialization
 *    - JVM handles thread safety during class loading
 * 
 * 2. Real-world Application:
 *    - Connection pooling prevents resource exhaustion
 *    - Single manager ensures consistent pool state
 *    - Thread-safe operations using BlockingQueue
 * 
 * 3. Resource Management:
 *    - Proper acquisition and release of connections
 *    - Statistics tracking for monitoring
 *    - Graceful shutdown handling
 * 
 * 4. Concurrency Handling:
 *    - BlockingQueue handles thread synchronization
 *    - AtomicInteger for thread-safe counting
 *    - Demonstrates behavior under high concurrency
 * 
 * 5. Enterprise Considerations:
 *    - Pool size configuration
 *    - Connection timeout handling
 *    - Monitoring and statistics
 *    - Resource cleanup
 */