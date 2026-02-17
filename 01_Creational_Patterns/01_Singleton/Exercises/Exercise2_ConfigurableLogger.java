/**
 * Exercise 2: Configurable Logger Singleton (Intermediate Level)
 * 
 * PROBLEM STATEMENT:
 * Create a configurable Logger singleton that:
 * 1. Supports multiple log levels (DEBUG, INFO, WARN, ERROR)
 * 2. Can write to both console and file simultaneously
 * 3. Allows runtime configuration changes
 * 4. Provides log filtering based on current log level
 * 5. Includes timestamp and thread information in log messages
 * 6. Is thread-safe for concurrent logging
 * 
 * REQUIREMENTS:
 * - Use Double-Checked Locking Singleton implementation
 * - Support log levels with proper filtering
 * - Write logs to both console and file (configurable)
 * - Include timestamp, thread name, log level, and message
 * - Allow changing log level and output destinations at runtime
 * - Provide statistics (total logs, logs by level)
 * - Handle file I/O errors gracefully
 * 
 * LEARNING OBJECTIVES:
 * - Implement Double-Checked Locking pattern correctly
 * - Handle complex state management in Singleton
 * - Practice thread-safe file operations
 * - Implement configurable behavior
 * - Learn proper resource management
 * 
 * HINTS:
 * - Use volatile keyword for the instance variable
 * - Use ReentrantReadWriteLock for configuration changes
 * - DateTimeFormatter for consistent timestamp formatting
 * - PrintWriter with auto-flush for file writing
 * - AtomicLong arrays for statistics by log level
 * 
 * EXPECTED OUTPUT:
 * - Logs should appear in both console and file (if enabled)
 * - Log level filtering should work correctly
 * - Configuration changes should take effect immediately
 * - Statistics should be accurate under concurrent access
 */

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class ConfigurableLogger {
    
    // Log levels enum
    public enum LogLevel {
        DEBUG(0), INFO(1), WARN(2), ERROR(3);
        
        private final int priority;
        
        LogLevel(int priority) {
            this.priority = priority;
        }
        
        public int getPriority() {
            return priority;
        }
    }
    
    // TODO: Implement the ConfigurableLogger singleton class here
    //
    // Your implementation should include:
    // 1. Double-checked locking singleton pattern with volatile
    // 2. Configuration fields: currentLogLevel, logToConsole, logToFile, logFilePath
    // 3. ReentrantReadWriteLock for thread-safe configuration changes
    // 4. PrintWriter for file operations
    // 5. AtomicLong array for statistics by log level
    // 6. DateTimeFormatter for timestamps
    // 7. Methods: debug(), info(), warn(), error(), setLogLevel(), setLogToConsole(), 
    //    setLogToFile(), setLogFilePath(), getStatistics(), shutdown()
    
    // STARTER CODE (Remove this comment and implement):
    /*
    private static volatile ConfigurableLogger instance;
    
    // Configuration
    private volatile LogLevel currentLogLevel;
    private volatile boolean logToConsole;
    private volatile boolean logToFile;
    private volatile String logFilePath;
    
    // Thread safety
    private final ReentrantReadWriteLock configLock;
    
    // File handling
    private PrintWriter fileWriter;
    
    // Statistics
    private final AtomicLong[] logCounts;
    private final AtomicLong totalLogs;
    
    // Formatting
    private final DateTimeFormatter timestampFormatter;
    
    private ConfigurableLogger() {
        // Initialize all fields with default values
        // currentLogLevel = LogLevel.INFO
        // logToConsole = true
        // logToFile = false
        // logFilePath = "application.log"
        // Initialize locks, statistics, and formatter
    }
    
    public static ConfigurableLogger getInstance() {
        // Implement double-checked locking
        if (instance == null) {
            synchronized (ConfigurableLogger.class) {
                if (instance == null) {
                    instance = new ConfigurableLogger();
                }
            }
        }
        return instance;
    }
    
    // Logging methods
    public void debug(String message) {
        log(LogLevel.DEBUG, message);
    }
    
    public void info(String message) {
        log(LogLevel.INFO, message);
    }
    
    public void warn(String message) {
        log(LogLevel.WARN, message);
    }
    
    public void error(String message) {
        log(LogLevel.ERROR, message);
    }
    
    private void log(LogLevel level, String message) {
        // Check if log level is enabled
        // Format the log message with timestamp, thread, level
        // Write to console and/or file based on configuration
        // Update statistics
        // Use read lock for logging operations
    }
    
    // Configuration methods
    public void setLogLevel(LogLevel level) {
        // Use write lock to change configuration
    }
    
    public void setLogToConsole(boolean enabled) {
        // Use write lock to change configuration
    }
    
    public void setLogToFile(boolean enabled) {
        // Use write lock to change configuration
        // Handle file writer initialization/cleanup
    }
    
    public void setLogFilePath(String filePath) {
        // Use write lock to change configuration
        // Reinitialize file writer if logging to file is enabled
    }
    
    // Statistics
    public String getStatistics() {
        // Return formatted statistics string
    }
    
    // Resource management
    public void shutdown() {
        // Close file writer and cleanup resources
    }
    
    private void initializeFileWriter() {
        // Initialize PrintWriter for file logging
        // Handle IOException gracefully
    }
    
    private void closeFileWriter() {
        // Close current file writer
    }
    
    private String formatLogMessage(LogLevel level, String message) {
        // Format: [timestamp] [thread] [level] message
    }
    */
    
    // Test method - DO NOT MODIFY
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Configurable Logger Exercise ===");
        
        ConfigurableLogger logger = ConfigurableLogger.getInstance();
        
        // Test singleton behavior
        ConfigurableLogger logger2 = ConfigurableLogger.getInstance();
        System.out.println("Same instance? " + (logger == logger2));
        
        // Test basic logging
        System.out.println("\n=== Basic Logging Test ===");
        logger.debug("This is a debug message");
        logger.info("This is an info message");
        logger.warn("This is a warning message");
        logger.error("This is an error message");
        
        // Test log level filtering
        System.out.println("\n=== Log Level Filtering Test ===");
        logger.setLogLevel(LogLevel.WARN);
        System.out.println("Log level set to WARN - only WARN and ERROR should appear:");
        logger.debug("This debug should not appear");
        logger.info("This info should not appear");
        logger.warn("This warning should appear");
        logger.error("This error should appear");
        
        // Test file logging
        System.out.println("\n=== File Logging Test ===");
        logger.setLogToFile(true);
        logger.setLogFilePath("test_exercise.log");
        logger.info("This message should go to both console and file");
        logger.error("This error should also go to both console and file");
        
        // Test configuration changes
        System.out.println("\n=== Configuration Changes Test ===");
        logger.setLogToConsole(false);
        logger.info("This should only go to file (not console)");
        logger.setLogToConsole(true);
        logger.info("This should go to both again");
        
        // Test concurrent logging
        System.out.println("\n=== Concurrent Logging Test ===");
        logger.setLogLevel(LogLevel.DEBUG);
        
        Thread[] threads = new Thread[5];
        for (int i = 0; i < threads.length; i++) {
            final int threadId = i;
            threads[i] = new Thread(() -> {
                ConfigurableLogger threadLogger = ConfigurableLogger.getInstance();
                for (int j = 0; j < 20; j++) {
                    threadLogger.debug("Debug from thread " + threadId + ", iteration " + j);
                    threadLogger.info("Info from thread " + threadId + ", iteration " + j);
                    if (j % 5 == 0) {
                        threadLogger.warn("Warning from thread " + threadId + ", iteration " + j);
                    }
                    if (j % 10 == 0) {
                        threadLogger.error("Error from thread " + threadId + ", iteration " + j);
                    }
                    
                    try {
                        Thread.sleep(10); // Small delay to see interleaving
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }, "LoggerThread-" + i);
            threads[i].start();
        }
        
        // Wait for all threads to complete
        for (Thread thread : threads) {
            thread.join();
        }
        
        // Test runtime configuration changes during logging
        System.out.println("\n=== Runtime Configuration Test ===");
        Thread configChanger = new Thread(() -> {
            try {
                Thread.sleep(500);
                logger.setLogLevel(LogLevel.ERROR);
                System.out.println("Changed log level to ERROR");
                
                Thread.sleep(500);
                logger.setLogToFile(false);
                System.out.println("Disabled file logging");
                
                Thread.sleep(500);
                logger.setLogLevel(LogLevel.DEBUG);
                System.out.println("Changed log level back to DEBUG");
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });
        
        Thread continuousLogger = new Thread(() -> {
            for (int i = 0; i < 50; i++) {
                logger.debug("Continuous debug " + i);
                logger.info("Continuous info " + i);
                logger.warn("Continuous warn " + i);
                logger.error("Continuous error " + i);
                
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        });
        
        configChanger.start();
        continuousLogger.start();
        
        configChanger.join();
        continuousLogger.join();
        
        // Print statistics
        System.out.println("\n=== Final Statistics ===");
        System.out.println(logger.getStatistics());
        
        // Cleanup
        logger.shutdown();
        System.out.println("\nLogger shutdown complete. Check test_exercise.log file for file output.");
    }
}

/*
 * EVALUATION CRITERIA:
 * 
 * 1. Correctness (35 points):
 *    - Proper Double-Checked Locking implementation
 *    - Log level filtering works correctly
 *    - File and console output work as expected
 *    - Configuration changes take effect immediately
 * 
 * 2. Thread Safety (30 points):
 *    - Volatile instance variable
 *    - Proper use of ReentrantReadWriteLock
 *    - No race conditions in concurrent logging
 *    - Statistics are accurate under concurrency
 * 
 * 3. Resource Management (20 points):
 *    - Proper file handling with error recovery
 *    - Resource cleanup in shutdown method
 *    - No resource leaks
 * 
 * 4. Code Quality (15 points):
 *    - Clean, readable code structure
 *    - Proper error handling
 *    - Good separation of concerns
 * 
 * COMMON MISTAKES TO AVOID:
 * - Forgetting volatile keyword on instance variable
 * - Not using proper locking for configuration changes
 * - Resource leaks with file operations
 * - Incorrect log level comparison
 * - Not handling file I/O exceptions
 * - Race conditions in statistics updates
 * 
 * BONUS CHALLENGES (Optional):
 * 1. Add log rotation based on file size
 * 2. Implement custom log formatters
 * 3. Add email notifications for ERROR level logs
 * 4. Implement log compression for old files
 * 5. Add performance metrics (logs per second)
 */