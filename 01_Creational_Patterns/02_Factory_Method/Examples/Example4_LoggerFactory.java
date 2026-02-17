/**
 * Example 4: Logger Factory with Configuration
 * Registry-based Factory Method for different logging strategies
 */

import java.util.*;
import java.util.function.Supplier;

interface Logger {
    void log(String level, String message);
    void close();
}

class ConsoleLogger implements Logger {
    public void log(String level, String message) {
        System.out.printf("[%s] %s: %s%n", new Date(), level, message);
    }
    public void close() { System.out.println("Console logger closed"); }
}

class FileLogger implements Logger {
    private String filename;
    
    public FileLogger(String filename) { this.filename = filename; }
    
    public void log(String level, String message) {
        System.out.printf("Writing to %s: [%s] %s: %s%n", filename, new Date(), level, message);
    }
    public void close() { System.out.println("File logger closed: " + filename); }
}

class DatabaseLogger implements Logger {
    private String connectionString;
    
    public DatabaseLogger(String connectionString) { this.connectionString = connectionString; }
    
    public void log(String level, String message) {
        System.out.printf("Logging to DB %s: [%s] %s%n", connectionString, level, message);
    }
    public void close() { System.out.println("Database logger closed"); }
}

class LoggerFactory {
    private static final Map<String, Supplier<Logger>> loggerRegistry = new HashMap<>();
    
    static {
        loggerRegistry.put("console", ConsoleLogger::new);
        loggerRegistry.put("file", () -> new FileLogger("app.log"));
        loggerRegistry.put("database", () -> new DatabaseLogger("jdbc:mysql://localhost/logs"));
    }
    
    public static void registerLogger(String type, Supplier<Logger> supplier) {
        loggerRegistry.put(type.toLowerCase(), supplier);
    }
    
    public static Logger createLogger(String type) {
        Supplier<Logger> supplier = loggerRegistry.get(type.toLowerCase());
        if (supplier == null) {
            throw new IllegalArgumentException("Unknown logger type: " + type);
        }
        return supplier.get();
    }
    
    public static Logger createFileLogger(String filename) {
        return new FileLogger(filename);
    }
    
    public static Logger createDatabaseLogger(String connectionString) {
        return new DatabaseLogger(connectionString);
    }
    
    public static Set<String> getAvailableTypes() {
        return loggerRegistry.keySet();
    }
}

public class LoggerFactoryExample {
    public static void main(String[] args) {
        System.out.println("Available logger types: " + LoggerFactory.getAvailableTypes());
        
        // Create different loggers
        Logger consoleLogger = LoggerFactory.createLogger("console");
        Logger fileLogger = LoggerFactory.createLogger("file");
        Logger dbLogger = LoggerFactory.createLogger("database");
        
        // Custom loggers
        Logger customFileLogger = LoggerFactory.createFileLogger("custom.log");
        Logger customDbLogger = LoggerFactory.createDatabaseLogger("jdbc:postgresql://localhost/logs");
        
        // Test logging
        Logger[] loggers = {consoleLogger, fileLogger, dbLogger, customFileLogger, customDbLogger};
        
        for (int i = 0; i < loggers.length; i++) {
            loggers[i].log("INFO", "Test message " + (i + 1));
            loggers[i].log("ERROR", "Error message " + (i + 1));
            loggers[i].close();
            System.out.println();
        }
        
        // Register custom logger
        LoggerFactory.registerLogger("network", () -> new Logger() {
            public void log(String level, String message) {
                System.out.println("Sending to network: [" + level + "] " + message);
            }
            public void close() { System.out.println("Network logger closed"); }
        });
        
        Logger networkLogger = LoggerFactory.createLogger("network");
        networkLogger.log("DEBUG", "Network test message");
        networkLogger.close();
    }
}