# Singleton Pattern - Interview Questions & Answers

## 🎯 Fundamental Questions

### Q1: What is the Singleton pattern and when would you use it?

**Answer:**
The Singleton pattern ensures that a class has only one instance throughout the application lifecycle and provides a global point of access to that instance.

**Use cases:**
- **Database Connection Pool**: Only one pool should manage all connections
- **Logger**: Single logging instance across the application  
- **Configuration Manager**: One source of truth for app settings
- **Cache Manager**: Single cache instance to avoid memory duplication
- **Thread Pool**: One pool to manage all threads efficiently

**Benefits:**
- Memory efficiency (only one instance)
- Global access point
- Lazy initialization possible
- Thread safety can be ensured

**Drawbacks:**
- Global state makes testing difficult
- Hidden dependencies
- Violates Single Responsibility Principle
- Can become bottleneck in multi-threaded applications

---

### Q2: Explain different ways to implement Singleton pattern in Java.

**Answer:**

#### 1. Eager Initialization
```java
public class EagerSingleton {
    private static final EagerSingleton INSTANCE = new EagerSingleton();
    
    private EagerSingleton() {}
    
    public static EagerSingleton getInstance() {
        return INSTANCE;
    }
}
```
**Pros:** Thread-safe, simple
**Cons:** Instance created even if never used

#### 2. Lazy Initialization (Not Thread-Safe)
```java
public class LazySingleton {
    private static LazySingleton instance;
    
    private LazySingleton() {}
    
    public static LazySingleton getInstance() {
        if (instance == null) {
            instance = new LazySingleton();
        }
        return instance;
    }
}
```
**Pros:** Lazy loading
**Cons:** Not thread-safe

#### 3. Thread-Safe (Synchronized Method)
```java
public class ThreadSafeSingleton {
    private static ThreadSafeSingleton instance;
    
    private ThreadSafeSingleton() {}
    
    public static synchronized ThreadSafeSingleton getInstance() {
        if (instance == null) {
            instance = new ThreadSafeSingleton();
        }
        return instance;
    }
}
```
**Pros:** Thread-safe, lazy loading
**Cons:** Performance overhead due to synchronization

#### 4. Double-Checked Locking
```java
public class DoubleCheckedSingleton {
    private static volatile DoubleCheckedSingleton instance;
    
    private DoubleCheckedSingleton() {}
    
    public static DoubleCheckedSingleton getInstance() {
        if (instance == null) {
            synchronized (DoubleCheckedSingleton.class) {
                if (instance == null) {
                    instance = new DoubleCheckedSingleton();
                }
            }
        }
        return instance;
    }
}
```
**Pros:** Thread-safe, lazy loading, better performance
**Cons:** Complex, requires volatile keyword

#### 5. Bill Pugh Solution (Recommended)
```java
public class BillPughSingleton {
    private BillPughSingleton() {}
    
    private static class SingletonHelper {
        private static final BillPughSingleton INSTANCE = new BillPughSingleton();
    }
    
    public static BillPughSingleton getInstance() {
        return SingletonHelper.INSTANCE;
    }
}
```
**Pros:** Thread-safe, lazy loading, no synchronization overhead
**Cons:** None significant

#### 6. Enum Singleton
```java
public enum EnumSingleton {
    INSTANCE;
    
    public void doSomething() {
        // Implementation
    }
}
```
**Pros:** Thread-safe, serialization-safe, reflection-proof
**Cons:** Less flexible

---

### Q3: Why is volatile keyword necessary in Double-Checked Locking?

**Answer:**
The `volatile` keyword is crucial in double-checked locking to prevent instruction reordering by the JVM compiler.

**Without volatile, this can happen:**
```java
// Thread 1 creates instance
instance = new Singleton(); // This is actually 3 steps:
// 1. Allocate memory
// 2. Initialize object  
// 3. Assign reference

// Due to reordering, steps 2 and 3 might be swapped:
// 1. Allocate memory
// 3. Assign reference (instance != null now!)
// 2. Initialize object (not done yet!)

// Thread 2 sees instance != null and returns partially constructed object
if (instance == null) { // false!
    return instance; // Returns partially constructed object!
}
```

