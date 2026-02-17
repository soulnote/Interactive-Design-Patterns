# Factory Method Pattern - Interview Questions & Answers

## 🎯 Fundamental Questions

### Q1: What is the Factory Method pattern and when would you use it?

**Answer:**
The Factory Method pattern defines an interface for creating objects, but lets subclasses decide which class to instantiate. It delegates object creation to subclasses.

**Use cases:**
- **Framework Development**: Creating platform-specific components
- **Plugin Architecture**: Loading different plugin types
- **Database Drivers**: Creating connections for different databases
- **Document Processing**: Creating parsers for different formats
- **Payment Processing**: Creating handlers for different payment methods

**Benefits:**
- Loose coupling between creator and products
- Easy to extend with new product types
- Follows Open/Closed Principle
- Centralizes object creation logic

---

### Q2: What's the difference between Factory Method and Simple Factory?

**Answer:**

| Factory Method | Simple Factory |
|----------------|----------------|
| Uses inheritance (abstract creator) | Uses composition (single factory class) |
| Subclasses decide what to create | Factory class decides what to create |
| Follows Open/Closed Principle | Violates Open/Closed Principle |
| More flexible but complex | Simpler but less flexible |

**Factory Method Example:**
```java
abstract class DocumentProcessor {
    public abstract Document createDocument();
    
    public void processDocument() {
        Document doc = createDocument();
        doc.process();
    }
}

class PDFProcessor extends DocumentProcessor {
    public Document createDocument() {
        return new PDFDocument();
    }
}
```

**Simple Factory Example:**
```java
class DocumentFactory {
    public static Document createDocument(String type) {
        switch (type) {
            case "PDF": return new PDFDocument();
            case "Word": return new WordDocument();
            default: throw new IllegalArgumentException("Unknown type");
        }
    }
}
```

---

### Q3: How does Factory Method promote loose coupling?

**Answer:**
Factory Method promotes loose coupling by:

1. **Abstract Dependencies**: Client depends on abstract creator, not concrete classes
2. **Delegation**: Object creation delegated to subclasses
3. **Interface Segregation**: Products implement common interface
4. **Dependency Inversion**: High-level modules don't depend on low-level modules

**Example:**
```java
// Client code doesn't know about concrete products
abstract class PaymentProcessorFactory {
    public abstract PaymentProcessor createProcessor();
    
    public boolean processPayment(double amount) {
        PaymentProcessor processor = createProcessor(); // Delegated to subclass
        return processor.process(amount);
    }
}

// Adding new payment method doesn't affect existing code
class CryptoPaymentFactory extends PaymentProcessorFactory {
    public PaymentProcessor createProcessor() {
        return new CryptoPaymentProcessor();
    }
}
```

---

### Q4: What's the difference between Factory Method and Abstract Factory?

**Answer:**

| Factory Method | Abstract Factory |
|----------------|------------------|
| Creates one product | Creates families of products |
| Uses inheritance | Uses composition |
| One factory method | Multiple factory methods |
| Single product hierarchy | Multiple product hierarchies |

**Factory Method:**
```java
abstract class ButtonFactory {
    public abstract Button createButton(); // Single product
}
```

**Abstract Factory:**
```java
interface UIFactory {
    Button createButton();     // Family of
    Checkbox createCheckbox(); // related products
    TextField createTextField();
}
```

---

### Q5: How do you handle parameterized Factory Methods?

**Answer:**
Several approaches for parameterized factory methods:

#### 1. Enum-Based Factory
```java
public enum VehicleType {
    CAR {
        public Vehicle create(String model) {
            return new Car(model);
        }
    },
    TRUCK {
        public Vehicle create(String model) {
            return new Truck(model);
        }
    };
    
    public abstract Vehicle create(String model);
}
```

#### 2. Registry-Based Factory
```java
class VehicleFactory {
    private static final Map<String, Function<String, Vehicle>> registry = new HashMap<>();
    
    static {
        registry.put("car", Car::new);
        registry.put("truck", Truck::new);
    }
    
    public static Vehicle create(String type, String model) {
        Function<String, Vehicle> constructor = registry.get(type.toLowerCase());
        if (constructor == null) {
            throw new IllegalArgumentException("Unknown vehicle type: " + type);
        }
        return constructor.apply(model);
    }
}
```

