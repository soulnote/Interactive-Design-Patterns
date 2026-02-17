/**
 * Solution 4: Document Prototype
 */

class Document implements Cloneable {
    private String title, type;
    private java.util.List<String> sections;
    private java.util.Map<String, Object> metadata;
    
    public Document(String title, String type) {
        this.title = title; this.type = type;
        this.sections = new java.util.ArrayList<>();
        this.metadata = new java.util.HashMap<>();
    }
    
    public Document clone() {
        Document d = new Document(title, type);
        d.sections = new java.util.ArrayList<>(sections);
        d.metadata = new java.util.HashMap<>(metadata);
        return d;
    }
    
    public void addSection(String s) { sections.add(s); }
    public void setMeta(String k, Object v) { metadata.put(k, v); }
    public String getTitle() { return title; }
}

class DocTemplates {
    private static java.util.Map<String, Document> templates = new java.util.HashMap<>();
    static {
        Document report = new Document("Report Template", "report");
        report.addSection("Executive Summary");
        report.addSection("Introduction");
        report.addSection("Conclusion");
        templates.put("report", report);
        
        Document memo = new Document("Memo Template", "memo");
        memo.addSection("To");
        memo.addSection("From");
        memo.addSection("Subject");
        templates.put("memo", memo);
    }
    
    public static Document getTemplate(String type) { return templates.get(type).clone(); }
}

public class Solution4_DocumentPrototype {
    public static void main(String[] args) {
        Document d1 = DocTemplates.getTemplate("report");
        d1.setMeta("author", "John");
        
        Document d2 = DocTemplates.getTemplate("report");
        System.out.println(d2.getTitle());
    }
}
