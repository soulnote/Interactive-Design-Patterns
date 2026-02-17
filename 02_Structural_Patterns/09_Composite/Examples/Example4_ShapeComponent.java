/**
 * Example 4: Shape Composite
 * Demonstrates composite shapes.
 */

interface Shape {
    void draw();
    void move(int x, int y);
}

class Circle implements Shape {
    public void draw() { System.out.println("Drawing Circle"); }
    public void move(int x, int y) { System.out.println("Moving Circle to " + x + "," + y); }
}

class Rectangle implements Shape {
    public void draw() { System.out.println("Drawing Rectangle"); }
    public void move(int x, int y) { System.out.println("Moving Rectangle to " + x + "," + y); }
}

class CompoundShape implements Shape {
    private java.util.List<Shape> shapes = new java.util.ArrayList<>();
    
    public void add(Shape s) { shapes.add(s); }
    
    public void draw() {
        for (Shape s : shapes) s.draw();
    }
    public void move(int x, int y) {
        for (Shape s : shapes) s.move(x, y);
    }
}

public class Example4_ShapeComponent {
    public static void main(String[] args) {
        CompoundShape group = new CompoundShape();
        group.add(new Circle());
        group.add(new Rectangle());
        group.draw();
        group.move(10, 20);
    }
}
