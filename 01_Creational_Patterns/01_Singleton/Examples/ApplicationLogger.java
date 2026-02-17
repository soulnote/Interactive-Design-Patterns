/**
 * Example 2: Application Logger
 * 
 * Real-world scenario: Centralized logging system for an enterprise application.
 * Single logger instance ensures consistent log formatting, file handling, and configuration.
 * 
 * This example demonstrates:
 * - Thread-safe Singleton with double-checked locking
 * - Multiple log levels and formatting
 * - File rotation and management
 * - Configuration management
 * - Performance optimization
 */

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.locks.ReentrantReadWriteLock;
import java.util.concurrent.atomic.AtomicLong;

public class ApplicationLogger {
    
    // Log levels enum
    public enum LogLevel {
        DEBUG(0, "DEBUG"),
        INFO(1, "INFO"),
        WARN(2, "WARN"),
        ERROR(3, "ERROR"),
        FATAL(4, "FATAL");
        
        private final int priority;
        private final String name;
        
        LogLevel(int priority, String name) {
            this.priority = priority;
            this.name = name;
        }
        
        public int getPriority() { return priority; }
        public String getName() { return name; }
    }
    
    // Singleton instance with volatile for thread safety
    private static volatile ApplicationLogger instance;
    
    // Configuration
    private LogLevel currentLogLevel;
    private String logFilePath;
    private long maxFileSize;
    private int maxBackupFiles;
    private DateTimeFormatter timestampFormat;
    
    // File handling
    private PrintWriter logWriter;
    private File currentLogFile;
    private final AtomicLong currentFileSize;
    
    // Thread safety
    private final ReentrantReadWriteLock lock;
    
    // Statistics
    private final AtomicLong totalLogsWritten;
    private final AtomicLong[] logCountByLevel;
    
    // Private constructor
    private ApplicationLogger() {
        this.currentLogLevel = LogLevel.INFO;
        this.logFilePath = "application.log";
        this.maxFileSize = 10 * 1024 * 1024; // 10MB
        this.maxBackupFiles = 5;
        this.timestampFormat = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
        this.currentFileSize = new AtomicLong(0);
        this.lock = new ReentrantReadWriteLock();
        this.totalLogsWritten = new AtomicLong(0);
        this.logCountByLevel = new AtomicLong[LogLevel.values().length];
        
        // Initialize counters
        for (int i = 0; i < logCountByLevel.length; i++) {
            logCountByLevel[i] = new AtomicLong(0);
        }
        
        initializeLogFile();
    }
    
    // Double-checked locking singleton implementation
    public static ApplicationLogger getInstance() {
        if (instance == null) {
            synchronized (ApplicationLogger.class) {
                if (instance == null) {
                    instance = new ApplicationLogger();
                }
            }
        }
        return instance;
    }
    
    // Initialize log file
    private void initializeLogFile() {
        try {
            currentLogFile = new File(logFilePath);
            logWriter = new PrintWriter(new FileWriter(currentLogFile, true));
            
            if (currentLogFile.exists()) {
                currentFileSize.set(currentLogFile.length());
            }
            
            // Log initialization
            writeLogEntry(LogLevel.INFO, "ApplicationLogger", "Logger initialized successfully");
        } catch (IOException e) {
            System.err.println("Failed to initialize log file: " + e.getMessage());
        }
    }
    
