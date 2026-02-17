/**
 * Solution 1: Compression Strategy
 */

interface CompressionStrategy {
    void compress(String file);
}

class ZipCompression implements CompressionStrategy {
    @Override
    public void compress(String file) {
        System.out.println("Compressing " + file + " using ZIP");
    }
}

class RarCompression implements CompressionStrategy {
    @Override
    public void compress(String file) {
        System.out.println("Compressing " + file + " using RAR");
    }
}

class Compressor {
    private CompressionStrategy strategy;
    
    public void setStrategy(CompressionStrategy s) { strategy = s; }
    public void compressFile(String file) { strategy.compress(file); }
}

public class Solution1_CompressionStrategy {
    public static void main(String[] args) {
        Compressor c = new Compressor();
        c.setStrategy(new ZipCompression());
        c.compressFile("data.txt");
        
        c.setStrategy(new RarCompression());
        c.compressFile("data.txt");
    }
}
