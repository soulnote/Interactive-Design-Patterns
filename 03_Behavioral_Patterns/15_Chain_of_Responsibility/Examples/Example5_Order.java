/**
 * Example 5: Order Processing Chain
 */

interface OrderHandler {
    void setNext(OrderHandler h);
    void process(String order);
}

abstract class OrderChain implements OrderHandler {
    protected OrderHandler next;
    public void setNext(OrderHandler h) { next = h; }
    public void process(String order) {
        if (next != null) next.process(order);
    }
}

class ValidateOrder extends OrderChain {
    public void process(String order) {
        System.out.println("Validating: " + order);
        super.process(order);
    }
}

class ProcessPayment extends OrderChain {
    public void process(String order) {
        System.out.println("Processing payment: " + order);
        super.process(order);
    }
}

class ShipOrder extends OrderChain {
    public void process(String order) {
        System.out.println("Shipping: " + order);
        super.process(order);
    }
}

public class Example5_Order {
    public static void main(String[] args) {
        OrderHandler chain = new ValidateOrder();
        chain.setNext(new ProcessPayment());
        chain.setNext(new ShipOrder());
        chain.process("Order123");
    }
}
