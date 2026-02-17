# Abstract Factory Pattern - Interview Questions & Answers

## Beginner Level

### Q1: What is the Abstract Factory pattern?
**Answer:** The Abstract Factory pattern provides an interface for creating families of related or dependent objects without specifying their concrete classes. It ensures that products created together are compatible with each other.

### Q2: When should you use Abstract Factory?
**Answer:**
- When you need to create families of related objects
- When you want to ensure consistency among products
- When you need to switch between product families at runtime
- When you have multiple product hierarchies that must work together

### Q3: What are the main components of Abstract Factory?
**Answer:**
1. Abstract Factory - Interface for creating abstract products
2. Concrete Factory - Implements operations to create concrete products
3. Abstract Product - Interface for a product type
4. Concrete Product - Product object created by corresponding factory
5. Client - Uses interfaces declared by Abstract Factory and Abstract Product

## Intermediate Level

### Q4: How does Abstract Factory differ from Factory Method?
**Answer:**
| Aspect | Abstract Factory | Factory Method |
|--------|----------------|----------------|
| Creates | Families of products | Single product |
| Implementation | Composition | Inheritance |
| Factory methods | Multiple | Single |
| Product hierarchies | Multiple | Single |

### Q5: What are the advantages of Abstract Factory?
**Answer:**
- Ensures product consistency
- Isolates concrete implementations from client
- Easy to exchange product families
- Promotes loose coupling

### Q6: What are the disadvantages?
**Answer:**
- Adding new products requires changing all factories
- Can lead to class explosion
- More complex than simple factory patterns
- May be overkill for simple scenarios

## Advanced Level

### Q7: How would you extend Abstract Factory for new products?
**Answer:**
1. Add new abstract product interface
2. Implement concrete products for all existing factories
3. Add new factory method to abstract factory
4. Implement in all concrete factories

### Q8: How does Abstract Factory relate to other patterns?
**Answer:**
- Often uses Factory Method internally
- Can be combined with Singleton for factories
- Works with Builder for complex object construction
- Complementary to Strategy for varying behavior

### Q9: How do you handle runtime factory switching?
**Answer:**
```java
class FactoryRegistry {
    private static Map<String, UIFactory> factories = new HashMap<>();
    
    static {
        factories.put("windows", new WindowsFactory());
        factories.put("mac", new MacFactory());
    }
    
    public static UIFactory getFactory(String type) {
        return factories.get(type);
    }
}
```

### Q10: What are real-world examples of Abstract Factory?
**Answer:**
- JDBC Driver Manager
- Java Swing Look and Feel
- Theme systems in applications
- Cross-platform UI toolkits

## Expert Level

### Q11: How would you implement Abstract Factory with generics?
**Answer:**
```java
interface GenericFactory<P> {
    P create();
}

class ButtonFactory implements GenericFactory<Button> {
    public Button create() { return new WindowsButton(); }
}
```

### Q12: How do you handle product variants in Abstract Factory?
**Answer:**
- Use composition over inheritance
- Implement decorator pattern for product variations
- Use configuration objects for customization
- Apply strategy pattern for behavior variations

### Q13: How does Abstract Factory support Open/Closed Principle?
**Answer:**
- Open for extension: Can add new factories for new product families
- Closed for modification: Existing client code doesn't change when adding new products

### Q14: What are the thread safety considerations?
**Answer:**
- Factory instances should be thread-safe
- Consider using Singleton for factories
- Product creation may need synchronization
- Use immutability where possible

### Q15: How would you test Abstract Factory implementations?
**Answer:**
- Test each concrete factory independently
- Verify product consistency within families
- Test factory switching behavior
- Mock factories for client unit testing
