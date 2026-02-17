# Singleton Design Pattern - Complete Tutorial

## 🎯 What is Singleton Pattern?

The Singleton pattern ensures that a class has only one instance throughout the application lifecycle and provides a global point of access to that instance. It's one of the most commonly asked patterns in SDE interviews.

## 🤔 Why Use Singleton?

### Real-World Scenarios:
- **Database Connection Pool**: Only one pool should manage all connections
- **Logger**: Single logging instance across the application
- **Configuration Manager**: One source of truth for app settings
- **Cache Manager**: Single cache instance to avoid memory duplication
- **Thread Pool**: One pool to manage all threads efficiently

### Benefits:
1. **Memory Efficiency**: Only one instance exists
2. **Global Access**: Easy access from anywhere in the application
3. **Lazy Initialization**: Create instance only when needed
4. **Thread Safety**: Can be made thread-safe for concurrent access

### Drawbacks:
1. **Global State**: Can make testing difficult
2. **Hidden Dependencies**: Classes using singleton have hidden dependencies
3. **Scalability Issues**: Can become bottleneck in multi-threaded environments
4. **Violates Single Responsibility**: Class manages both its functionality and instance creation

## 🏗️ Implementation Approaches

### 1. Eager Initialization (Thread-Safe but Wasteful)
```java
public class EagerSingleton {
    // Instance created at class loading time
    private static final EagerSingleton INSTANCE = new EagerSingleton();
    
    private EagerSingleton() {
        // Private constructor prevents instantiation
    }
    
    public static EagerSingleton getInstance() {
        return INSTANCE;
    }
}
```

**Pros**: Thread-safe, simple
**Cons**: Instance created even if never used, no lazy loading

### 2. Lazy Initialization (Not Thread-Safe)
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

**Pros**: Lazy loading, memory efficient
**Cons**: Not thread-safe, can create multiple instances in multi-threaded environment

### 3. Thread-Safe Lazy Initialization (Synchronized Method)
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

**Pros**: Thread-safe, lazy loading
**Cons**: Performance overhead due to synchronization on every call

### 4. Double-Checked Locking (Optimized Thread-Safe)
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

**Pros**: Thread-safe, lazy loading, better performance than synchronized method
**Cons**: Complex implementation, requires volatile keyword

### 5. Bill Pugh Solution (Initialization-on-Demand Holder)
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

**Pros**: Thread-safe, lazy loading, no synchronization overhead, simple
**Cons**: None significant - this is the recommended approach

### 6. Enum Singleton (Best for Simple Cases)
```java
public enum EnumSingleton {
    INSTANCE;
    
    public void doSomething() {
        // Your singleton logic here
    }
}
```

**Pros**: Thread-safe, serialization-safe, reflection-proof, concise
**Cons**: Less flexible, not suitable for inheritance

## 🔒 Thread Safety Deep Dive

### The Problem with Lazy Initialization:
```java
// Thread 1 and Thread 2 can both see instance as null
// and create separate instances
if (instance == null) {  // Both threads pass this check
    instance = new LazySingleton();  // Two instances created!
}
```

### Why Double-Checked Locking Works:
```java
if (instance == null) {  // First check (no synchronization)
    synchronized (DoubleCheckedSingleton.class) {
        if (instance == null) {  // Second check (synchronized)
            instance = new DoubleCheckedSingleton();
        }
    }
}
```

### Why volatile is Necessary:
Without `volatile`, the JVM might reorder instructions, causing another thread to see a partially constructed object.

## 🧪 Breaking Singleton Pattern

### 1. Reflection Attack:
```java
Constructor<Singleton> constructor = Singleton.class.getDeclaredConstructor();
constructor.setAccessible(true);
Singleton instance1 = constructor.newInstance();
Singleton instance2 = constructor.newInstance();
// Now we have two instances!
```

**Defense**: Throw exception in constructor if instance already exists:
```java
private Singleton() {
    if (instance != null) {
        throw new RuntimeException("Use getInstance() method to create instance");
    }
}
```

