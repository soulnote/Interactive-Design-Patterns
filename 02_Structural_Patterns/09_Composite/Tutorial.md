# Composite Design Pattern Tutorial

## Overview
The Composite pattern lets you compose objects into tree structures to represent part-whole hierarchies. It lets clients treat individual objects and compositions uniformly.

## When to Use
- When you want to represent part-whole hierarchies
- When you want clients to ignore the difference between compositions and individual objects

## Structure
- **Component**: Declares interface for objects in composition
- **Leaf**: Represents leaf objects with no children
- **Composite**: Defines behavior for components having children

## Example
```java
interface FileSystem {
    void ls();
}

class File implements FileSystem {
    String name;
    File(String n) { name = n; }
    public void ls() { System.out.println(name); }
}

class Folder implements FileSystem {
    String name;
    List<FileSystem> files = new ArrayList<>();
    void add(FileSystem f) { files.add(f); }
    public void ls() {
        System.out.println(name + "/");
        for (FileSystem f : files) f.ls();
    }
}
```

## Benefits
1. Treat individual and composite objects uniformly
2. Easy to add new component types
3. Simplifies client code

## Real-World Uses
- File systems
- GUI components
- Organization charts
- Menu systems