#### 3. Configuration-Based Factory
```java
abstract class DatabaseFactory {
    public abstract Connection createConnection(DatabaseConfig config);
    
    protected Connection configureConnection(Connection conn, DatabaseConfig config) {
        conn.setAutoCommit(config.isAutoCommit());
        conn.setTransactionIsolation(config.getIsolationLevel());
        return conn;
    }
}
```

---

## 🚀 Advanced Questions

### Q6: How would you implement a thread-safe Factory Method?

**Answer:**
Several approaches for thread safety:

#### 1. Synchronized Factory Method
```java
public class ThreadSafeFactory {
    private static final Map<String, Product> cache = new HashMap<>();
    
    public static synchronized Product createProduct(String type) {
        return cache.computeIfAbsent(type, key -> {
            switch (key) {
                case "A": return new ProductA();
                case "B": return new ProductB();
                default: throw new IllegalArgumentException("Unknown type: " + key);
            }
        });
    }
}
```

#### 2. Concurrent Collections
```java
public class ConcurrentFactory {
    private static final ConcurrentHashMap<String, Product> cache = new ConcurrentHashMap<>();
    
    public static Product createProduct(String type) {
        return cache.computeIfAbsent(type, key -> createNewProduct(key));
    }
    
    private static Product createNewProduct(String type) {
        // Factory logic here
        switch (type) {
            case "A": return new ProductA();
            case "B": return new ProductB();
            default: throw new IllegalArgumentException("Unknown type: " + type);
        }
    }
}
```

#### 3. Double-Checked Locking for Expensive Objects
```java
public class ExpensiveObjectFactory {
    private static volatile ExpensiveObject instance;
    
    public static ExpensiveObject getInstance() {
        if (instance == null) {
            synchronized (ExpensiveObjectFactory.class) {
                if (instance == null) {
                    instance = new ExpensiveObject();
                }
            }
        }
        return instance;
    }
}
```

---

### Q7: How do you handle Factory Method with dependency injection?

**Answer:**
Integrate Factory Method with DI frameworks:

#### 1. Spring Framework Integration
```java
@Component
public abstract class ServiceFactory {
    @Autowired
    protected ConfigurationManager config;
    
    @Autowired
    protected Logger logger;
    
    public abstract Service createService();
    
    protected void configureService(Service service) {
        service.setConfiguration(config);
        service.setLogger(logger);
    }
}

@Component
public class EmailServiceFactory extends ServiceFactory {
    public Service createService() {
        EmailService service = new EmailService();
        configureService(service);
        return service;
    }
}
```

#### 2. Factory with Injected Dependencies
```java
public class DatabaseConnectionFactory {
    private final ConfigurationProvider configProvider;
    private final ConnectionPoolManager poolManager;
    
    @Inject
    public DatabaseConnectionFactory(ConfigurationProvider configProvider,
                                   ConnectionPoolManager poolManager) {
        this.configProvider = configProvider;
        this.poolManager = poolManager;
    }
    
    public Connection createConnection(String databaseType) {
        DatabaseConfig config = configProvider.getConfig(databaseType);
        return poolManager.getConnection(config);
    }
}
```

---

### Q8: How would you implement a Factory Method with validation?

**Answer:**
Add validation at multiple levels:

```java
public abstract class ValidatingFactory<T> {
    public T create(Map<String, Object> parameters) {
        validateParameters(parameters);
        T instance = createInstance(parameters);
        validateInstance(instance);
        return instance;
    }
    
    protected abstract void validateParameters(Map<String, Object> parameters);
    protected abstract T createInstance(Map<String, Object> parameters);
    protected abstract void validateInstance(T instance);
}

public class UserFactory extends ValidatingFactory<User> {
    @Override
    protected void validateParameters(Map<String, Object> parameters) {
        if (!parameters.containsKey("email")) {
            throw new IllegalArgumentException("Email is required");
        }
        
        String email = (String) parameters.get("email");
        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email format");
        }
        
        Integer age = (Integer) parameters.get("age");
        if (age != null && (age < 0 || age > 150)) {
            throw new IllegalArgumentException("Invalid age: " + age);
        }
    }
    
    @Override
    protected User createInstance(Map<String, Object> parameters) {
        return new User(
            (String) parameters.get("name"),
            (String) parameters.get("email"),
            (Integer) parameters.get("age", 0)
        );
    }
    
    @Override
    protected void validateInstance(User user) {
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            throw new IllegalStateException("User name cannot be empty");
        }
    }
    
    private boolean isValidEmail(String email) {
        return email != null && email.contains("@") && email.contains(".");
    }
}
```