    // Configuration methods
    public void setLogLevel(LogLevel level) {
        lock.writeLock().lock();
        try {
            this.currentLogLevel = level;
            writeLogEntry(LogLevel.INFO, "ApplicationLogger", "Log level changed to: " + level.getName());
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    public void setLogFilePath(String filePath) {
        lock.writeLock().lock();
        try {
            closeCurrentLogFile();
            this.logFilePath = filePath;
            initializeLogFile();
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    public void setMaxFileSize(long maxSize) {
        this.maxFileSize = maxSize;
    }
    
    // Main logging methods
    public void debug(String className, String message) {
        log(LogLevel.DEBUG, className, message);
    }
    
    public void info(String className, String message) {
        log(LogLevel.INFO, className, message);
    }
    
    public void warn(String className, String message) {
        log(LogLevel.WARN, className, message);
    }
    
    public void error(String className, String message) {
        log(LogLevel.ERROR, className, message);
    }
    
    public void error(String className, String message, Throwable throwable) {
        log(LogLevel.ERROR, className, message + " - Exception: " + throwable.getMessage());
        
        // Log stack trace
        StringWriter sw = new StringWriter();
        PrintWriter pw = new PrintWriter(sw);
        throwable.printStackTrace(pw);
        log(LogLevel.ERROR, className, "Stack trace:\n" + sw.toString());
    }
    
    public void fatal(String className, String message) {
        log(LogLevel.FATAL, className, message);
    }
    
    // Core logging method
    private void log(LogLevel level, String className, String message) {
        if (level.getPriority() < currentLogLevel.getPriority()) {
            return; // Skip logging if level is below current threshold
        }
        
        lock.readLock().lock();
        try {
            writeLogEntry(level, className, message);
        } finally {
            lock.readLock().unlock();
        }
    }
    
    // Write log entry to file
    private void writeLogEntry(LogLevel level, String className, String message) {
        if (logWriter == null) return;
        
        String timestamp = LocalDateTime.now().format(timestampFormat);
        String threadName = Thread.currentThread().getName();
        String logEntry = String.format("[%s] [%s] [%s] [%s] - %s",
                timestamp, level.getName(), threadName, className, message);
        
        logWriter.println(logEntry);
        logWriter.flush();
        
        // Update statistics
        totalLogsWritten.incrementAndGet();
        logCountByLevel[level.ordinal()].incrementAndGet();
        
        // Update file size and check for rotation
        long entrySize = logEntry.getBytes().length + System.lineSeparator().getBytes().length;
        long newSize = currentFileSize.addAndGet(entrySize);
        
        if (newSize > maxFileSize) {
            rotateLogFile();
        }
    }
    
    // Log file rotation
    private void rotateLogFile() {
        lock.writeLock().lock();
        try {
            closeCurrentLogFile();
            
            // Rotate existing backup files
            for (int i = maxBackupFiles - 1; i > 0; i--) {
                File oldFile = new File(logFilePath + "." + i);
                File newFile = new File(logFilePath + "." + (i + 1));
                if (oldFile.exists()) {
                    if (newFile.exists()) {
                        newFile.delete();
                    }
                    oldFile.renameTo(newFile);
                }
            }
            
            // Move current log to backup
            File backupFile = new File(logFilePath + ".1");
            if (backupFile.exists()) {
                backupFile.delete();
            }
            currentLogFile.renameTo(backupFile);
            
            // Create new log file
            currentFileSize.set(0);
            initializeLogFile();
            
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    // Statistics and monitoring
    public void printStatistics() {
        lock.readLock().lock();
        try {
            System.out.println("=== Logger Statistics ===");
            System.out.println("Total logs written: " + totalLogsWritten.get());
            System.out.println("Current log level: " + currentLogLevel.getName());
            System.out.println("Current file size: " + currentFileSize.get() + " bytes");
            System.out.println("Log file path: " + logFilePath);
            
            System.out.println("\nLogs by level:");
            for (LogLevel level : LogLevel.values()) {
                System.out.println("  " + level.getName() + ": " + 
                                 logCountByLevel[level.ordinal()].get());
            }
        } finally {
            lock.readLock().unlock();
        }
    }
    
    // Cleanup
    private void closeCurrentLogFile() {
        if (logWriter != null) {
            logWriter.close();
            logWriter = null;
        }
    }
    
    public void shutdown() {
        lock.writeLock().lock();
        try {
            writeLogEntry(LogLevel.INFO, "ApplicationLogger", "Logger shutting down");
            closeCurrentLogFile();
        } finally {
            lock.writeLock().unlock();
        }
    }
    
    // Demonstration
    public static void main(String[] args) {
        ApplicationLogger logger = ApplicationLogger.getInstance();
        
        // Verify singleton behavior
        ApplicationLogger logger2 = ApplicationLogger.getInstance();
        System.out.println("Same instance? " + (logger == logger2));
        
        // Configure logger
        logger.setLogLevel(LogLevel.DEBUG);
        logger.setMaxFileSize(1024); // Small size for demonstration
        
        // Simulate application logging from multiple threads
        Runnable loggingTask = () -> {
            String threadName = Thread.currentThread().getName();
            ApplicationLogger threadLogger = ApplicationLogger.getInstance();
            
            for (int i = 0; i < 10; i++) {
                threadLogger.debug(threadName, "Debug message " + i);
                threadLogger.info(threadName, "Processing request " + i);
                
                if (i % 3 == 0) {
                    threadLogger.warn(threadName, "Warning: High memory usage detected");
                }
                
                if (i % 7 == 0) {
                    try {
                        throw new RuntimeException("Simulated error for demonstration");
                    } catch (Exception e) {
                        threadLogger.error(threadName, "Error processing request " + i, e);
                    }
                }
                
                try {
                    Thread.sleep(50); // Simulate processing time
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        };
        
        // Create multiple threads
        Thread[] threads = new Thread[5];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(loggingTask, "Worker-" + (i + 1));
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
        
        // Print statistics and shutdown
        logger.printStatistics();
        logger.shutdown();
        
        System.out.println("\nCheck the generated log files in your current directory!");
    }
}

/*
 * Key Learning Points:
 * 
 * 1. Double-Checked Locking:
 *    - Volatile keyword prevents instruction reordering
 *    - Reduces synchronization overhead after initialization
 *    - Thread-safe lazy initialization
 * 
 * 2. Thread Safety with ReentrantReadWriteLock:
 *    - Multiple threads can read simultaneously
 *    - Exclusive write access for configuration changes
 *    - Better performance than synchronized methods
 * 
 * 3. Real-world Features:
 *    - Log levels and filtering
 *    - File rotation based on size
 *    - Statistics tracking
 *    - Exception handling and stack traces
 * 
 * 4. Performance Optimizations:
 *    - AtomicLong for counters (lock-free)
 *    - Buffered writing with flush
 *    - Level-based filtering to avoid unnecessary work
 * 
 * 5. Enterprise Considerations:
 *    - Configuration management
 *    - Resource cleanup
 *    - Monitoring and statistics
 *    - Graceful shutdown
 * 
 * 6. Singleton Benefits Demonstrated:
 *    - Consistent configuration across application
 *    - Centralized file management
 *    - Global access point for logging
 *    - Resource sharing (single file handle)
 */