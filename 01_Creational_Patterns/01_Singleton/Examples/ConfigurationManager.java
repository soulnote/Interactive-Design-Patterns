/**
 * Example 3: Configuration Manager
 * 
 * Real-world scenario: Managing application configuration in a microservice.
 * Single configuration manager ensures consistent settings across all components
 * and provides hot-reload capability for configuration changes.
 * 
 * This example demonstrates:
 * - Enum Singleton implementation (thread-safe and serialization-safe)
 * - Configuration hot-reload from multiple sources
 * - Type-safe configuration access
 * - Configuration validation
 * - Observer pattern integration for change notifications
 */

import java.io.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public enum ConfigurationManager {
    INSTANCE;
    
    // Configuration sources
    public enum ConfigSource {
        PROPERTIES_FILE,
        ENVIRONMENT_VARIABLES,
        SYSTEM_PROPERTIES,
        DATABASE,
        REMOTE_CONFIG_SERVER
    }
    
    // Configuration change listener interface
    public interface ConfigChangeListener {
        void onConfigChanged(String key, String oldValue, String newValue);
    }
    
    // Internal configuration storage
    private final Map<String, String> configurations;
    private final Map<String, ConfigSource> configSources;
    private final List<ConfigChangeListener> listeners;
    private final ScheduledExecutorService scheduler;
    
    // File monitoring
    private String configFilePath;
    private long lastModified;
    
    // Default configurations
    private final Map<String, String> defaultConfigs;
    
    // Constructor (called only once due to enum nature)
    ConfigurationManager() {
        this.configurations = new ConcurrentHashMap<>();
        this.configSources = new ConcurrentHashMap<>();
        this.listeners = new CopyOnWriteArrayList<>();
        this.scheduler = Executors.newScheduledThreadPool(2);
        this.defaultConfigs = new HashMap<>();
        
        initializeDefaultConfigurations();
        loadConfigurations();
        startConfigurationMonitoring();
    }
    
    // Initialize default configurations
    private void initializeDefaultConfigurations() {
        defaultConfigs.put("app.name", "MyApplication");
        defaultConfigs.put("app.version", "1.0.0");
        defaultConfigs.put("server.port", "8080");
        defaultConfigs.put("server.host", "localhost");
        defaultConfigs.put("database.url", "jdbc:h2:mem:testdb");
        defaultConfigs.put("database.username", "sa");
        defaultConfigs.put("database.password", "");
        defaultConfigs.put("database.pool.size", "10");
        defaultConfigs.put("cache.enabled", "true");
        defaultConfigs.put("cache.ttl", "3600");
        defaultConfigs.put("logging.level", "INFO");
        defaultConfigs.put("security.jwt.secret", "default-secret-key");
        defaultConfigs.put("security.jwt.expiration", "86400");
        defaultConfigs.put("feature.new-ui", "false");
        defaultConfigs.put("monitoring.enabled", "true");
        
        // Load defaults first
        configurations.putAll(defaultConfigs);
        defaultConfigs.forEach((key, value) -> 
            configSources.put(key, ConfigSource.PROPERTIES_FILE));
    }
    
    // Load configurations from multiple sources
    private void loadConfigurations() {
        loadFromPropertiesFile();
        loadFromEnvironmentVariables();
        loadFromSystemProperties();
        // loadFromDatabase(); // Would be implemented in real scenario
        // loadFromRemoteConfigServer(); // Would be implemented in real scenario
    }
    
    // Load from properties file
    private void loadFromPropertiesFile() {
        configFilePath = "application.properties";
        File configFile = new File(configFilePath);
        
        if (!configFile.exists()) {
            createDefaultPropertiesFile(configFile);
        }
        
        try (InputStream input = new FileInputStream(configFile)) {
            Properties props = new Properties();
            props.load(input);
            
            props.forEach((key, value) -> {
                String keyStr = key.toString();
                String valueStr = value.toString();
                String oldValue = configurations.put(keyStr, valueStr);
                configSources.put(keyStr, ConfigSource.PROPERTIES_FILE);
                
                if (!valueStr.equals(oldValue)) {
                    notifyListeners(keyStr, oldValue, valueStr);
                }
            });
            
            lastModified = configFile.lastModified();
            System.out.println("Loaded " + props.size() + " configurations from properties file");
            
        } catch (IOException e) {
            System.err.println("Error loading properties file: " + e.getMessage());
        }
    }
    
    // Create default properties file
    private void createDefaultPropertiesFile(File configFile) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(configFile))) {
            writer.println("# Application Configuration");
            writer.println("# This file is auto-generated with default values");
            writer.println();
            
            defaultConfigs.forEach((key, value) -> {
                writer.println(key + "=" + value);
            });
            
            System.out.println("Created default properties file: " + configFile.getAbsolutePath());
        } catch (IOException e) {
            System.err.println("Error creating default properties file: " + e.getMessage());
        }
    }
    
    // Load from environment variables
    private void loadFromEnvironmentVariables() {
        Map<String, String> envVars = System.getenv();
        int count = 0;
        
        for (Map.Entry<String, String> entry : envVars.entrySet()) {
            String key = entry.getKey().toLowerCase().replace('_', '.');
            
            // Only load environment variables that match our configuration keys
            if (defaultConfigs.containsKey(key)) {
                String oldValue = configurations.put(key, entry.getValue());
                configSources.put(key, ConfigSource.ENVIRONMENT_VARIABLES);
                
                if (!entry.getValue().equals(oldValue)) {
                    notifyListeners(key, oldValue, entry.getValue());
                }
                count++;
            }
        }
        
        System.out.println("Loaded " + count + " configurations from environment variables");
    }
    
    // Load from system properties
    private void loadFromSystemProperties() {
        Properties sysProps = System.getProperties();
        int count = 0;
        
        for (String key : defaultConfigs.keySet()) {
            String value = sysProps.getProperty(key);
            if (value != null) {
                String oldValue = configurations.put(key, value);
                configSources.put(key, ConfigSource.SYSTEM_PROPERTIES);
                
                if (!value.equals(oldValue)) {
                    notifyListeners(key, oldValue, value);
                }
                count++;
            }
        }
        
        System.out.println("Loaded " + count + " configurations from system properties");
    }
    
    // Start configuration file monitoring
    private void startConfigurationMonitoring() {
        scheduler.scheduleWithFixedDelay(() -> {
            File configFile = new File(configFilePath);
            if (configFile.exists() && configFile.lastModified() > lastModified) {
                System.out.println("Configuration file changed, reloading...");
                loadFromPropertiesFile();
            }
        }, 5, 5, TimeUnit.SECONDS);
    }
    
    // Configuration access methods
    public String getString(String key) {
        return configurations.get(key);
    }
    
    public String getString(String key, String defaultValue) {
        return configurations.getOrDefault(key, defaultValue);
    }
    
    public int getInt(String key) {
        String value = configurations.get(key);
        if (value == null) {
            throw new IllegalArgumentException("Configuration key not found: " + key);
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid integer value for key " + key + ": " + value);
        }
    }
    
    public int getInt(String key, int defaultValue) {
        String value = configurations.get(key);
        if (value == null) return defaultValue;
        
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    public boolean getBoolean(String key) {
        String value = configurations.get(key);
        if (value == null) {
            throw new IllegalArgumentException("Configuration key not found: " + key);
        }
        return Boolean.parseBoolean(value);
    }
    
    public boolean getBoolean(String key, boolean defaultValue) {
        String value = configurations.get(key);
        return value != null ? Boolean.parseBoolean(value) : defaultValue;
    }
    
    public double getDouble(String key) {
        String value = configurations.get(key);
        if (value == null) {
            throw new IllegalArgumentException("Configuration key not found: " + key);
        }
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid double value for key " + key + ": " + value);
        }
    }
    
    public double getDouble(String key, double defaultValue) {
        String value = configurations.get(key);
        if (value == null) return defaultValue;
        
        try {
            return Double.parseDouble(value);
        } catch (NumberFormatException e) {
            return defaultValue;
        }
    }
    
    // Configuration modification
    public void setConfiguration(String key, String value) {
        String oldValue = configurations.put(key, value);
        configSources.put(key, ConfigSource.SYSTEM_PROPERTIES); // Mark as programmatically set
        
        if (!value.equals(oldValue)) {
            notifyListeners(key, oldValue, value);
        }
    }
    
    // Listener management
    public void addConfigChangeListener(ConfigChangeListener listener) {
        listeners.add(listener);
    }
    
    public void removeConfigChangeListener(ConfigChangeListener listener) {
        listeners.remove(listener);
    }
    
    private void notifyListeners(String key, String oldValue, String newValue) {
        for (ConfigChangeListener listener : listeners) {
            try {
                listener.onConfigChanged(key, oldValue, newValue);
            } catch (Exception e) {
                System.err.println("Error notifying config change listener: " + e.getMessage());
            }
        }
    }
    
    // Utility methods
    public Set<String> getAllKeys() {
        return new HashSet<>(configurations.keySet());
    }
    
    public Map<String, String> getAllConfigurations() {
        return new HashMap<>(configurations);
    }
    
    public ConfigSource getConfigSource(String key) {
        return configSources.get(key);
    }
    
    public void printAllConfigurations() {
        System.out.println("=== Current Configurations ===");
        configurations.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .forEach(entry -> {
                String source = configSources.get(entry.getKey()).name();
                System.out.printf("%-30s = %-20s [%s]%n", 
                    entry.getKey(), entry.getValue(), source);
            });
    }
    
    // Validation
    public boolean validateConfiguration() {
        boolean isValid = true;
        
        // Validate required configurations
        String[] requiredKeys = {"app.name", "server.port", "database.url"};
        for (String key : requiredKeys) {
            if (!configurations.containsKey(key) || configurations.get(key).trim().isEmpty()) {
                System.err.println("Missing required configuration: " + key);
                isValid = false;
            }
        }
        
        // Validate port number
        try {
            int port = getInt("server.port");
            if (port < 1 || port > 65535) {
                System.err.println("Invalid port number: " + port);
                isValid = false;
            }
        } catch (Exception e) {
            System.err.println("Invalid port configuration: " + e.getMessage());
            isValid = false;
        }
        
        // Validate database pool size
        try {
            int poolSize = getInt("database.pool.size");
            if (poolSize < 1 || poolSize > 100) {
                System.err.println("Invalid database pool size: " + poolSize);
                isValid = false;
            }
        } catch (Exception e) {
            System.err.println("Invalid database pool size configuration: " + e.getMessage());
            isValid = false;
        }
        
        return isValid;
    }
    
    // Cleanup
    public void shutdown() {
        scheduler.shutdown();
        try {
            if (!scheduler.awaitTermination(5, TimeUnit.SECONDS)) {
                scheduler.shutdownNow();
            }
        } catch (InterruptedException e) {
            scheduler.shutdownNow();
            Thread.currentThread().interrupt();
        }
        System.out.println("Configuration Manager shutdown complete");
    }
    
    // Demonstration
    public static void main(String[] args) {
        ConfigurationManager config = ConfigurationManager.INSTANCE;
        
        // Verify singleton behavior (enum singletons are always the same instance)
        ConfigurationManager config2 = ConfigurationManager.INSTANCE;
        System.out.println("Same instance? " + (config == config2));
        
        // Add configuration change listener
        config.addConfigChangeListener((key, oldValue, newValue) -> {
            System.out.println("Configuration changed: " + key + 
                             " [" + oldValue + " -> " + newValue + "]");
        });
        
        // Display current configurations
        config.printAllConfigurations();
        
        // Demonstrate type-safe access
        System.out.println("\n=== Type-safe Configuration Access ===");
        System.out.println("App Name: " + config.getString("app.name"));
        System.out.println("Server Port: " + config.getInt("server.port"));
        System.out.println("Cache Enabled: " + config.getBoolean("cache.enabled"));
        System.out.println("Cache TTL: " + config.getInt("cache.ttl"));
        
        // Demonstrate configuration validation
        System.out.println("\n=== Configuration Validation ===");
        boolean isValid = config.validateConfiguration();
        System.out.println("Configuration is valid: " + isValid);
        
        // Demonstrate runtime configuration change
        System.out.println("\n=== Runtime Configuration Change ===");
        config.setConfiguration("feature.new-ui", "true");
        config.setConfiguration("server.port", "9090");
        
        // Simulate application components using configuration
        simulateApplicationComponents(config);
        
        // Wait a bit to see file monitoring in action
        System.out.println("\n=== File Monitoring Demo ===");
        System.out.println("Try modifying the application.properties file and watch for changes...");
        
        try {
            Thread.sleep(10000); // Wait 10 seconds
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        
        config.shutdown();
    }
    
    private static void simulateApplicationComponents(ConfigurationManager config) {
        // Simulate web server component
        System.out.println("\n=== Simulated Application Components ===");
        System.out.println("Starting web server on " + config.getString("server.host") + 
                          ":" + config.getInt("server.port"));
        
        // Simulate database component
        System.out.println("Connecting to database: " + config.getString("database.url"));
        System.out.println("Database pool size: " + config.getInt("database.pool.size"));
        
        // Simulate cache component
        if (config.getBoolean("cache.enabled")) {
            System.out.println("Cache enabled with TTL: " + config.getInt("cache.ttl") + " seconds");
        } else {
            System.out.println("Cache disabled");
        }
        
        // Simulate feature flags
        if (config.getBoolean("feature.new-ui")) {
            System.out.println("New UI feature is enabled");
        } else {
            System.out.println("Using legacy UI");
        }
    }
}

