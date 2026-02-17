# Builder Design Pattern - Complete Tutorial

## 🎯 What is Builder Pattern?

The Builder pattern constructs complex objects step by step. It allows you to produce different types and representations of an object using the same construction code. The pattern separates the construction of a complex object from its representation.

## 🤔 Why Use Builder Pattern?

### Real-World Scenarios:
- **SQL Query Builder**: Building complex SQL queries with optional clauses
- **HTTP Request Builder**: Creating HTTP requests with optional headers, parameters
- **Configuration Objects**: Building configuration with many optional parameters
- **UI Components**: Creating complex UI elements with various properties
- **Test Data Builders**: Creating test objects with specific configurations

### Benefits:
1. **Readable Code**: Method chaining makes code more readable
2. **Immutable Objects**: Can create immutable objects easily
3. **Optional Parameters**: Handle many optional parameters elegantly
4. **Validation**: Validate object state before creation
5. **Flexible Construction**: Different representations of the same object

### Drawbacks:
1. **Code Duplication**: Builder class duplicates object fields
2. **Increased Complexity**: More classes to maintain
3. **Memory Overhead**: Additional builder objects

## 🏗️ Implementation Approaches

### 1. Classic Builder Pattern
```java
public class Computer {
    private final String cpu;
    private final String ram;
    private final String storage;
    private final String gpu;
    private final boolean hasWifi;
    
    private Computer(Builder builder) {
        this.cpu = builder.cpu;
        this.ram = builder.ram;
        this.storage = builder.storage;
        this.gpu = builder.gpu;
        this.hasWifi = builder.hasWifi;
    }
    
    public static class Builder {
        private String cpu;
        private String ram;
        private String storage;
        private String gpu = "Integrated";
        private boolean hasWifi = true;
        
        public Builder cpu(String cpu) { this.cpu = cpu; return this; }
        public Builder ram(String ram) { this.ram = ram; return this; }
        public Builder storage(String storage) { this.storage = storage; return this; }
        public Builder gpu(String gpu) { this.gpu = gpu; return this; }
        public Builder hasWifi(boolean hasWifi) { this.hasWifi = hasWifi; return this; }
        
        public Computer build() {
            if (cpu == null || ram == null || storage == null) {
                throw new IllegalStateException("CPU, RAM, and Storage are required");
            }
            return new Computer(this);
        }
    }
}
```

### 2. Fluent Interface Builder
```java
public class HttpRequest {
    private final String url;
    private final String method;
    private final Map<String, String> headers;
    private final String body;
    
    private HttpRequest(Builder builder) {
        this.url = builder.url;
        this.method = builder.method;
        this.headers = Collections.unmodifiableMap(builder.headers);
        this.body = builder.body;
    }
    
    public static Builder newBuilder() {
        return new Builder();
    }
    
    public static class Builder {
        private String url;
        private String method = "GET";
        private Map<String, String> headers = new HashMap<>();
        private String body;
        
        public Builder url(String url) { this.url = url; return this; }
        public Builder method(String method) { this.method = method; return this; }
        public Builder header(String key, String value) { 
            this.headers.put(key, value); 
            return this; 
        }
        public Builder body(String body) { this.body = body; return this; }
        
        public HttpRequest build() {
            Objects.requireNonNull(url, "URL is required");
            return new HttpRequest(this);
        }
    }
}
```

### 3. Step Builder Pattern
```java
public class DatabaseConnection {
    private final String host;
    private final int port;
    private final String database;
    private final String username;
    private final String password;
    
    private DatabaseConnection(Builder builder) {
        this.host = builder.host;
        this.port = builder.port;
        this.database = builder.database;
        this.username = builder.username;
        this.password = builder.password;
    }
    
    public static HostStep newBuilder() {
        return new Builder();
    }
    
    public interface HostStep {
        PortStep host(String host);
    }
    
    public interface PortStep {
        DatabaseStep port(int port);
    }
    
    public interface DatabaseStep {
        UsernameStep database(String database);
    }
    
    public interface UsernameStep {
        PasswordStep username(String username);
    }
    
    public interface PasswordStep {
        BuildStep password(String password);
    }
    
    public interface BuildStep {
        DatabaseConnection build();
    }
    
    private static class Builder implements HostStep, PortStep, DatabaseStep, 
                                          UsernameStep, PasswordStep, BuildStep {
        private String host;
        private int port;
        private String database;
        private String username;
        private String password;
        
        public PortStep host(String host) { this.host = host; return this; }
        public DatabaseStep port(int port) { this.port = port; return this; }
        public UsernameStep database(String database) { this.database = database; return this; }
        public PasswordStep username(String username) { this.username = username; return this; }
        public BuildStep password(String password) { this.password = password; return this; }
        
        public DatabaseConnection build() {
            return new DatabaseConnection(this);
        }
    }
}
```

## 🎯 Interview Questions & Best Practices

### Q1: "When would you use Builder pattern over constructor?"
**Answer:**
- When you have more than 4-5 parameters
- When many parameters are optional
- When you want to create immutable objects
- When parameter validation is complex
- When you need different representations of the same object

### Q2: "What's the difference between Builder and Factory patterns?"
**Answer:**
- **Builder**: Constructs complex objects step by step, focuses on how to build
- **Factory**: Creates objects in one step, focuses on what to build
- **Builder**: Same construction process, different representations
- **Factory**: Different construction processes, same interface

### Q3: "How do you ensure thread safety in Builder pattern?"
**Answer:**
```java
public class ThreadSafeBuilder {
    public static class Builder {
        private final Object lock = new Object();
        private String field1;
        private String field2;
        
        public Builder field1(String field1) {
            synchronized (lock) {
                this.field1 = field1;
                return this;
            }
        }
        
        public Builder field2(String field2) {
            synchronized (lock) {
                this.field2 = field2;
                return this;
            }
        }
        
        public ThreadSafeBuilder build() {
            synchronized (lock) {
                return new ThreadSafeBuilder(this);
            }
        }
    }
}
```

## 🚀 Best Practices

1. **Make the built object immutable**
2. **Validate in the build() method**
3. **Use method chaining for fluent interface**
4. **Provide sensible defaults**
5. **Consider using static factory methods**
6. **Make builder reusable if needed**

## 📊 Performance Considerations

- Builder objects create temporary overhead
- Method chaining can impact performance in tight loops
- Consider object pooling for frequently used builders
- Immutable objects are thread-safe but use more memory

## 🎓 Summary

Builder pattern is essential for creating complex objects with many parameters. It provides a clean, readable way to construct objects while maintaining immutability and validation. Perfect for configuration objects, API builders, and test data creation.