---

### Q9: How do you implement Factory Method with caching and performance optimization?

**Answer:**
Implement caching strategies for better performance:

```java
public abstract class CachedFactory<T> {
    private final Map<String, T> cache = new ConcurrentHashMap<>();
    private final int maxCacheSize;
    private final long cacheExpirationMs;
    
    public CachedFactory(int maxCacheSize, long cacheExpirationMs) {
        this.maxCacheSize = maxCacheSize;
        this.cacheExpirationMs = cacheExpirationMs;
    }
    
    public T getInstance(String key) {
        return cache.computeIfAbsent(key, this::createAndCacheInstance);
    }
    
    private T createAndCacheInstance(String key) {
        if (cache.size() >= maxCacheSize) {
            evictOldestEntry();
        }
        
        T instance = createInstance(key);
        scheduleEviction(key);
        return instance;
    }
    
    protected abstract T createInstance(String key);
    
    private void evictOldestEntry() {
        // Simple eviction - in practice, use LRU
        String firstKey = cache.keySet().iterator().next();
        cache.remove(firstKey);
    }
    
    private void scheduleEviction(String key) {
        // Schedule removal after expiration time
        ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
        executor.schedule(() -> cache.remove(key), cacheExpirationMs, TimeUnit.MILLISECONDS);
    }
    
    public void clearCache() {
        cache.clear();
    }
    
    public int getCacheSize() {
        return cache.size();
    }
}

public class DatabaseConnectionFactory extends CachedFactory<Connection> {
    public DatabaseConnectionFactory() {
        super(50, TimeUnit.MINUTES.toMillis(30)); // 50 connections, 30 min expiration
    }
    
    @Override
    protected Connection createInstance(String connectionString) {
        // Expensive connection creation
        System.out.println("Creating new connection for: " + connectionString);
        
        if (connectionString.startsWith("mysql://")) {
            return new MySQLConnection(connectionString);
        } else if (connectionString.startsWith("postgresql://")) {
            return new PostgreSQLConnection(connectionString);
        }
        
        throw new IllegalArgumentException("Unsupported connection string: " + connectionString);
    }
}
```

---

### Q10: How would you test Factory Method implementations?

**Answer:**
Comprehensive testing strategy:

```java
public class PaymentProcessorFactoryTest {
    
    @Test
    public void testFactoryCreatesCorrectTypes() {
        PaymentProcessorFactory creditCardFactory = new CreditCardProcessorFactory();
        PaymentProcessor processor = creditCardFactory.createProcessor();
        
        assertThat(processor).isInstanceOf(CreditCardProcessor.class);
        assertThat(processor.getPaymentMethod()).isEqualTo("CREDIT_CARD");
    }
    
    @Test
    public void testFactoryWithDifferentConfigurations() {
        Map<String, String> config = new HashMap<>();
        config.put("currency", "EUR");
        config.put("timeout", "30000");
        
        PaymentProcessorFactory factory = new PayPalProcessorFactory();
        PaymentProcessor processor = factory.createProcessor(config);
        
        assertThat(processor.getCurrency()).isEqualTo("EUR");
        assertThat(processor.getTimeout()).isEqualTo(30000);
    }
    
    @Test
    public void testFactoryValidation() {
        PaymentProcessorFactory factory = new CreditCardProcessorFactory();
        
        assertThatThrownBy(() -> factory.createProcessor(null))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessageContaining("Configuration cannot be null");
    }
    
    @Test
    public void testFactoryPerformance() {
        PaymentProcessorFactory factory = new CachedPaymentProcessorFactory();
        
        long startTime = System.currentTimeMillis();
        
        for (int i = 0; i < 1000; i++) {
            PaymentProcessor processor = factory.createProcessor("credit_card");
            assertThat(processor).isNotNull();
        }
        
        long endTime = System.currentTimeMillis();
        assertThat(endTime - startTime).isLessThan(1000); // Should be fast due to caching
    }
    
    @Test
    public void testFactoryThreadSafety() throws InterruptedException {
        PaymentProcessorFactory factory = new ThreadSafePaymentProcessorFactory();
        int threadCount = 10;
        int operationsPerThread = 100;
        
        ExecutorService executor = Executors.newFixedThreadPool(threadCount);
        CountDownLatch latch = new CountDownLatch(threadCount);
        List<Exception> exceptions = Collections.synchronizedList(new ArrayList<>());
        
        for (int i = 0; i < threadCount; i++) {
            executor.submit(() -> {
                try {
                    for (int j = 0; j < operationsPerThread; j++) {
                        PaymentProcessor processor = factory.createProcessor("paypal");
                        assertThat(processor).isNotNull();
                    }
                } catch (Exception e) {
                    exceptions.add(e);
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await(10, TimeUnit.SECONDS);
        assertThat(exceptions).isEmpty();
        
        executor.shutdown();
    }
    
    @Test
    public void testFactoryWithMockDependencies() {
        ConfigurationManager mockConfig = mock(ConfigurationManager.class);
        when(mockConfig.getString("payment.timeout")).thenReturn("5000");
        
        PaymentProcessorFactory factory = new PaymentProcessorFactory(mockConfig);
        PaymentProcessor processor = factory.createProcessor("stripe");
        
        assertThat(processor.getTimeout()).isEqualTo(5000);
        verify(mockConfig).getString("payment.timeout");
    }
}
```

