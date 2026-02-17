/**
 * Solution 3: Bidding System
 */

import java.util.*;

interface Bidder {
    void update(String item, double bid);
}

class Auction {
    private Map<String, Double> items = new HashMap<>();
    private List<Bidder> bidders = new ArrayList<>();
    
    public void addItem(String item, double startPrice) {
        items.put(item, startPrice);
    }
    
    public void addBidder(Bidder b) { bidders.add(b); }
    
    public void newBid(String item, double amount) {
        items.put(item, amount);
        for (Bidder b : bidders) b.update(item, amount);
    }
}

class Buyer implements Bidder {
    private String name;
    public Buyer(String n) { name = n; }
    
    @Override
    public void update(String item, double bid) {
        System.out.println(name + " notified: " + item + " now $" + bid);
    }
}

public class Solution3_BiddingSystem {
    public static void main(String[] args) {
        Auction a = new Auction();
        a.addItem("iPhone", 500);
        a.addBidder(new Buyer("Alice"));
        a.addBidder(new Buyer("Bob"));
        
        a.newBid("iPhone", 550);
        a.newBid("iPhone", 600);
    }
}
