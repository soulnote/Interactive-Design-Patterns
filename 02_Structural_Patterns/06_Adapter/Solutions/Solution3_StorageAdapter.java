/**
 * Solution 3: Storage Adapter
 */

interface Storage {
    void save(String file, String data);
    String load(String file);
}

class CloudStorage {
    public void uploadFile(String path, byte[] data) {
        System.out.println("Cloud: Uploading " + path);
    }
    
    public byte[] downloadFile(String path) {
        System.out.println("Cloud: Downloading " + path);
        return "data".getBytes();
    }
}

class StorageAdapter implements Storage {
    private CloudStorage cloud;
    
    public StorageAdapter() { this.cloud = new CloudStorage(); }
    
    @Override
    public void save(String file, String data) {
        cloud.uploadFile(file, data.getBytes());
    }
    
    @Override
    public String load(String file) {
        return new String(cloud.downloadFile(file));
    }
}

public class Solution3_StorageAdapter {
    public static void main(String[] args) {
        Storage storage = new StorageAdapter();
        storage.save("test.txt", "Hello Cloud");
        System.out.println("Loaded: " + storage.load("test.txt"));
    }
}
