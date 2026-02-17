/**
 * Solution 2: Shopping Cart Command
 */

interface Command { void execute(); void undo(); }

class Cart {
    private java.util.List<String> items = new java.util.ArrayList<>();
    public void add(String item) { items.add(item); }
    public void remove(String item) { items.remove(item); }
    public void show() { System.out.println(items); }
}

class AddItem implements Command {
    private Cart cart; private String item;
    public AddItem(Cart c, String i) { cart = c; item = i; }
    public void execute() { cart.add(item); }
    public void undo() { cart.remove(item); }
}

public class Solution2_ShoppingCartCommand {
    public static void main(String[] args) {
        Cart cart = new Cart();
        Command cmd = new AddItem(cart, "Book");
        cmd.execute();
        cart.show();
        cmd.undo();
        cart.show();
    }
}
