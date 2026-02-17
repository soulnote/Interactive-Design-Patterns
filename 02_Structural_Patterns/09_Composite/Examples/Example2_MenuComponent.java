/**
 * Example 2: Menu Composite
 * Demonstrates menu and menu item hierarchy.
 */

interface MenuItemComponent {
    void display(int depth);
}

class MenuItem implements MenuItemComponent {
    private String name;
    
    public MenuItem(String name) { this.name = name; }
    
    @Override
    public void display(int depth) {
        System.out.println("- ".repeat(depth) + name);
    }
}

class Menu implements MenuItemComponent {
    private String name;
    private java.util.List<MenuItemComponent> items = new java.util.ArrayList<>();
    
    public Menu(String name) { this.name = name; }
    
    public void add(MenuItemComponent item) { items.add(item); }
    
    @Override
    public void display(int depth) {
        System.out.println("+ ".repeat(depth) + "[" + name + "]");
        for (MenuItemComponent item : items) {
            item.display(depth + 1);
        }
    }
}

public class Example2_MenuComponent {
    public static void main(String[] args) {
        Menu fileMenu = new Menu("File");
        fileMenu.add(new MenuItem("New"));
        fileMenu.add(new MenuItem("Open"));
        
        Menu editMenu = new Menu("Edit");
        editMenu.add(new MenuItem("Cut"));
        editMenu.add(new MenuItem("Paste"));
        
        Menu mainMenu = new Menu("Main");
        mainMenu.add(fileMenu);
        mainMenu.add(editMenu);
        
        mainMenu.display(0);
    }
}