**With volatile:**
- Prevents instruction reordering
- Ensures memory visibility across threads
- Guarantees that instance assignment happens after complete object construction

---

### Q4: How can Singleton pattern be broken and how to prevent it?

**Answer:**

#### 1. Reflection Attack
```java
Constructor<Singleton> constructor = Singleton.class.getDeclaredConstructor();
constructor.setAccessible(true);
Singleton instance1 = constructor.newInstance();
Singleton instance2 = constructor.newInstance(); // Two instances!
```

**Prevention:**
```java
private Singleton() {
    if (instance != null) {
        throw new RuntimeException("Use getInstance() method");
    }
}
```

#### 2. Serialization Attack
```java
// Serialize and deserialize creates new instance
ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("singleton.ser"));
oos.writeObject(singleton);

ObjectInputStream ois = new ObjectInputStream(new FileInputStream("singleton.ser"));
Singleton deserializedSingleton = (Singleton) ois.readObject();
// deserializedSingleton != singleton
```

**Prevention:**
```java
protected Object readResolve() {
    return getInstance();
}
```

#### 3. Cloning Attack
**Prevention:**
```java
@Override
protected Object clone() throws CloneNotSupportedException {
    throw new CloneNotSupportedException("Cloning not allowed");
}
```

#### 4. Multiple ClassLoaders
Different class loaders can create separate instances.

**Prevention:**
- Use same class loader
- Or implement class loader specific logic

---

### Q5: What are the problems with Singleton pattern?

**Answer:**

#### 1. Testing Difficulties
- Global state makes unit testing hard
- Cannot easily mock Singleton dependencies
- Tests become interdependent

**Solution:**
```java
// Use dependency injection instead
public class Service {
    private final Logger logger;
    
    public Service(Logger logger) { // Inject dependency
        this.logger = logger;
    }
}
```

#### 2. Hidden Dependencies
```java
public class OrderService {
    public void processOrder(Order order) {
        Logger.getInstance().log("Processing order"); // Hidden dependency!
        // Hard to test, hard to change
    }
}
```

#### 3. Violates Single Responsibility Principle
Singleton class manages both:
- Its own functionality
- Instance creation and lifecycle

#### 4. Scalability Issues
- Single instance can become bottleneck
- No horizontal scaling possible
- Memory usage concentrated

#### 5. Thread Safety Complexity
- Requires careful implementation
- Performance vs safety trade-offs
- Debugging concurrent issues is hard

---

## 🚀 Advanced Questions

### Q6: How would you implement a thread-safe Singleton that can be reset for testing?

**Answer:**
```java
public class TestableLogger {
    private static volatile TestableLogger instance;
    private static final Object lock = new Object();
    
    private TestableLogger() {}
    
    public static TestableLogger getInstance() {
        if (instance == null) {
            synchronized (lock) {
                if (instance == null) {
                    instance = new TestableLogger();
                }
            }
        }
        return instance;
    }
    
    // For testing only - not thread-safe by design
    public static void resetForTesting() {
        synchronized (lock) {
            instance = null;
        }
    }
    
    public void log(String message) {
        System.out.println(message);
    }
}

// In test
@After
public void tearDown() {
    TestableLogger.resetForTesting();
}
```

**Better approach - Use Dependency Injection:**
```java
public class Logger {
    public void log(String message) {
        System.out.println(message);
    }
}

public class Service {
    private final Logger logger;
    
    public Service(Logger logger) {
        this.logger = logger;
    }
}

// In production
Service service = new Service(new Logger());

// In test
Service service = new Service(mock(Logger.class));
```

---

### Q7: Implement a generic Singleton factory that can create Singletons of any type.

