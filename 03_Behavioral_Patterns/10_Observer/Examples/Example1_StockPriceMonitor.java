/**
 * Example 1: Stock Price Monitoring System
 * Demonstrates Observer pattern for real-time stock price updates
 */

import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

interface StockObserver {
    void update(String symbol, double price, double change);
}

interface StockSubject {
    void addObserver(StockObserver observer);
    void removeObserver(StockObserver observer);
    void notifyObservers(String symbol, double price, double change);
}

class StockPrice implements StockSubserver {
    private final List<StockObserver> observers = new CopyOnWriteArrayList<>();
    private final Map<String, Double> prices = new HashMap<>();
    
    public void addObserver(StockObserver observer) {
        observers.add(observer);
    }
    
    public void removeObserver(StockObserver observer) {
        observers.remove(observer);
    }
    
    public void notifyObservers(String symbol, double price, double change) {
        for (StockObserver observer : observers) {
            try {
                observer.update(symbol, price, change);
            } catch (Exception e) {
                System.err.println("Error notifying observer: " + e.getMessage());
            }
        }
    }
    
    public void updatePrice(String symbol, double newPrice) {
        double oldPrice = prices.getOrDefault(symbol, newPrice);
        double change = newPrice - oldPrice;
        prices.put(symbol, newPrice);
        notifyObservers(symbol, newPrice, change);
    }
    
    public double getPrice(String symbol) {
        return prices.getOrDefault(symbol, 0.0);
    }
}

class StockDisplay implements StockObserver {
    private String name;
    
    public StockDisplay(String name) { this.name = name; }
    
    public void update(String symbol, double price, double change) {
        String changeStr = change >= 0 ? "+" + change : String.valueOf(change);
        System.out.printf("%s Display: %s = $%.2f (%s)%n", name, symbol, price, changeStr);
    }
}

class StockAlert implements StockObserver {
    private String symbol;
    private double threshold;
    private boolean isUpperThreshold;
    
    public StockAlert(String symbol, double threshold, boolean isUpperThreshold) {
        this.symbol = symbol;
        this.threshold = threshold;
        this.isUpperThreshold = isUpperThreshold;
    }
    
    public void update(String symbol, double price, double change) {
        if (!this.symbol.equals(symbol)) return;
        
        if (isUpperThreshold && price >= threshold) {
            System.out.println("ALERT: " + symbol + " reached upper threshold $" + threshold);
        } else if (!isUpperThreshold && price <= threshold) {
            System.out.println("ALERT: " + symbol + " reached lower threshold $" + threshold);
        }
    }
}

public class StockPriceMonitorExample {
    public static void main(String[] args) {
        StockPrice stockPrice = new StockPrice();
        
        // Create observers
        StockDisplay mainDisplay = new StockDisplay("Main");
        StockDisplay mobileDisplay = new StockDisplay("Mobile");
        StockAlert highAlert = new StockAlert("AAPL", 150.0, true);
        StockAlert lowAlert = new StockAlert("AAPL", 140.0, false);
        
        // Subscribe observers
        stockPrice.addObserver(mainDisplay);
        stockPrice.addObserver(mobileDisplay);
        stockPrice.addObserver(highAlert);
        stockPrice.addObserver(lowAlert);
        
        // Simulate price updates
        System.out.println("=== Stock Price Updates ===");
        stockPrice.updatePrice("AAPL", 145.50);
        stockPrice.updatePrice("GOOGL", 2750.25);
        stockPrice.updatePrice("AAPL", 148.75);
        stockPrice.updatePrice("AAPL", 151.00); // Should trigger high alert
        stockPrice.updatePrice("AAPL", 139.50); // Should trigger low alert
        
        // Remove an observer
        stockPrice.removeObserver(mobileDisplay);
        System.out.println("\n=== After removing mobile display ===");
        stockPrice.updatePrice("AAPL", 142.00);
    }
}