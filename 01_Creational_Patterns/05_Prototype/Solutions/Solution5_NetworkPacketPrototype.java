/**
 * Solution 5: Network Packet Prototype
 */

class NetworkPacket implements Cloneable {
    private String protocol, sourceIP, destIP;
    private int port, payloadSize;
    private byte[] data;
    
    public NetworkPacket(String protocol, String src, String dest, int port, int size) {
        this.protocol = protocol; sourceIP = src; destIP = dest; port = port; payloadSize = size;
    }
    
    public NetworkPacket clone() {
        return new NetworkPacket(protocol, sourceIP, destIP, port, payloadSize);
    }
    
    public void setSourceIP(String ip) { sourceIP = ip; }
    public void setDestIP(String ip) { destIP = ip; }
    public String getProtocol() { return protocol; }
}

class PacketFactory {
    private static java.util.Map<String, NetworkPacket> packets = new java.util.HashMap<>();
    static {
        packets.put("tcp", new NetworkPacket("TCP", "0.0.0.0", "0.0.0.0", 80, 1500));
        packets.put("udp", new NetworkPacket("UDP", "0.0.0.0", "0.0.0.0", 53, 512));
    }
    
    public static NetworkPacket getPacket(String type) { return packets.get(type).clone(); }
}

public class Solution5_NetworkPacketPrototype {
    public static void main(String[] args) {
        NetworkPacket p1 = PacketFactory.getPacket("tcp");
        p1.setSourceIP("192.168.1.1");
        p1.setDestIP("10.0.0.1");
        
        NetworkPacket p2 = PacketFactory.getPacket("tcp");
        System.out.println(p2.getProtocol() + " packet created");
    }
}
