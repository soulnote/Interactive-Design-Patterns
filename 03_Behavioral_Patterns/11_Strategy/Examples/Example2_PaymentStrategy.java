/**
 * Example 2: Payment Strategy
 */

interface PaymentStrategy {
    void pay(double amount);
}

class CreditCardPayment implements PaymentStrategy {
    private String cardNumber;
    public CreditCardPayment(String card) { cardNumber = card; }
    
    @Override
    public void pay(double amount) {
        System.out.println("Paid $" + amount + " with Credit Card " + cardNumber.substring(cardNumber.length() - 4));
    }
}

class PayPalPayment implements PaymentStrategy {
    private String email;
    public PayPalPayment(String email) { this.email = email; }
    
    @Override
    public void pay(double amount) {
        System.out.println("Paid $" + amount + " via PayPal: " + email);
    }
}

class ShoppingCart {
    private PaymentStrategy strategy;
    
    public void setPaymentStrategy(PaymentStrategy s) { strategy = s; }
    public void checkout(double amount) { strategy.pay(amount); }
}

public class Example2_PaymentStrategy {
    public static void main(String[] args) {
        ShoppingCart cart = new ShoppingCart();
        
        cart.setPaymentStrategy(new CreditCardPayment("1234567890123456"));
        cart.checkout(100);
        
        cart.setPaymentStrategy(new PayPalPayment("user@email.com"));
        cart.checkout(50);
    }
}
