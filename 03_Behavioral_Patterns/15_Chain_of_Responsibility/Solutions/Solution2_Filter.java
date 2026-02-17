git init/**
 * Solution 2: Filter Chain
 */
interface Filter {
    void setNext(Filter f);
    void process(String data);
}
abstract class FilterChain implements Filter {
    protected Filter next;
    public void setNext(Filter f) { next = f; }
    public void process(String data) {
        if (next != null) next.process(data);
    }
}
class SpamFilter extends FilterChain {
    public void process(String data) { System.out.println("Spam check"); super.process(data); }
}
public class Solution2_Filter {
    public static void main(String[] args) { new SpamFilter().process("data"); }
}
