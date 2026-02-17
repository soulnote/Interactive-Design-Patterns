# Facade Design Pattern Tutorial

## Overview
The Facade pattern provides a simplified interface to a complex subsystem. It hides the complexity of underlying systems and provides a unified interface to the client.

## When to Use
- When you need a simple interface to a complex subsystem
- When there are many dependencies between clients and implementation classes
- When you want to layer your subsystems

## Structure
- **Facade**: Knows which subsystem classes to use to fulfill client requests
- **Subsystem Classes**: Implement subsystem functionality, handle work assigned by Facade

## Example
```java
class CPU { void freeze() { } void jump(long pos) { } void execute() { } }
class Memory { void load(long pos, byte[] data) { } }
class HardDrive { byte[] read(long lba, int size) { return null; } }

class ComputerFacade {
    private CPU cpu = new CPU();
    private Memory memory = new Memory();
    private HardDrive hd = new HardDrive();
    
    public void start() {
        cpu.freeze();
        memory.load(0, hd.read(0, 1024));
        cpu.jump(0);
        cpu.execute();
    }
}
```

## Benefits
1. Simplifies client code
2. Promotes weak coupling
3. Layers subsystems

## Real-World Uses
- Home automation remotes
- GUI frameworks
- API gateways
