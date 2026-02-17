/**
 * Example 1: Shape Prototype
 */

abstract class Shape implements Cloneable {
    private int x, y;
    private String color;
    
    public Shape(int x, int y, String color) {
        this.x = x; this.y = y; this.color = color;
    }
    
    public abstract Shape clone();
    
    public int getX() { return x; }
    public void setX(int x) { this.x = x; }
    public int getY() { return y; }
    public void setY(int y) { this.y = y; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
}

class Rectangle extends Shape {
    private int width, height;
    
    public Rectangle(int x, int y, String color, int w, int h) {
        super(x, y, color); width = w; height = h;
    }
    
    public Rectangle clone() {
        return new Rectangle(getX(), getY(), getColor(), width, height);
    }
    
    public int getWidth() { return width; }
    public void setWidth(int w) { width = w; }
    public int getHeight() { return height; }
    public void setHeight(int h) { height = h; }
}

class Circle extends Shape {
    private int radius;
    
    public Circle(int x, int y, String color, int r) {
        super(x, y, color); radius = r;
    }
    
    public Circle clone() {
        return new Circle(getX(), getY(), getColor(), radius);
    }
    
    public int getRadius() { return radius; }
    public void setRadius(int r) { radius = r; }
}

class ShapeCache {
    private static java.util.Map<String, Shape> cache = new java.util.HashMap<>();
    
    static {
        cache.put("rect", new Rectangle(0, 0, "red", 10, 20));
        cache.put("circle", new Circle(0, 0, "blue", 5));
    }
    
    public static Shape getShape(String type) {
        return cache.get(type).clone();
    }
}

public class Example1_ShapePrototype {
    public static void main(String[] args) {
        Shape s1 = ShapeCache.getShape("rect");
        s1.setX(10); s1.setY(20);
        
        Shape s2 = ShapeCache.getShape("rect");
        
        System.out.println("s1: " + s1.getX() + "," + s1.getY());
        System.out.println("s2: " + s2.getX() + "," + s2.getY());
    }
}
