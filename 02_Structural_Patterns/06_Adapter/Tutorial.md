# Adapter Design Pattern - Complete Tutorial

## 🎯 What is Adapter Pattern?

The Adapter pattern allows incompatible interfaces to work together. It acts as a bridge between two incompatible interfaces by wrapping an existing class with a new interface. Also known as Wrapper pattern.

## 🤔 Why Use Adapter Pattern?

### Real-World Scenarios:
- **Legacy System Integration**: Integrating old systems with new interfaces
- **Third-Party Library Integration**: Adapting external libraries to your interface
- **Database Drivers**: JDBC adapters for different databases
- **Media Players**: Supporting different audio/video formats
- **Payment Gateways**: Uniform interface for different payment providers

### Benefits:
1. **Reusability**: Reuse existing classes with incompatible interfaces
2. **Separation of Concerns**: Business logic separated from interface conversion
3. **Open/Closed Principle**: Add new adapters without modifying existing code
4. **Legacy Support**: Integrate legacy code without modification

### Drawbacks:
1. **Code Complexity**: Additional layer of abstraction
2. **Performance Overhead**: Extra method calls through adapter
3. **Maintenance**: More classes to maintain

## 🏗️ Implementation Approaches

### 1. Object Adapter (Composition)
```java
// Target interface (what client expects)
interface MediaPlayer {
    void play(String audioType, String fileName);
}

// Adaptee (existing incompatible interface)
class AdvancedMediaPlayer {
    public void playVlc(String fileName) {
        System.out.println("Playing vlc file: " + fileName);
    }
    
    public void playMp4(String fileName) {
        System.out.println("Playing mp4 file: " + fileName);
    }
}

// Adapter
class MediaAdapter implements MediaPlayer {
    private AdvancedMediaPlayer advancedPlayer;
    
    public MediaAdapter(String audioType) {
        if (audioType.equalsIgnoreCase("vlc") || audioType.equalsIgnoreCase("mp4")) {
            advancedPlayer = new AdvancedMediaPlayer();
        }
    }
    
    public void play(String audioType, String fileName) {
        if (audioType.equalsIgnoreCase("vlc")) {
            advancedPlayer.playVlc(fileName);
        } else if (audioType.equalsIgnoreCase("mp4")) {
            advancedPlayer.playMp4(fileName);
        }
    }
}

// Client
class AudioPlayer implements MediaPlayer {
    private MediaAdapter mediaAdapter;
    
    public void play(String audioType, String fileName) {
        if (audioType.equalsIgnoreCase("mp3")) {
            System.out.println("Playing mp3 file: " + fileName);
        } else {
            mediaAdapter = new MediaAdapter(audioType);
            mediaAdapter.play(audioType, fileName);
        }
    }
}
```

### 2. Class Adapter (Inheritance)
```java
// Target interface
interface Target {
    void request();
}

// Adaptee
class Adaptee {
    public void specificRequest() {
        System.out.println("Specific request");
    }
}

// Class Adapter (using inheritance)
class ClassAdapter extends Adaptee implements Target {
    public void request() {
        specificRequest(); // Delegate to inherited method
    }
}
```

### 3. Two-Way Adapter
```java
interface NewInterface {
    void newMethod();
}

interface OldInterface {
    void oldMethod();
}

class TwoWayAdapter implements NewInterface, OldInterface {
    private NewInterface newObject;
    private OldInterface oldObject;
    
    public TwoWayAdapter(NewInterface newObject, OldInterface oldObject) {
        this.newObject = newObject;
        this.oldObject = oldObject;
    }
    
    public void newMethod() {
        newObject.newMethod();
    }
    
    public void oldMethod() {
        oldObject.oldMethod();
    }
}
```

## 🎯 Interview Questions & Best Practices

### Q1: "What's the difference between Adapter and Facade patterns?"
**Answer:**
- **Adapter**: Makes incompatible interfaces compatible, one-to-one mapping
- **Facade**: Provides simplified interface to complex subsystem, one-to-many mapping
- **Adapter**: Structural conversion
- **Facade**: Simplification and unification

### Q2: "When would you use Object Adapter vs Class Adapter?"
**Answer:**
- **Object Adapter**: More flexible, supports composition, can adapt multiple adaptees
- **Class Adapter**: Less flexible, uses inheritance, can override adaptee methods
- **Object Adapter**: Preferred in most cases due to composition over inheritance principle

### Q3: "How do you handle multiple incompatible interfaces?"
**Answer:**
```java
class MultiAdapter implements TargetInterface {
    private AdapteeA adapteeA;
    private AdapteeB adapteeB;
    
    public MultiAdapter(AdapteeA a, AdapteeB b) {
        this.adapteeA = a;
        this.adapteeB = b;
    }
    
    public void targetMethod() {
        // Coordinate calls to multiple adaptees
        adapteeA.methodA();
        adapteeB.methodB();
    }
}
```

## 🚀 Best Practices

1. **Prefer Object Adapter over Class Adapter**
2. **Keep adapter logic simple and focused**
3. **Use interfaces for better flexibility**
4. **Consider performance implications**
5. **Document the adaptation logic clearly**
6. **Handle exceptions appropriately**

## 📊 Performance Considerations

- Adapter adds method call overhead
- Object adapters use more memory (composition)
- Class adapters have less overhead but less flexibility
- Consider caching for expensive adaptations

## 🎓 Summary

Adapter pattern is essential for integrating incompatible systems and libraries. It promotes code reuse and helps maintain clean architecture when dealing with legacy systems or third-party components. The pattern is widely used in frameworks and libraries for providing unified interfaces.