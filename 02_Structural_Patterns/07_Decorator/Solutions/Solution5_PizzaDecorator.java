/**
 * Solution 5: Pizza Decorator
 */

interface Pizza {
    String getDescription();
    double getCost();
}

class PlainPizza implements Pizza {
    @Override
    public String getDescription() { return "Plain Pizza"; }
    @Override
    public double getCost() { return 5.00; }
}

abstract class PizzaDecorator implements Pizza {
    protected Pizza pizza;
    public PizzaDecorator(Pizza p) { this.pizza = p; }
}

class Cheese extends PizzaDecorator {
    public Cheese(Pizza p) { super(p); }
    @Override
    public String getDescription() { return pizza.getDescription() + ", Cheese"; }
    @Override
    public double getCost() { return pizza.getCost() + 1.50; }
}

class Pepperoni extends PizzaDecorator {
    public Pepperoni(Pizza p) { super(p); }
    @Override
    public String getDescription() { return pizza.getDescription() + ", Pepperoni"; }
    @Override
    public double getCost() { return pizza.getCost() + 2.00; }
}

public class Solution5_PizzaDecorator {
    public static void main(String[] args) {
        Pizza pizza = new PlainPizza();
        pizza = new Cheese(pizza);
        pizza = new Pepperoni(pizza);
        System.out.println(pizza.getDescription() + " = $" + pizza.getCost());
    }
}
