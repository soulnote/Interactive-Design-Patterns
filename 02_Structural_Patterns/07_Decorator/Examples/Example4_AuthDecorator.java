/**
 * Example 4: Authentication Decorator
 * 
 * Demonstrates adding authentication to operations.
 */

interface WebService {
    String get(String page);
}

class SimpleWebService implements WebService {
    @Override
    public String get(String page) {
        return "Content of " + page;
    }
}

abstract class WebServiceDecorator implements WebService {
    protected WebService service;
    
    public WebServiceDecorator(WebService s) { this.service = s; }
}

class AuthDecorator extends WebServiceDecorator {
    private String token;
    
    public AuthDecorator(WebService s, String token) {
        super(s);
        this.token = token;
    }
    
    @Override
    public String get(String page) {
        System.out.println("Authenticating with token: " + token);
        return service.get(page);
    }
}

class RateLimitDecorator extends WebServiceDecorator {
    private int requests = 0;
    
    public RateLimitDecorator(WebService s) { super(s); }
    
    @Override
    public String get(String page) {
        if (requests++ >= 5) {
            return "Rate limit exceeded";
        }
        return service.get(page);
    }
}

public class Example4_AuthDecorator {
    public static void main(String[] args) {
        WebService service = new SimpleWebService();
        service = new AuthDecorator(service, "abc123");
        service = new RateLimitDecorator(service);
        
        System.out.println(service.get("home"));
    }
}
