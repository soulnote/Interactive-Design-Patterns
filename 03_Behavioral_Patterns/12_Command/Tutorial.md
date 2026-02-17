# Command Design Pattern Tutorial

## Overview
The Command pattern encapsulates a request as an object, allowing parameterization of clients with different requests, queue or log requests, and support undoable operations.

## When to Use
- When you want to parameterize objects with an action to perform
- When you want to queue, specify, and execute requests at different times
- When you need support for undo/redo operations

## Structure
- **Command**: Declares interface for executing operation
- **ConcreteCommand**: Binds receiver to action, implements execute()
- **Invoker**: Asks command to carry out request
- **Receiver**: Knows how to perform operations

## Example
```java
interface Command { void execute(); }

class Light { void on() { } void off() { } }

class LightOnCommand implements Command {
    private Light light;
    LightOnCommand(Light l) { light = l; }
    public void execute() { light.on(); }
}

class RemoteControl {
    private Command command;
    void setCommand(Command c) { command = c; }
    void pressButton() { command.execute(); }
}
```

## Benefits
1. Decouples invoker from receiver
2. Supports undo/redo
3. Easy to add new commands

## Real-World Uses
- GUI buttons and menu items
- Transaction management
- Macro recording
- Task scheduling
