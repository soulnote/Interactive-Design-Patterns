/**
 * Solution 1: Database Connection Factory
 */

import java.util.*;

// Abstract Products
interface DBConnection {
    void connect();
    void disconnect();
    boolean isConnected();
    String getConnectionString();
}

interface DBStatement {
    void execute(String query);
    DBResultSet executeQuery(String query);
}

interface DBResultSet {
    List<Map<String, Object>> getResults();
    boolean next();
}

// Concrete Products - MySQL
class MySQLConnection implements DBConnection {
    private boolean connected;
    private String host, database;
    
    public MySQLConnection(String host, String database) {
        this.host = host; this.database = database;
    }
    
    @Override
    public void connect() {
        System.out.println("Connecting to MySQL: " + host + "/" + database);
        connected = true;
    }
    
    @Override
    public void disconnect() { connected = false; }
    @Override
    public boolean isConnected() { return connected; }
    @Override
    public String getConnectionString() { return "jdbc:mysql://" + host + "/" + database; }
}

class MySQLStatement implements DBStatement {
    private DBConnection conn;
    public MySQLStatement(DBConnection conn) { this.conn = conn; }
    
    @Override
    public void execute(String query) {
        System.out.println("MySQL executing: " + query);
    }
    
    @Override
    public DBResultSet executeQuery(String query) {
        System.out.println("MySQL executing query: " + query);
        return new MySQLResultSet();
    }
}

class MySQLResultSet implements DBResultSet {
    private List<Map<String, Object>> data = new ArrayList<>();
    
    public MySQLResultSet() {
        Map<String, Object> row = new HashMap<>();
        row.put("id", 1); row.put("name", "John");
        data.add(row);
    }
    
    @Override
    public List<Map<String, Object>> getResults() { return data; }
    @Override
    public boolean next() { return !data.isEmpty(); }
}

// Concrete Products - PostgreSQL
class PostgreSQLConnection implements DBConnection {
    private boolean connected;
    private String host, database;
    
    public PostgreSQLConnection(String host, String database) {
        this.host = host; this.database = database;
    }
    
    @Override
    public void connect() {
        System.out.println("Connecting to PostgreSQL: " + host + "/" + database);
        connected = true;
    }
    
    @Override
    public void disconnect() { connected = false; }
    @Override
    public boolean isConnected() { return connected; }
    @Override
    public String getConnectionString() { return "jdbc:postgresql://" + host + "/" + database; }
}

class PostgreSQLStatement implements DBStatement {
    private DBConnection conn;
    public PostgreSQLStatement(DBConnection conn) { this.conn = conn; }
    
    @Override
    public void execute(String query) {
        System.out.println("PostgreSQL executing: " + query);
    }
    
    @Override
    public DBResultSet executeQuery(String query) {
        System.out.println("PostgreSQL executing query: " + query);
        return new PostgreSQLResultSet();
    }
}

class PostgreSQLResultSet implements DBResultSet {
    private List<Map<String, Object>> data = new ArrayList<>();
    
    public PostgreSQLResultSet() {
        Map<String, Object> row = new HashMap<>();
        row.put("id", 2); row.put("name", "Jane");
        data.add(row);
    }
    
    @Override
    public List<Map<String, Object>> getResults() { return data; }
    @Override
    public boolean next() { return !data.isEmpty(); }
}

// Concrete Products - Oracle
class OracleConnection implements DBConnection {
    private boolean connected;
    private String serviceName;
    
    public OracleConnection(String serviceName) { this.serviceName = serviceName; }
    
    @Override
    public void connect() {
        System.out.println("Connecting to Oracle: " + serviceName);
        connected = true;
    }
    
    @Override
    public void disconnect() { connected = false; }
    @Override
    public boolean isConnected() { return connected; }
    @Override
    public String getConnectionString() { return "jdbc:oracle:thin:@" + serviceName; }
}

class OracleStatement implements DBStatement {
    private DBConnection conn;
    public OracleStatement(DBConnection conn) { this.conn = conn; }
    
    @Override
    public void execute(String query) {
        System.out.println("Oracle executing: " + query);
    }
    
    @Override
    public DBResultSet executeQuery(String query) {
        System.out.println("Oracle executing query: " + query);
        return new OracleResultSet();
    }
}

class OracleResultSet implements DBResultSet {
    private List<Map<String, Object>> data = new ArrayList<>();
    
    public OracleResultSet() {
        Map<String, Object> row = new HashMap<>();
        row.put("ID", 3); row.put("NAME", "Bob");
        data.add(row);
    }
    
    @Override
    public List<Map<String, Object>> getResults() { return data; }
    @Override
    public boolean next() { return !data.isEmpty(); }
}

// Abstract Factory
interface DatabaseFactory {
    DBConnection createConnection();
    DBStatement createStatement();
}

// Concrete Factories
class MySQLFactory implements DatabaseFactory {
    private String host, database;
    
    public MySQLFactory(String host, String database) {
        this.host = host; this.database = database;
    }
    
    @Override
    public DBConnection createConnection() { return new MySQLConnection(host, database); }
    @Override
    public DBStatement createStatement() { return new MySQLStatement(createConnection()); }
}

class PostgreSQLFactory implements DatabaseFactory {
    private String host, database;
    
    public PostgreSQLFactory(String host, String database) {
        this.host = host; this.database = database;
    }
    
    @Override
    public DBConnection createConnection() { return new PostgreSQLConnection(host, database); }
    @Override
    public DBStatement createStatement() { return new PostgreSQLStatement(createConnection()); }
}

class OracleFactory implements DatabaseFactory {
    private String serviceName;
    
    public OracleFactory(String serviceName) { this.serviceName = serviceName; }
    
    @Override
    public DBConnection createConnection() { return new OracleConnection(serviceName); }
    @Override
    public DBStatement createStatement() { return new OracleStatement(createConnection()); }
}

// Client Code
class DatabaseClient {
    private DBConnection connection;
    private DBStatement statement;
    
    public DatabaseClient(DatabaseFactory factory) {
        this.connection = factory.createConnection();
        this.statement = factory.createStatement();
    }
    
    public void executeQuery(String query) {
        connection.connect();
        DBResultSet rs = statement.executeQuery(query);
        System.out.println("Results: " + rs.getResults());
        connection.disconnect();
    }
}

// Main
public class Solution1_DatabaseConnectionFactory {
    public static void main(String[] args) {
        System.out.println("=== Database Abstract Factory Demo ===\n");
        
        // MySQL Family
        System.out.println("--- MySQL Family ---");
        DatabaseClient mysqlClient = new DatabaseClient(new MySQLFactory("localhost", "mydb"));
        mysqlClient.executeQuery("SELECT * FROM users");
        
        // PostgreSQL Family
        System.out.println("\n--- PostgreSQL Family ---");
        DatabaseClient pgClient = new DatabaseClient(new PostgreSQLFactory("localhost", "mydb"));
        pgClient.executeQuery("SELECT * FROM users");
        
        // Oracle Family
        System.out.println("\n--- Oracle Family ---");
        DatabaseClient oracleClient = new DatabaseClient(new OracleFactory("orcl"));
        oracleClient.executeQuery("SELECT * FROM users");
    }
}
