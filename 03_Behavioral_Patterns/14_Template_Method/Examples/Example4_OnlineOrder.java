/**
 * Example 4: Online Order Template
 */

abstract class OrderProcessor {
    void process() {
        validate();
        processPayment();
        ship();
    }
    abstract void processPayment();
    void validate() { System.out.println("Validating order..."); }
    void ship() { System.out.println("Shipping order..."); }
}

class DigitalOrder extends OrderProcessor {
    public void processPayment() { System.out.println("Processing digital payment"); }
}

public class Example4_OnlineOrder {
    public static void main(String[] args) {
        new DigitalOrder().process();
    }
}
