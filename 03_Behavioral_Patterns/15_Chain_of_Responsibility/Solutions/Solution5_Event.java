
/**
 * Solution 5: Event Chain
 */
interface EventHandler {
    void setNext(EventHandler h);
    void handle(String event);
}
abstract class EventChain implements EventHandler {
    protected EventHandler next;
    public void setNext(EventHandler h) { next = h; }
    public void handle(String event) {
        if (next != null) next.handle(event);
    }
}
class ClickHandler extends EventChain {
    public void handle(String event) { System.out.println("Click handled"); super.handle(event); }
}
public class Solution5_Event {
    public static void main(String[] args) { new ClickHandler().handle("click"); }
}
