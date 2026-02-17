/**
 * Example 4: Order Processing Facade
 * 
 * Simplifies complex order processing.
 */

class Inventory { boolean check(String item) { return true; } void reserve(String item) { } }
class Payment { boolean process(double amount) { return true; } }
class Shipping { void ship(String address) { } void track() { } }
class Notification { void send(String msg) { } }

class OrderFacade {
    private Inventory inventory;
    private Payment payment;
    private Shipping shipping;
    private Notification notification;
    
    public OrderFacade() {
        this.inventory = new Inventory();
        this.payment = new Payment();
        this.shipping = new Shipping();
        this.notification = new Notification();
    }
    
    public void placeOrder(String item, double amount, String address) {
        System.out.println("=== Processing Order ===");
        if (inventory.check(item)) {
            inventory.reserve(item);
            if (payment.process(amount)) {
                shipping.ship(address);
                notification.send("Order shipped!");
            }
        }
    }
}

public class Example4_OrderFacade {
    public static void main(String[] args) {
        OrderFacade order = new OrderFacade();
        order.placeOrder("Laptop", 999.99, "123 Main St");
    }
}
