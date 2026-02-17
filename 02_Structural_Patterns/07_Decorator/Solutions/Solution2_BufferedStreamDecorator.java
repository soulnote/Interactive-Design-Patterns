/**
 * Solution 2: Buffered Stream Decorator
 */

interface Stream {
    void write(String data);
    String read();
}

class BasicStream implements Stream {
    private String data = "";
    @Override
    public void write(String d) { data = d; }
    @Override
    public String read() { return data; }
}

abstract class StreamDecorator implements Stream {
    protected Stream s;
    public StreamDecorator(Stream s) { this.s = s; }
}

class BufferedWriter extends StreamDecorator {
    private java.util.List<String> buffer = new java.util.ArrayList<>();
    public BufferedWriter(Stream s) { super(s); }
    
    public void write(String data) { 
        buffer.add(data); 
        if (buffer.size() >= 3) flush();
    }
    
    public void flush() {
        if (!buffer.isEmpty()) {
            s.write(String.join("", buffer));
            buffer.clear();
        }
    }
    
    public String read() { return s.read(); }
}

public class Solution2_BufferedStreamDecorator {
    public static void main(String[] args) {
        Stream s = new BasicStream();
        BufferedWriter bw = new BufferedWriter(s);
        
        bw.write("Hello ");
        bw.write("World ");
        bw.write("!");
        bw.flush();
        
        System.out.println(s.read());
    }
}
