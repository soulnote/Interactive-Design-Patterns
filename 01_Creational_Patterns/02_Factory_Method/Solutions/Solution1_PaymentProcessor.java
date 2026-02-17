/**
 * Solution 1: Payment Processing System
 */

interface PaymentProcessor {
    boolean processPayment(double amount);
    String getPaymentMethod();
}

class CreditCardProcessor implements PaymentProcessor {
    private String cardNumber;
    
    public CreditCardProcessor(String cardNumber) { this.cardNumber = cardNumber; }
    
    public boolean processPayment(double amount) {
        if (amount <= 0) return false;
        System.out.println("Processing $" + amount + " via Credit Card ending in " + 
                          cardNumber.substring(cardNumber.length() - 4));
        return true;
    }
    
    public String getPaymentMethod() { return "Credit Card"; }
}

class PayPalProcessor implements PaymentProcessor {
    private String email;
    
    public PayPalProcessor(String email) { this.email = email; }
    
    public boolean processPayment(double amount) {
        if (amount <= 0) return false;
        System.out.println("Processing $" + amount + " via PayPal account: " + email);
        return true;
    }
    
    public String getPaymentMethod() { return "PayPal"; }
}

class CryptoProcessor implements PaymentProcessor {
    private String walletAddress;
    
    public CryptoProcessor(String walletAddress) { this.walletAddress = walletAddress; }
    
    public boolean processPayment(double amount) {
        if (amount <= 0) return false;
        System.out.println("Processing $" + amount + " via Crypto wallet: " + 
                          walletAddress.substring(0, 8) + "...");
        return true;
    }
    
    public String getPaymentMethod() { return "Cryptocurrency"; }
}

abstract class PaymentProcessorFactory {
    public abstract PaymentProcessor createProcessor();
    
    public boolean processTransaction(double amount) {
        PaymentProcessor processor = createProcessor();
        return processor.processPayment(amount);
    }
}

class CreditCardFactory extends PaymentProcessorFactory {
    private String cardNumber;
    
    public CreditCardFactory(String cardNumber) { this.cardNumber = cardNumber; }
    
    public PaymentProcessor createProcessor() {
        return new CreditCardProcessor(cardNumber);
    }
}

class PayPalFactory extends PaymentProcessorFactory {
    private String email;
    
    public PayPalFactory(String email) { this.email = email; }
    
    public PaymentProcessor createProcessor() {
        return new PayPalProcessor(email);
    }
}

class CryptoFactory extends PaymentProcessorFactory {
    private String walletAddress;
    
    public CryptoFactory(String walletAddress) { this.walletAddress = walletAddress; }
    
    public PaymentProcessor createProcessor() {
        return new CryptoProcessor(walletAddress);
    }
}

public class Solution1_PaymentProcessor {
    public static void main(String[] args) {
        PaymentProcessorFactory[] factories = {
            new CreditCardFactory("1234567890123456"),
            new PayPalFactory("user@example.com"),
            new CryptoFactory("1A1zP1eP5QGefi2DMPTfTL5SLmv7DivfNa")
        };
        
        double[] amounts = {100.0, 250.50, -10.0, 0.0, 1000.0};
        
        for (PaymentProcessorFactory factory : factories) {
            for (double amount : amounts) {
                boolean success = factory.processTransaction(amount);
                System.out.println("Transaction " + (success ? "successful" : "failed"));
                System.out.println();
            }
        }
    }
}