/**
 * Solution 4: Computer Builder
 */

class Computer {
    private String cpu, ram, storage, gpu;
    private String os;
    private boolean bluetooth, wifi;
    
    private Computer(Builder b) {
        this.cpu = b.cpu; this.ram = b.ram; this.storage = b.storage;
        this.gpu = b.gpu; this.os = b.os;
        this.bluetooth = b.bluetooth; this.wifi = b.wifi;
    }
    
    @Override
    public String toString() {
        return "Computer: " + cpu + ", " + ram + " RAM, " + storage + 
            ", " + gpu + ", OS: " + os +
            (bluetooth ? ", Bluetooth" : "") + (wifi ? ", WiFi" : "");
    }
    
    static class Builder {
        private String cpu = "i5", ram = "8GB", storage = "256GB SSD", gpu = "integrated";
        private String os = "Windows";
        private boolean bluetooth, wifi;
        
        public Builder cpu(String c) { cpu = c; return this; }
        public Builder ram(String r) { ram = r; return this; }
        public Builder storage(String s) { storage = s; return this; }
        public Builder gpu(String g) { gpu = g; return this; }
        public Builder os(String o) { os = o; return this; }
        public Builder bluetooth(boolean b) { bluetooth = b; return this; }
        public Builder wifi(boolean w) { wifi = w; return this; }
        
        public Computer build() { return new Computer(this); }
    }
}

public class Solution4_ComputerBuilder {
    public static void main(String[] args) {
        Computer comp = new Computer.Builder()
            .cpu("i9")
            .ram("32GB")
            .storage("1TB SSD")
            .gpu("RTX 4090")
            .os("Ubuntu")
            .bluetooth(true)
            .wifi(true)
            .build();
        
        System.out.println(comp);
    }
}
