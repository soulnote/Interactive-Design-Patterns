/**
 * Solution 1: Pizza Builder
 */

import java.util.*;

// Product
class Pizza {
    private String size;
    private String crust;
    private List<String> toppings = new ArrayList<>();
    private double basePrice;
    
    private Pizza(Builder b) {
        this.size = b.size;
        this.crust = b.crust;
        this.toppings = b.toppings;
        this.basePrice = b.basePrice;
    }
    
    public String getSize() { return size; }
    public String getCrust() { return crust; }
    public List<String> getToppings() { return toppings; }
    public double getPrice() { return calculatePrice(); }
    
    private double calculatePrice() {
        double price = basePrice;
        if (size.equals("large")) price += 4;
        else if (size.equals("medium")) price += 2;
        price += toppings.size() * 1.5;
        return price;
    }
    
    @Override
    public String toString() {
        return "Pizza{" + size + ", " + crust + ", toppings=" + toppings + ", price=$" + getPrice() + "}";
    }
    
    static class Builder {
        private String size = "medium";
        private String crust = "regular";
        private List<String> toppings = new ArrayList<>();
        private double basePrice = 8.0;
        
        public Builder size(String size) { this.size = size; return this; }
        public Builder crust(String crust) { this.crust = crust; return this; }
        public Builder addTopping(String topping) { this.toppings.add(topping); return this; }
        public Builder basePrice(double price) { this.basePrice = price; return this; }
        
        public Pizza build() {
            if (toppings.isEmpty()) throw new IllegalStateException("Add at least one topping");
            return new Pizza(this);
        }
    }
}

// Main
public class Solution1_PizzaBuilder {
    public static void main(String[] args) {
        Pizza pizza = new Pizza.Builder()
            .size("large")
            .crust("thin")
            .addTopping("pepperoni")
            .addTopping("mushrooms")
            .addTopping("cheese")
            .build();
        
        System.out.println(pizza);
    }
}
