/**
 * Example 1: Payment Gateway Adapter
 * Demonstrates Adapter pattern for integrating different payment gateways
 */

import java.util.*;

// Target interface that our application expects
interface PaymentGateway {
    PaymentResult processPayment(PaymentRequest request);
    boolean refund(String transactionId, double amount);
    PaymentStatus getTransactionStatus(String transactionId);
}

// Common classes used by our application
class PaymentRequest {
    private String orderId;
    private double amount;
    private String currency;
    private String customerEmail;
    
    public PaymentRequest(String orderId, double amount, String currency, String customerEmail) {
        this.orderId = orderId;
        this.amount = amount;
        this.currency = currency;
        this.customerEmail = customerEmail;
    }
    
    // Getters
    public String getOrderId() { return orderId; }
    public double getAmount() { return amount; }
    public String getCurrency() { return currency; }
    public String getCustomerEmail() { return customerEmail; }
}

class PaymentResult {
    private boolean success;
    private String transactionId;
    private String message;
    
    public PaymentResult(boolean success, String transactionId, String message) {
        this.success = success;
        this.transactionId = transactionId;
        this.message = message;
    }
    
    // Getters
    public boolean isSuccess() { return success; }
    public String getTransactionId() { return transactionId; }
    public String getMessage() { return message; }
}

enum PaymentStatus {
    PENDING, SUCCESS, FAILED, REFUNDED
}

// Adaptee 1: Stripe Payment Gateway (Third-party library)
class StripePaymentService {
    public StripeResponse charge(StripeChargeRequest request) {
        // Simulate Stripe API call
        System.out.println("Stripe: Processing charge for $" + request.getAmountInCents() / 100.0);
        return new StripeResponse(true, "stripe_" + UUID.randomUUID().toString().substring(0, 8));
    }
    
    public boolean createRefund(String chargeId, int amountInCents) {
        System.out.println("Stripe: Creating refund for charge " + chargeId);
        return true;
    }
    
    public String getChargeStatus(String chargeId) {
        return "succeeded"; // Stripe status format
    }
}

class StripeChargeRequest {
    private int amountInCents;
    private String currency;
    private String customerEmail;
    
    public StripeChargeRequest(int amountInCents, String currency, String customerEmail) {
        this.amountInCents = amountInCents;
        this.currency = currency;
        this.customerEmail = customerEmail;
    }
    
    public int getAmountInCents() { return amountInCents; }
    public String getCurrency() { return currency; }
    public String getCustomerEmail() { return customerEmail; }
}

class StripeResponse {
    private boolean success;
    private String chargeId;
    
    public StripeResponse(boolean success, String chargeId) {
        this.success = success;
        this.chargeId = chargeId;
    }
    
    public boolean isSuccess() { return success; }
    public String getChargeId() { return chargeId; }
}

// Adaptee 2: PayPal Payment Gateway (Different third-party library)
class PayPalPaymentService {
    public PayPalTransaction executePayment(PayPalPaymentInfo paymentInfo) {
        System.out.println("PayPal: Executing payment for $" + paymentInfo.getTotal());
        return new PayPalTransaction("pp_" + UUID.randomUUID().toString().substring(0, 8), "COMPLETED");
    }
    
    public PayPalRefund issueRefund(String transactionId, double amount) {
        System.out.println("PayPal: Issuing refund for transaction " + transactionId);
        return new PayPalRefund(true, "refund_" + UUID.randomUUID().toString().substring(0, 8));
    }
    
    public PayPalTransaction getTransaction(String transactionId) {
        return new PayPalTransaction(transactionId, "COMPLETED");
    }
}

class PayPalPaymentInfo {
    private double total;
    private String currency;
    private String payerEmail;
    
    public PayPalPaymentInfo(double total, String currency, String payerEmail) {
        this.total = total;
        this.currency = currency;
        this.payerEmail = payerEmail;
    }
    
    public double getTotal() { return total; }
    public String getCurrency() { return currency; }
    public String getPayerEmail() { return payerEmail; }
}

class PayPalTransaction {
    private String transactionId;
    private String state;
    
    public PayPalTransaction(String transactionId, String state) {
        this.transactionId = transactionId;
        this.state = state;
    }
    
    public String getTransactionId() { return transactionId; }
    public String getState() { return state; }
}

class PayPalRefund {
    private boolean success;
    private String refundId;
    
    public PayPalRefund(boolean success, String refundId) {
        this.success = success;
        this.refundId = refundId;
    }
    
    public boolean isSuccess() { return success; }
    public String getRefundId() { return refundId; }
}

// Adapter 1: Stripe Adapter
class StripePaymentAdapter implements PaymentGateway {
    private StripePaymentService stripeService;
    
    public StripePaymentAdapter(StripePaymentService stripeService) {
        this.stripeService = stripeService;
    }
    
