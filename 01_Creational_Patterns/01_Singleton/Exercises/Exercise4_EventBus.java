/**
 * Exercise 4: Event Bus Singleton (Expert Level)
 * 
 * PROBLEM STATEMENT:
 * Create a sophisticated Event Bus singleton that:
 * 1. Supports type-safe event publishing and subscription
 * 2. Handles both synchronous and asynchronous event processing
 * 3. Provides event filtering and priority-based processing
 * 4. Includes dead letter queue for failed event processing
 * 5. Supports event replay and audit trail
 * 6. Implements circuit breaker pattern for subscriber failures
 * 7. Provides comprehensive monitoring and metrics
 * 
 * REQUIREMENTS:
 * - Use Bill Pugh Singleton with lazy initialization
 * - Generic event system with type safety
 * - Synchronous and asynchronous event processing
 * - Priority-based event ordering
 * - Subscriber health monitoring with circuit breaker
 * - Event persistence for replay capability
 * - Dead letter queue for failed events
 * - Comprehensive metrics and monitoring
 * - Graceful shutdown with event completion
 * 
 * LEARNING OBJECTIVES:
 * - Master complex Singleton state management
 * - Implement advanced concurrency patterns
 * - Practice generic programming with type safety
 * - Learn circuit breaker and resilience patterns
 * - Understand event-driven architecture patterns
 * 
 * HINTS:
 * - Use ConcurrentHashMap for subscriber management
 * - PriorityBlockingQueue for event ordering
 * - CompletableFuture for async processing
 * - WeakReference for automatic cleanup
 * - Reflection for type-safe event handling
 * - Circuit breaker state machine
 * 
 * EXPECTED OUTPUT:
 * - Demonstrate type-safe event publishing/subscribing
 * - Show priority-based event processing
 * - Display circuit breaker behavior
 * - Prove dead letter queue functionality
 * - Show event replay capability
 * - Display comprehensive metrics
 */

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.*;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.time.LocalDateTime;

public class EventBus {
    
    // Event interface
    public interface Event {
        default int getPriority() { return 5; } // Default priority (1-10, higher = more priority)
        default String getEventId() { return getClass().getSimpleName() + "-" + System.nanoTime(); }
        default LocalDateTime getTimestamp() { return LocalDateTime.now(); }
    }
    
    // Event wrapper with metadata
    public static class EventEnvelope implements Comparable<EventEnvelope> {
        private final Event event;
        private final String eventId;
        private final LocalDateTime timestamp;
        private final int priority;
        private final AtomicInteger retryCount;
        private final long submissionTime;
        
        public EventEnvelope(Event event) {
            this.event = event;
            this.eventId = event.getEventId();
            this.timestamp = event.getTimestamp();
            this.priority = event.getPriority();
            this.retryCount = new AtomicInteger(0);
            this.submissionTime = System.currentTimeMillis();
        }
        
        @Override
        public int compareTo(EventEnvelope other) {
            // Higher priority first, then FIFO for same priority
            int priorityCompare = Integer.compare(other.priority, this.priority);
            return priorityCompare != 0 ? priorityCompare : 
                   Long.compare(this.submissionTime, other.submissionTime);
        }
        
        // Getters
        public Event getEvent() { return event; }
        public String getEventId() { return eventId; }
        public LocalDateTime getTimestamp() { return timestamp; }
        public int getPriority() { return priority; }
        public int getRetryCount() { return retryCount.get(); }
        public int incrementRetryCount() { return retryCount.incrementAndGet(); }
        public long getAge() { return System.currentTimeMillis() - submissionTime; }
    }
    
    // Subscriber interface
    public interface EventSubscriber<T extends Event> {
        void handleEvent(T event) throws Exception;
        default Class<T> getEventType() {
            Type[] genericInterfaces = getClass().getGenericInterfaces();
            for (Type genericInterface : genericInterfaces) {
                if (genericInterface instanceof ParameterizedType) {
                    ParameterizedType parameterizedType = (ParameterizedType) genericInterface;
                    if (parameterizedType.getRawType().equals(EventSubscriber.class)) {
                        @SuppressWarnings("unchecked")
                        Class<T> eventType = (Class<T>) parameterizedType.getActualTypeArguments()[0];
                        return eventType;
                    }
                }
            }
            throw new IllegalStateException("Could not determine event type for subscriber");
        }
        default String getSubscriberId() { return getClass().getSimpleName() + "-" + hashCode(); }
        default Predicate<T> getEventFilter() { return event -> true; } // Accept all events by default
        default boolean isAsync() { return false; } // Synchronous by default
    }
    
