/**
 * Example 1: Stream Decorator
 */

interface DataStream {
    String read();
    void write(String data);
}

class FileStream implements DataStream {
    private String data = "Original data";
    
    @Override
    public String read() { return data; }
    @Override
    public void write(String data) { this.data = data; }
}

abstract class StreamDecorator implements DataStream {
    protected DataStream stream;
    public StreamDecorator(DataStream s) { stream = s; }
}

class EncryptionDecorator extends StreamDecorator {
    public EncryptionDecorator(DataStream s) { super(s); }
    
    @Override
    public String read() { return decrypt(stream.read()); }
    @Override
    public void write(String data) { stream.write(encrypt(data)); }
    
    private String encrypt(String s) { return "ENC[" + s + "]"; }
    private String decrypt(String s) { return s.substring(4, s.length() - 1); }
}

class CompressionDecorator extends StreamDecorator {
    public CompressionDecorator(DataStream s) { super(s); }
    
    @Override
    public String read() { return decompress(stream.read()); }
    @Override
    public void write(String data) { stream.write(compress(data)); }
    
    private String compress(String s) { return "COMP[" + s.length() + ":" + s + "]"; }
    private String decompress(String s) { 
        int start = s.indexOf(":") + 1;
        int end = s.lastIndexOf("]");
        return s.substring(start, end);
    }
}

public class Example1_StreamDecorator {
    public static void main(String[] args) {
        DataStream stream = new FileStream();
        
        // Add encryption
        stream = new EncryptionDecorator(stream);
        stream.write("Secret message");
        System.out.println("Encrypted & Written: " + stream.read());
        
        // Add compression
        stream = new CompressionDecorator(stream);
        stream.write("Long message");
        System.out.println("Compressed & Encrypted: " + stream.read());
    }
}
