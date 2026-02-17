/**
 * Solution 1: Graphics Component
 */

interface Graphic {
    void draw();
}

class Circle implements Graphic {
    public void draw() { System.out.println("Circle"); }
}

class Group implements Graphic {
    private java.util.List<Graphic> graphics = new java.util.ArrayList<>();
    public void add(Graphic g) { graphics.add(g); }
    public void draw() { for (Graphic g : graphics) g.draw(); }
}

public class Solution1_GraphicsComponent {
    public static void main(String[] args) {
        Group g = new Group();
        g.add(new Circle());
        g.add(new Circle());
        g.draw();
    }
}
