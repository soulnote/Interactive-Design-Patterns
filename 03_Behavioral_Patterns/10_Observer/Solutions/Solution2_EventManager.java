/**
 * Solution 2: Event Manager
 */

import java.util.*;

class EventManager {
    private Map<String, List<Runnable>> listeners = new HashMap<>();
    
    public void subscribe(String event, Runnable handler) {
        listeners.computeIfAbsent(event, k -> new ArrayList<>()).add(handler);
    }
    
    public void unsubscribe(String event, Runnable handler) {
        List<Runnable> l = listeners.get(event);
        if (l != null) l.remove(handler);
    }
    
    public void publish(String event) {
        List<Runnable> l = listeners.get(event);
        if (l != null) for (Runnable r : l) r.run();
    }
}

public class Solution2_EventManager {
    public static void main(String[] args) {
        EventManager em = new EventManager();
        
        em.subscribe("click", () -> System.out.println("Button clicked!"));
        em.subscribe("click", () -> System.out.println("Analytics tracked"));
        
        em.publish("click");
    }
}
