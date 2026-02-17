/**
 * Solution 3: Report Generation Facade
 */

class DataCollector { void collect() { } }
class ReportFormatter { void format() { } }
class ReportPrinter { void print() { } }

class ReportFacade {
    private DataCollector collector;
    private ReportFormatter formatter;
    private ReportPrinter printer;
    
    public ReportFacade() {
        this.collector = new DataCollector();
        this.formatter = new ReportFormatter();
        this.printer = new ReportPrinter();
    }
    
    public void generate() {
        collector.collect();
        formatter.format();
        printer.print();
    }
}

public class Solution3_ReportFacade {
    public static void main(String[] args) {
        ReportFacade report = new ReportFacade();
        report.generate();
    }
}
