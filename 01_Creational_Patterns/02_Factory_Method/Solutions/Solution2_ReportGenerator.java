/**
 * Solution 2: Report Generator System
 */

import java.util.*;

interface Report {
    void generate(List<Map<String, Object>> data, ReportOptions options);
    void save(String filename);
    String getContent();
    String getFileExtension();
}

class ReportOptions {
    private Map<String, Object> options = new HashMap<>();
    
    public ReportOptions set(String key, Object value) {
        options.put(key, value);
        return this;
    }
    
    public Object get(String key) { return options.get(key); }
    public Object get(String key, Object defaultValue) { return options.getOrDefault(key, defaultValue); }
}

class PDFReport implements Report {
    private String content;
    
    public void generate(List<Map<String, Object>> data, ReportOptions options) {
        StringBuilder pdf = new StringBuilder();
        pdf.append("PDF Report\n");
        pdf.append("Font: ").append(options.get("font", "Arial")).append("\n");
        pdf.append("Page Size: ").append(options.get("pageSize", "A4")).append("\n\n");
        
        for (Map<String, Object> record : data) {
            pdf.append("Record: ").append(record).append("\n");
        }
        this.content = pdf.toString();
    }
    
    public void save(String filename) {
        System.out.println("Saving PDF: " + filename + getFileExtension());
    }
    
    public String getContent() { return content; }
    public String getFileExtension() { return ".pdf"; }
}

class ExcelReport implements Report {
    private String content;
    
    public void generate(List<Map<String, Object>> data, ReportOptions options) {
        StringBuilder excel = new StringBuilder();
        excel.append("Excel Report\n");
        excel.append("Include Charts: ").append(options.get("charts", false)).append("\n\n");
        
        if (!data.isEmpty()) {
            excel.append("Headers: ").append(String.join(", ", data.get(0).keySet())).append("\n");
            for (Map<String, Object> record : data) {
                excel.append("Row: ").append(String.join(", ", record.values().stream()
                    .map(String::valueOf).toArray(String[]::new))).append("\n");
            }
        }
        this.content = excel.toString();
    }
    
    public void save(String filename) {
        System.out.println("Saving Excel: " + filename + getFileExtension());
    }
    
    public String getContent() { return content; }
    public String getFileExtension() { return ".xlsx"; }
}

class CSVReport implements Report {
    private String content;
    
    public void generate(List<Map<String, Object>> data, ReportOptions options) {
        String delimiter = (String) options.get("delimiter", ",");
        StringBuilder csv = new StringBuilder();
        
        if (!data.isEmpty()) {
            csv.append(String.join(delimiter, data.get(0).keySet())).append("\n");
            for (Map<String, Object> record : data) {
                csv.append(String.join(delimiter, record.values().stream()
                    .map(String::valueOf).toArray(String[]::new))).append("\n");
            }
        }
        this.content = csv.toString();
    }
    
    public void save(String filename) {
        System.out.println("Saving CSV: " + filename + getFileExtension());
    }
    
    public String getContent() { return content; }
    public String getFileExtension() { return ".csv"; }
}

class JSONReport implements Report {
    private String content;
    
    public void generate(List<Map<String, Object>> data, ReportOptions options) {
        boolean pretty = (Boolean) options.get("pretty", true);
        StringBuilder json = new StringBuilder();
        
        json.append("{\n");
        json.append("  \"report\": {\n");
        json.append("    \"type\": \"JSON\",\n");
        json.append("    \"data\": [\n");
        
        for (int i = 0; i < data.size(); i++) {
            json.append("      ").append(data.get(i));
            if (i < data.size() - 1) json.append(",");
            json.append("\n");
        }
        
        json.append("    ]\n");
        json.append("  }\n");
        json.append("}");
        
        this.content = json.toString();
    }
    
    public void save(String filename) {
        System.out.println("Saving JSON: " + filename + getFileExtension());
    }
    
    public String getContent() { return content; }
    public String getFileExtension() { return ".json"; }
}

abstract class ReportFactory {
    public abstract Report createReport();
    
    public Report generateReport(List<Map<String, Object>> data, ReportOptions options) {
        if (data == null || data.isEmpty()) {
            throw new IllegalArgumentException("Data cannot be null or empty");
        }
        
        Report report = createReport();
        report.generate(data, options != null ? options : new ReportOptions());
        return report;
    }
}

class PDFReportFactory extends ReportFactory {
    public Report createReport() { return new PDFReport(); }
}

class ExcelReportFactory extends ReportFactory {
    public Report createReport() { return new ExcelReport(); }
}

class CSVReportFactory extends ReportFactory {
    public Report createReport() { return new CSVReport(); }
}

class JSONReportFactory extends ReportFactory {
    public Report createReport() { return new JSONReport(); }
}

public class Solution2_ReportGenerator {
    public static void main(String[] args) {
        List<Map<String, Object>> sampleData = Arrays.asList(
            createRecord("John Doe", 30, "Engineering", 75000),
            createRecord("Jane Smith", 28, "Marketing", 65000),
            createRecord("Bob Johnson", 35, "Sales", 70000)
        );
        
        ReportFactory[] factories = {
            new PDFReportFactory(),
            new ExcelReportFactory(),
            new CSVReportFactory(),
            new JSONReportFactory()
        };
        
        ReportOptions[] optionsArray = {
            new ReportOptions().set("font", "Times").set("pageSize", "Letter"),
            new ReportOptions().set("charts", true),
            new ReportOptions().set("delimiter", ";"),
            new ReportOptions().set("pretty", true)
        };
        
        for (int i = 0; i < factories.length; i++) {
            Report report = factories[i].generateReport(sampleData, optionsArray[i]);
            System.out.println("=== " + report.getClass().getSimpleName() + " ===");
            System.out.println(report.getContent());
            report.save("employee_report_" + (i + 1));
            System.out.println();
        }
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