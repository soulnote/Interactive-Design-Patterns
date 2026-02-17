# Chain of Responsibility Design Pattern Tutorial

## Overview
The Chain of Responsibility pattern passes a request along a chain of handlers. Each handler decides to process the request or pass it to the next handler.

## When to Use
- When more than one object may handle a request
- When you want to issue a request to one of several objects without specifying the receiver
- When you want to decouple sender and receivers

## Structure
- **Handler**: Interface for handling requests
- **ConcreteHandler**: Handles requests it is responsible for
- **Client**: Initiates request to a ConcreteHandler

## Example
```java
interface Handler {
    void setNext(Handler h);
    void handle(Request req);
}

class HandlerA implements Handler {
    private Handler next;
    public void setNext(Handler h) { next = h; }
    public void handle(Request req) {
        if (req.canHandle()) process(req);
        else if (next != null) next.handle(req);
    }
}
```

## Benefits
1. Decouples sender and receiver
2. Flexible and dynamic
3. Easy to add new handlers

## Real-World Uses
- Event handling
- Logging frameworks
- Authentication/Authorization
