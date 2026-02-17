# State Design Pattern Tutorial

## Overview
The State pattern allows an object to alter its behavior when its internal state changes. The object will appear to change its class.

## When to Use
- When object's behavior depends on its state
- When operations have large conditional statements that depend on state

## Structure
- **Context**: Maintains instance of state
- **State**: Interface for encapsulating behavior
- **Concrete States**: Each subclass implements behavior

## Example
```java
interface State { void handle(Context ctx); }

class ConcreteStateA implements State {
    public void handle(Context ctx) { ctx.setState(new ConcreteStateB()); }
}

class Context {
    private State state;
    public void setState(State s) { state = s; }
    public void request() { state.handle(this); }
}
```

## Benefits
1. Simplifies context by moving state-specific code to states
2. Makes state transitions explicit
3. Easier to add new states

## Real-World Uses
- Vending machines
- Order processing
- Document workflows
- Traffic lights
