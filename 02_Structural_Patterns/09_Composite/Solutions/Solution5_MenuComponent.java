/**
 * Solution 5: Menu Component
 */

interface MenuItem {
    void display();
}

class MenuEntry implements MenuItem {
    private String name;
    public MenuEntry(String n) { name = n; }
    public void display() { System.out.println("- " + name); }
}

class MenuCategory implements MenuItem {
    private String name;
    private java.util.List<MenuItem> items = new java.util.ArrayList<>();
    public MenuCategory(String n) { name = n; }
    public void add(MenuItem i) { items.add(i); }
    public void display() {
        System.out.println("+ " + name);
        for (MenuItem i : items) i.display();
    }
}

public class Solution5_MenuComponent {
    public static void main(String[] args) {
        MenuCategory dinner = new MenuCategory("Dinner");
        dinner.add(new MenuEntry("Pizza"));
        dinner.add(new MenuEntry("Pasta"));
        dinner.display();
    }
}
