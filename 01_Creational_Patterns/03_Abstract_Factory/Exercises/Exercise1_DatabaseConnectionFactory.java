/**
 * Exercise 1: Database Connection Factory (Beginner Level)
 * 
 * PROBLEM STATEMENT:
 * Create a database abstraction layer using Abstract Factory pattern that:
 * 1. Supports multiple database systems (MySQL, PostgreSQL, Oracle)
 * 2. Each database family includes: Connection, Statement, ResultSet
 * 3. Uses Abstract Factory to create consistent product families
 * 4. Handles database-specific configurations
 * 
 * REQUIREMENTS:
 * - Abstract factory interface with createConnection(), createStatement(), createResultSet()
 * - Connection, Statement, ResultSet abstract products
 * - Concrete factories for each database type
 * - Client code that works with any database family
 */

public class Exercise1_DatabaseConnectionFactory {
    public static void main(String[] args) {
        // Test different database families
        System.out.println("=== Database Connection Factory ===");
        
        // Your implementation should handle these scenarios:
        
        // 1. Create MySQL database connection family
        // 2. Create PostgreSQL database connection family
        // 3. Create Oracle database connection family
        // 4. Demonstrate that each family works consistently
        // 5. Show database-specific configurations
    }
}

/*
 * EVALUATION CRITERIA:
 * 1. Correct Abstract Factory implementation (40%)
 * 2. Proper product hierarchy (25%)
 * 3. Database-specific implementations (20%)
 * 4. Code quality and structure (15%)
 */
