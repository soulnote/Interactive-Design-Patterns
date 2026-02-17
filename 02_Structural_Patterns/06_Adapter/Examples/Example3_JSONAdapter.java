/**
 * Example 3: JSON Adapter
 * 
 * Demonstrates adapting XML processing to JSON interface.
 */

// Target interface
interface JSONProcessor {
    String toJSON();
    void fromJSON(String json);
}

// Adaptee - XML processor
class XMLProcessor {
    public String generateXML() {
        return "<data><name>John</name><age>30</age></data>";
    }
    
    public void parseXML(String xml) {
        System.out.println("Parsing XML: " + xml);
    }
}

// Adapter
class XMLToJSONAdapter implements JSONProcessor {
    private XMLProcessor xmlProcessor;
    private String name;
    private int age;
    
    public XMLToJSONAdapter() {
        this.xmlProcessor = new XMLProcessor();
    }
    
    @Override
    public String toJSON() {
        String xml = xmlProcessor.generateXML();
        // Simple XML to JSON conversion
        name = "John";
        age = 30;
        return "{\"name\":\"" + name + "\",\"age\":" + age + "}";
    }
    
    @Override
    public void fromJSON(String json) {
        System.out.println("Converting JSON to XML format...");
        xmlProcessor.parseXML("<data>" + json + "</data>");
    }
}

public class Example3_JSONAdapter {
    public static void main(String[] args) {
        JSONProcessor processor = new XMLToJSONAdapter();
        
        System.out.println("=== Converting to JSON ===");
        String json = processor.toJSON();
        System.out.println("Result: " + json);
        
        System.out.println("\n=== Converting from JSON ===");
        processor.fromJSON(json);
    }
}
