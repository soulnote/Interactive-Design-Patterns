# Observer Design Pattern - Complete Tutorial

## 🎯 What is Observer Pattern?

The Observer pattern defines a one-to-many dependency between objects so that when one object changes state, all its dependents are notified and updated automatically. It's also known as the Publish-Subscribe pattern.

## 🤔 Why Use Observer Pattern?

### Real-World Scenarios:
- **Event Management Systems**: GUI events, user interactions
- **Model-View Architecture**: MVC, MVP, MVVM patterns
- **Stock Price Monitoring**: Multiple displays showing same stock data
- **News Subscription**: Multiple subscribers to news feeds
- **Social Media**: Followers getting notified of new posts

### Benefits:
1. **Loose Coupling**: Subject and observers are loosely coupled
2. **Dynamic Relationships**: Can add/remove observers at runtime
3. **Broadcast Communication**: One-to-many communication
4. **Open/Closed Principle**: Can add new observers without modifying subject

### Drawbacks:
1. **Memory Leaks**: Observers not properly removed can cause leaks
2. **Unexpected Updates**: Cascade of updates can be hard to track
3. **Performance**: Many observers can impact performance

## 🏗️ Implementation Approaches

### 1. Classic Observer Pattern
```java
interface Observer {
    void update(String message);
}

interface Subject {
    void attach(Observer observer);
    void detach(Observer observer);
    void notifyObservers();
}

class NewsAgency implements Subject {
    private List<Observer> observers = new ArrayList<>();
    private String news;
    
    public void attach(Observer observer) {
        observers.add(observer);
    }
    
    public void detach(Observer observer) {
        observers.remove(observer);
    }
    
    public void notifyObservers() {
        for (Observer observer : observers) {
            observer.update(news);
        }
    }
    
    public void setNews(String news) {
        this.news = news;
        notifyObservers();
    }
}

class NewsChannel implements Observer {
    private String name;
    
    public NewsChannel(String name) { this.name = name; }
    
    public void update(String news) {
        System.out.println(name + " received news: " + news);
    }
}
```

### 2. Generic Observer Pattern
```java
interface Observer<T> {
    void update(T data);
}

class Observable<T> {
    private List<Observer<T>> observers = new ArrayList<>();
    
    public void addObserver(Observer<T> observer) {
        observers.add(observer);
    }
    
    public void removeObserver(Observer<T> observer) {
        observers.remove(observer);
    }
    
    protected void notifyObservers(T data) {
        for (Observer<T> observer : observers) {
            observer.update(data);
        }
    }
}
```

### 3. Event-Driven Observer
```java
class EventManager {
    private Map<String, List<EventListener>> listeners = new HashMap<>();
    
    public void subscribe(String eventType, EventListener listener) {
        listeners.computeIfAbsent(eventType, k -> new ArrayList<>()).add(listener);
    }
    
    public void unsubscribe(String eventType, EventListener listener) {
        List<EventListener> eventListeners = listeners.get(eventType);
        if (eventListeners != null) {
            eventListeners.remove(listener);
        }
    }
    
    public void notify(String eventType, Object data) {
        List<EventListener> eventListeners = listeners.get(eventType);
        if (eventListeners != null) {
            for (EventListener listener : eventListeners) {
                listener.handle(eventType, data);
            }
        }
    }
}

interface EventListener {
    void handle(String eventType, Object data);
}
```

## 🎯 Interview Questions & Best Practices

### Q1: "How do you prevent memory leaks in Observer pattern?"
**Answer:**
- Use WeakReference for observers
- Provide explicit unsubscribe methods
- Implement automatic cleanup
- Use try-finally blocks for cleanup

### Q2: "How do you handle exceptions in observer notifications?"
**Answer:**
```java
protected void notifyObservers(T data) {
    for (Observer<T> observer : observers) {
        try {
            observer.update(data);
        } catch (Exception e) {
            // Log error but continue with other observers
            logger.error("Observer notification failed", e);
        }
    }
}
```

### Q3: "What's the difference between Observer and Pub-Sub patterns?"
**Answer:**
- **Observer**: Direct reference between subject and observers
- **Pub-Sub**: Indirect communication through message broker
- **Observer**: Synchronous by default
- **Pub-Sub**: Can be asynchronous

## 🚀 Best Practices

1. **Use WeakReference to prevent memory leaks**
2. **Handle exceptions in notifications**
3. **Consider thread safety for concurrent access**
4. **Provide both push and pull notification models**
5. **Use event types for different kinds of notifications**
6. **Implement proper cleanup mechanisms**

## 🎓 Summary

Observer pattern is fundamental for event-driven programming and reactive systems. It enables loose coupling between components and supports dynamic subscription/unsubscription. Essential for GUI frameworks, MVC architectures, and real-time systems.