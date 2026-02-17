/**
 * Example 3: Caching Decorator
 * 
 * Demonstrates adding caching to expensive operations.
 */

interface DataService {
    String getData(String key);
}

class DatabaseService implements DataService {
    @Override
    public String getData(String key) {
        System.out.println("Fetching from database: " + key);
        return "Data for " + key;
    }
}

abstract class DataServiceDecorator implements DataService {
    protected DataService service;
    
    public DataServiceDecorator(DataService s) { this.service = s; }
}

class CachingDecorator extends DataServiceDecorator {
    private java.util.Map<String, String> cache = new java.util.HashMap<>();
    
    public CachingDecorator(DataService s) { super(s); }
    
    @Override
    public String getData(String key) {
        if (cache.containsKey(key)) {
            System.out.println("Cache hit: " + key);
            return cache.get(key);
        }
        String result = service.getData(key);
        cache.put(key, result);
        return result;
    }
}

public class Example3_CachingDecorator {
    public static void main(String[] args) {
        DataService service = new DatabaseService();
        service = new CachingDecorator(service);
        
        System.out.println(service.getData("user:1"));
        System.out.println(service.getData("user:1"));
    }
}