    public PaymentResult processPayment(PaymentRequest request) {
        try {
            // Convert our request to Stripe format
            StripeChargeRequest stripeRequest = new StripeChargeRequest(
                (int) (request.getAmount() * 100), // Convert to cents
                request.getCurrency(),
                request.getCustomerEmail()
            );
            
            StripeResponse response = stripeService.charge(stripeRequest);
            
            return new PaymentResult(
                response.isSuccess(),
                response.getChargeId(),
                response.isSuccess() ? "Payment successful" : "Payment failed"
            );
        } catch (Exception e) {
            return new PaymentResult(false, null, "Payment processing error: " + e.getMessage());
        }
    }
    
    public boolean refund(String transactionId, double amount) {
        return stripeService.createRefund(transactionId, (int) (amount * 100));
    }
    
    public PaymentStatus getTransactionStatus(String transactionId) {
        String stripeStatus = stripeService.getChargeStatus(transactionId);
        switch (stripeStatus) {
            case "succeeded": return PaymentStatus.SUCCESS;
            case "pending": return PaymentStatus.PENDING;
            case "failed": return PaymentStatus.FAILED;
            default: return PaymentStatus.FAILED;
        }
    }
}

// Adapter 2: PayPal Adapter
class PayPalPaymentAdapter implements PaymentGateway {
    private PayPalPaymentService paypalService;
    
    public PayPalPaymentAdapter(PayPalPaymentService paypalService) {
        this.paypalService = paypalService;
    }
    
    public PaymentResult processPayment(PaymentRequest request) {
        try {
            // Convert our request to PayPal format
            PayPalPaymentInfo paypalInfo = new PayPalPaymentInfo(
                request.getAmount(),
                request.getCurrency(),
                request.getCustomerEmail()
            );
            
            PayPalTransaction transaction = paypalService.executePayment(paypalInfo);
            
            return new PaymentResult(
                "COMPLETED".equals(transaction.getState()),
                transaction.getTransactionId(),
                "COMPLETED".equals(transaction.getState()) ? "Payment successful" : "Payment failed"
            );
        } catch (Exception e) {
            return new PaymentResult(false, null, "Payment processing error: " + e.getMessage());
        }
    }
    
    public boolean refund(String transactionId, double amount) {
        PayPalRefund refund = paypalService.issueRefund(transactionId, amount);
        return refund.isSuccess();
    }
    
    public PaymentStatus getTransactionStatus(String transactionId) {
        PayPalTransaction transaction = paypalService.getTransaction(transactionId);
        switch (transaction.getState()) {
            case "COMPLETED": return PaymentStatus.SUCCESS;
            case "PENDING": return PaymentStatus.PENDING;
            case "FAILED": return PaymentStatus.FAILED;
            case "REFUNDED": return PaymentStatus.REFUNDED;
            default: return PaymentStatus.FAILED;
        }
    }
}

// Client code that uses the unified interface
class PaymentProcessor {
    private PaymentGateway gateway;
    
    public PaymentProcessor(PaymentGateway gateway) {
        this.gateway = gateway;
    }
    
    public void setGateway(PaymentGateway gateway) {
        this.gateway = gateway;
    }
    
    public void processOrder(PaymentRequest request) {
        System.out.println("Processing order: " + request.getOrderId());
        
        PaymentResult result = gateway.processPayment(request);
        
        if (result.isSuccess()) {
            System.out.println("Payment successful! Transaction ID: " + result.getTransactionId());
            
            // Check status
            PaymentStatus status = gateway.getTransactionStatus(result.getTransactionId());
            System.out.println("Transaction status: " + status);
        } else {
            System.out.println("Payment failed: " + result.getMessage());
        }
    }
}

public class PaymentGatewayAdapterExample {
    public static void main(String[] args) {
        // Create payment requests
        PaymentRequest order1 = new PaymentRequest("ORD-001", 99.99, "USD", "customer1@example.com");
        PaymentRequest order2 = new PaymentRequest("ORD-002", 149.50, "USD", "customer2@example.com");
        
        // Create payment processor
        PaymentProcessor processor = new PaymentProcessor(null);
        
        System.out.println("=== Processing with Stripe Gateway ===");
        StripePaymentService stripeService = new StripePaymentService();
        PaymentGateway stripeAdapter = new StripePaymentAdapter(stripeService);
        processor.setGateway(stripeAdapter);
        processor.processOrder(order1);
        
        System.out.println("\n=== Processing with PayPal Gateway ===");
        PayPalPaymentService paypalService = new PayPalPaymentService();
        PaymentGateway paypalAdapter = new PayPalPaymentAdapter(paypalService);
        processor.setGateway(paypalAdapter);
        processor.processOrder(order2);
        
        System.out.println("\n=== Testing Refunds ===");
        boolean stripeRefund = stripeAdapter.refund("stripe_12345", 50.0);
        System.out.println("Stripe refund successful: " + stripeRefund);
        
        boolean paypalRefund = paypalAdapter.refund("pp_67890", 75.0);
        System.out.println("PayPal refund successful: " + paypalRefund);
    }
}