---

## 🎯 Scenario-Based Questions

### Q11: Design a Factory Method for a multi-tenant SaaS application where different tenants need different database configurations.

**Answer:**
```java
public abstract class TenantDatabaseFactory {
    protected final TenantConfigurationService configService;
    
    public TenantDatabaseFactory(TenantConfigurationService configService) {
        this.configService = configService;
    }
    
    public DatabaseConnection createConnection(String tenantId) {
        TenantConfig config = configService.getConfiguration(tenantId);
        validateTenantConfig(config);
        
        DatabaseConnection connection = createTenantConnection(config);
        configureTenantSpecificSettings(connection, config);
        
        return connection;
    }
    
    protected abstract DatabaseConnection createTenantConnection(TenantConfig config);
    
    private void validateTenantConfig(TenantConfig config) {
        if (config == null) {
            throw new IllegalArgumentException("Tenant configuration not found");
        }
        if (!config.isActive()) {
            throw new IllegalStateException("Tenant is not active");
        }
    }
    
    private void configureTenantSpecificSettings(DatabaseConnection connection, TenantConfig config) {
        connection.setSchema(config.getDatabaseSchema());
        connection.setConnectionTimeout(config.getConnectionTimeout());
        connection.setMaxPoolSize(config.getMaxConnectionPoolSize());
        
        // Apply tenant-specific security settings
        if (config.isEncryptionRequired()) {
            connection.enableEncryption();
        }
    }
}

public class PostgreSQLTenantFactory extends TenantDatabaseFactory {
    public PostgreSQLTenantFactory(TenantConfigurationService configService) {
        super(configService);
    }
    
    @Override
    protected DatabaseConnection createTenantConnection(TenantConfig config) {
        return new PostgreSQLConnection(
            config.getDatabaseUrl(),
            config.getUsername(),
            config.getPassword()
        );
    }
}

public class MySQLTenantFactory extends TenantDatabaseFactory {
    public MySQLTenantFactory(TenantConfigurationService configService) {
        super(configService);
    }
    
    @Override
    protected DatabaseConnection createTenantConnection(TenantConfig config) {
        MySQLConnection connection = new MySQLConnection(
            config.getDatabaseUrl(),
            config.getUsername(),
            config.getPassword()
        );
        
        // MySQL-specific optimizations
        connection.setUseServerPrepStmts(true);
        connection.setCachePrepStmts(true);
        
        return connection;
    }
}
```

---

### Q12: How would you implement a Factory Method for a plugin system where plugins are loaded dynamically at runtime?

