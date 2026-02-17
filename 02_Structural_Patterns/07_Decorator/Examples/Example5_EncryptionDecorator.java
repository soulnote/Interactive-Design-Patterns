/**
 * Example 5: Encryption Decorator
 * 
 * Demonstrates adding encryption to data operations.
 */

interface DataStore {
    void save(String key, String data);
    String read(String key);
}

class FileDataStore implements DataStore {
    private java.util.Map<String, String> files = new java.util.HashMap<>();
    
    @Override
    public void save(String key, String data) {
        files.put(key, data);
    }
    
    @Override
    public String read(String key) {
        return files.get(key);
    }
}

abstract class DataStoreDecorator implements DataStore {
    protected DataStore store;
    
    public DataStoreDecorator(DataStore s) { this.store = s; }
    
    public void save(String key, String data) { }
    public String read(String key) { return null; }
}

class EncryptionDecorator extends DataStoreDecorator {
    public EncryptionDecorator(DataStore s) { super(s); }
    
    @Override
    public void save(String key, String data) {
        String encrypted = new StringBuilder(data).reverse().toString();
        store.save(key, encrypted);
    }
    
    @Override
    public String read(String key) {
        String data = store.read(key);
        return new StringBuilder(data).reverse().toString();
    }
}

public class Example5_EncryptionDecorator {
    public static void main(String[] args) {
        DataStore store = new FileDataStore();
        store = new EncryptionDecorator(store);
        
        store.save("secret", "Hello World");
        System.out.println(store.read("secret"));
    }
}