**Answer:**
```java
public class SingletonFactory {
    private static final Map<Class<?>, Object> instances = new ConcurrentHashMap<>();
    
    @SuppressWarnings("unchecked")
    public static <T> T getInstance(Class<T> clazz) {
        return (T) instances.computeIfAbsent(clazz, key -> {
            try {
                Constructor<T> constructor = clazz.getDeclaredConstructor();
                constructor.setAccessible(true);
                return constructor.newInstance();
            } catch (Exception e) {
                throw new RuntimeException("Failed to create singleton instance", e);
            }
        });
    }
    
    // For testing
    public static void clearInstances() {
        instances.clear();
    }
}

// Usage
DatabaseService dbService = SingletonFactory.getInstance(DatabaseService.class);
Logger logger = SingletonFactory.getInstance(Logger.class);
```

---

### Q8: How would you implement a Singleton with lazy initialization that supports parameters?

**Answer:**
```java
public class ConfigurableLogger {
    private static volatile ConfigurableLogger instance;
    private final String logLevel;
    private final String logFile;
    
    private ConfigurableLogger(String logLevel, String logFile) {
        this.logLevel = logLevel;
        this.logFile = logFile;
    }
    
    public static ConfigurableLogger getInstance(String logLevel, String logFile) {
        if (instance == null) {
            synchronized (ConfigurableLogger.class) {
                if (instance == null) {
                    instance = new ConfigurableLogger(logLevel, logFile);
                } else {
                    // Validate parameters match existing instance
                    if (!instance.logLevel.equals(logLevel) || 
                        !instance.logFile.equals(logFile)) {
                        throw new IllegalArgumentException(
                            "Singleton already initialized with different parameters");
                    }
                }
            }
        }
        return instance;
    }
    
    public static ConfigurableLogger getInstance() {
        if (instance == null) {
            throw new IllegalStateException("Singleton not initialized");
        }
        return instance;
    }
}
```

**Better approach - Builder pattern:**
```java
public class ConfigurableLogger {
    private static volatile ConfigurableLogger instance;
    private final String logLevel;
    private final String logFile;
    
    private ConfigurableLogger(Builder builder) {
        this.logLevel = builder.logLevel;
        this.logFile = builder.logFile;
    }
    
    public static class Builder {
        private String logLevel = "INFO";
        private String logFile = "app.log";
        
        public Builder logLevel(String logLevel) {
            this.logLevel = logLevel;
            return this;
        }
        
        public Builder logFile(String logFile) {
            this.logFile = logFile;
            return this;
        }
        
        public ConfigurableLogger build() {
            if (instance == null) {
                synchronized (ConfigurableLogger.class) {
                    if (instance == null) {
                        instance = new ConfigurableLogger(this);
                    }
                }
            }
            return instance;
        }
    }
    
    public static ConfigurableLogger getInstance() {
        if (instance == null) {
            throw new IllegalStateException("Singleton not initialized");
        }
        return instance;
    }
}

// Usage
ConfigurableLogger logger = new ConfigurableLogger.Builder()
    .logLevel("DEBUG")
    .logFile("debug.log")
    .build();
```

---

### Q9: Compare Singleton pattern with other creational patterns.

**Answer:**

| Pattern | Purpose | When to Use | Pros | Cons |
|---------|---------|-------------|------|------|
| **Singleton** | One instance only | Global access needed | Memory efficient, Global access | Testing issues, Global state |
| **Factory Method** | Create objects without specifying class | Need flexibility in object creation | Loose coupling, Extensible | More complex |
| **Abstract Factory** | Create families of objects | Need consistent object families | Consistency, Easy to swap families | Complex hierarchy |
| **Builder** | Construct complex objects | Many optional parameters | Readable, Flexible construction | More code |
| **Prototype** | Clone existing objects | Expensive object creation | Performance, Dynamic creation | Cloning complexity |

**When to choose Singleton:**
- Need exactly one instance (database connection pool)
- Global access point required (logger, configuration)
- Resource sharing needed (cache, thread pool)

**When NOT to choose Singleton:**
- Need multiple instances with different configurations
- Testing is important (prefer dependency injection)
- Scalability is a concern
- State management is complex

---

### Q10: How would you implement Singleton in a distributed system?

**Answer:**

