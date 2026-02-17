# Factory Method Design Pattern - Complete Tutorial

## 🎯 What is Factory Method Pattern?

The Factory Method pattern defines an interface for creating objects, but lets subclasses decide which class to instantiate. It delegates the object creation to subclasses, promoting loose coupling and following the Open/Closed Principle.

## 🤔 Why Use Factory Method?

### Real-World Scenarios:
- **UI Framework**: Creating different types of buttons (Windows, Mac, Linux)
- **Database Drivers**: Creating connections for different databases (MySQL, PostgreSQL, Oracle)
- **Document Processing**: Creating parsers for different formats (PDF, Word, Excel)
- **Payment Processing**: Creating handlers for different payment methods (Credit Card, PayPal, Crypto)
- **Logging Framework**: Creating loggers for different destinations (File, Console, Database)

### Benefits:
1. **Loose Coupling**: Client code doesn't depend on concrete classes
2. **Extensibility**: Easy to add new product types without modifying existing code
3. **Single Responsibility**: Each factory is responsible for creating one type of object
4. **Open/Closed Principle**: Open for extension, closed for modification

### Drawbacks:
1. **Increased Complexity**: More classes and interfaces to maintain
2. **Indirect Object Creation**: Less straightforward than direct instantiation
3. **Potential Over-Engineering**: May be overkill for simple scenarios

## 🏗️ Structure and Components

### Core Components:

#### 1. Product Interface
```java
public interface Product {
    void operation();
}
```

#### 2. Concrete Products
```java
public class ConcreteProductA implements Product {
    @Override
    public void operation() {
        System.out.println("ConcreteProductA operation");
    }
}

public class ConcreteProductB implements Product {
    @Override
    public void operation() {
        System.out.println("ConcreteProductB operation");
    }
}
```

#### 3. Creator (Abstract Factory)
```java
public abstract class Creator {
    // Factory method - to be implemented by subclasses
    public abstract Product factoryMethod();
    
    // Template method that uses the factory method
    public void someOperation() {
        Product product = factoryMethod();
        product.operation();
    }
}
```

#### 4. Concrete Creators
```java
public class ConcreteCreatorA extends Creator {
    @Override
    public Product factoryMethod() {
        return new ConcreteProductA();
    }
}

public class ConcreteCreatorB extends Creator {
    @Override
    public Product factoryMethod() {
        return new ConcreteProductB();
    }
}
```

## 🎨 Implementation Variations

### 1. Classic Factory Method
```java
public abstract class DocumentProcessor {
    public abstract Document createDocument();
    
    public void processDocument() {
        Document doc = createDocument();
        doc.open();
        doc.process();
        doc.save();
        doc.close();
    }
}

public class PDFProcessor extends DocumentProcessor {
    @Override
    public Document createDocument() {
        return new PDFDocument();
    }
}
```

### 2. Parameterized Factory Method
```java
public class DatabaseConnectionFactory {
    public static Connection createConnection(String type) {
        switch (type.toLowerCase()) {
            case "mysql":
                return new MySQLConnection();
            case "postgresql":
                return new PostgreSQLConnection();
            case "oracle":
                return new OracleConnection();
            default:
                throw new IllegalArgumentException("Unknown database type: " + type);
        }
    }
}
```

### 3. Registry-Based Factory
```java
public class ShapeFactory {
    private static final Map<String, Supplier<Shape>> shapeRegistry = new HashMap<>();
    
    static {
        shapeRegistry.put("circle", Circle::new);
        shapeRegistry.put("rectangle", Rectangle::new);
        shapeRegistry.put("triangle", Triangle::new);
    }
    
    public static void registerShape(String type, Supplier<Shape> constructor) {
        shapeRegistry.put(type.toLowerCase(), constructor);
    }
    
    public static Shape createShape(String type) {
        Supplier<Shape> constructor = shapeRegistry.get(type.toLowerCase());
        if (constructor == null) {
            throw new IllegalArgumentException("Unknown shape type: " + type);
        }
        return constructor.get();
    }
}
```

### 4. Enum-Based Factory
```java
public enum VehicleType {
    CAR {
        @Override
        public Vehicle create() {
            return new Car();
        }
    },
    MOTORCYCLE {
        @Override
        public Vehicle create() {
            return new Motorcycle();
        }
    },
    TRUCK {
        @Override
        public Vehicle create() {
            return new Truck();
        }
    };
    
    public abstract Vehicle create();
}

// Usage
Vehicle car = VehicleType.CAR.create();
```

## 🔄 Factory Method vs Other Patterns

### Factory Method vs Simple Factory
| Factory Method | Simple Factory |
|----------------|----------------|
| Uses inheritance | Uses composition |
| Subclasses decide what to create | Single class decides what to create |
| Open/Closed principle | Violates Open/Closed principle |
| More flexible | Simpler |

