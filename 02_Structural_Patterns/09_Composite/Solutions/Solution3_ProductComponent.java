/**
 * Solution 3: Product Component
 */

interface ProductItem {
    void display();
}

class Product implements ProductItem {
    private String name;
    public Product(String n) { name = n; }
    public void display() { System.out.println("Product: " + name); }
}

class Category implements ProductItem {
    private String name;
    private java.util.List<ProductItem> items = new java.util.ArrayList<>();
    public Category(String n) { name = n; }
    public void add(ProductItem i) { items.add(i); }
    public void display() {
        System.out.println("Category: " + name);
        for (ProductItem i : items) i.display();
    }
}

public class Solution3_ProductComponent {
    public static void main(String[] args) {
        Category electronics = new Category("Electronics");
        electronics.add(new Product("Laptop"));
        electronics.add(new Product("Phone"));
        electronics.display();
    }
}