/*
 * Key Learning Points:
 * 
 * 1. Enum Singleton Benefits:
 *    - Thread-safe by default (JVM guarantees)
 *    - Serialization-safe (no multiple instances after deserialization)
 *    - Reflection-proof (cannot instantiate enum via reflection)
 *    - Simple and concise implementation
 * 
 * 2. Configuration Management Features:
 *    - Multiple configuration sources with precedence
 *    - Type-safe configuration access methods
 *    - Hot-reload capability with file monitoring
 *    - Configuration change notifications
 * 
 * 3. Enterprise Patterns:
 *    - Observer pattern for change notifications
 *    - Validation of configuration values
 *    - Default value handling
 *    - Source tracking for debugging
 * 
 * 4. Thread Safety:
 *    - ConcurrentHashMap for thread-safe storage
 *    - CopyOnWriteArrayList for listener management
 *    - Enum singleton eliminates synchronization needs
 * 
 * 5. Real-world Considerations:
 *    - Configuration precedence (env vars > system props > file)
 *    - Graceful error handling
 *    - Resource cleanup
 *    - Monitoring and debugging support
 * 
 * 6. Microservice Architecture:
 *    - Centralized configuration management
 *    - Runtime configuration updates
 *    - Feature flag support
 *    - Environment-specific configurations
 */