/**
 * Solution 4: News Subscriber System
 */

import java.util.*;

interface Subscriber {
    void receive(String news);
}

class NewsAgency {
    private List<Subscriber> subs = new ArrayList<>();
    
    public void subscribe(Subscriber s) { subs.add(s); }
    public void unsubscribe(Subscriber s) { subs.remove(s); }
    public void publish(String news) {
        for (Subscriber s : subs) s.receive(news);
    }
}

class EmailSub implements Subscriber {
    private String email;
    public EmailSub(String e) { email = e; }
    @Override
    public void receive(String news) {
        System.out.println("[Email to " + email + "] " + news);
    }
}

public class Solution4_NewsSubscriber {
    public static void main(String[] args) {
        NewsAgency agency = new NewsAgency();
        agency.subscribe(new EmailSub("alice@test.com"));
        agency.subscribe(new EmailSub("bob@test.com"));
        
        agency.publish("Breaking: Java 21 released!");
    }
}