    // Circuit breaker for subscriber health
    public static class CircuitBreaker {
        public enum State { CLOSED, OPEN, HALF_OPEN }
        
        private volatile State state = State.CLOSED;
        private final AtomicInteger failureCount = new AtomicInteger(0);
        private final AtomicInteger successCount = new AtomicInteger(0);
        private volatile long lastFailureTime = 0;
        
        private final int failureThreshold;
        private final long timeoutMs;
        private final int halfOpenMaxCalls;
        
        public CircuitBreaker(int failureThreshold, long timeoutMs, int halfOpenMaxCalls) {
            this.failureThreshold = failureThreshold;
            this.timeoutMs = timeoutMs;
            this.halfOpenMaxCalls = halfOpenMaxCalls;
        }
        
        public boolean canExecute() {
            if (state == State.CLOSED) return true;
            if (state == State.OPEN) {
                if (System.currentTimeMillis() - lastFailureTime > timeoutMs) {
                    state = State.HALF_OPEN;
                    successCount.set(0);
                    return true;
                }
                return false;
            }
            // HALF_OPEN state
            return successCount.get() < halfOpenMaxCalls;
        }
        
        public void recordSuccess() {
            if (state == State.HALF_OPEN) {
                if (successCount.incrementAndGet() >= halfOpenMaxCalls) {
                    state = State.CLOSED;
                    failureCount.set(0);
                }
            } else {
                failureCount.set(0);
            }
        }
        
        public void recordFailure() {
            lastFailureTime = System.currentTimeMillis();
            if (failureCount.incrementAndGet() >= failureThreshold) {
                state = State.OPEN;
            }
        }
        
        public State getState() { return state; }
        public int getFailureCount() { return failureCount.get(); }
        public int getSuccessCount() { return successCount.get(); }
    }
    
    // Subscriber wrapper with circuit breaker
    public static class SubscriberWrapper<T extends Event> {
        private final EventSubscriber<T> subscriber;
        private final CircuitBreaker circuitBreaker;
        private final AtomicLong totalEvents = new AtomicLong(0);
        private final AtomicLong successfulEvents = new AtomicLong(0);
        private final AtomicLong failedEvents = new AtomicLong(0);
        
        public SubscriberWrapper(EventSubscriber<T> subscriber) {
            this.subscriber = subscriber;
            this.circuitBreaker = new CircuitBreaker(5, 30000, 3); // 5 failures, 30s timeout, 3 half-open calls
        }
        
        public boolean handleEvent(T event) {
            if (!circuitBreaker.canExecute()) {
                return false; // Circuit breaker is open
            }
            
            totalEvents.incrementAndGet();
            try {
                subscriber.handleEvent(event);
                circuitBreaker.recordSuccess();
                successfulEvents.incrementAndGet();
                return true;
            } catch (Exception e) {
                circuitBreaker.recordFailure();
                failedEvents.incrementAndGet();
                System.err.println("Subscriber " + subscriber.getSubscriberId() + 
                                 " failed to handle event: " + e.getMessage());
                return false;
            }
        }
        
        // Getters
        public EventSubscriber<T> getSubscriber() { return subscriber; }
        public CircuitBreaker getCircuitBreaker() { return circuitBreaker; }
        public long getTotalEvents() { return totalEvents.get(); }
        public long getSuccessfulEvents() { return successfulEvents.get(); }
        public long getFailedEvents() { return failedEvents.get(); }
    }
    
    // Event Bus Statistics
    public static class EventBusStatistics {
        private final long totalEventsPublished;
        private final long totalEventsProcessed;
        private final long totalEventsFailed;
        private final long totalEventsInDeadLetter;
        private final int activeSubscribers;
        private final int queueSize;
        private final Map<String, Long> eventTypeStats;
        private final Map<String, CircuitBreaker.State> subscriberStates;
        
        public EventBusStatistics(long totalEventsPublished, long totalEventsProcessed,
                                long totalEventsFailed, long totalEventsInDeadLetter,
                                int activeSubscribers, int queueSize,
                                Map<String, Long> eventTypeStats,
                                Map<String, CircuitBreaker.State> subscriberStates) {
            this.totalEventsPublished = totalEventsPublished;
            this.totalEventsProcessed = totalEventsProcessed;
            this.totalEventsFailed = totalEventsFailed;
            this.totalEventsInDeadLetter = totalEventsInDeadLetter;
            this.activeSubscribers = activeSubscribers;
            this.queueSize = queueSize;
            this.eventTypeStats = new HashMap<>(eventTypeStats);
            this.subscriberStates = new HashMap<>(subscriberStates);
        }
        
