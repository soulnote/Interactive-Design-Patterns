/**
 * Example 2: File Adapter
 * 
 * This example demonstrates the Adapter pattern for converting 
 * different file format interfaces to a common interface.
 */

// Target interface that client expects
interface FileProcessor {
    void readFile(String filename);
    void writeFile(String filename, String content);
}

// Adaptee - legacy class with different interface
class LegacyFileSystem {
    public void open(String path) {
        System.out.println("Legacy: Opening file at " + path);
    }
    
    public String read() {
        System.out.println("Legacy: Reading file content");
        return "Legacy file content";
    }
    
    public void save(String data) {
        System.out.println("Legacy: Saving data: " + data);
    }
    
    public void close() {
        System.out.println("Legacy: Closing file");
    }
}

// Adapter class
class FileAdapter implements FileProcessor {
    private LegacyFileSystem legacyFile;
    private String currentFile;
    
    public FileAdapter() {
        this.legacyFile = new LegacyFileSystem();
    }
    
    @Override
    public void readFile(String filename) {
        currentFile = filename;
        legacyFile.open(filename);
        String content = legacyFile.read();
        System.out.println("Adapter: Processed content - " + content);
    }
    
    @Override
    public void writeFile(String filename, String content) {
        currentFile = filename;
        legacyFile.open(filename);
        legacyFile.save(content);
        legacyFile.close();
    }
}

// Main
public class Example2_FileAdapter {
    public static void main(String[] args) {
        FileProcessor processor = new FileAdapter();
        
        System.out.println("=== Reading File ===");
        processor.readFile("data.txt");
        
        System.out.println("\n=== Writing File ===");
        processor.writeFile("output.txt", "New content");
    }
}

/*
 * Key Points:
 * 1. Adapter converts LegacyFileSystem interface to FileProcessor interface
 * 2. Client code works with FileProcessor, unaware of legacy system
 * 3. Allows integration of legacy code with new systems
 */
