/**
 * Exercise 1: Payment Processing System (Beginner Level)
 * 
 * PROBLEM STATEMENT:
 * Create a payment processing system using Factory Method pattern that:
 * 1. Supports different payment methods (CreditCard, PayPal, Crypto)
 * 2. Each payment method has different processing logic
 * 3. Uses Factory Method to create appropriate payment processors
 * 4. Handles payment validation and processing
 * 
 * REQUIREMENTS:
 * - PaymentProcessor interface with processPayment() method
 * - Concrete implementations for each payment type
 * - Abstract PaymentFactory with factory method
 * - Concrete factories for each payment type
 * - Proper error handling and validation
 */

// TODO: Implement the payment processing system
// 
// Your implementation should include:
// 1. PaymentProcessor interface
// 2. CreditCardProcessor, PayPalProcessor, CryptoProcessor classes
// 3. Abstract PaymentProcessorFactory class
// 4. Concrete factory classes for each payment type
// 5. Payment validation logic
// 6. Main method demonstrating usage

public class PaymentProcessorExample {
    public static void main(String[] args) {
        // Test different payment methods
        System.out.println("=== Payment Processing System ===");
        
        // Test cases will be provided here
        // Your implementation should handle these scenarios:
        
        // 1. Process credit card payment
        // 2. Process PayPal payment  
        // 3. Process crypto payment
        // 4. Handle invalid payment amounts
        // 5. Handle payment processing failures
    }
}

/*
 * EVALUATION CRITERIA:
 * 1. Correct Factory Method implementation (40%)
 * 2. Proper inheritance hierarchy (25%)
 * 3. Error handling and validation (20%)
 * 4. Code quality and structure (15%)
 */