#### 1. Database-based Singleton
```java
public class DistributedSingleton {
    private static volatile DistributedSingleton instance;
    private final String nodeId;
    
    private DistributedSingleton(String nodeId) {
        this.nodeId = nodeId;
    }
    
    public static DistributedSingleton getInstance() {
        if (instance == null) {
            synchronized (DistributedSingleton.class) {
                if (instance == null) {
                    String nodeId = acquireLeadershipFromDatabase();
                    if (nodeId != null) {
                        instance = new DistributedSingleton(nodeId);
                    } else {
                        throw new RuntimeException("Failed to acquire leadership");
                    }
                }
            }
        }
        return instance;
    }
    
    private static String acquireLeadershipFromDatabase() {
        // Try to insert a record with unique constraint
        // If successful, this node becomes the leader
        // Use database transactions for atomicity
        try {
            String nodeId = UUID.randomUUID().toString();
            // INSERT INTO singleton_leader (id, node_id, timestamp) 
            // VALUES (1, nodeId, NOW())
            // ON DUPLICATE KEY UPDATE node_id = node_id
            return nodeId;
        } catch (Exception e) {
            return null; // Another node is already leader
        }
    }
}
```

#### 2. Redis-based Singleton with Lease
```java
public class RedisDistributedSingleton {
    private static volatile RedisDistributedSingleton instance;
    private final String nodeId;
    private final ScheduledExecutorService heartbeatExecutor;
    
    private RedisDistributedSingleton(String nodeId) {
        this.nodeId = nodeId;
        this.heartbeatExecutor = Executors.newSingleThreadScheduledExecutor();
        startHeartbeat();
    }
    
    public static RedisDistributedSingleton getInstance() {
        if (instance == null) {
            synchronized (RedisDistributedSingleton.class) {
                if (instance == null) {
                    String nodeId = acquireLeadershipFromRedis();
                    if (nodeId != null) {
                        instance = new RedisDistributedSingleton(nodeId);
                    }
                }
            }
        }
        return instance;
    }
    
    private static String acquireLeadershipFromRedis() {
        String nodeId = UUID.randomUUID().toString();
        // SET singleton_leader nodeId NX EX 30
        // NX = only if not exists, EX = expire in 30 seconds
        boolean acquired = redisClient.set("singleton_leader", nodeId, "NX", "EX", 30);
        return acquired ? nodeId : null;
    }
    
    private void startHeartbeat() {
        heartbeatExecutor.scheduleAtFixedRate(() -> {
            // Extend lease if we're still the leader
            String currentLeader = redisClient.get("singleton_leader");
            if (nodeId.equals(currentLeader)) {
                redisClient.expire("singleton_leader", 30);
            } else {
                // We lost leadership, shutdown
                shutdown();
            }
        }, 10, 10, TimeUnit.SECONDS);
    }
}
```

#### 3. Consensus-based Singleton (Raft/Paxos)
```java
public class ConsensusBasedSingleton {
    private static volatile ConsensusBasedSingleton instance;
    private final ConsensusProtocol consensus;
    
    public static ConsensusBasedSingleton getInstance() {
        if (instance == null) {
            synchronized (ConsensusBasedSingleton.class) {
                if (instance == null) {
                    ConsensusProtocol consensus = new RaftConsensus();
                    if (consensus.electLeader()) {
                        instance = new ConsensusBasedSingleton(consensus);
                    }
                }
            }
        }
        return instance;
    }
    
    // Implementation depends on consensus algorithm
}
```

**Key Considerations:**
- **Network Partitions**: Handle split-brain scenarios
- **Failure Detection**: Heartbeat mechanisms
- **Lease Management**: Time-based leadership
- **Consistency**: CAP theorem trade-offs
- **Performance**: Latency of distributed coordination

---

## 🎯 Scenario-Based Questions

### Q11: You're building a microservice that needs to maintain a single WebSocket connection to an external service. How would you implement this?

