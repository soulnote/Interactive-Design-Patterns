# Strategy Design Pattern - Complete Tutorial

## 🎯 What is Strategy Pattern?

The Strategy pattern defines a family of algorithms, encapsulates each one, and makes them interchangeable. It lets the algorithm vary independently from clients that use it. The pattern promotes composition over inheritance.

## 🤔 Why Use Strategy Pattern?

### Real-World Scenarios:
- **Payment Processing**: Different payment methods (Credit Card, PayPal, Crypto)
- **Sorting Algorithms**: Different sorting strategies (QuickSort, MergeSort, BubbleSort)
- **Compression**: Different compression algorithms (ZIP, RAR, GZIP)
- **Navigation**: Different route calculation strategies (Fastest, Shortest, Scenic)
- **Pricing**: Different pricing strategies (Regular, Premium, Discount)

### Benefits:
1. **Open/Closed Principle**: Open for extension, closed for modification
2. **Runtime Algorithm Selection**: Can change algorithms at runtime
3. **Eliminates Conditional Statements**: No large if-else or switch statements
4. **Code Reusability**: Algorithms can be reused across different contexts
5. **Easy Testing**: Each strategy can be tested independently

### Drawbacks:
1. **Increased Number of Classes**: More classes to maintain
2. **Client Awareness**: Clients must be aware of different strategies
3. **Communication Overhead**: Extra layer of abstraction

## 🏗️ Implementation Approaches

### 1. Classic Strategy Pattern
```java
interface PaymentStrategy {
    boolean pay(double amount);
}

class CreditCardPayment implements PaymentStrategy {
    private String cardNumber;
    
    public CreditCardPayment(String cardNumber) {
        this.cardNumber = cardNumber;
    }
    
    public boolean pay(double amount) {
        System.out.println("Paid $" + amount + " using Credit Card");
        return true;
    }
}

class PayPalPayment implements PaymentStrategy {
    private String email;
    
    public PayPalPayment(String email) {
        this.email = email;
    }
    
    public boolean pay(double amount) {
        System.out.println("Paid $" + amount + " using PayPal");
        return true;
    }
}

class ShoppingCart {
    private PaymentStrategy paymentStrategy;
    
    public void setPaymentStrategy(PaymentStrategy strategy) {
        this.paymentStrategy = strategy;
    }
    
    public boolean checkout(double amount) {
        return paymentStrategy.pay(amount);
    }
}
```

### 2. Functional Strategy Pattern (Java 8+)
```java
class Calculator {
    public static double calculate(double a, double b, BinaryOperator<Double> strategy) {
        return strategy.apply(a, b);
    }
}

// Usage
double result1 = Calculator.calculate(10, 5, (a, b) -> a + b); // Addition
double result2 = Calculator.calculate(10, 5, (a, b) -> a - b); // Subtraction
double result3 = Calculator.calculate(10, 5, Double::max);     // Maximum
```

### 3. Enum-Based Strategy Pattern
```java
public enum SortingStrategy {
    BUBBLE_SORT {
        public void sort(int[] array) {
            // Bubble sort implementation
            for (int i = 0; i < array.length - 1; i++) {
                for (int j = 0; j < array.length - i - 1; j++) {
                    if (array[j] > array[j + 1]) {
                        int temp = array[j];
                        array[j] = array[j + 1];
                        array[j + 1] = temp;
                    }
                }
            }
        }
    },
    QUICK_SORT {
        public void sort(int[] array) {
            quickSort(array, 0, array.length - 1);
        }
        
        private void quickSort(int[] array, int low, int high) {
            if (low < high) {
                int pi = partition(array, low, high);
                quickSort(array, low, pi - 1);
                quickSort(array, pi + 1, high);
            }
        }
        
        private int partition(int[] array, int low, int high) {
            int pivot = array[high];
            int i = (low - 1);
            
            for (int j = low; j < high; j++) {
                if (array[j] < pivot) {
                    i++;
                    int temp = array[i];
                    array[i] = array[j];
                    array[j] = temp;
                }
            }
            
            int temp = array[i + 1];
            array[i + 1] = array[high];
            array[high] = temp;
            
            return i + 1;
        }
    };
    
    public abstract void sort(int[] array);
}
```

## 🎯 Interview Questions & Best Practices

### Q1: "When would you use Strategy pattern over inheritance?"
**Answer:**
- When you have multiple ways to perform a task
- When you want to avoid large conditional statements
- When algorithms need to be selected at runtime
- When you want to add new algorithms without modifying existing code

### Q2: "What's the difference between Strategy and State patterns?"
**Answer:**
- **Strategy**: Algorithms are independent and interchangeable
- **State**: States are dependent and represent object's internal state
- **Strategy**: Client chooses the strategy
- **State**: Context changes state based on internal logic

### Q3: "How do you handle strategy selection in a large application?"
**Answer:**
```java
class StrategyFactory {
    private static final Map<String, PaymentStrategy> strategies = new HashMap<>();
    
    static {
        strategies.put("credit", new CreditCardPayment("1234"));
        strategies.put("paypal", new PayPalPayment("user@email.com"));
        strategies.put("crypto", new CryptoPayment("wallet123"));
    }
    
    public static PaymentStrategy getStrategy(String type) {
        PaymentStrategy strategy = strategies.get(type.toLowerCase());
        if (strategy == null) {
            throw new IllegalArgumentException("Unknown payment type: " + type);
        }
        return strategy;
    }
}
```

## 🚀 Best Practices

1. **Use interfaces for strategy contracts**
2. **Consider using functional interfaces for simple strategies**
3. **Implement strategy factory for complex selection logic**
4. **Make strategies stateless when possible**
5. **Use dependency injection for strategy selection**
6. **Consider performance implications of strategy switching**

## 📊 Performance Considerations

- Strategy objects can be cached and reused
- Consider using flyweight pattern for stateless strategies
- Functional strategies have less overhead than class-based strategies
- Strategy selection logic should be optimized for frequent calls

## 🎓 Summary

Strategy pattern is essential for creating flexible, maintainable code that can adapt to changing requirements. It promotes good OOP principles and makes code more testable and extensible. Perfect for scenarios where you need to choose between different algorithms or behaviors at runtime.