**Answer:**
```java
public interface Plugin {
    String getName();
    String getVersion();
    void initialize();
    void execute(Map<String, Object> parameters);
    void shutdown();
}

public abstract class PluginFactory {
    private static final Map<String, PluginFactory> registeredFactories = new ConcurrentHashMap<>();
    
    public static void registerFactory(String pluginType, PluginFactory factory) {
        registeredFactories.put(pluginType.toLowerCase(), factory);
    }
    
    public static Plugin createPlugin(String pluginType, Map<String, Object> config) {
        PluginFactory factory = registeredFactories.get(pluginType.toLowerCase());
        if (factory == null) {
            throw new IllegalArgumentException("Unknown plugin type: " + pluginType);
        }
        
        Plugin plugin = factory.doCreatePlugin(config);
        plugin.initialize();
        return plugin;
    }
    
    public static Set<String> getAvailablePluginTypes() {
        return new HashSet<>(registeredFactories.keySet());
    }
    
    protected abstract Plugin doCreatePlugin(Map<String, Object> config);
}

// Dynamic plugin loading
public class PluginLoader {
    private final ClassLoader pluginClassLoader;
    
    public PluginLoader(String pluginDirectory) {
        this.pluginClassLoader = createPluginClassLoader(pluginDirectory);
    }
    
    public void loadPlugins() {
        try {
            // Scan for plugin JAR files
            File pluginDir = new File("plugins");
            File[] pluginFiles = pluginDir.listFiles((dir, name) -> name.endsWith(".jar"));
            
            if (pluginFiles != null) {
                for (File pluginFile : pluginFiles) {
                    loadPlugin(pluginFile);
                }
            }
        } catch (Exception e) {
            throw new RuntimeException("Failed to load plugins", e);
        }
    }
    
    private void loadPlugin(File pluginFile) throws Exception {
        // Load plugin metadata
        PluginMetadata metadata = readPluginMetadata(pluginFile);
        
        // Load plugin factory class
        Class<?> factoryClass = pluginClassLoader.loadClass(metadata.getFactoryClassName());
        PluginFactory factory = (PluginFactory) factoryClass.getDeclaredConstructor().newInstance();
        
        // Register the factory
        PluginFactory.registerFactory(metadata.getPluginType(), factory);
        
        System.out.println("Loaded plugin: " + metadata.getPluginType() + 
                          " v" + metadata.getVersion());
    }
    
    private ClassLoader createPluginClassLoader(String pluginDirectory) {
        // Create URLClassLoader for plugin directory
        try {
            File dir = new File(pluginDirectory);
            URL[] urls = {dir.toURI().toURL()};
            return new URLClassLoader(urls, getClass().getClassLoader());
        } catch (Exception e) {
            throw new RuntimeException("Failed to create plugin class loader", e);
        }
    }
    
    private PluginMetadata readPluginMetadata(File pluginFile) {
        // Read plugin.properties from JAR file
        // Return metadata object with plugin type, version, factory class name
        return new PluginMetadata("example", "1.0.0", "com.example.ExamplePluginFactory");
    }
}

// Example plugin implementation
public class DataProcessingPluginFactory extends PluginFactory {
    @Override
    protected Plugin doCreatePlugin(Map<String, Object> config) {
        return new DataProcessingPlugin(config);
    }
}

public class DataProcessingPlugin implements Plugin {
    private final Map<String, Object> config;
    private boolean initialized = false;
    
    public DataProcessingPlugin(Map<String, Object> config) {
        this.config = config;
    }
    
    @Override
    public String getName() { return "Data Processing Plugin"; }
    
    @Override
    public String getVersion() { return "1.0.0"; }
    
    @Override
    public void initialize() {
        // Plugin initialization logic
        initialized = true;
        System.out.println("Data Processing Plugin initialized");
    }
    
    @Override
    public void execute(Map<String, Object> parameters) {
        if (!initialized) {
            throw new IllegalStateException("Plugin not initialized");
        }
        
        // Plugin execution logic
        System.out.println("Processing data with parameters: " + parameters);
    }
    
    @Override
    public void shutdown() {
        initialized = false;
        System.out.println("Data Processing Plugin shutdown");
    }
}
```

---

## 💡 Best Practices Summary

### ✅ Do's:
1. **Use meaningful names** for factory methods and products
2. **Implement proper validation** in factory methods
3. **Consider thread safety** for concurrent environments
4. **Use generics** for type safety when appropriate
5. **Provide clear documentation** for factory usage
6. **Handle errors gracefully** with proper exception handling
7. **Consider caching** for expensive object creation

### ❌ Don'ts:
1. **Don't overuse** Factory Method for simple object creation
2. **Don't create factories** for every single class
3. **Don't ignore performance** implications of factory overhead
4. **Don't make factories** too complex or hard to understand
5. **Don't forget to test** factory implementations thoroughly
6. **Don't mix concerns** - keep factories focused on object creation

### 🎯 Interview Tips:
1. **Know when to use** Factory Method vs other creational patterns
2. **Understand the trade-offs** between flexibility and complexity
3. **Be able to implement** different variations (parameterized, cached, etc.)
4. **Explain the benefits** of loose coupling and extensibility
5. **Discuss real-world examples** from frameworks and libraries
6. **Practice coding** factory implementations from scratch
7. **Understand integration** with dependency injection frameworks