**Answer:**
```java
public class WebSocketConnectionManager {
    private static volatile WebSocketConnectionManager instance;
    private volatile WebSocketConnection connection;
    private final Object connectionLock = new Object();
    private final ScheduledExecutorService reconnectExecutor;
    
    private WebSocketConnectionManager() {
        this.reconnectExecutor = Executors.newSingleThreadScheduledExecutor();
        establishConnection();
        startHealthCheck();
    }
    
    public static WebSocketConnectionManager getInstance() {
        if (instance == null) {
            synchronized (WebSocketConnectionManager.class) {
                if (instance == null) {
                    instance = new WebSocketConnectionManager();
                }
            }
        }
        return instance;
    }
    
    public void sendMessage(String message) {
        synchronized (connectionLock) {
            if (connection != null && connection.isOpen()) {
                connection.send(message);
            } else {
                // Queue message or throw exception
                throw new IllegalStateException("WebSocket connection not available");
            }
        }
    }
    
    private void establishConnection() {
        synchronized (connectionLock) {
            try {
                connection = new WebSocketConnection("ws://external-service.com");
                connection.connect();
            } catch (Exception e) {
                scheduleReconnect();
            }
        }
    }
    
    private void startHealthCheck() {
        reconnectExecutor.scheduleWithFixedDelay(() -> {
            synchronized (connectionLock) {
                if (connection == null || !connection.isOpen()) {
                    establishConnection();
                }
            }
        }, 30, 30, TimeUnit.SECONDS);
    }
    
    private void scheduleReconnect() {
        reconnectExecutor.schedule(this::establishConnection, 5, TimeUnit.SECONDS);
    }
    
    public void shutdown() {
        synchronized (connectionLock) {
            if (connection != null) {
                connection.close();
            }
        }
        reconnectExecutor.shutdown();
    }
}
```

**Key Design Decisions:**
- **Singleton ensures single connection** across the microservice
- **Automatic reconnection** for resilience
- **Thread-safe operations** with proper synchronization
- **Health checking** to detect connection failures
- **Graceful shutdown** for clean resource cleanup

---

### Q12: How would you implement a Singleton cache that can be configured differently for different environments (dev, staging, prod)?