        @Override
        public String toString() {
            return String.format(
                "EventBusStats{published=%d, processed=%d, failed=%d, deadLetter=%d, " +
                "subscribers=%d, queueSize=%d, successRate=%.2f%%}",
                totalEventsPublished, totalEventsProcessed, totalEventsFailed,
                totalEventsInDeadLetter, activeSubscribers, queueSize,
                totalEventsPublished > 0 ? (double) totalEventsProcessed / totalEventsPublished * 100 : 0
            );
        }
        
        // Getters
        public long getTotalEventsPublished() { return totalEventsPublished; }
        public long getTotalEventsProcessed() { return totalEventsProcessed; }
        public long getTotalEventsFailed() { return totalEventsFailed; }
        public long getTotalEventsInDeadLetter() { return totalEventsInDeadLetter; }
        public int getActiveSubscribers() { return activeSubscribers; }
        public int getQueueSize() { return queueSize; }
        public Map<String, Long> getEventTypeStats() { return eventTypeStats; }
        public Map<String, CircuitBreaker.State> getSubscriberStates() { return subscriberStates; }
    }
    
    // TODO: Implement the EventBus singleton class here
    //
    // Your implementation should include:
    // 1. Bill Pugh Singleton pattern
    // 2. ConcurrentHashMap<Class<?>, List<SubscriberWrapper<?>>> for subscribers
    // 3. PriorityBlockingQueue<EventEnvelope> for event queue
    // 4. ExecutorService for async processing
    // 5. Dead letter queue for failed events
    // 6. Event history for replay capability
    // 7. Statistics tracking
    // 8. Methods: subscribe(), unsubscribe(), publish(), publishAsync(), 
    //    replayEvents(), getStatistics(), shutdown()
    
    // STARTER CODE (Remove this comment and implement):
    /*
    private static class EventBusHolder {
        private static final EventBus INSTANCE = new EventBus();
    }
    
    public static EventBus getInstance() {
        return EventBusHolder.INSTANCE;
    }
    
    // Core components
    private final ConcurrentHashMap<Class<?>, List<SubscriberWrapper<?>>> subscribers;
    private final PriorityBlockingQueue<EventEnvelope> eventQueue;
    private final BlockingQueue<EventEnvelope> deadLetterQueue;
    private final List<EventEnvelope> eventHistory;
    
    // Thread pools
    private final ExecutorService syncProcessor;
    private final ExecutorService asyncProcessor;
    private final ScheduledExecutorService maintenanceExecutor;
    
    // Statistics
    private final AtomicLong totalEventsPublished;
    private final AtomicLong totalEventsProcessed;
    private final AtomicLong totalEventsFailed;
    private final ConcurrentHashMap<String, AtomicLong> eventTypeStats;
    
    // Configuration
    private final int maxEventHistorySize;
    private final int maxRetries;
    private volatile boolean isShutdown;
    
    private EventBus() {
        // Initialize all components
        // Start event processing threads
        // Start maintenance tasks
    }
    
    public <T extends Event> void subscribe(EventSubscriber<T> subscriber) {
        // Add subscriber to appropriate event type list
        // Handle generic type resolution
    }
    
    public <T extends Event> void unsubscribe(EventSubscriber<T> subscriber) {
        // Remove subscriber from event type list
    }
    
    public void publish(Event event) {
        // Publish event synchronously
        // Add to queue and process immediately if possible
    }
    
    public CompletableFuture<Void> publishAsync(Event event) {
        // Publish event asynchronously
        // Return CompletableFuture for completion tracking
    }
    
    public void replayEvents(Class<? extends Event> eventType, LocalDateTime since) {
        // Replay events of specific type since given time
    }
    
    public EventBusStatistics getStatistics() {
        // Calculate and return current statistics
    }
    
    public void shutdown() {
        // Graceful shutdown with event completion
    }
    
    private void startEventProcessing() {
        // Start background threads for event processing
    }
    
    private void processEvent(EventEnvelope envelope) {
        // Process single event with all matching subscribers
    }
    
    private void handleFailedEvent(EventEnvelope envelope, Exception error) {
        // Handle event processing failure
        // Retry logic and dead letter queue
    }
    
    private void startMaintenanceTasks() {
        // Start periodic maintenance (cleanup, health checks)
    }
    */
    
