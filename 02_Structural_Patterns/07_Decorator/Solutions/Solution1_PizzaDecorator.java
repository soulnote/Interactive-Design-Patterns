/**
 * Solution 1: Pizza Decorator
 */

interface Pizza {
    String getDescription();
    double getPrice();
}

class BasicPizza implements Pizza {
    @Override
    public String getDescription() { return "Plain pizza"; }
    @Override
    public double getPrice() { return 5.0; }
}

abstract class PizzaDecorator implements Pizza {
    protected Pizza pizza;
    public PizzaDecorator(Pizza p) { pizza = p; }
}

class CheeseDecorator extends PizzaDecorator {
    public CheeseDecorator(Pizza p) { super(p); }
    @Override
    public String getDescription() { return pizza.getDescription() + ", Cheese"; }
    @Override
    public double getPrice() { return pizza.getPrice() + 1.5; }
}

class PepperoniDecorator extends PizzaDecorator {
    public PepperoniDecorator(Pizza p) { super(p); }
    @Override
    public String getDescription() { return pizza.getDescription() + ", Pepperoni"; }
    @Override
    public double getPrice() { return pizza.getPrice() + 2.0; }
}

public class Solution1_PizzaDecorator {
    public static void main(String[] args) {
        Pizza p = new BasicPizza();
        p = new CheeseDecorator(p);
        p = new PepperoniDecorator(p);
        
        System.out.println(p.getDescription());
        System.out.println("$" + p.getPrice());
    }
}