### Factory Method vs Abstract Factory
| Factory Method | Abstract Factory |
|----------------|------------------|
| Creates one product | Creates families of products |
| Uses inheritance | Uses composition |
| One factory method | Multiple factory methods |
| Single product hierarchy | Multiple product hierarchies |

### Factory Method vs Builder
| Factory Method | Builder |
|----------------|---------|
| Creates different types | Creates complex objects step by step |
| Simple object creation | Complex object construction |
| Type-based creation | Configuration-based creation |
| Immutable result | Mutable during construction |

## 🧪 Advanced Patterns and Techniques

### 1. Factory Method with Dependency Injection
```java
public abstract class ServiceFactory {
    protected final ConfigurationManager config;
    protected final Logger logger;
    
    public ServiceFactory(ConfigurationManager config, Logger logger) {
        this.config = config;
        this.logger = logger;
    }
    
    public abstract Service createService();
    
    protected void configureService(Service service) {
        service.setConfiguration(config);
        service.setLogger(logger);
    }
}

public class EmailServiceFactory extends ServiceFactory {
    public EmailServiceFactory(ConfigurationManager config, Logger logger) {
        super(config, logger);
    }
    
    @Override
    public Service createService() {
        EmailService service = new EmailService();
        configureService(service);
        service.setSmtpServer(config.getString("smtp.server"));
        return service;
    }
}
```

### 2. Factory Method with Caching
```java
public abstract class CachedFactory<T> {
    private final Map<String, T> cache = new ConcurrentHashMap<>();
    
    public T getInstance(String key) {
        return cache.computeIfAbsent(key, this::createInstance);
    }
    
    protected abstract T createInstance(String key);
    
    public void clearCache() {
        cache.clear();
    }
    
    public int getCacheSize() {
        return cache.size();
    }
}

public class DatabaseConnectionFactory extends CachedFactory<Connection> {
    @Override
    protected Connection createInstance(String connectionString) {
        // Parse connection string and create appropriate connection
        if (connectionString.startsWith("mysql://")) {
            return new MySQLConnection(connectionString);
        } else if (connectionString.startsWith("postgresql://")) {
            return new PostgreSQLConnection(connectionString);
        }
        throw new IllegalArgumentException("Unsupported connection string");
    }
}
```

### 3. Factory Method with Validation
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
        if (!email.contains("@")) {
            throw new IllegalArgumentException("Invalid email format");
        }
    }
    
    @Override
    protected User createInstance(Map<String, Object> parameters) {
        return new User(
            (String) parameters.get("name"),
            (String) parameters.get("email"),
            (String) parameters.get("role")
        );
    }
    
    @Override
    protected void validateInstance(User user) {
        if (user.getName() == null || user.getName().trim().isEmpty()) {
            throw new IllegalStateException("User name cannot be empty");
        }
    }
}
```

## 🎯 Interview Questions & Scenarios

### Q1: "When would you use Factory Method over direct instantiation?"
**Answer:**
- When you don't know the exact type of object to create at compile time
- When you want to delegate object creation to subclasses
- When you need to follow the Open/Closed Principle
- When object creation logic is complex and might change
- When you want to centralize object creation logic

### Q2: "How does Factory Method promote loose coupling?"
**Answer:**
- Client code depends on abstract interfaces, not concrete classes
- Object creation is delegated to factory methods
- New product types can be added without modifying existing client code
- Dependencies are inverted - high-level modules don't depend on low-level modules

### Q3: "What's the difference between Factory Method and Simple Factory?"
**Answer:**
- **Factory Method**: Uses inheritance, subclasses decide what to create, follows Open/Closed principle
- **Simple Factory**: Uses a single class with conditional logic, violates Open/Closed principle but simpler

### Q4: "How would you handle object creation with complex dependencies?"
**Answer:**
```java
public abstract class ServiceFactory {
    protected final DependencyContainer container;
    
    public ServiceFactory(DependencyContainer container) {
        this.container = container;
    }
    
    public final Service createService() {
        Service service = doCreateService();
        injectDependencies(service);
        initializeService(service);
        return service;
    }
    
    protected abstract Service doCreateService();
    
    private void injectDependencies(Service service) {
        container.injectDependencies(service);
    }
    
    private void initializeService(Service service) {
        service.initialize();
    }
}
```

## 🏢 Real-World Applications

### 1. JDBC Driver Manager
```java
// JDBC uses Factory Method pattern
Connection conn = DriverManager.getConnection(url, username, password);
// Different drivers register themselves and create appropriate connections
```

### 2. Spring Framework
```java
// Spring's BeanFactory uses Factory Method pattern
@Component
public class ServiceFactory {
    @Bean
    public EmailService emailService() {
        return new EmailService();
    }
    