    // Example event types for testing
    public static class UserRegisteredEvent implements Event {
        private final String userId;
        private final String email;
        private final LocalDateTime timestamp;
        
        public UserRegisteredEvent(String userId, String email) {
            this.userId = userId;
            this.email = email;
            this.timestamp = LocalDateTime.now();
        }
        
        @Override
        public int getPriority() { return 8; } // High priority
        
        public String getUserId() { return userId; }
        public String getEmail() { return email; }
        public LocalDateTime getTimestamp() { return timestamp; }
    }
    
    public static class OrderPlacedEvent implements Event {
        private final String orderId;
        private final String userId;
        private final double amount;
        
        public OrderPlacedEvent(String orderId, String userId, double amount) {
            this.orderId = orderId;
            this.userId = userId;
            this.amount = amount;
        }
        
        @Override
        public int getPriority() { return 6; } // Medium priority
        
        public String getOrderId() { return orderId; }
        public String getUserId() { return userId; }
        public double getAmount() { return amount; }
    }
    
    public static class SystemMaintenanceEvent implements Event {
        private final String message;
        private final LocalDateTime scheduledTime;
        
        public SystemMaintenanceEvent(String message, LocalDateTime scheduledTime) {
            this.message = message;
            this.scheduledTime = scheduledTime;
        }
        
        @Override
        public int getPriority() { return 3; } // Low priority
        
        public String getMessage() { return message; }
        public LocalDateTime getScheduledTime() { return scheduledTime; }
    }
    
    // Test method - DO NOT MODIFY
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== Event Bus Exercise ===");
        
        EventBus eventBus = EventBus.getInstance();
        
        // Test singleton behavior
        EventBus eventBus2 = EventBus.getInstance();
        System.out.println("Same instance? " + (eventBus == eventBus2));
        
        // Create subscribers
        System.out.println("\n=== Creating Subscribers ===");
        
        // Email notification subscriber
        EventSubscriber<UserRegisteredEvent> emailSubscriber = new EventSubscriber<UserRegisteredEvent>() {
            @Override
            public void handleEvent(UserRegisteredEvent event) throws Exception {
                System.out.println("Sending welcome email to: " + event.getEmail());
                Thread.sleep(100); // Simulate email sending
            }
            
            @Override
            public String getSubscriberId() { return "EmailNotificationService"; }
        };
        
        // Analytics subscriber (async)
        EventSubscriber<UserRegisteredEvent> analyticsSubscriber = new EventSubscriber<UserRegisteredEvent>() {
            @Override
            public void handleEvent(UserRegisteredEvent event) throws Exception {
                System.out.println("Recording user registration analytics for: " + event.getUserId());
                Thread.sleep(50); // Simulate analytics processing
            }
            
            @Override
            public String getSubscriberId() { return "AnalyticsService"; }
            
            @Override
            public boolean isAsync() { return true; }
        };
        
        // Order processing subscriber
        EventSubscriber<OrderPlacedEvent> orderSubscriber = new EventSubscriber<OrderPlacedEvent>() {
            @Override
            public void handleEvent(OrderPlacedEvent event) throws Exception {
                System.out.println("Processing order: " + event.getOrderId() + 
                                 " for $" + event.getAmount());
                Thread.sleep(200); // Simulate order processing
            }
            
            @Override
            public String getSubscriberId() { return "OrderProcessingService"; }
        };
        
        // Failing subscriber for circuit breaker demo
        EventSubscriber<OrderPlacedEvent> failingSubscriber = new EventSubscriber<OrderPlacedEvent>() {
            private final AtomicInteger callCount = new AtomicInteger(0);
            
            @Override
            public void handleEvent(OrderPlacedEvent event) throws Exception {
                int count = callCount.incrementAndGet();
                if (count <= 3) {
                    throw new RuntimeException("Simulated failure " + count);
                }
                System.out.println("Failing subscriber recovered for order: " + event.getOrderId());
            }
            
            @Override
            public String getSubscriberId() { return "FailingService"; }
        };
        
        // Subscribe all subscribers
        eventBus.subscribe(emailSubscriber);
        eventBus.subscribe(analyticsSubscriber);
        eventBus.subscribe(orderSubscriber);
        eventBus.subscribe(failingSubscriber);
        
