/**
 * Example 5: Database Adapter
 * 
 * Demonstrates adapting different database APIs to a common interface.
 */

// Target interface
interface Database {
    void connect();
    void disconnect();
    void execute(String query);
}

// Adaptee - Old database system
class LegacyDatabase {
    public void establishConnection() {
        System.out.println("Legacy: Establishing connection...");
    }
    
    public void closeConnection() {
        System.out.println("Legacy: Closing connection...");
    }
    
    public void runQuery(String sql) {
        System.out.println("Legacy: Running query - " + sql);
    }
}

// Adapter
class DatabaseAdapter implements Database {
    private LegacyDatabase legacyDb;
    
    public DatabaseAdapter() {
        this.legacyDb = new LegacyDatabase();
    }
    
    @Override
    public void connect() {
        legacyDb.establishConnection();
    }
    
    @Override
    public void disconnect() {
        legacyDb.closeConnection();
    }
    
    @Override
    public void execute(String query) {
        legacyDb.runQuery(query);
    }
}

public class Example5_DatabaseAdapter {
    public static void main(String[] args) {
        Database db = new DatabaseAdapter();
        
        System.out.println("=== Connecting ===");
        db.connect();
        
        System.out.println("\n=== Executing Query ===");
        db.execute("SELECT * FROM users");
        
        System.out.println("\n=== Disconnecting ===");
        db.disconnect();
    }
}
