/**
 * Exercise 1: Basic Singleton Implementation (Beginner Level)
 * 
 * PROBLEM STATEMENT:
 * Create a basic Singleton class called "Counter" that:
 * 1. Maintains a single integer counter value
 * 2. Provides methods to increment, decrement, and get the current value
 * 3. Ensures only one instance exists throughout the application
 * 4. Is thread-safe for concurrent access
 * 
 * REQUIREMENTS:
 * - Use the Bill Pugh Singleton implementation approach
 * - Provide increment(), decrement(), getValue(), and reset() methods
 * - Make it thread-safe without using synchronized methods
 * - Add a method to get the total number of operations performed
 * - Include proper validation (e.g., prevent counter from going below zero)
 * 
 * LEARNING OBJECTIVES:
 * - Understand basic Singleton implementation
 * - Learn Bill Pugh Singleton pattern
 * - Practice thread-safe design without explicit synchronization
 * - Implement basic validation and error handling
 * 
 * HINTS:
 * - Use AtomicInteger for thread-safe counter operations
 * - Bill Pugh pattern uses a static inner class
 * - Consider what should happen when decrement would make counter negative
 * - Think about how to track total operations performed
 * 
 * EXPECTED OUTPUT:
 * When you run the main method, it should demonstrate:
 * - Singleton behavior (same instance)
 * - Thread-safe operations from multiple threads
 * - Proper validation (no negative values)
 * - Operation counting
 */

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class Counter {
    
    // TODO: Implement the Counter singleton class here
    // 
    // Your implementation should include:
    // 1. Private constructor
    // 2. Bill Pugh Singleton pattern with static inner class
    // 3. AtomicInteger for the counter value
    // 4. AtomicLong for operation counting
    // 5. Methods: increment(), decrement(), getValue(), reset(), getOperationCount()
    // 6. Proper validation in decrement() method
    
    // STARTER CODE (Remove this comment and implement):
    /*
    private final AtomicInteger counter;
    private final AtomicLong operationCount;
    
    private Counter() {
        // Initialize your fields here
    }
    
    // Bill Pugh Singleton implementation
    private static class SingletonHelper {
        // Create the singleton instance here
    }
    
    public static Counter getInstance() {
        // Return the singleton instance
    }
    
    public int increment() {
        // Implement increment logic
        // Don't forget to update operation count
    }
    
    public int decrement() {
        // Implement decrement logic with validation
        // Should not allow negative values
        // Don't forget to update operation count
    }
    
    public int getValue() {
        // Return current counter value
    }
    
    public void reset() {
        // Reset counter to zero
        // Don't forget to update operation count
    }
    
    public long getOperationCount() {
        // Return total operations performed
    }
    */
    
    // Test method - DO NOT MODIFY
    public static void main(String[] args) {
        System.out.println("=== Counter Singleton Exercise ===");
        
        // Test singleton behavior
        Counter counter1 = Counter.getInstance();
        Counter counter2 = Counter.getInstance();
        System.out.println("Same instance? " + (counter1 == counter2));
        
        // Test basic operations
        System.out.println("\n=== Basic Operations ===");
        System.out.println("Initial value: " + counter1.getValue());
        System.out.println("After increment: " + counter1.increment());
        System.out.println("After increment: " + counter1.increment());
        System.out.println("After increment: " + counter1.increment());
        System.out.println("After decrement: " + counter1.decrement());
        System.out.println("Current value: " + counter1.getValue());
        System.out.println("Operations performed: " + counter1.getOperationCount());
        
        // Test validation (should not go below zero)
        System.out.println("\n=== Validation Test ===");
        counter1.reset();
        System.out.println("After reset: " + counter1.getValue());
        System.out.println("Trying to decrement from 0: " + counter1.decrement());
        System.out.println("Current value: " + counter1.getValue());
        
        // Test thread safety
        System.out.println("\n=== Thread Safety Test ===");
        counter1.reset();
        
        Thread[] threads = new Thread[10];
        for (int i = 0; i < threads.length; i++) {
            threads[i] = new Thread(() -> {
                Counter threadCounter = Counter.getInstance();
                for (int j = 0; j < 100; j++) {
                    threadCounter.increment();
                    if (j % 10 == 0) {
                        threadCounter.decrement();
                    }
                }
            });
            threads[i].start();
        }
        
        // Wait for all threads to complete
        for (Thread thread : threads) {
            try {
                thread.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }
        
        System.out.println("Final counter value: " + counter1.getValue());
        System.out.println("Total operations: " + counter1.getOperationCount());
        System.out.println("Expected value: " + (10 * 100 - 10 * 10)); // 10 threads * (100 increments - 10 decrements)
    }
}

/*
 * EVALUATION CRITERIA:
 * 
 * 1. Correctness (40 points):
 *    - Proper Bill Pugh Singleton implementation
 *    - All methods work as expected
 *    - Validation prevents negative values
 *    - Operation counting is accurate
 * 
 * 2. Thread Safety (30 points):
 *    - Uses AtomicInteger/AtomicLong appropriately
 *    - No race conditions in concurrent access
 *    - Final counter value matches expected result
 * 
 * 3. Code Quality (20 points):
 *    - Clean, readable code
 *    - Proper error handling
 *    - Good method naming and structure
 * 
 * 4. Understanding (10 points):
 *    - Demonstrates understanding of Singleton pattern
 *    - Proper use of thread-safe operations
 *    - Appropriate validation logic
 * 
 * COMMON MISTAKES TO AVOID:
 * - Using synchronized methods instead of atomic operations
 * - Forgetting to update operation count
 * - Not handling the negative value case properly
 * - Incorrect Bill Pugh implementation
 * - Not making the constructor private
 * 
 * BONUS CHALLENGES (Optional):
 * 1. Add a getStatistics() method that returns min/max values reached
 * 2. Implement a listener pattern for counter change notifications
 * 3. Add persistence to save/load counter state
 * 4. Implement counter with upper bound limit
 */