        // Test basic event publishing
        System.out.println("\n=== Basic Event Publishing ===");
        eventBus.publish(new UserRegisteredEvent("user1", "user1@example.com"));
        eventBus.publish(new UserRegisteredEvent("user2", "user2@example.com"));
        
        Thread.sleep(500); // Wait for async processing
        
        // Test priority-based processing
        System.out.println("\n=== Priority-based Processing ===");
        eventBus.publish(new SystemMaintenanceEvent("Low priority maintenance", LocalDateTime.now()));
        eventBus.publish(new UserRegisteredEvent("user3", "user3@example.com")); // High priority
        eventBus.publish(new OrderPlacedEvent("order1", "user1", 99.99)); // Medium priority
        
        Thread.sleep(1000);
        
        // Test circuit breaker behavior
        System.out.println("\n=== Circuit Breaker Test ===");
        for (int i = 1; i <= 6; i++) {
            eventBus.publish(new OrderPlacedEvent("order" + i, "user1", 50.0 + i));
            Thread.sleep(100);
        }
        
        // Test async publishing
        System.out.println("\n=== Async Publishing Test ===");
        List<CompletableFuture<Void>> futures = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            CompletableFuture<Void> future = eventBus.publishAsync(
                new UserRegisteredEvent("asyncUser" + i, "async" + i + "@example.com"));
            futures.add(future);
        }
        
        // Wait for all async events to complete
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        System.out.println("All async events completed");
        
        // Test concurrent publishing
        System.out.println("\n=== Concurrent Publishing Test ===");
        ExecutorService testExecutor = Executors.newFixedThreadPool(5);
        
        for (int i = 0; i < 20; i++) {
            final int eventId = i;
            testExecutor.submit(() -> {
                eventBus.publish(new OrderPlacedEvent("concurrentOrder" + eventId, 
                                                    "user" + (eventId % 3), 25.0 + eventId));
            });
        }
        
        testExecutor.shutdown();
        testExecutor.awaitTermination(5, TimeUnit.SECONDS);
        
        // Wait for all events to be processed
        Thread.sleep(2000);
        
        // Test event replay
        System.out.println("\n=== Event Replay Test ===");
        LocalDateTime replayFrom = LocalDateTime.now().minusMinutes(1);
        eventBus.replayEvents(UserRegisteredEvent.class, replayFrom);
        
        Thread.sleep(1000);
        
        // Display final statistics
        System.out.println("\n=== Final Statistics ===");
        EventBusStatistics stats = eventBus.getStatistics();
        System.out.println(stats);
        
        System.out.println("\nEvent type breakdown:");
        stats.getEventTypeStats().forEach((type, count) -> 
            System.out.println("  " + type + ": " + count + " events"));
        
        System.out.println("\nSubscriber circuit breaker states:");
        stats.getSubscriberStates().forEach((subscriber, state) -> 
            System.out.println("  " + subscriber + ": " + state));
        
        // Shutdown
        eventBus.shutdown();
        System.out.println("\nEvent Bus shutdown complete");
    }
}

/*
 * EVALUATION CRITERIA:
 * 
 * 1. Correctness (35 points):
 *    - Proper Bill Pugh Singleton implementation
 *    - Type-safe event subscription and publishing
 *    - Priority-based event processing
 *    - Circuit breaker functionality
 *    - Dead letter queue handling
 * 
 * 2. Concurrency (30 points):
 *    - Thread-safe subscriber management
 *    - Proper async event processing
 *    - No race conditions in statistics
 *    - Correct use of concurrent collections
 * 
 * 3. Advanced Features (25 points):
 *    - Event replay functionality
 *    - Comprehensive monitoring and metrics
 *    - Graceful shutdown with event completion
 *    - Circuit breaker pattern implementation
 * 
 * 4. Code Quality (10 points):
 *    - Clean, maintainable code structure
 *    - Proper error handling and recovery
 *    - Good separation of concerns
 * 
 * COMMON MISTAKES TO AVOID:
 * - Type erasure issues with generic events
 * - Race conditions in subscriber lists
 * - Memory leaks in event history
 * - Improper circuit breaker state management
 * - Not handling async processing errors
 * - Resource leaks in shutdown
 * 
 * BONUS CHALLENGES (Optional):
 * 1. Add event batching for performance
 * 2. Implement event persistence to database
 * 3. Add distributed event bus support
 * 4. Implement event transformation pipelines
 * 5. Add rate limiting for event publishing
 */