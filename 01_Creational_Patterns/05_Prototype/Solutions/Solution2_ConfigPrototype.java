/**
 * Solution 2: Configuration Prototype
 */

class AppConfig implements Cloneable {
    private String name, env, dbUrl;
    private int maxConn;
    private java.util.Map<String, String> props;
    
    public AppConfig(String name, String env, String dbUrl, int maxConn) {
        this.name = name; this.env = env; this.dbUrl = dbUrl;
        this.maxConn = maxConn; this.props = new java.util.HashMap<>();
    }
    
    public AppConfig clone() {
        AppConfig c = new AppConfig(name, env, dbUrl, maxConn);
        c.props = new java.util.HashMap<>(props);
        return c;
    }
    
    public void set(String k, String v) { props.put(k, v); }
    public String get(String k) { return props.get(k); }
    public String getName() { return name; }
    public String getEnv() { return env; }
}

class ConfigCache {
    private static java.util.Map<String, AppConfig> cache = new java.util.HashMap<>();
    static {
        cache.put("dev", new AppConfig("myapp", "dev", "jdbc:mysql://localhost:3306/devdb", 10));
        cache.put("prod", new AppConfig("myapp", "prod", "jdbc:mysql://prod:3306/proddb", 100));
    }
    
    public static AppConfig getConfig(String env) { return cache.get(env).clone(); }
}

public class Solution2_ConfigPrototype {
    public static void main(String[] args) {
        AppConfig dev = ConfigCache.getConfig("dev");
        dev.set("debug", "true");
        
        AppConfig prod = ConfigCache.getConfig("prod");
        System.out.println("Dev env: " + dev.getEnv());
        System.out.println("Prod env: " + prod.getEnv());
    }
}
