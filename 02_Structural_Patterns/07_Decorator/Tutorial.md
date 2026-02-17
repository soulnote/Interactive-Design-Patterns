# Decorator Design Pattern - Complete Tutorial

## 🎯 What is Decorator Pattern?

The Decorator pattern attaches additional responsibilities to an object dynamically. It provides a flexible alternative to subclassing for extending functionality.

## 🤔 Why Use Decorator?

### Benefits:
1. **Flexible Extension**: Add responsibilities at runtime
2. **Single Responsibility**: Split monolithic class into smaller modules
3. **Avoid Subclassing**: Extend behavior without inheritance
4. **Combine Behaviors**: Stack multiple decorators

## 🏗️ Implementation

```java
interface DataStream {
    String read();
    void write(String data);
}

class FileStream implements DataStream {
    public String read() { /* read from file */ }
    public void write(String data) { /* write to file */ }
}

class EncryptionStream extends Decorator {
    public String read() { return decrypt(super.read()); }
    public void write(String data) { super.write(encrypt(data)); }
}
```

## 🎓 Summary

Use Decorator when:
- You need to add responsibilities dynamically
- You want to avoid subclassing
- You need to combine multiple behaviors
