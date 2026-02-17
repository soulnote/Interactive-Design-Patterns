/**
 * Exercise 2: Report Generator System (Intermediate Level)
 * 
 * PROBLEM STATEMENT:
 * Create a report generation system using Factory Method pattern that:
 * 1. Supports different report formats (PDF, Excel, CSV, JSON)
 * 2. Each format has different generation logic and file extensions
 * 3. Reports can be generated from different data sources
 * 4. Includes validation and error handling
 * 5. Supports custom formatting options
 * 
 * REQUIREMENTS:
 * - Report interface with generate() and save() methods
 * - Concrete implementations for each format
 * - Abstract ReportFactory with factory method
 * - Concrete factories for each report type
 * - Data validation and format-specific options
 * - File naming and path handling
 */

import java.util.*;

// TODO: Implement the report generation system
// 
// Your implementation should include:
// 1. Report interface with generate(data, options) and save(filename) methods
// 2. PDFReport, ExcelReport, CSVReport, JSONReport classes
// 3. Abstract ReportFactory class with createReport() method
// 4. Concrete factory classes for each report type
// 5. ReportOptions class for format-specific settings
// 6. Data validation and error handling
// 7. Main method demonstrating usage with sample data

public class ReportGeneratorExample {
    public static void main(String[] args) {
        // Test data
        List<Map<String, Object>> sampleData = Arrays.asList(
            createRecord("John Doe", 30, "Engineering", 75000),
            createRecord("Jane Smith", 28, "Marketing", 65000),
            createRecord("Bob Johnson", 35, "Sales", 70000)
        );
        
        // Test cases will be provided here
        // Your implementation should handle these scenarios:
        
        // 1. Generate PDF report with custom formatting
        // 2. Generate Excel report with charts
        // 3. Generate CSV report with custom delimiters
        // 4. Generate JSON report with nested structure
        // 5. Handle invalid data and format options
        // 6. Test file saving with different paths
    }
    
    private static Map<String, Object> createRecord(String name, int age, String dept, double salary) {
        Map<String, Object> record = new HashMap<>();
        record.put("name", name);
        record.put("age", age);
        record.put("department", dept);
        record.put("salary", salary);
        return record;
    }
}

/*
 * EVALUATION CRITERIA:
 * 1. Correct Factory Method implementation (35%)
 * 2. Proper format-specific logic (25%)
 * 3. Error handling and validation (20%)
 * 4. Code organization and quality (20%)
 * 
 * BONUS POINTS:
 * - Custom formatting options
 * - File compression support
 * - Progress tracking for large reports
 */