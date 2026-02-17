/**
 * Solution 1: Order Notification System
 */

import java.util.*;

interface Observer {
    void update(String orderId, String status);
}

class OrderSystem {
    private List<Observer> observers = new ArrayList<>();
    
    public void addObserver(Observer o) { observers.add(o); }
    public void removeObserver(Observer o) { observers.remove(o); }
    
    public void updateOrder(String orderId, String status) {
        System.out.println("Order " + orderId + " status: " + status);
        for (Observer o : observers) o.update(orderId, status);
    }
}

class EmailNotifier implements Observer {
    @Override
    public void update(String orderId, String status) {
        System.out.println("[Email] Order " + orderId + " is " + status);
    }
}

class SMSNotifier implements Observer {
    @Override
    public void update(String orderId, String status) {
        System.out.println("[SMS] Order " + orderId + " is " + status);
    }
}

public class Solution1_OrderNotification {
    public static void main(String[] args) {
        OrderSystem system = new OrderSystem();
        system.addObserver(new EmailNotifier());
        system.addObserver(new SMSNotifier());
        
        system.updateOrder("ORD-001", "Shipped");
        system.updateOrder("ORD-002", "Delivered");
    }
}
