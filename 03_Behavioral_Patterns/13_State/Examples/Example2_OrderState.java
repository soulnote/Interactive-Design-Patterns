/**
 * Example 2: Order State
 * Demonstrates state pattern with order processing.
 */

interface OrderState {
    void proceed(Order order);
    void cancel(Order order);
}

class NewOrder implements OrderState {
    public void proceed(Order o) { System.out.println("Order confirmed"); o.setState(new Confirmed()); }
    public void cancel(Order o) { System.out.println("Order cancelled"); o.setState(new Cancelled()); }
}

class Confirmed implements OrderState {
    public void proceed(Order o) { System.out.println("Order shipped"); o.setState(new Shipped()); }
    public void cancel(Order o) { System.out.println("Cannot cancel shipped order"); }
}

class Shipped implements OrderState {
    public void proceed(Order o) { System.out.println("Order delivered"); o.setState(new Delivered()); }
    public void cancel(Order o) { System.out.println("Cannot cancel delivered order"); }
}

class Delivered implements OrderState {
    public void proceed(Order o) { System.out.println("Order complete"); }
    public void cancel(Order o) { System.out.println("Cannot cancel completed order"); }
}

class Cancelled implements OrderState {
    public void proceed(Order o) { }
    public void cancel(Order o) { }
}

class Order {
    private OrderState state = new NewOrder();
    public void setState(OrderState s) { state = s; }
    public void proceed() { state.proceed(this); }
    public void cancel() { state.cancel(this); }
}

public class Example2_OrderState {
    public static void main(String[] args) {
        Order order = new Order();
        order.proceed();
        order.proceed();
    }
}
