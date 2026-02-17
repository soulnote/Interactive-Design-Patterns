# Template Method Design Pattern Tutorial

## Overview
The Template Method pattern defines the skeleton of an algorithm in a method, deferring some steps to subclasses.

## When to Use
- When you have an algorithm with invariant steps
- When you want to let subclasses redefine certain steps without changing structure

## Structure
- **AbstractClass**: Defines abstract primitive operations, implements template method
- **ConcreteClass**: Implements primitive operations

## Example
```java
abstract class Game {
    void play() {
        initialize();
        startPlay();
        endPlay();
    }
    abstract void initialize();
    abstract void startPlay();
    void endPlay() { System.out.println("Game ended"); }
}
```

## Benefits
1. Code reuse
2. Enforces algorithm structure
3. Flexible customization

## Real-World Uses
- Frameworks
- Data processing
- Build processes
