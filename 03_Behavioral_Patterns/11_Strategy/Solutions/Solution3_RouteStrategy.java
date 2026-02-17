/**
 * Solution 3: Route Strategy
 */

interface RouteStrategy {
    String findRoute(String from, String to);
}

class CarRoute implements RouteStrategy {
    @Override
    public String findRoute(String from, String to) {
        return "Driving route from " + from + " to " + to;
    }
}

class WalkRoute implements RouteStrategy {
    @Override
    public String findRoute(String from, String to) {
        return "Walking route from " + from + " to " + to;
    }
}

class Navigator {
    private RouteStrategy strategy;
    
    public void setStrategy(RouteStrategy s) { strategy = s; }
    public String navigate(String from, String to) { return strategy.findRoute(from, to); }
}

public class Solution3_RouteStrategy {
    public static void main(String[] args) {
        Navigator nav = new Navigator();
        
        nav.setStrategy(new CarRoute());
        System.out.println(nav.navigate("A", "B"));
        
        nav.setStrategy(new WalkRoute());
        System.out.println(nav.navigate("A", "B"));
    }
}
