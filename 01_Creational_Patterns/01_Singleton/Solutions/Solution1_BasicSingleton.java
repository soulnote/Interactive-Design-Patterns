/**
 * Solution 1: Basic Singleton Implementation (Counter)
 * 
 * This solution demonstrates the Bill Pugh Singleton pattern with:
 * - Thread-safe operations using AtomicInteger
 * - Proper validation to prevent negative values
 * - Operation counting for monitoring
 * - Clean, maintainable code structure
 */

import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

public class Counter {
    
    // Thread-safe counter using AtomicInteger
    private final AtomicInteger counter;
    // Track total operations performed
    private final AtomicLong operationCount;
    
    // Private constructor prevents external instantiation
    private Counter() {
        this.counter = new AtomicInteger(0);
        this.operationCount = new AtomicLong(0);
    }
    
    // Bill Pugh Singleton implementation
    // The inner class is loaded only when getInstance() is called (lazy loading)
    // JVM guarantees thread safety during class loading
    private static class SingletonHelper {
        private static final Counter INSTANCE = new Counter();
    }
    
    public static Counter getInstance() {
        return SingletonHelper.INSTANCE;
    }
    
    /**
     * Increment the counter by 1
     * @return the new counter value after increment
     */
    public int increment() {
        operationCount.incrementAndGet();
        return counter.incrementAndGet();
    }
    
    /**
     * Decrement the counter by 1, but prevent going below zero
     * @return the new counter value after decrement (or current value if already zero)
     */
    public int decrement() {
        operationCount.incrementAndGet();
        
        // Use compareAndSet to ensure atomic decrement with validation
        int current;
        int next;
        do {
            current = counter.get();
            if (current == 0) {
                return current; // Don't decrement below zero
            }
            next = current - 1;
        } while (!counter.compareAndSet(current, next));
        
        return next;
    }
    
    /**
     * Get the current counter value
     * @return current counter value
     */
    public int getValue() {
        return counter.get();
    }
    
    /**
     * Reset the counter to zero
     */
    public void reset() {
        operationCount.incrementAndGet();
        counter.set(0);
    }
    
    /**
     * Get the total number of operations performed
     * @return total operation count
     */
    public long getOperationCount() {
        return operationCount.get();
    }
    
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
 * Key Implementation Details:
 * 
 * 1. Bill Pugh Singleton Pattern:
 *    - Uses static inner class for lazy initialization
 *    - JVM handles thread safety during class loading
 *    - No synchronization overhead after initialization
 *    - Memory efficient (instance created only when needed)
 * 
 * 2. Thread Safety:
 *    - AtomicInteger provides lock-free thread-safe operations
 *    - compareAndSet ensures atomic read-modify-write for decrement validation
 *    - AtomicLong for operation counting without synchronization
 * 
 * 3. Validation Logic:
 *    - Decrement method prevents counter from going below zero
 *    - Uses compare-and-set loop to ensure atomicity with validation
 *    - Returns current value if decrement would result in negative
 * 
 * 4. Operation Tracking:
 *    - Every operation (increment, decrement, reset) updates operation count
 *    - Provides monitoring capability for usage statistics
 *    - Thread-safe counting using AtomicLong
 * 
 * 5. Design Benefits:
 *    - Simple and clean API
 *    - High performance with lock-free operations
 *    - Thread-safe without explicit synchronization
 *    - Proper encapsulation with private constructor
 * 
 * Performance Characteristics:
 * - O(1) time complexity for all operations
 * - Lock-free implementation for high concurrency
 * - Minimal memory overhead
 * - No contention points except for CAS operations
 * 
 * Thread Safety Guarantee:
 * - All operations are atomic
 * - No race conditions possible
 * - Consistent state under concurrent access
 * - Memory visibility guaranteed by atomic operations
 */