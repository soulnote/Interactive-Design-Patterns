/**
 * Example 2: Logging Decorator
 * 
 * Demonstrates adding logging functionality to any operation.
 */

interface DataProcessor {
    String process(String data);
}

class DataProcessorImpl implements DataProcessor {
    @Override
    public String process(String data) {
        return "Processed: " + data;
    }
}

abstract class DataProcessorDecorator implements DataProcessor {
    protected DataProcessor processor;
    
    public DataProcessorDecorator(DataProcessor p) {
        this.processor = p;
    }
}

class LoggingDecorator extends DataProcessorDecorator {
    public LoggingDecorator(DataProcessor p) { super(p); }
    
    @Override
    public String process(String data) {
        System.out.println("Before: " + data);
        String result = processor.process(data);
        System.out.println("After: " + result);
        return result;
    }
}

class ValidationDecorator extends DataProcessorDecorator {
    public ValidationDecorator(DataProcessor p) { super(p); }
    
    @Override
    public String process(String data) {
        if (data == null || data.isEmpty()) {
            throw new IllegalArgumentException("Data cannot be empty");
        }
        return processor.process(data);
    }
}

public class Example2_LoggingDecorator {
    public static void main(String[] args) {
        DataProcessor processor = new DataProcessorImpl();
        processor = new LoggingDecorator(processor);
        processor = new ValidationDecorator(processor);
        
        System.out.println(processor.process("Hello"));
    }
}
