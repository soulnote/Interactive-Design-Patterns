/**
 * Example 2: Database Connection Factory
 * Parameterized Factory Method for different database types
 */

import java.util.concurrent.ConcurrentHashMap;
import java.util.Map;

interface DatabaseConnection {
    void connect();
    void executeQuery(String query);
    void disconnect();
    String getConnectionInfo();
}

class MySQLConnection implements DatabaseConnection {
    private String host;
    
    public MySQLConnection(String host) { this.host = host; }
    
    public void connect() { System.out.println("Connecting to MySQL at " + host); }
    public void executeQuery(String query) { System.out.println("MySQL executing: " + query); }
    public void disconnect() { System.out.println("Disconnecting from MySQL"); }
    public String getConnectionInfo() { return "MySQL Connection to " + host; }
}

class PostgreSQLConnection implements DatabaseConnection {
    private String host;
    
    public PostgreSQLConnection(String host) { this.host = host; }
    
    public void connect() { System.out.println("Connecting to PostgreSQL at " + host); }
    public void executeQuery(String query) { System.out.println("PostgreSQL executing: " + query); }
    public void disconnect() { System.out.println("Disconnecting from PostgreSQL"); }
    public String getConnectionInfo() { return "PostgreSQL Connection to " + host; }
}

class OracleConnection implements DatabaseConnection {
    private String host;
    
    public OracleConnection(String host) { this.host = host; }
    
    public void connect() { System.out.println("Connecting to Oracle at " + host); }
    public void executeQuery(String query) { System.out.println("Oracle executing: " + query); }
    public void disconnect() { System.out.println("Disconnecting from Oracle"); }
    public String getConnectionInfo() { return "Oracle Connection to " + host; }
}

class DatabaseConnectionFactory {
    private static final Map<String, DatabaseConnection> connectionPool = new ConcurrentHashMap<>();
    
    public static DatabaseConnection createConnection(String type, String host) {
        String key = type + ":" + host;
        return connectionPool.computeIfAbsent(key, k -> {
            switch (type.toLowerCase()) {
                case "mysql": return new MySQLConnection(host);
                case "postgresql": return new PostgreSQLConnection(host);
                case "oracle": return new OracleConnection(host);
                default: throw new IllegalArgumentException("Unknown database type: " + type);
            }
        });
    }
    
    public static void clearPool() { connectionPool.clear(); }
}

public class DatabaseConnectionExample {
    public static void main(String[] args) {
        String[] dbTypes = {"mysql", "postgresql", "oracle"};
        String[] hosts = {"localhost", "prod-server"};
        
        for (String dbType : dbTypes) {
            for (String host : hosts) {
                DatabaseConnection conn = DatabaseConnectionFactory.createConnection(dbType, host);
                conn.connect();
                conn.executeQuery("SELECT * FROM users");
                System.out.println("Info: " + conn.getConnectionInfo());
                conn.disconnect();
                System.out.println();
            }
        }
    }
}