### 2. Serialization Attack:
```java
// Serialize and deserialize creates new instance
ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream("singleton.ser"));
oos.writeObject(singleton);

ObjectInputStream ois = new ObjectInputStream(new FileInputStream("singleton.ser"));
Singleton deserializedSingleton = (Singleton) ois.readObject();
// deserializedSingleton != singleton
```

**Defense**: Implement `readResolve()` method:
```java
protected Object readResolve() {
    return getInstance();
}
```

### 3. Cloning Attack:
**Defense**: Override clone() method:
```java
@Override
protected Object clone() throws CloneNotSupportedException {
    throw new CloneNotSupportedException("Cloning of singleton is not allowed");
}
```

## 🎯 Interview Questions & Answers

### Q1: "Why not just use static methods instead of Singleton?"
**Answer**: 
- Static methods can't implement interfaces or extend classes
- No lazy initialization with static methods
- Singleton can be passed as parameter, static class cannot
- Singleton can be serialized, static class cannot
- Better testability with Singleton (can be mocked)

### Q2: "How do you make Singleton thread-safe?"
**Answer**: Multiple approaches:
1. Eager initialization (thread-safe by default)
2. Synchronized method (performance overhead)
3. Double-checked locking with volatile
4. Bill Pugh solution (recommended)
5. Enum singleton

### Q3: "What are the problems with Singleton?"
**Answer**:
- Global state makes unit testing difficult
- Hidden dependencies
- Violates Single Responsibility Principle
- Can become bottleneck in multi-threaded applications
- Difficult to extend or modify

### Q4: "How do you test a class that uses Singleton?"
**Answer**:
- Use dependency injection instead of direct Singleton access
- Create interfaces for Singletons to enable mocking
- Use factory methods to create testable instances
- Reset Singleton state between tests (if possible)

## 🏢 Real-World Applications

### 1. Spring Framework
Spring's ApplicationContext is essentially a Singleton that manages all beans.

### 2. Java Runtime
`Runtime.getRuntime()` returns a Singleton instance.

### 3. Desktop Applications
Window managers, print spoolers, and device drivers often use Singleton.

### 4. Web Applications
Session managers, connection pools, and caches frequently implement Singleton.

## 🚀 Best Practices

1. **Use Bill Pugh Solution** for most cases
2. **Use Enum Singleton** for simple cases without inheritance
3. **Always make constructor private**
4. **Handle serialization properly** if needed
5. **Consider using Dependency Injection** instead of Singleton
6. **Document thread-safety guarantees**
7. **Provide clear getInstance() method**
8. **Consider lazy vs eager initialization** based on use case

## 🔄 Alternatives to Singleton

### 1. Dependency Injection
```java
@Component
public class DatabaseService {
    // Spring manages this as singleton
}
```

### 2. Factory Pattern
```java
public class ConnectionFactory {
    public static Connection getConnection() {
        // Return connection from pool
    }
}
```

### 3. Registry Pattern
```java
public class ServiceRegistry {
    private static Map<String, Object> services = new HashMap<>();
    
    public static void register(String name, Object service) {
        services.put(name, service);
    }
    
    public static Object getService(String name) {
        return services.get(name);
    }
}
```

## 📊 Performance Considerations

### Memory Usage:
- Eager: Higher initial memory usage
- Lazy: Lower initial memory, but synchronization overhead

### CPU Usage:
- Synchronized method: High overhead on every call
- Double-checked locking: Low overhead after initialization
- Bill Pugh: No synchronization overhead

### Scalability:
- Single instance can become bottleneck
- Consider using object pools for better scalability

## 🎓 Summary

The Singleton pattern is fundamental but should be used judiciously. While it solves the problem of ensuring single instance creation, it introduces global state and can make testing difficult. Modern applications often prefer dependency injection frameworks over direct Singleton usage.

**Key Takeaways for SDE Interviews:**
1. Know multiple implementation approaches and their trade-offs
2. Understand thread-safety implications
3. Be aware of ways to break Singleton and how to prevent them
4. Know when NOT to use Singleton
5. Understand alternatives like dependency injection

**Recommended Implementation**: Bill Pugh Solution for most cases, Enum Singleton for simple scenarios.