    @Bean
    public SmsService smsService() {
        return new SmsService();
    }
}
```

### 3. Java Collections
```java
// Collections.synchronizedList() is a factory method
List<String> syncList = Collections.synchronizedList(new ArrayList<>());
```

### 4. Logging Frameworks
```java
// LoggerFactory in SLF4J
Logger logger = LoggerFactory.getLogger(MyClass.class);
```

## 🚀 Best Practices

### 1. Use Meaningful Names
```java
// Good
public abstract class DocumentParserFactory {
    public abstract DocumentParser createParser();
}

// Bad
public abstract class Factory {
    public abstract Object create();
}
```

### 2. Consider Using Generics
```java
public abstract class GenericFactory<T> {
    public abstract T create();
    
    public List<T> createMultiple(int count) {
        List<T> items = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            items.add(create());
        }
        return items;
    }
}
```

### 3. Provide Default Implementations
```java
public abstract class ConfigurableFactory {
    protected Configuration getDefaultConfiguration() {
        return new DefaultConfiguration();
    }
    
    public abstract Product createProduct();
    
    public Product createProductWithDefaults() {
        Product product = createProduct();
        product.configure(getDefaultConfiguration());
        return product;
    }
}
```

### 4. Handle Errors Gracefully
```java
public abstract class RobustFactory<T> {
    public Optional<T> tryCreate(String type) {
        try {
            return Optional.of(create(type));
        } catch (Exception e) {
            logError("Failed to create instance of type: " + type, e);
            return Optional.empty();
        }
    }
    
    protected abstract T create(String type) throws Exception;
    protected abstract void logError(String message, Exception e);
}
```

### 5. Consider Thread Safety
```java
public abstract class ThreadSafeFactory<T> {
    private final Object lock = new Object();
    private final Map<String, T> cache = new HashMap<>();
    
    public T getInstance(String key) {
        synchronized (lock) {
            return cache.computeIfAbsent(key, this::createInstance);
        }
    }
    
    protected abstract T createInstance(String key);
}
```

## 📊 Performance Considerations

### 1. Caching Strategy
```java
public class PerformantFactory {
    private final ConcurrentHashMap<String, Product> cache = new ConcurrentHashMap<>();
    private final int maxCacheSize;
    
    public PerformantFactory(int maxCacheSize) {
        this.maxCacheSize = maxCacheSize;
    }
    
    public Product getProduct(String type) {
        return cache.computeIfAbsent(type, key -> {
            if (cache.size() >= maxCacheSize) {
                evictOldestEntry();
            }
            return createProduct(key);
        });
    }
    
    private Product createProduct(String type) {
        // Expensive object creation
        return new ConcreteProduct(type);
    }
    
    private void evictOldestEntry() {
        // Simple eviction - in practice, use LRU
        String firstKey = cache.keys().nextElement();
        cache.remove(firstKey);
    }
}
```

### 2. Lazy Initialization
```java
public class LazyFactory {
    private volatile Product product;
    
    public Product getProduct() {
        if (product == null) {
            synchronized (this) {
                if (product == null) {
                    product = createExpensiveProduct();
                }
            }
        }
        return product;
    }
    
    private Product createExpensiveProduct() {
        // Expensive initialization
        return new ExpensiveProduct();
    }
}
```

## 🔄 Alternatives and When to Use Them

### 1. Use Simple Factory When:
- You have a small, stable set of products
- Creation logic is simple
- You don't need extensibility

### 2. Use Abstract Factory When:
- You need to create families of related objects
- You want to ensure consistency among products
- You have multiple product hierarchies

### 3. Use Builder When:
- Object construction is complex
- You have many optional parameters
- You want to create immutable objects

### 4. Use Dependency Injection When:
- You want to invert control completely
- You need sophisticated lifecycle management
- You're using a DI framework

## 🎓 Summary

The Factory Method pattern is a fundamental creational pattern that promotes loose coupling and extensibility. It's particularly useful when:

- You need to delegate object creation to subclasses
- You want to follow the Open/Closed Principle
- Object creation logic might vary or change
- You need to centralize and standardize object creation

**Key Takeaways for SDE Interviews:**
1. Understand the difference between Factory Method and other factory patterns
2. Know when to use Factory Method vs alternatives
3. Be able to implement various factory method variations
4. Understand the trade-offs and performance implications
5. Know real-world examples and applications

**Common Implementation Approaches:**
- Classic inheritance-based factory method
- Parameterized factory methods
- Registry-based factories
- Enum-based factories
- Generic factory methods

The pattern is widely used in frameworks and libraries, making it essential knowledge for senior developers working on extensible and maintainable systems.