**Answer:**
```java
public class EnvironmentAwareCache {
    private static volatile EnvironmentAwareCache instance;
    private final CacheConfig config;
    private final Map<String, Object> cache;
    private final ScheduledExecutorService cleanupExecutor;
    
    public static class CacheConfig {
        private final int maxSize;
        private final long ttlMs;
        private final boolean enableStatistics;
        private final String environment;
        
        private CacheConfig(Builder builder) {
            this.maxSize = builder.maxSize;
            this.ttlMs = builder.ttlMs;
            this.enableStatistics = builder.enableStatistics;
            this.environment = builder.environment;
        }
        
        public static class Builder {
            private int maxSize = 1000;
            private long ttlMs = 3600000; // 1 hour
            private boolean enableStatistics = false;
            private String environment = "dev";
            
            public Builder maxSize(int maxSize) { this.maxSize = maxSize; return this; }
            public Builder ttl(long ttlMs) { this.ttlMs = ttlMs; return this; }
            public Builder enableStatistics(boolean enable) { this.enableStatistics = enable; return this; }
            public Builder environment(String env) { this.environment = env; return this; }
            
            public CacheConfig build() { return new CacheConfig(this); }
        }
        
        // Getters
        public int getMaxSize() { return maxSize; }
        public long getTtlMs() { return ttlMs; }
        public boolean isStatisticsEnabled() { return enableStatistics; }
        public String getEnvironment() { return environment; }
    }
    
    private EnvironmentAwareCache(CacheConfig config) {
        this.config = config;
        this.cache = new ConcurrentHashMap<>();
        this.cleanupExecutor = Executors.newSingleThreadScheduledExecutor();
        startCleanupTask();
    }
    
    public static void initialize(CacheConfig config) {
        if (instance != null) {
            throw new IllegalStateException("Cache already initialized");
        }
        synchronized (EnvironmentAwareCache.class) {
            if (instance == null) {
                instance = new EnvironmentAwareCache(config);
            }
        }
    }
    
    public static EnvironmentAwareCache getInstance() {
        if (instance == null) {
            // Auto-initialize with environment-specific defaults
            String env = System.getProperty("app.environment", "dev");
            CacheConfig defaultConfig = createDefaultConfig(env);
            initialize(defaultConfig);
        }
        return instance;
    }
    
    private static CacheConfig createDefaultConfig(String environment) {
        CacheConfig.Builder builder = new CacheConfig.Builder().environment(environment);
        
        switch (environment.toLowerCase()) {
            case "dev":
                return builder
                    .maxSize(100)
                    .ttl(300000) // 5 minutes
                    .enableStatistics(true)
                    .build();
            case "staging":
                return builder
                    .maxSize(500)
                    .ttl(1800000) // 30 minutes
                    .enableStatistics(true)
                    .build();
            case "prod":
                return builder
                    .maxSize(10000)
                    .ttl(3600000) // 1 hour
                    .enableStatistics(false)
                    .build();
            default:
                return builder.build();
        }
    }
    
    public void put(String key, Object value) {
        if (cache.size() >= config.getMaxSize()) {
            evictOldestEntry();
        }
        cache.put(key, new CacheEntry(value, System.currentTimeMillis()));
    }
    
    public Object get(String key) {
        CacheEntry entry = (CacheEntry) cache.get(key);
        if (entry == null) return null;
        
        if (System.currentTimeMillis() - entry.timestamp > config.getTtlMs()) {
            cache.remove(key);
            return null;
        }
        
        return entry.value;
    }
    
    private static class CacheEntry {
        final Object value;
        final long timestamp;
        
        CacheEntry(Object value, long timestamp) {
            this.value = value;
            this.timestamp = timestamp;
        }
    }
    
    private void evictOldestEntry() {
        // Simple LRU eviction - in real implementation, use LinkedHashMap
        String oldestKey = cache.keySet().iterator().next();
        cache.remove(oldestKey);
    }
    
    private void startCleanupTask() {
        cleanupExecutor.scheduleWithFixedDelay(() -> {
            long now = System.currentTimeMillis();
            cache.entrySet().removeIf(entry -> {
                CacheEntry cacheEntry = (CacheEntry) entry.getValue();
                return now - cacheEntry.timestamp > config.getTtlMs();
            });
        }, 60, 60, TimeUnit.SECONDS);
    }
    
    public CacheConfig getConfig() { return config; }
    
    public void shutdown() {
        cleanupExecutor.shutdown();
        cache.clear();
    }
    
    // For testing
    public static void reset() {
        if (instance != null) {
            instance.shutdown();
            instance = null;
        }
    }
}

// Usage
// In application startup
String environment = System.getProperty("app.environment", "dev");
CacheConfig config = new CacheConfig.Builder()
    .environment(environment)
    .maxSize(environment.equals("prod") ? 10000 : 1000)
    .build();
EnvironmentAwareCache.initialize(config);

// Anywhere in application
EnvironmentAwareCache cache = EnvironmentAwareCache.getInstance();
cache.put("key", "value");
```

**Key Features:**
- **Environment-aware configuration** with sensible defaults
- **Builder pattern** for flexible configuration
- **Initialization control** to prevent multiple configurations
- **Automatic cleanup** based on TTL
- **Testing support** with reset capability

---

## 💡 Best Practices Summary

### ✅ Do's:
1. **Use Bill Pugh pattern** for most cases
2. **Use Enum singleton** for simple cases
3. **Always make constructor private**
4. **Handle serialization properly** if needed
5. **Consider dependency injection** instead of Singleton
6. **Document thread-safety guarantees**
7. **Provide clear getInstance() method**

### ❌ Don'ts:
1. **Don't use synchronized methods** unless necessary
2. **Don't forget volatile** in double-checked locking
3. **Don't ignore reflection attacks** if security is important
4. **Don't make Singleton mutable** without proper synchronization
5. **Don't use Singleton** when you need multiple instances
6. **Don't ignore testing difficulties**
7. **Don't create God objects** with Singleton

### 🎯 Interview Tips:
1. **Know multiple implementations** and their trade-offs
2. **Understand thread-safety implications**
3. **Be aware of ways to break Singleton**
4. **Know when NOT to use Singleton**
5. **Understand alternatives** like dependency injection
6. **Practice explaining** the pattern clearly
7. **Be ready to code** different implementations from scratch