/**
 * Example 1: Document Processing System
 * Factory Method for creating different document processors
 */

import java.util.*;

// Product interface
interface Document {
    void open();
    void process();
    void save();
    void close();
}

// Concrete Products
class PDFDocument implements Document {
    private String content = "";
    
    public void open() { System.out.println("Opening PDF document"); }
    public void process() { System.out.println("Processing PDF with OCR"); }
    public void save() { System.out.println("Saving PDF document"); }
    public void close() { System.out.println("Closing PDF document"); }
}

class WordDocument implements Document {
    public void open() { System.out.println("Opening Word document"); }
    public void process() { System.out.println("Processing Word document"); }
    public void save() { System.out.println("Saving Word document"); }
    public void close() { System.out.println("Closing Word document"); }
}

class ExcelDocument implements Document {
    public void open() { System.out.println("Opening Excel document"); }
    public void process() { System.out.println("Processing Excel formulas"); }
    public void save() { System.out.println("Saving Excel document"); }
    public void close() { System.out.println("Closing Excel document"); }
}

// Creator
abstract class DocumentProcessor {
    public abstract Document createDocument();
    
    public void processDocument() {
        Document doc = createDocument();
        doc.open();
        doc.process();
        doc.save();
        doc.close();
    }
}

// Concrete Creators
class PDFProcessor extends DocumentProcessor {
    public Document createDocument() { return new PDFDocument(); }
}

class WordProcessor extends DocumentProcessor {
    public Document createDocument() { return new WordDocument(); }
}

class ExcelProcessor extends DocumentProcessor {
    public Document createDocument() { return new ExcelDocument(); }
}

public class DocumentProcessorExample {
    public static void main(String[] args) {
        DocumentProcessor[] processors = {
            new PDFProcessor(),
            new WordProcessor(), 
            new ExcelProcessor()
        };
        
        for (DocumentProcessor processor : processors) {
            processor.processDocument();
            System.out.println();
        }
    }
}