/**
 * Solution 1: Payment Adapter
 */

// Target interface
interface PaymentProcessor {
    void process(double amount);
}

// Adaptee
class NewPaymentSystem {
    public void makePayment(String card, double amount) {
        System.out.println("Processing $" + amount + " via card: " + card);
    }
}

// Adapter
class PaymentAdapter implements PaymentProcessor {
    private NewPaymentSystem newSystem;
    private String cardNumber;
    
    public PaymentAdapter(String card) {
        this.newSystem = new NewPaymentSystem();
        this.cardNumber = card;
    }
    
    @Override
    public void process(double amount) {
        newSystem.makePayment(cardNumber, amount);
    }
}

// Main
public class Solution1_PaymentAdapter {
    public static void main(String[] args) {
        PaymentProcessor processor = new PaymentAdapter("1234567890123456");
        processor.process(100.00);
    }
}
